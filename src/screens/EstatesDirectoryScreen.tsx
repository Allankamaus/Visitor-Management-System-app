import React, { useMemo, useState } from 'react';
import { HOTLINK_IMAGES } from '../data/seedData';
import { Estate, ScreenId } from '../types/vms';
import { ResilientImage } from '../components/ResilientImage';

interface EstatesDirectoryScreenProps {
  estates: Estate[];
  selectedEstateId: string;
  onSelectEstateForRequest: (estateId: string) => void;
  onVerifyInvitationPin: (pin: string) => boolean;
  onNavigate: (screen: ScreenId) => void;
}

export const EstatesDirectoryScreen: React.FC<EstatesDirectoryScreenProps> = ({
  estates,
  selectedEstateId,
  onSelectEstateForRequest,
  onVerifyInvitationPin,
  onNavigate,
}) => {
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState<'all' | 'residential' | 'corporate' | 'luxury'>('all');
  const [inviteOpen, setInviteOpen] = useState(false);
  const [invitePin, setInvitePin] = useState('');
  const [inviteFeedback, setInviteFeedback] = useState<{ ok: boolean; text: string } | null>(null);

  const filteredEstates = useMemo(() => {
    const term = search.trim().toLowerCase();
    return estates.filter((est) => {
      const matchesSearch =
        !term ||
        est.name.toLowerCase().includes(term) ||
        est.subtitle.toLowerCase().includes(term) ||
        est.gateInfo.toLowerCase().includes(term);
      const matchesCat = category === 'all' || est.category === category;
      return matchesSearch && matchesCat;
    });
  }, [estates, search, category]);

  const handleRedeemPin = () => {
    const cleaned = invitePin.replace(/\s+/g, '').trim();
    if (cleaned.length < 6) {
      setInviteFeedback({ ok: false, text: 'Please enter a valid 6-digit guest pass code.' });
      return;
    }
    const found = onVerifyInvitationPin(cleaned);
    if (found) {
      setInviteFeedback({ ok: true, text: 'Code validated! Directing to Quick Gate Clearance...' });
      setTimeout(() => onNavigate('gate-verify'), 700);
    } else {
      setInviteFeedback({ ok: false, text: 'Code not found. Try 482913 or create a pass first.' });
    }
  };

  return (
    <div className="flex flex-col w-full pb-8 max-w-6xl mx-auto">
      {/* Top Welcome & Search Section */}
      <div className="px-4 lg:px-6 pt-5 pb-3">
        <div className="flex items-center justify-between gap-2 mb-2">
          <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded bg-surface-container text-on-surface-variant text-[11px] font-semibold">
            <span className="material-symbols-outlined text-[14px] text-primary">near_me</span>
            <span>Location: North District</span>
          </div>
          <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded bg-surface-container-high text-secondary text-[11px] font-semibold">
            <span>Gateways Active</span>
          </div>
        </div>

        <h2 className="text-[22px] lg:text-[26px] font-semibold text-on-surface tracking-tight leading-tight">
          Welcome to Executive VMS
        </h2>
        <p className="text-[13px] text-on-surface-variant mt-1 mb-4 max-w-2xl">
          Select your destination estate to request a visitor pass, or access authorized staff &amp; resident portals.
        </p>

        {/* Search & Category Controls */}
        <div className="flex flex-col md:flex-row md:items-center gap-3">
          <div className="relative flex-1">
            <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-on-surface-variant">
              <span className="material-symbols-outlined text-[20px]">search</span>
            </div>
            <input
              type="search"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Search estate, complex or gate..."
              className="w-full h-11 pl-10 pr-10 bg-surface-container-lowest text-on-surface text-[14px] font-medium rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-primary/20 placeholder:text-outline"
            />
            {search && (
              <button
                type="button"
                aria-label="Clear Search"
                onClick={() => setSearch('')}
                className="absolute inset-y-0 right-0 pr-3 flex items-center text-outline hover:text-on-surface cursor-pointer"
              >
                <span className="material-symbols-outlined text-[18px]">cancel</span>
              </button>
            )}
          </div>

          <div className="flex items-center gap-2 overflow-x-auto no-scrollbar py-0.5">
            {[
              { id: 'all', label: `All Estates (${estates.length})` },
              { id: 'residential', label: 'Residential' },
              { id: 'corporate', label: 'Corporate & Mixed' },
              { id: 'luxury', label: 'Private Villas' },
            ].map((pill) => {
              const active = category === pill.id;
              return (
                <button
                  key={pill.id}
                  type="button"
                  onClick={() => setCategory(pill.id as typeof category)}
                  className={`px-3.5 py-2 rounded-lg text-[11px] font-semibold whitespace-nowrap shrink-0 transition-colors cursor-pointer ${
                    active
                      ? 'bg-primary text-on-primary shadow-sm'
                      : 'bg-surface-container text-on-surface-variant hover:bg-surface-container-high'
                  }`}
                >
                  {pill.label}
                </button>
              );
            })}
          </div>
        </div>
      </div>

      {/* Section Divider Strip */}
      <div className="w-full bg-surface-container px-4 lg:px-6 py-2 flex items-center justify-between mt-1">
        <span className="text-[12px] font-semibold uppercase tracking-wider text-on-surface-variant">
          Select Destination Property
        </span>
        <span className="text-[11px] font-semibold text-on-surface-variant">Live Clearance</span>
      </div>

      {/* Estate Cards Grid */}
      <div className="px-4 lg:px-6 pt-4 grid grid-cols-1 md:grid-cols-2 gap-4">
        {filteredEstates.map((estate) => {
          const isSelected = estate.id === selectedEstateId;
          return (
            <div
              key={estate.id}
              className={`bg-surface-container-lowest rounded-xl shadow-sm hover:shadow-md transition-shadow overflow-hidden p-4 flex flex-col justify-between gap-3 ${
                isSelected ? 'ring-1 ring-primary/25' : ''
              }`}
            >
              <div className="flex items-start justify-between gap-3">
                <div className="flex items-center gap-3 min-w-0">
                  <div className="w-12 h-12 rounded-lg bg-surface-container flex items-center justify-center shrink-0 text-primary">
                    <span className="material-symbols-outlined text-[26px]">{estate.icon}</span>
                  </div>
                  <div className="min-w-0">
                    <h3 className="text-[16px] font-semibold text-on-surface truncate">{estate.name}</h3>
                    <p className="text-[13px] text-on-surface-variant mt-0.5 truncate">{estate.subtitle}</p>
                  </div>
                </div>
                <span className="inline-flex items-center px-2 py-0.5 rounded bg-emerald-50 text-emerald-700 text-[11px] font-semibold shrink-0 whitespace-nowrap">
                  Open for visitors
                </span>
              </div>

              <div className="bg-surface-container-low px-3 py-2 rounded-lg flex items-center justify-between text-on-surface-variant text-[13px]">
                <div className="flex items-center gap-1.5 min-w-0">
                  <span className="material-symbols-outlined text-[16px] text-primary shrink-0">meeting_room</span>
                  <span className="truncate">{estate.gateInfo}</span>
                </div>
                <span className="text-[11px] font-semibold text-secondary shrink-0 ml-2 tabular-nums">
                  {estate.waitMetric}
                </span>
              </div>

              <div className="flex items-center justify-between pt-1 gap-2">
                <div className="flex items-center -space-x-1.5 py-0.5">
                  <div className="h-6 w-6 rounded-full bg-surface-container-highest flex items-center justify-center text-[10px] font-semibold text-primary">
                    {estate.badges[0]}
                  </div>
                  <div className="h-6 w-6 rounded-full bg-secondary-container flex items-center justify-center text-[10px] font-semibold text-secondary">
                    {estate.badges[1]}
                  </div>
                  <span className="pl-3 text-[11px] font-medium text-on-surface-variant">
                    {estate.featureLabel}
                  </span>
                </div>

                <button
                  type="button"
                  onClick={() => onSelectEstateForRequest(estate.id)}
                  className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-primary text-on-primary text-[13px] font-semibold hover:bg-primary-container active:scale-[0.98] transition-all cursor-pointer whitespace-nowrap"
                >
                  <span>Request Pass</span>
                  <span className="material-symbols-outlined text-[16px]">arrow_forward</span>
                </button>
              </div>
            </div>
          );
        })}
      </div>

      {filteredEstates.length === 0 && (
        <div className="px-4 lg:px-6 pt-6">
          <div className="bg-surface-container-lowest rounded-xl p-8 text-center shadow-sm">
            <span className="material-symbols-outlined text-[32px] text-outline">search_off</span>
            <p className="text-[14px] font-medium text-on-surface mt-2">No estates match your filter</p>
            <button
              type="button"
              onClick={() => {
                setSearch('');
                setCategory('all');
              }}
              className="mt-3 px-4 py-2 rounded-lg bg-primary text-on-primary text-[12px] font-semibold cursor-pointer"
            >
              Reset Filters
            </button>
          </div>
        </div>
      )}

      {/* Invitation Code & Clearance Protocol Row */}
      <div className="px-4 lg:px-6 pt-5 grid grid-cols-1 lg:grid-cols-2 gap-4 items-start">
        {/* Quick Pass Invitation Code Module */}
        <div className="bg-surface-container-lowest rounded-xl p-4 shadow-sm">
          <button
            type="button"
            onClick={() => setInviteOpen(!inviteOpen)}
            className="w-full flex items-center justify-between text-left cursor-pointer"
          >
            <div className="flex items-center gap-3">
              <div className="w-9 h-9 rounded-lg bg-surface-container flex items-center justify-center text-primary shrink-0">
                <span className="material-symbols-outlined text-[18px]">confirmation_number</span>
              </div>
              <div>
                <h3 className="text-[15px] font-semibold text-on-surface">Have an invitation code?</h3>
                <p className="text-[13px] text-on-surface-variant">Direct pass check-in with a 6-digit PIN</p>
              </div>
            </div>
            <span
              className={`material-symbols-outlined text-[20px] text-on-surface-variant transition-transform ${
                inviteOpen ? 'rotate-180' : ''
              }`}
            >
              expand_more
            </span>
          </button>

          {inviteOpen && (
            <div className="mt-3 pt-3 border-t border-surface-container flex flex-col gap-2.5">
              <label htmlFor="invite-pin-input" className="text-[11px] font-semibold text-on-surface-variant uppercase tracking-wider">
                Enter 6-Digit Guest Token (e.g. 482913)
              </label>
              <div className="flex items-center gap-2">
                <input
                  id="invite-pin-input"
                  type="text"
                  maxLength={6}
                  value={invitePin}
                  onChange={(e) => setInvitePin(e.target.value.replace(/\D/g, ''))}
                  placeholder="482913"
                  className="flex-1 h-11 px-3 bg-surface-container-low text-on-surface font-mono font-bold text-[16px] tracking-widest rounded-lg focus:outline-none focus:ring-2 focus:ring-primary/20 text-center tabular-nums"
                />
                <button
                  type="button"
                  onClick={handleRedeemPin}
                  className="h-11 px-4 bg-primary text-on-primary text-[13px] font-semibold rounded-lg hover:bg-primary-container transition-colors shrink-0 cursor-pointer"
                >
                  Verify Code
                </button>
              </div>
              {inviteFeedback && (
                <p className={`text-[13px] font-medium ${inviteFeedback.ok ? 'text-emerald-700' : 'text-error'}`}>
                  {inviteFeedback.text}
                </p>
              )}
            </div>
          )}
        </div>

        {/* Multi-Role Management Banner Card */}
        <div className="bg-primary text-on-primary rounded-xl p-4 shadow-sm flex flex-col gap-3">
          <div className="flex items-start gap-3">
            <div className="w-10 h-10 rounded-lg bg-white/10 flex items-center justify-center shrink-0">
              <span className="material-symbols-outlined text-[22px] text-white">admin_panel_settings</span>
            </div>
            <div>
              <h3 className="text-[16px] font-semibold text-white">
                Resident, Security Guard, or Estate Admin?
              </h3>
              <p className="text-[13px] text-outline-variant mt-1">
                Sign in with authorized credentials to manage gate entries, resident approvals, or audit registers.
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={() => onNavigate('auth')}
            className="w-full h-11 flex items-center justify-center gap-2 rounded-lg bg-white text-primary text-[14px] font-semibold hover:bg-surface-bright transition-colors cursor-pointer"
          >
            <span>Sign In to Management Portal</span>
            <span className="material-symbols-outlined text-[18px]">arrow_forward</span>
          </button>
          <div className="flex items-center justify-center gap-4 pt-0.5 text-[11px] font-semibold text-outline-variant">
            <span className="flex items-center gap-1">
              <span className="material-symbols-outlined text-[14px]">lock</span> 256-Bit TLS
            </span>
            <span aria-hidden="true">·</span>
            <span className="flex items-center gap-1">
              <span className="material-symbols-outlined text-[14px]">badge</span> Role Access
            </span>
            <span aria-hidden="true">·</span>
            <span className="flex items-center gap-1">
              <span className="material-symbols-outlined text-[14px]">verified</span> 99.98% SLA
            </span>
          </div>
        </div>
      </div>

      {/* VMS Clearance Protocol Visual Walkthrough Strip */}
      <div className="px-4 lg:px-6 pt-5">
        <div className="bg-surface-container-lowest rounded-xl p-4 shadow-sm">
          <div className="flex items-center justify-between mb-3">
            <span className="text-[12px] font-semibold uppercase tracking-wider text-on-surface-variant">
              VMS Clearance Protocol
            </span>
            <span className="text-[11px] font-semibold text-secondary">Visual Guides</span>
          </div>
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-3">
            <button
              type="button"
              onClick={() => onNavigate('request-pass')}
              className="relative rounded-lg overflow-hidden bg-surface-container flex flex-col text-left group cursor-pointer"
            >
              <div className="relative w-full aspect-[4/5] overflow-hidden bg-primary-container">
                <ResilientImage
                  src={HOTLINK_IMAGES.residentModulePreview}
                  alt="Visitor Request Flow"
                  fallbackIcon="badge"
                  className="w-full h-full object-cover object-top opacity-90 group-hover:opacity-100 transition-opacity"
                />
                <div className="absolute bottom-0 inset-x-0 p-2.5 bg-gradient-to-t from-black/90 via-black/50 to-transparent text-white">
                  <span className="text-[11px] font-semibold block">1. Self-Service</span>
                  <span className="text-[11px] text-white/80 block">Submit details &amp; signature</span>
                </div>
              </div>
              <div className="p-2 text-center bg-surface-container-low w-full">
                <span className="text-[11px] font-semibold text-on-surface">Visitor Request</span>
              </div>
            </button>

            <button
              type="button"
              onClick={() => onNavigate('gate-verify')}
              className="relative rounded-lg overflow-hidden bg-surface-container flex flex-col text-left group cursor-pointer"
            >
              <div className="relative w-full aspect-[4/5] overflow-hidden bg-primary-container">
                <ResilientImage
                  src={HOTLINK_IMAGES.visitorsLogThumbnail}
                  alt="Security Check-in Verification"
                  fallbackIcon="qr_code_scanner"
                  className="w-full h-full object-cover object-top opacity-90 group-hover:opacity-100 transition-opacity"
                />
                <div className="absolute bottom-0 inset-x-0 p-2.5 bg-gradient-to-t from-black/90 via-black/50 to-transparent text-white">
                  <span className="text-[11px] font-semibold block">2. Gate Clearance</span>
                  <span className="text-[11px] text-white/80 block">Guard QR / PIN scan</span>
                </div>
              </div>
              <div className="p-2 text-center bg-surface-container-low w-full">
                <span className="text-[11px] font-semibold text-on-surface">Guard Verification</span>
              </div>
            </button>

            <button
              type="button"
              onClick={() => onNavigate('create-pass')}
              className="relative rounded-lg overflow-hidden bg-surface-container flex flex-col text-left group cursor-pointer"
            >
              <div className="relative w-full aspect-[4/5] overflow-hidden bg-primary-container">
                <ResilientImage
                  src={HOTLINK_IMAGES.guardModulePreview}
                  alt="Resident Pass Creation"
                  fallbackIcon="qr_code_2"
                  className="w-full h-full object-cover object-top opacity-90 group-hover:opacity-100 transition-opacity"
                />
                <div className="absolute bottom-0 inset-x-0 p-2.5 bg-gradient-to-t from-black/90 via-black/50 to-transparent text-white">
                  <span className="text-[11px] font-semibold block">3. Instant Pass</span>
                  <span className="text-[11px] text-white/80 block">WhatsApp &amp; SMS delivery</span>
                </div>
              </div>
              <div className="p-2 text-center bg-surface-container-low w-full">
                <span className="text-[11px] font-semibold text-on-surface">Create Pass</span>
              </div>
            </button>

            <button
              type="button"
              onClick={() => onNavigate('admin')}
              className="relative rounded-lg overflow-hidden bg-surface-container flex flex-col text-left group cursor-pointer"
            >
              <div className="relative w-full aspect-[4/5] overflow-hidden bg-primary-container">
                <ResilientImage
                  src={HOTLINK_IMAGES.adminModulePreview}
                  alt="GDPR Auto-Purge Compliance"
                  fallbackIcon="lock_clock"
                  className="w-full h-full object-cover object-top opacity-90 group-hover:opacity-100 transition-opacity"
                />
                <div className="absolute bottom-0 inset-x-0 p-2.5 bg-gradient-to-t from-black/90 via-black/50 to-transparent text-white">
                  <span className="text-[11px] font-semibold block">4. Auto-Purge</span>
                  <span className="text-[11px] text-white/80 block">24–48h PII scrubbing</span>
                </div>
              </div>
              <div className="p-2 text-center bg-surface-container-low w-full">
                <span className="text-[11px] font-semibold text-on-surface">Privacy Audit</span>
              </div>
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
