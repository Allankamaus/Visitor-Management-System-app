/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { useEffect, useRef, useState } from 'react';
import { AppShell } from './components/AppShell';
import { KotlinSourceModal } from './components/KotlinSourceModal';
import {
  INITIAL_CLEARANCE_LOG,
  INITIAL_ESTATES,
  INITIAL_NOTIFICATIONS,
  INITIAL_PASSES,
  INITIAL_PENDING_REQUESTS,
  INITIAL_TRAFFIC_STATS,
} from './data/seedData';
import { AdminPrivacyScreen } from './screens/AdminPrivacyScreen';
import { CreatePassScreen } from './screens/CreatePassScreen';
import { EstatesDirectoryScreen } from './screens/EstatesDirectoryScreen';
import { GateVerifyScreen } from './screens/GateVerifyScreen';
import { PassCreatedScreen } from './screens/PassCreatedScreen';
import { PendingApprovalsScreen } from './screens/PendingApprovalsScreen';
import { PortalAuthScreen } from './screens/PortalAuthScreen';
import { RequestPassScreen } from './screens/RequestPassScreen';
import { VisitorsHubScreen } from './screens/VisitorsHubScreen';
import {
  ClearanceLogEntry,
  DailyTrafficStat,
  NotificationItem,
  PassType,
  PendingRequest,
  RetentionHours,
  ScreenId,
  UserRole,
  VisitorPass,
} from './types/vms';

const STORAGE_KEY = 'executive_vms_state_v1';

interface PersistedVmsState {
  selectedEstateId: string;
  currentRole: UserRole;
  passes: VisitorPass[];
  activePassId: string;
  pendingRequests: PendingRequest[];
  clearanceLogs: ClearanceLogEntry[];
  retentionHours: RetentionHours;
  trafficStats: DailyTrafficStat[];
  scrubbedCount: number;
  lastPurgeLabel: string;
}

function loadInitialState(): PersistedVmsState {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw) as Partial<PersistedVmsState>;
      if (parsed.passes && parsed.pendingRequests && parsed.clearanceLogs) {
        return {
          selectedEstateId: parsed.selectedEstateId || 'pinecrest',
          currentRole: parsed.currentRole || 'resident',
          passes: parsed.passes,
          activePassId: parsed.activePassId || parsed.passes[0]?.id || '#PV-8409',
          pendingRequests: parsed.pendingRequests,
          clearanceLogs: parsed.clearanceLogs,
          retentionHours: parsed.retentionHours || 24,
          trafficStats: parsed.trafficStats || INITIAL_TRAFFIC_STATS,
          scrubbedCount: parsed.scrubbedCount ?? 14,
          lastPurgeLabel: parsed.lastPurgeLabel || 'Thu 15 Oct, 02:00',
        };
      }
    }
  } catch {
    // Ignore storage read error
  }
  return {
    selectedEstateId: 'pinecrest',
    currentRole: 'resident',
    passes: INITIAL_PASSES,
    activePassId: '#PV-8409',
    pendingRequests: INITIAL_PENDING_REQUESTS,
    clearanceLogs: INITIAL_CLEARANCE_LOG,
    retentionHours: 24,
    trafficStats: INITIAL_TRAFFIC_STATS,
    scrubbedCount: 14,
    lastPurgeLabel: 'Thu 15 Oct, 02:00',
  };
}

