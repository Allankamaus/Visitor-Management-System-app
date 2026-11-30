import React, { useState } from 'react';
import { QrCodeMatrix } from '../components/QrCodeMatrix';
import { ScreenId, VisitorPass } from '../types/vms';

interface PassCreatedScreenProps {
  pass: VisitorPass;
  onNavigate: (screen: ScreenId) => void;
  onToast: (msg: string) => void;
}

export const PassCreatedScreen: React.FC<PassCreatedScreenProps> = ({
  pass,
  onNavigate,
  onToast,
}) => {
  const [copiedInline, setCopiedInline] = useState(false);
  const [walletPreview, setWalletPreview] = useState<'apple' | 'google' | null>(null);

  const formattedPin = `${pass.pin.slice(0, 3)} ${pass.pin.slice(3)}`;

  const handleCopyPin = async () => {
    try {
      await navigator.clipboard?.writeText(pass.pin);
    } catch {
      // Clipboard API fallback
    }
    setCopiedInline(true);
    onToast(`Security code ${formattedPin} copied to clipboard`);
    setTimeout(() => setCopiedInline(false), 2000);
  };

  return (
    <div className="flex flex-col w-full max-w-4xl mx-auto px-4 lg:px-6 pt-4 pb-8 gap-4">
      {/* Status & Headline Banner */}
      <div className="flex items-center justify-between gap-2">
        <div className="flex flex-col">
          <div className="flex items-center gap-1.5 text-secondary">
            <span className="material-symbols-outlined text-[15px]">verified_user</span>
            <span className="text-[11px] uppercase tracking-wider font-semibold">Resident Authorization</span>
          </div>
          <h2 className="text-[22px] text-on-surface font-semibold tracking-tight">Pass Created</h2>
        </div>

        <div className="flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-secondary-container text-on-secondary-fixed text-[11px] font-semibold tracking-wide shadow-sm whitespace-nowrap">
          <span>{pass.passType} Pass · {pass.status === 'Flagged' ? 'Flagged' : 'Active'}</span>
        </div>
      </div>

      {/* Main 2-column responsive layout (1 col on mobile matching screenshot, 2 col on desktop) */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-4 items-start">
        {/* Main Digital Pass Card */}
        <div className="lg:col-span-7 bg-surface-container-lowest rounded-xl shadow-md p-4 flex flex-col items-center">
          <div className="w-full flex items-center justify-between mb-3 bg-surface-container-low px-3 py-2 rounded-lg">
            <div className="flex items-center gap-2">
              <span className="material-symbols-outlined text-[18px] text-secondary">badge</span>
              <span className="text-[13px] text-on-surface-variant font-medium">Single Entry Gate Pass</span>
            </div>
            <span className="text-[11px] text-on-surface-variant font-mono font-semibold bg-surface px-2 py-0.5 rounded tabular-nums">
              ID: {pass.id}
            </span>
          </div>

          <div className="relative p-3 bg-surface-container-lowest rounded-xl shadow-sm flex flex-col items-center">
            <QrCodeMatrix value={`EXEC-VMS:${pass.id}:${pass.pin}:${pass.carPlate}`} className="w-48 h-48" />
            <div className="mt-2 text-center">
              <span className="text-[11px] text-on-surface-variant font-medium">
                Valid for scanner at Gate A &amp; B
              </span>
            </div>
          </div>

          {/* Manual Backup PIN Section */}
          <div className="w-full flex flex-col items-center mt-3 pt-1">
            <span className="text-[13px] text-secondary font-medium tracking-tight">
              Or give the guard this code
            </span>
            <button
              type="button"
              onClick={handleCopyPin}
              className="flex items-center justify-center gap-3 mt-1.5 px-4 py-2 bg-surface-container rounded-lg active:scale-[0.98] transition-transform cursor-pointer"
            >
              <span className="text-[22px] font-mono font-bold tracking-[0.22em] text-on-surface pl-1 tabular-nums">
                {formattedPin}
              </span>
              <span className="w-8 h-8 rounded-full bg-surface-container-lowest flex items-center justify-center text-primary shadow-sm">
                <span className="material-symbols-outlined text-[17px]">
                  {copiedInline ? 'check' : 'content_copy'}
                </span>
              </span>
            </button>
            <span
              className={`text-[11px] text-secondary font-medium mt-1 transition-opacity duration-200 ${
                copiedInline ? 'opacity-100' : 'opacity-0'
              }`}
            >
              Code copied to clipboard!
            </span>
          </div>

          <div className="w-full h-px bg-surface-container-high my-3" />

          {/* Structured Key-Value Data Rows */}
          <div className="w-full space-y-2">
            <div className="flex items-center justify-between py-1">
              <span className="w-[38%] text-[13px] text-secondary font-medium flex items-center gap-1.5">
                <span className="material-symbols-outlined text-[15px] text-on-surface-variant">person</span>
                Guest
              </span>
              <span className="w-[62%] text-[14px] text-on-surface font-semibold text-right truncate">
                {pass.guestName}
              </span>
            </div>

            <div className="flex items-center justify-between py-1">
              <span className="w-[38%] text-[13px] text-secondary font-medium flex items-center gap-1.5">
                <span className="material-symbols-outlined text-[15px] text-on-surface-variant">calendar_clock</span>
                Arrival
              </span>
              <span className="w-[62%] text-[14px] text-on-surface font-semibold text-right tabular-nums">
                {pass.arrivalDisplay}
              </span>
            </div>

            <div className="flex items-center justify-between py-1">
              <span className="w-[38%] text-[13px] text-secondary font-medium flex items-center gap-1.5">
                <span className="material-symbols-outlined text-[15px] text-on-surface-variant">directions_car</span>
                Car plate
              </span>
              <span className="w-[62%] text-[14px] text-on-surface font-mono font-bold text-right tracking-wider">
                {pass.carPlate}
              </span>
            </div>

            <div className="flex items-center justify-between py-1">
              <span className="w-[38%] text-[13px] text-secondary font-medium flex items-center gap-1.5">
                <span className="material-symbols-outlined text-[15px] text-on-surface-variant">home</span>
                Unit / House
              </span>
              <span className="w-[62%] text-[14px] text-on-surface font-semibold text-right truncate">
                {pass.unit}
              </span>
            </div>

            <div className="flex items-center justify-between py-1">
              <span className="w-[38%] text-[13px] text-secondary font-medium flex items-center gap-1.5">
                <span className="material-symbols-outlined text-[15px] text-on-surface-variant">pending</span>
                Status
              </span>
              <div className="w-[62%] flex justify-end">
                <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded bg-surface-container text-[11px] font-semibold text-secondary">
                  {pass.status}
                </span>
              </div>
            </div>
          </div>
        </div>

        {/* Sharing, Wallet & Privacy Column */}
        <div className="lg:col-span-5 flex flex-col gap-3.5">
          <button
            type="button"
            onClick={() => onToast(`WhatsApp pass link prepared for ${pass.guestName} (PIN ${formattedPin})`)}
            className="w-full h-12 bg-primary text-on-primary rounded-xl text-[14px] font-semibold flex items-center justify-center gap-2.5 shadow-md hover:bg-primary-container active:scale-[0.99] transition-all cursor-pointer"
          >
            <span className="material-symbols-outlined text-[20px] text-tertiary-fixed">chat</span>
            <span>Share via WhatsApp</span>
          </button>

          <button
            type="button"
            onClick={() => onToast(`SMS invitation dispatched to ${pass.guestName}`)}
            className="w-full h-12 bg-surface-container-lowest text-on-surface rounded-xl text-[14px] font-semibold flex items-center justify-center gap-2.5 shadow-sm hover:bg-surface-container-low transition-colors cursor-pointer"
          >
            <span className="material-symbols-outlined text-[20px] text-secondary">sms</span>
            <span>Share via SMS / Message</span>
          </button>

          <div className="flex items-center justify-center gap-3 py-1">
            <button
              type="button"
              onClick={() => setWalletPreview('apple')}
              className="flex-1 flex items-center justify-center gap-1.5 px-3 py-2.5 rounded-lg bg-surface-container-low text-on-surface text-[12px] font-semibold hover:bg-surface-container transition-colors cursor-pointer whitespace-nowrap"
            >
              <span className="material-symbols-outlined text-[16px]">account_balance_wallet</span>
              <span>Add to Apple Wallet</span>
            </button>
            <button
              type="button"
              onClick={() => setWalletPreview('google')}
              className="flex-1 flex items-center justify-center gap-1.5 px-3 py-2.5 rounded-lg bg-surface-container-low text-on-surface text-[12px] font-semibold hover:bg-surface-container transition-colors cursor-pointer whitespace-nowrap"
            >
              <span className="material-symbols-outlined text-[16px]">contactless</span>
              <span>Google Wallet</span>
            </button>
          </div>

          {walletPreview && (
            <div className="bg-primary text-on-primary rounded-xl p-4 shadow-md flex flex-col gap-2">
              <div className="flex items-center justify-between">
                <span className="text-[11px] font-semibold uppercase tracking-wider text-tertiary-fixed">
                  {walletPreview === 'apple' ? 'Apple Wallet PKPass' : 'Google Wallet Pass'} Ready
                </span>
                <button
                  type="button"
                  onClick={() => setWalletPreview(null)}
                  className="text-white/70 hover:text-white cursor-pointer"
                >
                  <span className="material-symbols-outlined text-[16px]">close</span>
                </button>
              </div>
              <div className="text-[14px] font-semibold">
                {pass.estateName} · {pass.guestName}
              </div>
              <div className="text-[12px] text-outline-variant font-mono">
                Gate Token: {pass.id} · PIN {formattedPin}
              </div>
            </div>
          )}

          {/* Privacy & Data Retention Card */}
          <div className="bg-surface-container-lowest/90 rounded-xl p-4 flex items-start gap-3 shadow-sm">
            <span className="material-symbols-outlined text-[20px] text-secondary shrink-0 mt-0.5">lock_clock</span>
            <div className="flex flex-col">
              <span className="text-[12px] font-semibold text-on-surface uppercase tracking-wide">
                Automated Privacy Guard
              </span>
              <p className="text-[13px] text-on-surface-variant mt-0.5 leading-snug">
                Works once. Guest name and vehicle plate are automatically purged from estate records 24–48 hours after visit completion.
              </p>
            </div>
          </div>

          {/* Quick Gate Simulation Shortcut */}
          <button
            type="button"
            onClick={() => onNavigate('gate-verify')}
            className="w-full py-2.5 px-4 rounded-xl bg-surface-container text-on-surface text-[13px] font-semibold flex items-center justify-center gap-2 hover:bg-surface-container-high transition-colors cursor-pointer"
          >
            <span className="material-symbols-outlined text-[18px]">qr_code_scanner</span>
            <span>Test Pass in Guard Terminal</span>
          </button>

          {/* Auxiliary Footer Links */}
          <div className="flex items-center justify-between pt-1 px-1">
            <button
              type="button"
              onClick={() => onNavigate('create-pass')}
              className="flex items-center gap-1.5 text-primary text-[13px] font-semibold hover:text-secondary transition-colors cursor-pointer"
            >
              <span className="material-symbols-outlined text-[18px]">add_circle</span>
              <span>Create Another Pass</span>
            </button>
            <button
              type="button"
              onClick={() => onNavigate('visitors')}
              className="flex items-center gap-1.5 text-secondary text-[13px] font-medium hover:text-on-surface transition-colors cursor-pointer"
            >
              <span>View Active Passes</span>
              <span className="material-symbols-outlined text-[18px]">arrow_forward</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
