import React, { useMemo, useState } from 'react';
import { ResilientImage } from '../components/ResilientImage';
import { PendingRequest } from '../types/vms';

interface PendingApprovalsScreenProps {
  requests: PendingRequest[];
  onApprove: (requestId: string) => void;
  onDecline: (requestId: string) => void;
  onAddNote: (requestId: string, note: string) => void;
}

export const PendingApprovalsScreen: React.FC<PendingApprovalsScreenProps> = ({
  requests,
  onApprove,
  onDecline,
  onAddNote,
}) => {
  const [search, setSearch] = useState('');
  const [filter, setFilter] = useState<'all' | 'host' | 'security'>('all');
  const [noteOpenForId, setNoteOpenForId] = useState<string | null>(null);
  const [noteText, setNoteText] = useState('');

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    return requests.filter((req) => {
      if (filter !== 'all' && req.category !== filter) return false;
      if (!q) return true;
      return (
        req.fullName.toLowerCase().includes(q) ||
        req.host.name.toLowerCase().includes(q) ||
        req.id.toLowerCase().includes(q) ||
        (req.host.department || '').toLowerCase().includes(q)
      );
    });
  }, [requests, search, filter]);

  const hostCount = requests.filter((r) => r.category === 'host').length;
  const securityCount = requests.filter((r) => r.category === 'security').length;

  return (
    <div className="flex flex-col w-full max-w-5xl mx-auto pb-8">
      {/* Operational Subheader */}
      <div className="bg-surface-container-low px-4 lg:px-6 py-2.5 flex items-center justify-between">
        <div className="flex items-center gap-2">
          <span className="text-[12px] font-semibold uppercase tracking-wider text-on-surface-variant">
            Queue status
          </span>
          <span className="inline-flex items-center px-2 py-0.5 rounded-full bg-secondary-container text-on-secondary-fixed text-[11px] font-semibold tabular-nums">
            {requests.length} Awaiting Action
          </span>
        </div>
        <div className="text-secondary text-[11px] font-semibold">Live Syncing</div>
      </div>

      {/* Search & Filter Bar */}
      <div className="px-4 lg:px-6 pt-4 pb-3 bg-surface-container-lowest flex flex-col md:flex-row md:items-center gap-3 shadow-sm">
        <div className="relative flex-1 flex items-center">
          <span className="material-symbols-outlined absolute left-3 text-outline text-[20px] pointer-events-none">
            search
          </span>
          <input
            type="search"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search visitor, host, department..."
            className="w-full h-11 pl-10 pr-4 rounded-lg bg-surface-container text-on-surface text-[14px] placeholder:text-outline focus:outline-none focus:ring-2 focus:ring-primary/20"
          />
        </div>

        <div className="flex items-center gap-2 overflow-x-auto no-scrollbar">
          {[
            { id: 'all', label: 'All Pending', count: requests.length },
            { id: 'host', label: 'Awaiting Host', count: hostCount },
            { id: 'security', label: 'Security Review', count: securityCount },
          ].map((chip) => {
            const active = filter === chip.id;
            return (
              <button
                key={chip.id}
                type="button"
                onClick={() => setFilter(chip.id as typeof filter)}
                className={`px-3 py-1.5 rounded-full text-[11px] font-semibold whitespace-nowrap flex items-center gap-1.5 transition-colors cursor-pointer ${
                  active
                    ? 'bg-primary text-on-primary shadow-sm'
                    : 'bg-surface-container text-on-surface-variant hover:text-on-surface'
                }`}
              >
                <span>{chip.label}</span>
                <span
                  className={`px-1.5 rounded-full text-[10px] tabular-nums ${
                    active ? 'bg-white/20' : 'bg-outline/20'
                  }`}
                >
                  {chip.count}
                </span>
              </button>
            );
          })}
        </div>
      </div>

      {/* Request Cards */}
      <div className="flex flex-col gap-4 pt-3 lg:px-6">
        {filtered.map((req) => (
          <article
            key={req.id}
            className="bg-surface-container-lowest lg:rounded-xl shadow-sm overflow-hidden flex flex-col"
          >
            {/* Card Meta Bar */}
            <div className="px-4 py-2.5 flex items-center justify-between">
              <div className="flex items-center gap-2">
                <span className="text-[16px] font-semibold text-on-surface font-mono">#{req.id}</span>
                <span
                  className={`px-2.5 py-0.5 rounded-full text-[11px] font-semibold flex items-center gap-1 ${
                    req.category === 'security'
                      ? 'bg-error-container text-on-error-container'
                      : 'bg-secondary-container text-on-secondary-fixed'
                  }`}
                >
                  {req.category === 'security' && (
                    <span className="material-symbols-outlined text-[12px]">security</span>
                  )}
                  <span>{req.statusLabel}</span>
                </span>
              </div>
              <span className="text-on-surface-variant text-[11px] font-semibold">{req.submittedAgo}</span>
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-2 lg:divide-x lg:divide-surface-container">
              {/* Visitor Details */}
              <div className="flex flex-col">
                <div className="bg-surface-container-high px-4 py-2 flex items-center justify-between">
                  <span className="text-[12px] font-semibold uppercase tracking-wider text-secondary">
                    Visitor Details
                  </span>
                  <span
                    className={`text-[11px] font-semibold flex items-center gap-0.5 ${
                      req.category === 'security' ? 'text-error' : 'text-primary'
                    }`}
                  >
                    <span className="material-symbols-outlined text-[14px]">verified_user</span>
                    <span>{req.badgeLabel}</span>
                  </span>
                </div>

                <div className="flex flex-col divide-y divide-surface-container-high px-4">
                  <div className="py-2.5 flex items-center">
                    <div className="w-[35%] shrink-0 text-secondary text-[13px] font-medium">Name</div>
                    <div className="w-[65%] min-w-0 flex items-center gap-2">
                      {req.avatarUrl && (
                        <ResilientImage
                          src={req.avatarUrl}
                          alt={req.fullName}
                          fallbackIcon="person"
                          className="w-7 h-7 rounded-full object-cover shrink-0"
                        />
                      )}
                      <div className="min-w-0">
                        <span className="text-[14px] font-medium text-on-surface truncate block">
                          {req.fullName}
                        </span>
                        {req.roleTitle && (
                          <span className="text-[11px] font-semibold text-secondary truncate block">
                            {req.roleTitle}
                          </span>
                        )}
                      </div>
                    </div>
                  </div>

                  <div className="py-2.5 flex items-center">
                    <div className="w-[35%] shrink-0 text-secondary text-[13px] font-medium">Email</div>
                    <div className="w-[65%] min-w-0 text-[14px] font-medium text-on-surface truncate">
                      {req.email}
                    </div>
                  </div>

                  <div className="py-2.5 flex items-center">
                    <div className="w-[35%] shrink-0 text-secondary text-[13px] font-medium">Mobile</div>
                    <div className="w-[65%] min-w-0 text-[14px] font-medium text-on-surface flex items-center justify-between tabular-nums">
                      <span>{req.mobile}</span>
                      <span className="material-symbols-outlined text-[18px] text-secondary">phone_enabled</span>
                    </div>
                  </div>

                  <div className="py-2.5 flex items-center">
                    <div className="w-[35%] shrink-0 text-secondary text-[13px] font-medium">Purpose</div>
                    <div className="w-[65%] min-w-0 text-[14px] font-medium text-on-surface">
                      {req.purpose}{' '}
                      {req.purposeDetail && (
                        <span className="text-secondary text-[13px] font-normal">({req.purposeDetail})</span>
                      )}
                    </div>
                  </div>

                  <div className="py-2.5 flex items-center">
                    <div className="w-[35%] shrink-0 text-secondary text-[13px] font-medium">Date &amp; Time</div>
                    <div className="w-[65%] min-w-0 text-[14px] font-medium text-on-surface flex items-center gap-1.5 tabular-nums">
                      <span className="material-symbols-outlined text-[16px] text-secondary">calendar_today</span>
                      <span>{req.dateTime}</span>
                    </div>
                  </div>

                  {req.hardwareAssets && (
                    <div className="py-2.5 flex items-center">
                      <div className="w-[35%] shrink-0 text-secondary text-[13px] font-medium">Hardware Assets</div>
                      <div className="w-[65%] min-w-0 text-[14px] font-medium text-on-surface">
                        {req.hardwareAssets}
                      </div>
                    </div>
                  )}

                  {(req.id === 'VR-84029' || req.signatureDataUrl) && (
                    <div className="py-3 flex items-start">
                      <div className="w-[35%] shrink-0 text-secondary text-[13px] font-medium pt-1">Signature</div>
                      <div className="w-[65%] min-w-0 flex flex-col gap-1">
                        <div className="w-full h-14 bg-surface-container-low rounded-lg p-2 flex items-center justify-center relative overflow-hidden">
                          {req.signatureDataUrl ? (
                            <img src={req.signatureDataUrl} alt="Visitor signature" className="h-full object-contain" />
                          ) : (
                            <svg className="w-40 h-10 text-on-surface" fill="none" viewBox="0 0 160 40">
                              <path
                                d="M12 28C18 10 24 6 28 14C32 22 25 32 36 26C45 21 54 12 62 18C68 22 72 28 80 20C88 12 95 18 102 24C108 30 114 14 122 18C130 22 138 25 148 20"
                                stroke="currentColor"
                                strokeLinecap="round"
                                strokeLinejoin="round"
                                strokeWidth="2"
                              />
                              <path d="M26 18C38 18 52 16 66 16" stroke="currentColor" strokeLinecap="round" strokeWidth="1.5" />
                            </svg>
                          )}
                          <span className="absolute bottom-1 right-2 text-[9px] font-semibold uppercase tracking-wider text-outline">
                            Verified Token
                          </span>
                        </div>
                        <span className="text-[10px] text-outline font-medium">Signed on device at check-in portal</span>
                      </div>
                    </div>
                  )}
                </div>
              </div>

              {/* Host Overview */}
              <div className="flex flex-col">
                <div className="bg-surface-container-high px-4 py-2 flex items-center justify-between">
                  <span className="text-[12px] font-semibold uppercase tracking-wider text-secondary">
                    Host Overview
                  </span>
                  {req.host.empId && (
                    <span className="text-[11px] font-semibold text-secondary">{req.host.empId}</span>
                  )}
                </div>

                <div className="flex flex-col divide-y divide-surface-container-high px-4 flex-1">
                  <div className="py-2.5 flex items-center">
                    <div className="w-[35%] shrink-0 text-secondary text-[13px] font-medium">Name</div>
                    <div className="w-[65%] min-w-0 text-[14px] font-medium text-on-surface flex items-center gap-1.5">
                      <span className="truncate">{req.host.name}</span>
                      <span className="material-symbols-outlined text-outline text-[16px]">badge</span>
                    </div>
                  </div>
                  {req.host.email && (
                    <div className="py-2.5 flex items-center">
                      <div className="w-[35%] shrink-0 text-secondary text-[13px] font-medium">Email</div>
                      <div className="w-[65%] min-w-0 text-[14px] font-medium text-on-surface truncate">
                        {req.host.email}
                      </div>
                    </div>
                  )}
                  {req.host.mobile && (
                    <div className="py-2.5 flex items-center">
                      <div className="w-[35%] shrink-0 text-secondary text-[13px] font-medium">Mobile</div>
                      <div className="w-[65%] min-w-0 text-[14px] font-medium text-on-surface tabular-nums">
                        {req.host.mobile}
                      </div>
                    </div>
                  )}
                  {req.host.department && (
                    <div className="py-2.5 flex items-center">
                      <div className="w-[35%] shrink-0 text-secondary text-[13px] font-medium">Department</div>
                      <div className="w-[65%] min-w-0 text-[14px] font-medium text-on-surface">
                        {req.host.department}
                      </div>
                    </div>
                  )}
                  {req.host.jobTitle && (
                    <div className="py-2.5 flex items-center">
                      <div className="w-[35%] shrink-0 text-secondary text-[13px] font-medium">Job Title</div>
                      <div className="w-[65%] min-w-0 text-[14px] font-medium text-on-surface">
                        {req.host.jobTitle}
                      </div>
                    </div>
                  )}
                  {req.host.workLocation && (
                    <div className="py-2.5 flex items-center">
                      <div className="w-[35%] shrink-0 text-secondary text-[13px] font-medium">Work Location</div>
                      <div className="w-[65%] min-w-0 text-[14px] font-medium text-on-surface">
                        {req.host.workLocation}
                      </div>
                    </div>
                  )}
                  {req.host.address && (
                    <div className="py-2.5 flex items-start">
                      <div className="w-[35%] shrink-0 text-secondary text-[13px] font-medium pt-0.5">Address</div>
                      <div className="w-[65%] min-w-0 text-[13px] text-on-surface leading-snug whitespace-pre-line">
                        {req.host.address}
                      </div>
                    </div>
                  )}

                  {req.internalNotes.length > 0 && (
                    <div className="py-2.5">
                      <div className="bg-surface-container-low rounded-lg p-2.5 space-y-1">
                        <span className="text-[11px] font-semibold uppercase tracking-wider text-secondary">
                          Internal Security Notes
                        </span>
                        {req.internalNotes.map((note, idx) => (
                          <p key={idx} className="text-[12px] text-on-surface">
                            • {note}
                          </p>
                        ))}
                      </div>
                    </div>
                  )}
                </div>
              </div>
            </div>

            {/* Inline Note Editor */}
            {noteOpenForId === req.id && (
              <div className="px-4 py-3 bg-surface-container-low flex flex-col sm:flex-row gap-2">
                <input
                  type="text"
                  value={noteText}
                  onChange={(e) => setNoteText(e.target.value)}
                  placeholder="Identity badge verified against company visitor manifest..."
                  className="flex-1 h-10 px-3 rounded-lg bg-surface-container-lowest text-[13px] text-on-surface focus:outline-none focus:ring-1 focus:ring-primary"
                />
                <div className="flex gap-2">
                  <button
                    type="button"
                    onClick={() => {
                      if (noteText.trim()) {
                        onAddNote(req.id, noteText.trim());
                        setNoteText('');
                      }
                      setNoteOpenForId(null);
                    }}
                    className="h-10 px-4 rounded-lg bg-primary text-on-primary text-[12px] font-semibold cursor-pointer"
                  >
                    Save Note
                  </button>
                  <button
                    type="button"
                    onClick={() => setNoteOpenForId(null)}
                    className="h-10 px-3 rounded-lg bg-surface-container text-on-surface text-[12px] font-medium cursor-pointer"
                  >
                    Cancel
                  </button>
                </div>
              </div>
            )}

            {/* Admin Workflow Controls */}
            <div className="p-4 border-t border-surface-container flex flex-col gap-2">
              {req.category === 'security' ? (
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                  <button
                    type="button"
                    onClick={() => onDecline(req.id)}
                    className="h-11 rounded-lg bg-surface-container hover:bg-error-container text-on-surface-variant hover:text-on-error-container text-[14px] font-medium transition-colors flex items-center justify-center gap-1.5 cursor-pointer"
                  >
                    <span className="material-symbols-outlined text-[18px]">close</span>
                    <span>Decline</span>
                  </button>
                  <button
                    type="button"
                    onClick={() => onApprove(req.id)}
                    className="h-11 rounded-lg bg-primary-container hover:bg-primary text-on-primary text-[14px] font-semibold transition-all flex items-center justify-center gap-1.5 cursor-pointer"
                  >
                    <span className="material-symbols-outlined text-[16px]">policy</span>
                    <span>Run Escort Verification &amp; Approve</span>
                  </button>
                </div>
              ) : (
                <div className="grid grid-cols-2 gap-2">
                  <button
                    type="button"
                    onClick={() => onDecline(req.id)}
                    className="h-11 rounded-lg bg-surface-container hover:bg-error-container text-on-surface-variant hover:text-on-error-container text-[14px] font-medium transition-colors flex items-center justify-center gap-1.5 cursor-pointer"
                  >
                    <span className="material-symbols-outlined text-[18px]">close</span>
                    <span>Decline</span>
                  </button>
                  <button
                    type="button"
                    onClick={() => onApprove(req.id)}
                    className="h-11 rounded-lg bg-primary hover:bg-primary-container text-on-primary text-[14px] font-semibold shadow-sm transition-all flex items-center justify-center gap-1.5 cursor-pointer"
                  >
                    <span className="material-symbols-outlined text-[18px]">check_circle</span>
                    <span>Approve Pass</span>
                  </button>
                </div>
              )}

              <button
                type="button"
                onClick={() => {
                  setNoteOpenForId(noteOpenForId === req.id ? null : req.id);
                  setNoteText('');
                }}
                className="w-full py-2 flex items-center justify-center gap-1.5 text-secondary hover:text-on-surface text-[11px] font-semibold uppercase tracking-wide transition-colors cursor-pointer"
              >
                <span className="material-symbols-outlined text-[16px]">chat_bubble_outline</span>
                <span>Add Internal Security Note</span>
              </button>
            </div>
          </article>
        ))}

        {filtered.length === 0 && (
          <div className="bg-surface-container-lowest rounded-xl p-10 text-center shadow-sm">
            <span className="material-symbols-outlined text-[36px] text-secondary">task_alt</span>
            <h3 className="text-[16px] font-semibold text-on-surface mt-2">Queue Cleared</h3>
            <p className="text-[13px] text-on-surface-variant mt-1">
              All pending visitor requests in this filter have been processed.
            </p>
          </div>
        )}
      </div>
    </div>
  );
};
