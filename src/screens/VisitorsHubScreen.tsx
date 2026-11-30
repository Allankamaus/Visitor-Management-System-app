import React, { useState } from 'react';
import { ScreenId, VisitorPass } from '../types/vms';

interface VisitorsHubScreenProps {
  passes: VisitorPass[];
  pendingCount: number;
  onOpenPass: (passId: string) => void;
  onNavigate: (screen: ScreenId) => void;
}

export const VisitorsHubScreen: React.FC<VisitorsHubScreenProps> = ({
  passes,
  pendingCount,
  onOpenPass,
  onNavigate,
}) => {
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState<'all' | 'active' | 'checked-in' | 'completed'>('all');

  const filtered = passes.filter((p) => {
    const matchesSearch =
      !search.trim() ||
      p.guestName.toLowerCase().includes(search.toLowerCase()) ||
      p.id.toLowerCase().includes(search.toLowerCase()) ||
      p.carPlate.toLowerCase().includes(search.toLowerCase()) ||
      p.unit.toLowerCase().includes(search.toLowerCase());
    if (!matchesSearch) return false;
    if (statusFilter === 'active') return p.status === 'Pending Gate Arrival';
    if (statusFilter === 'checked-in') return p.status === 'Checked In';
    if (statusFilter === 'completed') return p.status === 'Completed' || p.status === 'Scrubbed';
    return true;
  });

  return (
    <div className="flex flex-col w-full max-w-5xl mx-auto px-4 lg:px-6 pt-5 pb-8 gap-4">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <span className="text-[11px] font-semibold uppercase tracking-wider text-secondary">
            Visitor &amp; Pass Registry
          </span>
          <h2 className="text-[22px] font-semibold text-on-surface tracking-tight">
            Active Visitors &amp; Requests
          </h2>
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => onNavigate('request-pass')}
            className="h-11 px-4 rounded-lg bg-primary text-on-primary text-[13px] font-semibold flex items-center gap-1.5 hover:bg-primary-container transition-colors cursor-pointer whitespace-nowrap"
          >
            <span className="material-symbols-outlined text-[18px]">add_moderator</span>
            <span>Request Pass</span>
          </button>
          <button
            type="button"
            onClick={() => onNavigate('pending')}
            className="h-11 px-4 rounded-lg bg-secondary-container text-on-secondary-fixed text-[13px] font-semibold flex items-center gap-1.5 hover:bg-surface-container-high transition-colors cursor-pointer whitespace-nowrap tabular-nums"
          >
            <span className="material-symbols-outlined text-[18px]">pending_actions</span>
            <span>Pending ({pendingCount})</span>
          </button>
        </div>
      </div>

      {/* Search & Filter Row */}
      <div className="bg-surface-container-lowest rounded-xl p-3.5 shadow-sm flex flex-col md:flex-row gap-3">
        <div className="relative flex-1">
          <span className="material-symbols-outlined absolute left-3 top-2.5 text-outline text-[20px]">search</span>
          <input
            type="search"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search guest name, plate, unit, or #PV ID..."
            className="w-full h-10 pl-10 pr-3 rounded-lg bg-surface-container-low text-[14px] text-on-surface focus:outline-none focus:ring-2 focus:ring-primary/20"
          />
        </div>
        <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar">
          {[
            { id: 'all', label: `All (${passes.length})` },
            { id: 'active', label: 'Awaiting Gate' },
            { id: 'checked-in', label: 'On Premises' },
            { id: 'completed', label: 'Completed / Scrubbed' },
          ].map((tab) => {
            const active = statusFilter === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => setStatusFilter(tab.id as typeof statusFilter)}
                className={`px-3 py-2 rounded-lg text-[12px] font-semibold whitespace-nowrap cursor-pointer transition-colors ${
                  active ? 'bg-primary text-on-primary' : 'bg-surface-container text-secondary hover:text-on-surface'
                }`}
              >
                {tab.label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Pass Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
        {filtered.map((pass) => (
          <button
            key={pass.id}
            type="button"
            onClick={() => onOpenPass(pass.id)}
            className="text-left bg-surface-container-lowest rounded-xl p-4 shadow-sm hover:shadow-md transition-shadow flex items-center justify-between gap-3 cursor-pointer"
          >
            <div className="min-w-0 flex-1">
              <div className="flex items-center gap-2">
                <span className="text-[15px] font-semibold text-on-surface truncate">{pass.guestName}</span>
                <span className="text-[11px] font-mono text-secondary bg-surface-container px-1.5 py-0.5 rounded">
                  {pass.id}
                </span>
              </div>
              <p className="text-[13px] text-on-surface-variant mt-1 truncate">
                {pass.unit} · {pass.carPlate} · {pass.arrivalDisplay}
              </p>
              <div className="mt-2 flex items-center gap-2 text-[11px] font-semibold">
                <span
                  className={`px-2 py-0.5 rounded ${
                    pass.status === 'Flagged'
                      ? 'bg-error-container text-on-error-container'
                      : pass.status === 'Checked In'
                      ? 'bg-emerald-50 text-emerald-700'
                      : 'bg-secondary-container text-on-secondary-fixed'
                  }`}
                >
                  {pass.status}
                </span>
                <span className="text-secondary">{pass.passType}</span>
              </div>
            </div>
            <div className="shrink-0 flex flex-col items-end gap-1">
              <span className="px-2.5 py-1 rounded-lg bg-surface-container font-mono font-bold text-[14px] text-on-surface tabular-nums">
                {pass.pin.slice(0, 3)} {pass.pin.slice(3)}
              </span>
              <span className="text-[11px] text-secondary flex items-center gap-0.5">
                <span>View QR</span>
                <span className="material-symbols-outlined text-[14px]">chevron_right</span>
              </span>
            </div>
          </button>
        ))}
      </div>
    </div>
  );
};
