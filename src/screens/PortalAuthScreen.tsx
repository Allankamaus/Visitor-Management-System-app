import React, { useState } from 'react';
import { HOTLINK_IMAGES } from '../data/seedData';
import { Estate, ScreenId, UserRole } from '../types/vms';
import { ResilientImage } from '../components/ResilientImage';

interface PortalAuthScreenProps {
  selectedEstate: Estate;
  currentRole: UserRole;
  activeVisitorCount: number;
  onBackToEstates: () => void;
  onSignInRole: (role: UserRole) => void;
  onNavigate: (screen: ScreenId) => void;
  onToast: (msg: string) => void;
}

export const PortalAuthScreen: React.FC<PortalAuthScreenProps> = ({
  selectedEstate,
  currentRole,
  activeVisitorCount,
  onBackToEstates,
  onSignInRole,
  onNavigate,
  onToast,
}) => {
  const [role, setRole] = useState<UserRole>(currentRole);
  const [rememberDevice, setRememberDevice] = useState(true);
  const [residentContact, setResidentContact] = useState('+1 (555) 432-8891');
  const [residentUnit, setResidentUnit] = useState('Building 3, Unit 4B');
  const [residentOtp, setResidentOtp] = useState('789210');
  const [guardBadge, setGuardBadge] = useState('GRD-2024-81');
  const [guardPin, setGuardPin] = useState('8472');
  const [adminEmail, setAdminEmail] = useState('ops.director@greenfield.io');
  const [adminPass, setAdminPass] = useState('SuperSec#2024!');
  const [adminMfa, setAdminMfa] = useState('619 304');

  const roleMeta: Record<UserRole, { banner: string; icon: string; cta: string; title: string; badge: string; preview: string }> = {
    resident: {
      banner: 'Manage guest invitations, view visitor requests & approve gate arrivals for your unit.',
      icon: 'home_pin',
      cta: 'Sign In to Resident Portal',
      title: 'Resident Portal',
      badge: 'Pre-entry request & guest approvals',
      preview: HOTLINK_IMAGES.residentModulePreview,
    },
    guard: {
      banner: 'Fast barcode & QR verification, plate scanner, and guest check-in terminal.',
      icon: 'qr_code_scanner',
      cta: 'Open Guard Verification Desk',
      title: 'Guard Verification',
      badge: 'Live tablet gate clearance',
      preview: HOTLINK_IMAGES.guardModulePreview,
    },
    admin: {
      banner: 'Estate-wide visitor logs, privacy settings, audit trails & security config.',
      icon: 'admin_panel_settings',
      cta: 'Sign In to Ops Management',
      title: 'Admin Control Suite',
      badge: 'Auto-purge & access governance',
      preview: HOTLINK_IMAGES.adminModulePreview,
    },
  };

  const activeMeta = roleMeta[role];

  return (
    <div className="flex flex-col w-full min-h-screen bg-surface pb-10">
      {/* Top Wireframe Header Bar */}
      <header className="bg-primary text-on-primary px-4 lg:px-6 py-3 flex items-center justify-between shadow-sm sticky top-0 z-30">
        <button
          type="button"
          onClick={onBackToEstates}
          className="flex items-center gap-1.5 text-on-primary hover:opacity-80 transition-opacity cursor-pointer"
        >
          <span className="material-symbols-outlined text-[18px]">arrow_back_ios</span>
          <span className="text-[15px] font-medium">Back to Estates</span>
        </button>
        <div className="flex items-center gap-3">
          <button
            type="button"
            aria-label="Help"
            onClick={() => onToast('Select Resident, Guard, or Admin to switch active portal view.')}
            className="text-surface-container-high hover:text-white cursor-pointer"
          >
            <span className="material-symbols-outlined text-[20px]">help_outline</span>
          </button>
        </div>
      </header>

      <div className="max-w-4xl w-full mx-auto">
        {/* Title & Context Area */}
        <div className="px-4 lg:px-6 pt-5 pb-4">
          <div className="flex items-center justify-between mb-1">
            <h1 className="text-[20px] font-semibold text-on-surface tracking-tight">Portal Authentication</h1>
            <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-surface-container-highest text-secondary text-[11px] font-semibold">
              Role Access
            </span>
          </div>
          <p className="text-[13px] text-on-surface-variant">
            Choose your role to access clearance, resident passes, or guard controls.
          </p>
        </div>

        {/* Estate Selector Strip */}
        <div className="bg-surface-container-low px-4 lg:px-6 py-2.5 flex items-center justify-between lg:mx-6 lg:rounded-lg">
          <div className="flex items-center gap-2 min-w-0">
            <span className="material-symbols-outlined text-secondary text-[18px] shrink-0">apartment</span>
            <div className="truncate">
              <span className="text-[13px] text-on-surface-variant">Estate: </span>
              <span className="text-[14px] text-on-surface font-semibold">{selectedEstate.name}</span>
            </div>
          </div>
          <button
            type="button"
            onClick={onBackToEstates}
            className="shrink-0 text-secondary hover:text-on-surface text-[12px] font-semibold underline ml-2 cursor-pointer"
          >
            Change
          </button>
        </div>

        {/* Main Content Grid */}
        <div className="px-4 lg:px-6 pt-4 grid grid-cols-1 lg:grid-cols-12 gap-4 items-start">
          {/* Left Column: Role Switcher + Module Preview */}
          <div className="lg:col-span-5 flex flex-col gap-4">
            <div className="bg-surface-container-highest p-1 rounded-xl flex items-center justify-between gap-1 shadow-inner">
              {(['resident', 'guard', 'admin'] as UserRole[]).map((r) => {
                const active = role === r;
                const icon = r === 'resident' ? 'home' : r === 'guard' ? 'local_police' : 'admin_panel_settings';
                const sub = r === 'resident' ? 'Owner / Tenant' : r === 'guard' ? 'Gate & Desk' : 'Ops & Security';
                return (
                  <button
                    key={r}
                    type="button"
                    onClick={() => setRole(r)}
                    className={`flex-1 py-2 px-1 flex flex-col items-center justify-center rounded-lg transition-all cursor-pointer ${
                      active
                        ? 'bg-primary text-on-primary shadow-sm'
                        : 'text-secondary hover:text-on-surface'
                    }`}
                  >
                    <span className="material-symbols-outlined text-[20px] mb-0.5">{icon}</span>
                    <span className="text-[12px] font-semibold capitalize">{r}</span>
                    <span className="text-[10px] opacity-80 font-normal">{sub}</span>
                  </button>
                );
              })}
            </div>

            <div className="bg-surface-container-low p-3 rounded-xl flex items-start gap-2.5">
              <span className="material-symbols-outlined text-secondary text-[20px] shrink-0 mt-0.5">{activeMeta.icon}</span>
              <p className="text-[13px] text-on-surface-variant">{activeMeta.banner}</p>
            </div>

            <div className="bg-surface-container-lowest rounded-xl overflow-hidden shadow-sm p-3">
              <div className="flex items-center justify-between mb-2">
                <span className="text-[11px] font-semibold text-secondary uppercase tracking-wider flex items-center gap-1">
                  <span className="material-symbols-outlined text-[14px]">preview</span>
                  <span>Module Preview · {activeMeta.title}</span>
                </span>
              </div>
              <div className="relative w-full h-36 rounded-lg overflow-hidden bg-surface-container">
                <ResilientImage
                  src={activeMeta.preview}
                  alt={activeMeta.title}
                  fallbackIcon={activeMeta.icon}
                  className="w-full h-full object-cover object-top"
                />
                <div className="absolute inset-0 bg-gradient-to-t from-black/75 via-transparent to-transparent flex items-end p-2.5">
                  <span className="text-[11px] font-semibold text-white bg-black/70 px-2 py-0.5 rounded">
                    {activeMeta.badge}
                  </span>
                </div>
              </div>
            </div>
          </div>

          {/* Right Column: Login Form + Guest Flow */}
          <div className="lg:col-span-7 flex flex-col gap-4">
            <div className="bg-surface-container-lowest rounded-xl p-4 shadow-sm flex flex-col gap-3.5">
              {role === 'resident' && (
                <>
                  <div className="flex flex-col gap-1">
                    <label className="text-[13px] font-medium text-on-surface-variant flex items-center justify-between">
                      <span>Mobile Number or Email <span className="text-error">*</span></span>
                      <span className="text-[11px] text-secondary">Resident file</span>
                    </label>
                    <div className="flex items-center bg-surface-container-low rounded-lg px-3 py-2.5">
                      <span className="material-symbols-outlined text-secondary text-[18px] mr-2">phone_iphone</span>
                      <input
                        type="text"
                        value={residentContact}
                        onChange={(e) => setResidentContact(e.target.value)}
                        className="w-full bg-transparent text-[14px] font-medium text-on-surface focus:outline-none"
                      />
                    </div>
                  </div>
                  <div className="flex flex-col gap-1">
                    <label className="text-[13px] font-medium text-on-surface-variant">
                      House / Unit Number <span className="text-error">*</span>
                    </label>
                    <div className="flex items-center bg-surface-container-low rounded-lg px-3 py-2.5">
                      <span className="material-symbols-outlined text-secondary text-[18px] mr-2">domain</span>
                      <input
                        type="text"
                        value={residentUnit}
                        onChange={(e) => setResidentUnit(e.target.value)}
                        className="w-full bg-transparent text-[14px] font-medium text-on-surface focus:outline-none"
                      />
                    </div>
                  </div>
                  <div className="flex flex-col gap-1">
                    <div className="flex items-center justify-between">
                      <label className="text-[13px] font-medium text-on-surface-variant">
                        One-Time Password (OTP) / PIN <span className="text-error">*</span>
                      </label>
                      <button
                        type="button"
                        onClick={() => onToast('A fresh 6-digit OTP has been sent via WhatsApp.')}
                        className="text-[12px] font-semibold text-secondary hover:underline cursor-pointer"
                      >
                        Forgot PIN?
                      </button>
                    </div>
                    <div className="flex items-center bg-surface-container-low rounded-lg px-3 py-2.5">
                      <span className="material-symbols-outlined text-secondary text-[18px] mr-2">lock</span>
                      <input
                        type="password"
                        value={residentOtp}
                        onChange={(e) => setResidentOtp(e.target.value)}
                        className="w-full bg-transparent text-[14px] font-mono tracking-widest text-on-surface focus:outline-none"
                      />
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => onToast(`OTP 789210 sent to ${residentContact} via WhatsApp / SMS`)}
                    className="w-full py-2.5 px-3 bg-secondary-container text-on-secondary-container hover:bg-surface-container-high rounded-lg flex items-center justify-center gap-2 transition-colors cursor-pointer"
                  >
                    <span className="material-symbols-outlined text-[18px]">chat</span>
                    <span className="text-[12px] font-semibold">Send OTP via WhatsApp / SMS</span>
                  </button>
                </>
              )}

              {role === 'guard' && (
                <>
                  <div className="flex flex-col gap-1">
                    <label className="text-[13px] font-medium text-on-surface-variant flex items-center justify-between">
                      <span>Guard Badge ID <span className="text-error">*</span></span>
                      <span className="text-[11px] text-secondary">Shift Roster ID</span>
                    </label>
                    <div className="flex items-center bg-surface-container-low rounded-lg px-3 py-2.5">
                      <span className="material-symbols-outlined text-secondary text-[18px] mr-2">badge</span>
                      <input
                        type="text"
                        value={guardBadge}
                        onChange={(e) => setGuardBadge(e.target.value)}
                        className="w-full bg-transparent text-[14px] font-medium text-on-surface focus:outline-none"
                      />
                    </div>
                  </div>
                  <div className="flex flex-col gap-1">
                    <label className="text-[13px] font-medium text-on-surface-variant">
                      Gate PIN &amp; Terminal Key <span className="text-error">*</span>
                    </label>
                    <div className="flex items-center bg-surface-container-low rounded-lg px-3 py-2.5">
                      <span className="material-symbols-outlined text-secondary text-[18px] mr-2">vpn_key</span>
                      <input
                        type="password"
                        value={guardPin}
                        onChange={(e) => setGuardPin(e.target.value)}
                        className="w-full bg-transparent text-[14px] font-mono tracking-widest text-on-surface focus:outline-none"
                      />
                    </div>
                  </div>
                  <div className="bg-surface-container-low p-2.5 rounded-lg flex items-center justify-between">
                    <div className="flex items-center gap-2">
                      <span className="material-symbols-outlined text-secondary text-[20px]">barcode_scanner</span>
                      <span className="text-[13px] text-on-surface">Main Gate Lane 1 Tablet</span>
                    </div>
                    <span className="text-[11px] font-semibold bg-surface-container-highest text-secondary px-2 py-0.5 rounded">
                      Active
                    </span>
                  </div>
                </>
              )}

              {role === 'admin' && (
                <>
                  <div className="flex flex-col gap-1">
                    <label className="text-[13px] font-medium text-on-surface-variant">
                      Work Email <span className="text-error">*</span>
                    </label>
                    <div className="flex items-center bg-surface-container-low rounded-lg px-3 py-2.5">
                      <span className="material-symbols-outlined text-secondary text-[18px] mr-2">mark_email_read</span>
                      <input
                        type="email"
                        value={adminEmail}
                        onChange={(e) => setAdminEmail(e.target.value)}
                        className="w-full bg-transparent text-[14px] font-medium text-on-surface focus:outline-none"
                      />
                    </div>
                  </div>
                  <div className="flex flex-col gap-1">
                    <label className="text-[13px] font-medium text-on-surface-variant">
                      Master Security Password <span className="text-error">*</span>
                    </label>
                    <div className="flex items-center bg-surface-container-low rounded-lg px-3 py-2.5">
                      <span className="material-symbols-outlined text-secondary text-[18px] mr-2">security</span>
                      <input
                        type="password"
                        value={adminPass}
                        onChange={(e) => setAdminPass(e.target.value)}
                        className="w-full bg-transparent text-[14px] tracking-widest text-on-surface focus:outline-none"
                      />
                    </div>
                  </div>
                  <div className="flex flex-col gap-1">
                    <label className="text-[13px] font-medium text-on-surface-variant">
                      Hardware / App MFA Token (TOTP) <span className="text-error">*</span>
                    </label>
                    <div className="flex items-center bg-surface-container-low rounded-lg px-3 py-2.5">
                      <span className="material-symbols-outlined text-secondary text-[18px] mr-2">password</span>
                      <input
                        type="text"
                        value={adminMfa}
                        onChange={(e) => setAdminMfa(e.target.value)}
                        className="w-full bg-transparent text-[14px] font-mono tracking-widest text-on-surface focus:outline-none tabular-nums"
                      />
                    </div>
                  </div>
                </>
              )}

              <label className="flex items-center gap-2.5 mt-1 cursor-pointer select-none">
                <input
                  type="checkbox"
                  checked={rememberDevice}
                  onChange={(e) => setRememberDevice(e.target.checked)}
                  className="w-4 h-4 rounded accent-primary cursor-pointer"
                />
                <span className="text-[13px] text-on-surface-variant">
                  Remember this terminal / personal device for 30 days
                </span>
              </label>

              <button
                type="button"
                onClick={() => onSignInRole(role)}
                className="w-full mt-1 py-3 px-4 bg-primary text-on-primary hover:bg-primary-container active:scale-[0.99] text-[15px] font-semibold rounded-lg flex items-center justify-center gap-2 transition-all shadow-sm cursor-pointer"
              >
                <span className="material-symbols-outlined text-[20px]">login</span>
                <span>{activeMeta.cta}</span>
              </button>
            </div>

            {/* Guest Self-Service Box */}
            <div className="bg-surface-container-low rounded-xl p-4 flex flex-col gap-2">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <span className="material-symbols-outlined text-secondary text-[22px]">directions_walk</span>
                  <span className="text-[16px] font-semibold text-on-surface">
                    Visiting {selectedEstate.name}?
                  </span>
                </div>
                <span className="material-symbols-outlined text-secondary text-[18px]">arrow_forward</span>
              </div>
              <p className="text-[13px] text-on-surface-variant">
                No login required. Submit pre-arrival clearance or show a visitor invitation barcode directly at the boom gate.
              </p>
              <button
                type="button"
                onClick={() => onNavigate('request-pass')}
                className="inline-flex items-center gap-1 text-[13px] text-primary hover:underline mt-1 font-semibold cursor-pointer self-start"
              >
                <span>Request a visitor pass without logging in</span>
                <span className="material-symbols-outlined text-[16px]">arrow_right_alt</span>
              </button>
            </div>

            {/* Live Estate Status Strip */}
            <div className="bg-surface-container-lowest p-3 rounded-xl flex items-center justify-between shadow-sm">
              <div className="flex items-center gap-2.5">
                <ResilientImage
                  src={HOTLINK_IMAGES.visitorsLogThumbnail}
                  alt="Current visitors log thumbnail"
                  fallbackIcon="badge"
                  className="w-9 h-9 rounded object-cover"
                />
                <div className="flex flex-col">
                  <span className="text-[11px] text-on-surface font-semibold">Live Estate Status</span>
                  <span className="text-[12px] text-secondary tabular-nums">
                    {activeVisitorCount} active visitors currently on premises
                  </span>
                </div>
              </div>
              <button
                type="button"
                onClick={() => onNavigate('visitors')}
                className="text-[12px] font-semibold text-primary hover:underline cursor-pointer"
              >
                View Log
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
