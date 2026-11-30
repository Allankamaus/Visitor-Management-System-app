import React, { useState } from 'react';
import { HOTLINK_IMAGES } from '../data/seedData';
import { ClearanceLogEntry, VisitorPass } from '../types/vms';
import { ResilientImage } from '../components/ResilientImage';

interface GateVerifyScreenProps {
  passes: VisitorPass[];
  lastVerifiedPass: VisitorPass | null;
  clearanceLogs: ClearanceLogEntry[];
  onVerifyPin: (pin: string) => VisitorPass | null;
  onFlagLastVerified: () => void;
  onResetBanner: () => void;
  onToast: (msg: string) => void;
}

export const GateVerifyScreen: React.FC<GateVerifyScreenProps> = ({
  passes,
  lastVerifiedPass,
  clearanceLogs,
  onVerifyPin,
  onFlagLastVerified,
  onResetBanner,
  onToast,
}) => {
  const [pinDigits, setPinDigits] = useState<string[]>(['4', '8', '2', '9']);
  const [torchActive, setTorchActive] = useState(false);
  const [cameraMode, setCameraMode] = useState<'Rear' | 'Front'>('Rear');
  const [audioEnabled, setAudioEnabled] = useState(true);

  const handleDigit = (d: string) => {
    if (pinDigits.length < 6) {
      setPinDigits((prev) => [...prev, d]);
    }
  };

  const handleDel = () => {
    setPinDigits((prev) => prev.slice(0, -1));
  };

  const handleClear = () => {
    setPinDigits([]);
  };

  const handleVerify = () => {
    const code = pinDigits.join('');
    if (code.length < 6) {
      onToast('Enter all 6 digits (try 482913)');
      return;
    }
    onVerifyPin(code);
  };

  const handleSimulateScan = () => {
    const target = passes.find((p) => p.status === 'Pending Gate Arrival') || passes[0];
    if (!target) {
      onToast('No active passes available to scan');
      return;
    }
    setPinDigits(target.pin.split(''));
    onVerifyPin(target.pin);
  };

  return (
    <div className="flex flex-col w-full max-w-6xl mx-auto">
      {/* Terminal Header Strip */}
      <div className="w-full bg-primary-container text-on-primary px-4 lg:px-6 py-3 shadow-sm flex items-center justify-between gap-2">
        <div className="flex items-center gap-2.5 min-w-0">
          <div className="flex items-center gap-1.5 bg-surface-container-highest/20 px-2.5 py-1 rounded shrink-0">
            <span className="text-[11px] font-semibold tracking-wider uppercase text-tertiary-fixed">
              Live Sync
            </span>
          </div>
          <div className="min-w-0">
            <div className="flex items-center gap-1.5">
              <span className="text-[15px] font-semibold truncate text-on-primary">
                Main Gate A • Terminal #04
              </span>
              <span className="material-symbols-outlined text-[16px] text-tertiary-fixed shrink-0">
                verified_user
              </span>
            </div>
            <p className="text-[11px] text-on-primary-container truncate">
              Shift: Officer Tom Becker (ID: #GB-481)
            </p>
          </div>
        </div>

        <div className="flex items-center gap-1.5 shrink-0">
          <div className="hidden sm:flex flex-col items-end mr-2">
            <span className="text-[11px] text-tertiary-fixed uppercase font-semibold">Queue Active</span>
            <span className="text-[11px] text-on-primary-container tabular-nums">
              {passes.filter((p) => p.status === 'Pending Gate Arrival').length} awaiting gate
            </span>
          </div>
          <button
            type="button"
            aria-label="Toggle terminal audio"
            onClick={() => {
              setAudioEnabled((a) => !a);
              onToast(`Terminal audio ${!audioEnabled ? 'enabled' : 'muted'}`);
            }}
            className="w-9 h-9 rounded bg-surface-container-highest/20 text-on-primary flex items-center justify-center hover:bg-surface-container-highest/30 transition-colors cursor-pointer"
          >
            <span className="material-symbols-outlined text-[18px]">
              {audioEnabled ? 'volume_up' : 'volume_off'}
            </span>
          </button>
          <button
            type="button"
            aria-label="Gate calibration"
            onClick={() => onToast('Optical Gate A & B laser alignment verified')}
            className="w-9 h-9 rounded bg-surface-container-highest/20 text-on-primary flex items-center justify-center hover:bg-surface-container-highest/30 transition-colors cursor-pointer"
          >
            <span className="material-symbols-outlined text-[18px]">tune</span>
          </button>
        </div>
      </div>

      {/* Operational Dual Verification Grid */}
      <div className="p-4 lg:p-6 grid grid-cols-1 lg:grid-cols-2 gap-4 items-stretch">
        {/* Zone 1: QR / Optical Scanner Module */}
        <div className="bg-surface-container-lowest rounded-xl shadow-sm p-4 flex flex-col justify-between">
          <div className="flex items-center justify-between pb-3">
            <div className="flex items-center gap-2">
              <span className="material-symbols-outlined text-primary text-[20px]">qr_code_scanner</span>
              <h2 className="text-[16px] font-semibold text-primary tracking-tight">Scan QR Code</h2>
            </div>
            <div className="flex items-center gap-1.5">
              <button
                type="button"
                onClick={() => setTorchActive((t) => !t)}
                className={`px-2.5 py-1 rounded text-[11px] font-semibold flex items-center gap-1 transition-colors cursor-pointer ${
                  torchActive
                    ? 'bg-primary text-on-primary'
                    : 'text-primary bg-surface-container hover:bg-surface-container-high'
                }`}
              >
                <span className="material-symbols-outlined text-[16px]">flashlight_on</span>
                <span>Torch</span>
              </button>
              <button
                type="button"
                onClick={() => setCameraMode((m) => (m === 'Rear' ? 'Front' : 'Rear'))}
                className="px-2.5 py-1 rounded text-primary bg-surface-container hover:bg-surface-container-high transition-colors flex items-center gap-1 text-[11px] font-semibold cursor-pointer"
              >
                <span className="material-symbols-outlined text-[16px]">flip_camera_ios</span>
                <span>{cameraMode}</span>
              </button>
            </div>
          </div>

          {/* Viewfinder Viewport */}
          <button
            type="button"
            onClick={handleSimulateScan}
            className="relative w-full aspect-square max-h-[340px] bg-primary rounded-xl overflow-hidden flex flex-col items-center justify-center shadow-inner my-2 group cursor-pointer"
          >
            <ResilientImage
              src={HOTLINK_IMAGES.gateCameraBackdrop}
              alt="Gate checkpoint optical camera feed"
              fallbackIcon="videocam"
              className={`absolute inset-0 w-full h-full object-cover mix-blend-luminosity transition-opacity ${
                torchActive ? 'opacity-65' : 'opacity-40'
              }`}
            />
            <div className="absolute inset-0 bg-gradient-to-b from-primary/80 via-transparent to-primary/80 pointer-events-none" />

            <div className="relative w-56 h-56 flex items-center justify-center">
              <div className="absolute -top-1 -left-1 w-7 h-7 bg-on-tertiary-container rounded-sm shadow-md" />
              <div className="absolute -top-1 -right-1 w-7 h-7 bg-on-tertiary-container rounded-sm shadow-md" />
              <div className="absolute -bottom-1 -left-1 w-7 h-7 bg-on-tertiary-container rounded-sm shadow-md" />
              <div className="absolute -bottom-1 -right-1 w-7 h-7 bg-on-tertiary-container rounded-sm shadow-md" />
              <div className="absolute inset-1.5 bg-primary/70 rounded flex items-center justify-center">
                <div className="w-36 h-36 rounded bg-surface-container-lowest/10 flex flex-col items-center justify-center relative">
                  <span className="material-symbols-outlined text-surface-bright/80 text-[48px]">
                    qr_code_2
                  </span>
                  <span className="text-[10px] font-semibold text-surface-bright/90 mt-1 uppercase tracking-widest">
                    Align Target
                  </span>
                  <span className="text-[9px] text-tertiary-fixed mt-1 opacity-80 group-hover:opacity-100">
                    Tap to scan next pass
                  </span>
                </div>
                <div className="absolute left-0 right-0 h-0.5 bg-on-tertiary-container shadow-[0_0_12px_#497cff]" />
              </div>
            </div>

            <div className="absolute bottom-3 left-3 right-3 text-center bg-primary/85 backdrop-blur-md py-1.5 px-3 rounded">
              <p className="text-[11px] text-surface-bright font-medium tracking-tight">
                Point camera at visitor badge, smartphone pass, or delivery receipt
              </p>
            </div>
          </button>

          <div className="flex items-center justify-between pt-2 text-on-surface-variant">
            <div className="flex items-center gap-1.5">
              <span className="material-symbols-outlined text-[16px] text-on-tertiary-container">sensors</span>
              <span className="text-[11px] font-semibold">Optical Feed: 60 FPS HD</span>
            </div>
            <span className="text-[11px] font-semibold">Laser Active</span>
          </div>
        </div>

        {/* Zone 2: Digital Keypad / 6-Digit Pass Code Entry */}
        <div className="bg-surface-container-lowest rounded-xl shadow-sm p-4 flex flex-col justify-between">
          <div className="flex items-center justify-between pb-3">
            <div className="flex items-center gap-2">
              <span className="material-symbols-outlined text-primary text-[20px]">pin</span>
              <h2 className="text-[16px] font-semibold text-primary tracking-tight">Or Type 6-Digit Code</h2>
            </div>
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={() => setPinDigits(['4', '8', '2', '9', '1', '3'])}
                className="text-[11px] font-semibold text-on-tertiary-fixed-variant hover:underline cursor-pointer"
              >
                Auto-fill #PV-8409
              </button>
              <span className="text-[11px] px-2 py-0.5 rounded bg-surface-container text-on-surface-variant font-semibold">
                PIN Mode
              </span>
            </div>
          </div>

          {/* 6-Digit PIN Display Boxes */}
          <div className="grid grid-cols-6 gap-2 my-2">
            {Array.from({ length: 6 }).map((_, idx) => {
              const digit = pinDigits[idx];
              const isCurrent = idx === pinDigits.length;
              return (
                <div
                  key={idx}
                  className={`h-12 rounded flex items-center justify-center text-[18px] font-mono font-bold transition-all tabular-nums ${
                    digit
                      ? 'bg-surface-container-low text-primary shadow-sm'
                      : isCurrent
                      ? 'bg-surface-container-highest/60 text-primary shadow-inner'
                      : 'bg-surface-container text-primary shadow-inner'
                  }`}
                >
                  {digit ? (
                    digit
                  ) : isCurrent ? (
                    <span className="w-2.5 h-0.5 bg-primary/50 rounded" />
                  ) : null}
                </div>
              );
            })}
          </div>

          {/* Numeric Keypad */}
          <div className="grid grid-cols-3 gap-2 my-2">
            {['1', '2', '3', '4', '5', '6', '7', '8', '9'].map((k) => (
              <button
                key={k}
                type="button"
                onClick={() => handleDigit(k)}
                className="h-12 rounded bg-surface-container-low hover:bg-surface-container active:bg-secondary-container text-[16px] text-primary font-semibold flex items-center justify-center transition-colors shadow-sm cursor-pointer tabular-nums"
              >
                {k}
              </button>
            ))}
            <button
              type="button"
              onClick={handleClear}
              className="h-12 rounded bg-error-container hover:bg-error-container/80 text-on-error-container text-[14px] font-semibold flex items-center justify-center transition-colors shadow-sm cursor-pointer"
            >
              Clear
            </button>
            <button
              type="button"
              onClick={() => handleDigit('0')}
              className="h-12 rounded bg-surface-container-low hover:bg-surface-container active:bg-secondary-container text-[16px] text-primary font-semibold flex items-center justify-center transition-colors shadow-sm cursor-pointer tabular-nums"
            >
              0
            </button>
            <button
              type="button"
              aria-label="Backspace"
              onClick={handleDel}
              className="h-12 rounded bg-surface-container-high hover:bg-surface-container-highest text-primary flex items-center justify-center transition-colors shadow-sm cursor-pointer"
            >
              <span className="material-symbols-outlined text-[20px]">backspace</span>
            </button>
          </div>

          <button
            type="button"
            onClick={handleVerify}
            className="w-full mt-2 h-12 bg-primary hover:bg-primary-container text-on-primary rounded-lg text-[14px] font-semibold tracking-wide flex items-center justify-center gap-2 shadow-md transition-all active:scale-[0.99] cursor-pointer"
          >
            <span className="material-symbols-outlined text-[18px]">lock_open</span>
            <span>Verify Pass</span>
          </button>
        </div>
      </div>

      {/* Operational Clearance Result Banner */}
      {lastVerifiedPass && (
        <div className="px-4 lg:px-6 pb-4">
          <div className="w-full bg-surface-container-lowest rounded-xl shadow-md p-4 flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
            <div className="flex items-start gap-3 min-w-0">
              <div
                className={`w-10 h-10 rounded-full flex items-center justify-center shrink-0 shadow-sm ${
                  lastVerifiedPass.status === 'Flagged'
                    ? 'bg-error-container text-on-error-container'
                    : 'bg-secondary-container text-on-secondary-container'
                }`}
              >
                <span className="material-symbols-outlined text-[24px]">
                  {lastVerifiedPass.status === 'Flagged' ? 'flag' : 'check_circle'}
                </span>
              </div>
              <div className="min-w-0">
                <div className="flex flex-wrap items-center gap-2">
                  <span className="text-[16px] text-primary font-bold">
                    {lastVerifiedPass.status === 'Flagged'
                      ? `Flagged Pass · ${lastVerifiedPass.id}`
                      : `✓ Valid Pass • Checked In ${lastVerifiedPass.checkedInAt || '16:02'}`}
                  </span>
                  <span
                    className={`px-2 py-0.5 rounded text-[11px] uppercase tracking-wide font-semibold ${
                      lastVerifiedPass.status === 'Flagged'
                        ? 'bg-error-container text-on-error-container'
                        : 'bg-secondary-container text-on-secondary-container'
                    }`}
                  >
                    {lastVerifiedPass.status === 'Flagged' ? 'Secondary Check' : 'Authorized'}
                  </span>
                </div>
                <p className="text-[14px] text-on-surface mt-1">
                  <span className="font-semibold text-primary">{lastVerifiedPass.guestName}</span> •{' '}
                  {lastVerifiedPass.unit} • Vehicle Plate:{' '}
                  <span className="font-mono font-semibold text-primary">{lastVerifiedPass.carPlate}</span>
                </p>
                <div className="flex flex-wrap items-center gap-2 mt-1 text-[11px] text-on-surface-variant">
                  <span className="flex items-center gap-1">
                    <span className="material-symbols-outlined text-[14px] text-secondary">
                      assignment_turned_in
                    </span>
                    <span>Pre-authorized (No ID card physical deposit needed)</span>
                  </span>
                  <span aria-hidden="true">·</span>
                  <span className="text-secondary font-medium">Host: {lastVerifiedPass.hostName}</span>
                </div>
              </div>
            </div>

            <div className="flex items-center gap-2 w-full md:w-auto shrink-0 pt-2 md:pt-0">
              <button
                type="button"
                onClick={onFlagLastVerified}
                className="flex-1 md:flex-initial h-11 px-4 rounded-lg bg-surface-container hover:bg-surface-container-high text-primary text-[14px] font-medium transition-colors flex items-center justify-center gap-1.5 cursor-pointer"
              >
                <span className="material-symbols-outlined text-[18px]">flag</span>
                <span>Flag</span>
              </button>
              <button
                type="button"
                onClick={() => {
                  setPinDigits([]);
                  onResetBanner();
                }}
                className="flex-1 md:flex-initial h-11 px-4 rounded-lg bg-primary text-on-primary hover:bg-primary-container text-[14px] font-semibold transition-colors flex items-center justify-center gap-1.5 shadow-sm cursor-pointer whitespace-nowrap"
              >
                <span>Next Visitor</span>
                <span className="material-symbols-outlined text-[18px]">arrow_forward</span>
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Recent Gate Entry Mini Log */}
      <div className="px-4 lg:px-6 pb-8">
        <div className="bg-surface-container-low rounded-xl p-3.5 flex flex-col gap-2.5">
          <div className="flex items-center justify-between px-1">
            <div className="flex items-center gap-1.5">
              <span className="material-symbols-outlined text-[16px] text-secondary">history</span>
              <span className="text-[12px] font-semibold uppercase text-secondary">
                Recent Clearances • Lane A
              </span>
            </div>
            <span className="text-[11px] text-on-tertiary-fixed-variant font-semibold tabular-nums">
              {clearanceLogs.length} entries
            </span>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-2">
            {clearanceLogs.slice(0, 6).map((entry) => (
              <div
                key={entry.id}
                className="bg-surface-container-lowest p-3 rounded-lg flex items-center justify-between shadow-sm"
              >
                <div className="min-w-0">
                  <p className="text-[14px] text-primary font-medium truncate">{entry.visitorName}</p>
                  <p className="text-[11px] text-on-surface-variant tabular-nums">
                    {entry.unitLabel} • {entry.time}
                  </p>
                </div>
                <span className="material-symbols-outlined text-secondary text-[18px] shrink-0">
                  task_alt
                </span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};