export default function App() {
  const initial = loadInitialState();

  const [currentScreen, setCurrentScreen] = useState<ScreenId>('estates');
  const [selectedEstateId, setSelectedEstateId] = useState<string>(initial.selectedEstateId);
  const [currentRole, setCurrentRole] = useState<UserRole>(initial.currentRole);
  const [passes, setPasses] = useState<VisitorPass[]>(initial.passes);
  const [activePassId, setActivePassId] = useState<string>(initial.activePassId);
  const [pendingRequests, setPendingRequests] = useState<PendingRequest[]>(initial.pendingRequests);
  const [clearanceLogs, setClearanceLogs] = useState<ClearanceLogEntry[]>(initial.clearanceLogs);
  const [lastVerifiedPass, setLastVerifiedPass] = useState<VisitorPass | null>(
    initial.passes.find((p) => p.id === '#PV-8409') || initial.passes[0] || null
  );
  const [retentionHours, setRetentionHours] = useState<RetentionHours>(initial.retentionHours);
  const [trafficStats, setTrafficStats] = useState<DailyTrafficStat[]>(initial.trafficStats);
  const [scrubbedCount, setScrubbedCount] = useState<number>(initial.scrubbedCount);
  const [lastPurgeLabel, setLastPurgeLabel] = useState<string>(initial.lastPurgeLabel);

  const [notifications, setNotifications] = useState<NotificationItem[]>(INITIAL_NOTIFICATIONS);
  const [showNotifications, setShowNotifications] = useState(false);
  const [showKotlinSource, setShowKotlinSource] = useState(false);
  const [toast, setToast] = useState<string | null>(null);
  const toastTimerRef = useRef<number | null>(null);

  useEffect(() => {
    try {
      const snapshot: PersistedVmsState = {
        selectedEstateId,
        currentRole,
        passes,
        activePassId,
        pendingRequests,
        clearanceLogs,
        retentionHours,
        trafficStats,
        scrubbedCount,
        lastPurgeLabel,
      };
      localStorage.setItem(STORAGE_KEY, JSON.stringify(snapshot));
    } catch {
      // Ignore storage quota errors
    }
  }, [
    selectedEstateId,
    currentRole,
    passes,
    activePassId,
    pendingRequests,
    clearanceLogs,
    retentionHours,
    trafficStats,
    scrubbedCount,
    lastPurgeLabel,
  ]);

  const showToast = (msg: string) => {
    setToast(msg);
    if (toastTimerRef.current) window.clearTimeout(toastTimerRef.current);
    toastTimerRef.current = window.setTimeout(() => setToast(null), 3500);
  };

  const selectedEstate =
    INITIAL_ESTATES.find((e) => e.id === selectedEstateId) || INITIAL_ESTATES[0];

  const activePass = passes.find((p) => p.id === activePassId) || passes[0];

  const handleCreatePass = (data: {
    guestName: string;
    passType: PassType;
    arrivalDate: string;
    expectedTime: string;
    carPlate: string;
    whatsapp: boolean;
    sms: boolean;
  }) => {
    const idNum = Math.floor(8411 + Math.random() * 1500);
    const pin = String(Math.floor(100000 + Math.random() * 899999));
    const newPass: VisitorPass = {
      id: `#PV-${idNum}`,
      pin,
      estateId: selectedEstate.id,
      estateName: selectedEstate.name,
      unit: selectedEstate.unitLabel,
      guestName: data.guestName.trim() || 'Guest Visitor',
      passType: data.passType,
      arrivalDate: data.arrivalDate,
      expectedTime: data.expectedTime,
      arrivalDisplay: `${data.arrivalDate.split('/').slice(0, 2).join('/')} • ${data.expectedTime}`,
      carPlate: data.carPlate.trim().toUpperCase() || 'WALK-IN',
      status: 'Pending Gate Arrival',
      hostName: 'Elena Vance',
      deliveryChannels: { whatsapp: data.whatsapp, sms: data.sms },
      createdAt: new Date().toISOString(),
    };
    setPasses((prev) => [newPass, ...prev]);
    setActivePassId(newPass.id);
    setCurrentScreen('pass-created');
    showToast(`Pass ${newPass.id} created (PIN ${pin.slice(0, 3)} ${pin.slice(3)})`);
  };

  const handleSubmitSelfServiceRequest = (data: {
    firstName: string;
    lastName: string;
    email: string;
    mobile: string;
    hostName: string;
    hostRole: string;
    purpose: string;
    dateTime: string;
    vehiclePlate: string;
    signatureDataUrl?: string;
  }) => {
    const reqId = `VR-${Math.floor(84032 + Math.random() * 5000)}`;
    const fullName = `${data.firstName.trim()} ${data.lastName.trim()}`.trim() || 'Guest Visitor';
    const newReq: PendingRequest = {
      id: reqId,
      firstName: data.firstName,
      lastName: data.lastName,
      fullName,
      roleTitle: data.email,
      email: data.email,
      mobile: data.mobile,
      purpose: data.purpose,
      purposeDetail: 'Self-Service Portal',
      dateTime: data.dateTime,
      vehiclePlate: data.vehiclePlate || undefined,
      submittedAgo: 'Just now',
      category: 'host',
      statusLabel: 'Awaiting Host Confirmation',
      badgeLabel: 'Self-Service',
      signatureDataUrl: data.signatureDataUrl,
      host: {
        name: data.hostName,
        department: data.hostRole,
      },
      internalNotes: [],
    };
    setPendingRequests((prev) => [newReq, ...prev]);
    setNotifications((prev) => [
      {
        id: `notif-${Date.now()}`,
        title: `New Request #${reqId}`,
        detail: `${fullName} requested clearance to meet ${data.hostName}.`,
        time: 'Just now',
        unread: true,
        targetScreen: 'pending',
      },
      ...prev,
    ]);
    setCurrentScreen('pending');
    showToast(`Pass request #${reqId} sent to ${data.hostName}`);
  };

  const handleApprovePending = (requestId: string) => {
    const req = pendingRequests.find((r) => r.id === requestId);
    if (!req) return;
    const pin = String(Math.floor(100000 + Math.random() * 899999));
    const idNum = Math.floor(8450 + Math.random() * 1400);
    const minted: VisitorPass = {
      id: `#PV-${idNum}`,
      pin,
      estateId: selectedEstate.id,
      estateName: selectedEstate.name,
      unit: selectedEstate.unitLabel,
      guestName: req.fullName,
      passType: 'One-time',
      arrivalDate: req.dateTime.slice(0, 11),
      expectedTime: req.dateTime.slice(12, 17) || '16:00',
      arrivalDisplay: req.dateTime,
      carPlate: req.vehiclePlate || 'WALK-IN',
      status: 'Pending Gate Arrival',
      hostName: req.host.name,
      deliveryChannels: { whatsapp: true, sms: true },
      createdAt: new Date().toISOString(),
    };
    setPendingRequests((prev) => prev.filter((r) => r.id !== requestId));
    setPasses((prev) => [minted, ...prev]);
    setActivePassId(minted.id);
    showToast(`Approved #${requestId}. Issued gate pass ${minted.id} (PIN ${pin.slice(0, 3)} ${pin.slice(3)})`);
  };

  const handleDeclinePending = (requestId: string) => {
    setPendingRequests((prev) => prev.filter((r) => r.id !== requestId));
    showToast(`Request #${requestId} declined.`);
  };

  const handleAddNote = (requestId: string, note: string) => {
    setPendingRequests((prev) =>
      prev.map((r) => (r.id === requestId ? { ...r, internalNotes: [...r.internalNotes, note] } : r))
    );
    showToast(`Internal security note attached to #${requestId}`);
  };

  const handleVerifyPin = (pin: string): VisitorPass | null => {
    const clean = pin.replace(/\s+/g, '').trim();
    const match = passes.find((p) => p.pin === clean);
    if (!match) {
      showToast(`No active pass found for PIN ${clean}. Try 482913.`);
      return null;
    }
    const now = new Date();
    const timeStr = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
    const updated: VisitorPass = { ...match, status: 'Checked In', checkedInAt: timeStr };
    setPasses((prev) => prev.map((p) => (p.id === match.id ? updated : p)));
    setLastVerifiedPass(updated);
    setClearanceLogs((prev) => [
      {
        id: `clr-${Date.now()}`,
        visitorName: `${match.guestName} (${match.passType})`,
        categoryLabel: match.passType,
        unitLabel: match.unit,
        time: timeStr,
        status: 'authorized',
        plate: match.carPlate,
        hostName: match.hostName,
      },
      ...prev,
    ]);
    setTrafficStats((prev) =>
      prev.map((stat, idx) => (idx === 3 ? { ...stat, count: stat.count + 1 } : stat))
    );
    showToast(`Valid Pass • ${match.guestName} checked in at ${timeStr}`);
    return updated;
  };

  const handleFlagLastVerified = () => {
    if (!lastVerifiedPass) return;
    const flagged: VisitorPass = { ...lastVerifiedPass, status: 'Flagged' };
    setLastVerifiedPass(flagged);
    setPasses((prev) => prev.map((p) => (p.id === flagged.id ? flagged : p)));
    showToast(`Pass ${flagged.id} flagged for secondary gate inspection`);
  };

  const handleRunPurge = () => {
    let scrubbed = 0;
    setPasses((prev) =>
      prev.map((p) => {
        if (p.status === 'Completed' || p.status === 'Checked In') {
          scrubbed += 1;
          return {
            ...p,
            guestName: 'Redacted Visitor',
            carPlate: 'SCRUBBED',
            status: 'Scrubbed',
            anonCode: p.anonCode || `ANON-${Math.floor(1000 + Math.random() * 8999)}`,
          };
        }
        return p;
      })
    );
    const delta = scrubbed > 0 ? scrubbed : 2;
    setScrubbedCount((c) => c + delta);
    setLastPurgeLabel('Just now');
    showToast(`Purge complete: ${delta} visitor identities permanently sanitized.`);
  };

  const handleExportAudit = () => {
    const rows = [
      ['PassID', 'Status', 'Type', 'Unit', 'Arrival', 'AnonToken'],
      ...passes.map((p) => [
        p.id,
        p.status,
        p.passType,
        p.unit,
        p.arrivalDisplay,
        p.anonCode || 'ACTIVE_VISIT',
      ]),
    ];
    const csv = rows.map((r) => r.map((v) => `"${String(v).replace(/"/g, '""')}"`).join(',')).join('\n');
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', `executive-vms-compliance-audit.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
    showToast('Compliance audit log (CSV) exported.');
  };

  const handleSignInRole = (role: UserRole) => {
    setCurrentRole(role);
    if (role === 'resident') setCurrentScreen('create-pass');
    else if (role === 'guard') setCurrentScreen('gate-verify');
    else setCurrentScreen('admin');
    showToast(`Signed in to ${role.toUpperCase()} workspace`);
  };

  return (
    <>
      <AppShell
        currentScreen={currentScreen}
        onNavigate={(s) => {
          setShowNotifications(false);
          setCurrentScreen(s);
        }}
        selectedEstate={selectedEstate}
        estates={INITIAL_ESTATES}
        onSelectEstate={(id) => {
          setSelectedEstateId(id);
          const est = INITIAL_ESTATES.find((e) => e.id === id);
          if (est) showToast(`Switched active property to ${est.name}`);
        }}
        currentRole={currentRole}
        pendingCount={pendingRequests.length}
        notifications={notifications}
        showNotifications={showNotifications}
        onToggleNotifications={() => setShowNotifications((v) => !v)}
        onMarkAllRead={() => {
          setNotifications((prev) => prev.map((n) => ({ ...n, unread: false })));
          showToast('All notifications marked as read');
        }}
        onOpenKotlinSource={() => setShowKotlinSource(true)}
      >
        {currentScreen === 'estates' && (
          <EstatesDirectoryScreen
            estates={INITIAL_ESTATES}
            selectedEstateId={selectedEstateId}
            onSelectEstateForRequest={(estateId) => {
              setSelectedEstateId(estateId);
              setCurrentScreen('request-pass');
            }}
            onVerifyInvitationPin={(pin) => handleVerifyPin(pin) !== null}
            onNavigate={setCurrentScreen}
          />
        )}

        {currentScreen === 'auth' && (
          <PortalAuthScreen
            selectedEstate={selectedEstate}
            currentRole={currentRole}
            activeVisitorCount={selectedEstate.activeVisitors + clearanceLogs.length - 3}
            onBackToEstates={() => setCurrentScreen('estates')}
            onSignInRole={handleSignInRole}
            onNavigate={setCurrentScreen}
            onToast={showToast}
          />
        )}

        {currentScreen === 'visitors' && (
          <VisitorsHubScreen
            passes={passes}
            pendingCount={pendingRequests.length}
            onOpenPass={(passId) => {
              setActivePassId(passId);
              setCurrentScreen('pass-created');
            }}
            onNavigate={setCurrentScreen}
          />
        )}

        {currentScreen === 'request-pass' && (
          <RequestPassScreen
            selectedEstate={selectedEstate}
            onSubmitRequest={handleSubmitSelfServiceRequest}
            onCancel={() => setCurrentScreen('estates')}
            onToast={showToast}
          />
        )}

        {currentScreen === 'create-pass' && (
          <CreatePassScreen
            selectedEstate={selectedEstate}
            onCreatePass={handleCreatePass}
          />
        )}

        {currentScreen === 'pass-created' && activePass && (
          <PassCreatedScreen
            pass={activePass}
            onNavigate={setCurrentScreen}
            onToast={showToast}
          />
        )}

        {currentScreen === 'pending' && (
          <PendingApprovalsScreen
            requests={pendingRequests}
            onApprove={handleApprovePending}
            onDecline={handleDeclinePending}
            onAddNote={handleAddNote}
          />
        )}

        {currentScreen === 'gate-verify' && (
          <GateVerifyScreen
            passes={passes}
            lastVerifiedPass={lastVerifiedPass}
            clearanceLogs={clearanceLogs}
            onVerifyPin={handleVerifyPin}
            onFlagLastVerified={handleFlagLastVerified}
            onResetBanner={() => setLastVerifiedPass(null)}
            onToast={showToast}
          />
        )}

        {currentScreen === 'admin' && (
          <AdminPrivacyScreen
            retentionHours={retentionHours}
            onChangeRetention={(hours) => {
              setRetentionHours(hours);
              const label = hours === 24 ? '24 hours' : hours === 48 ? '48 hours' : 'Custom (7d)';
              showToast(`Retention policy updated to ${label}`);
            }}
            trafficStats={trafficStats}
            scrubbedCount={scrubbedCount}
            lastPurgeLabel={lastPurgeLabel}
            onRunPurge={handleRunPurge}
            onExportAudit={handleExportAudit}
          />
        )}
      </AppShell>

      <KotlinSourceModal
        open={showKotlinSource}
        onClose={() => setShowKotlinSource(false)}
        onCopySuccess={showToast}
      />

      {/* Global Toast Banner */}
      {toast && (
        <div
          role="status"
          aria-live="polite"
          className="fixed bottom-20 lg:bottom-6 left-4 right-4 lg:left-auto lg:right-6 lg:w-96 z-[80] bg-primary text-on-primary px-4 py-3 rounded-xl shadow-xl flex items-center justify-between gap-3"
        >
          <div className="flex items-center gap-2.5 min-w-0">
            <span className="material-symbols-outlined text-[20px] text-tertiary-fixed shrink-0">
              check_circle
            </span>
            <span className="text-[13px] font-medium truncate">{toast}</span>
          </div>
          <button
            type="button"
            aria-label="Dismiss notification"
            onClick={() => setToast(null)}
            className="text-white/70 hover:text-white shrink-0 cursor-pointer"
          >
            <span className="material-symbols-outlined text-[18px]">close</span>
          </button>
        </div>
      )}
    </>
  );
}
