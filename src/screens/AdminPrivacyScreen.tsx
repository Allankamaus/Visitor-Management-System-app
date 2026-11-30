import React from 'react';
import { DailyTrafficStat, RetentionHours } from '../types/vms';

interface AdminPrivacyScreenProps {
  retentionHours: RetentionHours;
  onChangeRetention: (hours: RetentionHours) => void;
  trafficStats: DailyTrafficStat[];
  scrubbedCount: number;
  lastPurgeLabel: string;
  onRunPurge: () => void;
  onExportAudit: () => void;
}

export const AdminPrivacyScreen: React.FC<AdminPrivacyScreenProps> = ({
  retentionHours,
  onChangeRetention,
  trafficStats,
  scrubbedCount,
  lastPurgeLabel,
  onRunPurge,
  onExportAudit,
}) => {
  const maxTraffic = Math.max(...trafficStats.map((s) => s.count), 1);

  const purgeFlowText =
    retentionHours === 24
      ? 'auto-purge after 24 h (PII scrubbed)'
      : retentionHours === 48
      ? 'auto-purge after 48 h (PII scrubbed)'
      : 'auto-purge after 7 days (PII scrubbed)';

  return (
    <div className="flex flex-col w-full max-w-5xl mx-auto pb-8">
      {/* Top Intro Section */}
      <div className="px-4 lg:px-6 pt-5 pb-4 bg-surface-container-lowest">
        <div className="flex items-center gap-1.5 text-on-surface-variant text-[11px] font-semibold uppercase tracking-wider mb-1">
          <span className="material-symbols-outlined text-[15px] text-on-secondary-container">policy</span>
          <span>GDPR &amp; Security Compliance</span>
        </div>
        <h2 className="text-[22px] font-semibold text-on-surface tracking-tight">Privacy &amp; auto-purge</h2>
        <p className="text-[13px] text-secondary mt-1 max-w-xl">
          Personal details and vehicle plates are removed automatically per community governance and privacy compliance standards.
        </p>
      </div>

      {/* Content Grid */}
      <div className="px-4 lg:px-6 pt-4 grid grid-cols-1 lg:grid-cols-2 gap-4 items-start">
        {/* Card 1: Retention Policy Duration Selector */}
        <div className="bg-surface-container-lowest rounded-xl shadow-sm p-4 flex flex-col gap-3">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-1.5">
              <span className="material-symbols-outlined text-[18px] text-on-surface">timer</span>
              <span className="text-[12px] font-semibold uppercase tracking-wider text-on-surface">
                Retention Policy
              </span>
            </div>
            <span className="px-2.5 py-0.5 rounded-full bg-secondary-container text-on-secondary-container text-[11px] font-semibold">
              Active Enforced
            </span>
          </div>

          <p className="text-[14px] text-on-surface font-medium pt-1">
            Delete visitor name and plate after:
          </p>

          <div
            role="radiogroup"
            aria-label="Retention Duration"
            className="grid grid-cols-3 gap-1.5 p-1 bg-surface-container-low rounded-lg"
          >
            {[
              { hours: 24 as RetentionHours, label: '24 hours' },
              { hours: 48 as RetentionHours, label: '48 hours' },
              { hours: 168 as RetentionHours, label: 'Custom (7d)' },
            ].map((opt) => {
              const active = retentionHours === opt.hours;
              return (
                <button
                  key={opt.hours}
                  type="button"
                  role="radio"
                  aria-checked={active}
                  onClick={() => onChangeRetention(opt.hours)}
                  className={`py-2.5 px-2 rounded-md text-[13px] font-medium text-center transition-all cursor-pointer ${
                    active
                      ? 'bg-primary text-on-primary shadow-sm'
                      : 'text-secondary hover:text-on-surface'
                  }`}
                >
                  {opt.label}
                </button>
              );
            })}
          </div>

          <div className="flex items-center gap-2 pt-1 text-on-surface-variant text-[13px]">
            <span className="material-symbols-outlined text-[16px] text-secondary">info</span>
            <span>Applies automatically to all completed &amp; checked-out visits.</span>
          </div>
        </div>

        {/* Card 2: Lifecycle Architecture */}
        <div className="bg-surface-container-lowest rounded-xl shadow-sm p-4 flex flex-col gap-3">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-1.5">
              <span className="material-symbols-outlined text-[18px] text-on-surface">account_tree</span>
              <span className="text-[12px] font-semibold uppercase tracking-wider text-on-surface">
                Lifecycle Architecture
              </span>
            </div>
            <span className="text-[11px] font-semibold text-on-surface-variant">Step-by-step</span>
          </div>

          <h3 className="text-[16px] font-semibold text-on-surface">What happens to a visit record</h3>

          {/* Step 1: Active Visit */}
          <div className="bg-surface-container-low rounded-lg p-3">
            <div className="flex items-center justify-between mb-1.5">
              <span className="text-[13px] text-on-surface font-semibold">1. During the visit</span>
              <span className="text-[10px] px-1.5 py-0.5 rounded bg-error-container text-on-error-container font-semibold uppercase">
                Active PII
              </span>
            </div>
            <div className="bg-surface-container-lowest rounded p-2.5">
              <p className="text-[14px] text-on-surface font-semibold flex items-center justify-between">
                <span>Sam Rivera • KDA 123A</span>
                <span className="text-[11px] text-secondary font-normal">Gate Alpha</span>
              </p>
              <p className="text-[13px] text-on-surface-variant mt-0.5">
                House 12 • 16:02 • Full driver identification &amp; plate visible to guards
              </p>
            </div>
          </div>

          {/* Connector */}
          <div className="flex items-center justify-center">
            <div className="flex items-center gap-1.5 px-3 py-1 bg-surface-container rounded-full text-on-surface text-[11px] font-semibold">
              <span className="material-symbols-outlined text-[14px] text-primary">arrow_downward</span>
              <span>{purgeFlowText}</span>
            </div>
          </div>

          {/* Step 2: Anonymized Record */}
          <div className="bg-surface-container-low rounded-lg p-3">
            <div className="flex items-center justify-between mb-1.5">
              <span className="text-[13px] text-on-surface font-semibold">2. Kept for estate records</span>
              <span className="text-[10px] px-1.5 py-0.5 rounded bg-secondary-container text-on-secondary-container font-semibold uppercase">
                Safe Audit
              </span>
            </div>
            <div className="bg-surface-container-lowest rounded p-2.5">
              <p className="text-[14px] text-on-surface font-semibold flex items-center justify-between">
                <span>Thu 15 Oct • 1 visit</span>
                <span className="text-[11px] text-on-secondary-container bg-surface-container px-1.5 py-0.5 rounded font-mono">
                  ANON-9042
                </span>
              </p>
              <p className="text-[13px] text-on-surface-variant mt-0.5">
                Anonymous timestamp &amp; unit code only. Identity permanently overwritten.
              </p>
            </div>
          </div>
        </div>

        {/* Card 3: Audit Analytics Section */}
        <div className="bg-surface-container-lowest rounded-xl shadow-sm p-4 flex flex-col gap-3">
          <div className="flex items-center justify-between">
            <div>
              <span className="text-[12px] font-semibold uppercase tracking-wider text-on-surface">
                Aggregated Traffic
              </span>
              <h3 className="text-[16px] font-semibold text-on-surface mt-0.5">Anonymous visits per day</h3>
            </div>
            <span className="text-[11px] px-2.5 py-1 rounded bg-surface-container-high text-on-surface font-medium">
              This week
            </span>
          </div>

          <div className="bg-surface-container-low rounded-lg p-3 pt-4">
            <div className="flex items-end justify-between h-36 px-2 gap-2">
              {trafficStats.map((stat) => {
                const heightPct = Math.max(18, Math.round((stat.count / maxTraffic) * 95));
                return (
                  <div
                    key={stat.day}
                    className="flex-1 flex flex-col items-center gap-1.5 h-full justify-end group"
                  >
                    <span className="text-[11px] text-on-surface-variant group-hover:text-primary font-bold tabular-nums">
                      {stat.count}
                    </span>
                    <div
                      className={`w-full max-w-[28px] rounded-t transition-all duration-200 ${
                        stat.highlight
                          ? 'bg-primary shadow-sm'
                          : 'bg-secondary group-hover:bg-primary'
                      }`}
                      style={{ height: `${heightPct}%` }}
                    />
                    <span
                      className={`text-[11px] ${
                        stat.highlight ? 'text-on-surface font-semibold' : 'text-secondary group-hover:text-on-surface'
                      }`}
                    >
                      {stat.day}
                    </span>
                  </div>
                );
              })}
            </div>
          </div>

          <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-1 pt-1 text-on-surface-variant text-[13px]">
            <div className="flex items-center gap-1.5">
              <span className="material-symbols-outlined text-[16px] text-on-secondary-container">verified</span>
              <span className="font-medium text-on-surface">Last purge: {lastPurgeLabel}</span>
            </div>
            <div className="flex items-center gap-2 tabular-nums">
              <span className="font-semibold text-on-surface">{scrubbedCount} records scrubbed</span>
              <span className="text-outline">•</span>
              <span className="text-secondary font-medium">Zero PII retained</span>
            </div>
          </div>
        </div>

        {/* Card 4: Administrative Controls */}
        <div className="bg-surface-container-lowest rounded-xl shadow-sm p-4 flex flex-col gap-3">
          <div className="flex items-center justify-between">
            <span className="text-[12px] font-semibold uppercase tracking-wider text-on-surface">
              Administrative Controls
            </span>
            <span className="text-[11px] font-semibold text-secondary">Authorized Guard/Admin</span>
          </div>

          <button
            type="button"
            onClick={onRunPurge}
            className="w-full h-11 bg-primary text-on-primary text-[14px] font-medium rounded-lg flex items-center justify-center gap-2 hover:bg-primary-container active:scale-[0.99] transition-all cursor-pointer"
          >
            <span className="material-symbols-outlined text-[18px]">delete_sweep</span>
            <span>Run Immediate Purge Now</span>
          </button>

          <button
            type="button"
            onClick={onExportAudit}
            className="w-full h-11 bg-surface-container-high text-on-surface text-[14px] font-medium rounded-lg flex items-center justify-center gap-2 hover:bg-surface-variant active:scale-[0.99] transition-all cursor-pointer"
          >
            <span className="material-symbols-outlined text-[18px]">receipt_long</span>
            <span>Export Compliance Audit Log</span>
          </button>
        </div>
      </div>
    </div>
  );
};
