import React, { useState } from 'react';
import { RESIDENT_QUICK_CONTACTS } from '../data/seedData';
import { Estate, PassType } from '../types/vms';

interface CreatePassScreenProps {
  selectedEstate: Estate;
  onCreatePass: (data: {
    guestName: string;
    passType: PassType;
    arrivalDate: string;
    expectedTime: string;
    carPlate: string;
    whatsapp: boolean;
    sms: boolean;
  }) => void;
}

export const CreatePassScreen: React.FC<CreatePassScreenProps> = ({
  selectedEstate,
  onCreatePass,
}) => {
  const [passType, setPassType] = useState<PassType>('One-time');
  const [guestName, setGuestName] = useState('Marcus Vance');
  const [arrivalDate, setArrivalDate] = useState('18 / 10 / 2026');
  const [expectedTime, setExpectedTime] = useState('14:00 PM');
  const [carPlate, setCarPlate] = useState('KDA 123A');
  const [whatsapp, setWhatsapp] = useState(true);
  const [sms, setSms] = useState(true);
  const [showContacts, setShowContacts] = useState(false);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onCreatePass({
      guestName,
      passType,
      arrivalDate,
      expectedTime,
      carPlate,
      whatsapp,
      sms,
    });
  };

  return (
    <div className="flex flex-col w-full max-w-3xl mx-auto pb-8">
      {/* Resident Context Strip */}
      <div className="w-full bg-surface-container px-4 lg:px-6 py-2.5 flex items-center justify-between lg:mt-4 lg:rounded-t-xl">
        <div className="flex items-center gap-2 min-w-0">
          <span className="material-symbols-outlined text-secondary text-[18px] shrink-0">villa</span>
          <span className="text-[13px] font-medium text-on-surface truncate">
            {selectedEstate.name} • {selectedEstate.unitLabel}
          </span>
        </div>
        <span className="text-[11px] font-semibold bg-secondary-container text-on-secondary-container px-2.5 py-0.5 rounded uppercase tracking-wider shrink-0">
          Resident
        </span>
      </div>

      {/* Main Form Container */}
      <div className="flex flex-col px-4 lg:px-6 pt-5 pb-6 gap-5 bg-surface-container-lowest/40 lg:rounded-b-xl">
        <div className="flex flex-col gap-1">
          <div className="flex items-center gap-2">
            <span className="material-symbols-outlined text-primary text-[24px]">badge</span>
            <h2 className="text-[22px] font-semibold text-on-surface tracking-tight">Create a guest pass</h2>
          </div>
          <p className="text-[14px] text-on-surface-variant">
            Make a one-time pass and send it instantly to your guest.
          </p>
        </div>

        {/* Pass Type Selector */}
        <div className="flex flex-col gap-1.5">
          <span className="text-[12px] font-semibold uppercase tracking-wider text-secondary">Pass Type</span>
          <div className="grid grid-cols-3 gap-2 bg-surface-container-low p-1 rounded-lg">
            {(['One-time', 'Multi-day', 'Delivery'] as PassType[]).map((type) => {
              const active = passType === type;
              return (
                <button
                  key={type}
                  type="button"
                  onClick={() => setPassType(type)}
                  className={`py-2 px-1 text-center rounded-md text-[13px] font-semibold transition-all cursor-pointer ${
                    active
                      ? 'bg-primary text-on-primary shadow-sm'
                      : 'text-secondary hover:text-on-surface'
                  }`}
                >
                  {type}
                </button>
              );
            })}
          </div>
        </div>

        <form onSubmit={handleSubmit} className="flex flex-col gap-4">
          {/* Guest Name */}
          <div className="flex flex-col gap-1.5 relative">
            <div className="flex items-center justify-between">
              <label htmlFor="guest-name-input" className="text-[13px] font-medium text-on-surface">
                Guest name <span className="text-error font-semibold">*</span>
              </label>
              <span className="text-[11px] font-semibold text-secondary">Individual or Group</span>
            </div>
            <div className="relative flex items-center">
              <input
                id="guest-name-input"
                type="text"
                required
                value={guestName}
                onChange={(e) => setGuestName(e.target.value)}
                placeholder="Guest's full name"
                className="w-full bg-surface-container-lowest text-on-surface text-[14px] font-medium px-3.5 py-3 rounded-lg shadow-sm placeholder:text-outline focus:outline-none focus:ring-2 focus:ring-primary/20 pr-11"
              />
              <button
                type="button"
                aria-label="Open Saved Contacts"
                onClick={() => setShowContacts((v) => !v)}
                className="absolute right-2.5 p-1.5 text-secondary hover:text-primary transition-colors flex items-center justify-center cursor-pointer"
              >
                <span className="material-symbols-outlined text-[20px]">contacts</span>
              </button>
            </div>

            {showContacts && (
              <div className="bg-surface-container-lowest rounded-xl shadow-lg border border-surface-container p-2 grid grid-cols-1 sm:grid-cols-2 gap-1.5 mt-1">
                {RESIDENT_QUICK_CONTACTS.map((c) => (
                  <button
                    key={c.name}
                    type="button"
                    onClick={() => {
                      setGuestName(c.name);
                      setCarPlate(c.plate);
                      setShowContacts(false);
                    }}
                    className="flex items-center justify-between px-3 py-2 rounded-lg hover:bg-surface-container-low text-left cursor-pointer"
                  >
                    <div>
                      <div className="text-[13px] font-semibold text-on-surface">{c.name}</div>
                      <div className="text-[11px] text-secondary">{c.note}</div>
                    </div>
                    <span className="text-[11px] font-mono font-semibold text-on-surface-variant">{c.plate}</span>
                  </button>
                ))}
              </div>
            )}
          </div>

          {/* Date & Time Row */}
          <div className="grid grid-cols-2 gap-3">
            <div className="flex flex-col gap-1.5">
              <label htmlFor="arrival-date-input" className="text-[13px] font-medium text-on-surface">
                Arrival date <span className="text-error font-semibold">*</span>
              </label>
              <div className="relative flex items-center">
                <input
                  id="arrival-date-input"
                  type="text"
                  required
                  value={arrivalDate}
                  onChange={(e) => setArrivalDate(e.target.value)}
                  className="w-full bg-surface-container-lowest text-on-surface text-[13px] sm:text-[14px] font-medium px-3 py-3 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-primary/20 pr-9 tabular-nums"
                />
                <span className="material-symbols-outlined absolute right-2.5 text-secondary pointer-events-none text-[18px]">
                  calendar_today
                </span>
              </div>
            </div>

            <div className="flex flex-col gap-1.5">
              <label htmlFor="expected-time-input" className="text-[13px] font-medium text-on-surface">
                Expected time <span className="text-error font-semibold">*</span>
              </label>
              <div className="relative flex items-center">
                <input
                  id="expected-time-input"
                  type="text"
                  required
                  value={expectedTime}
                  onChange={(e) => setExpectedTime(e.target.value)}
                  className="w-full bg-surface-container-lowest text-on-surface text-[13px] sm:text-[14px] font-medium px-3 py-3 rounded-lg shadow-sm focus:outline-none focus:ring-2 focus:ring-primary/20 pr-9 tabular-nums"
                />
                <span className="material-symbols-outlined absolute right-2.5 text-secondary pointer-events-none text-[18px]">
                  schedule
                </span>
              </div>
            </div>
          </div>

          {/* Car Plate Number */}
          <div className="flex flex-col gap-1.5">
            <div className="flex items-center justify-between">
              <label htmlFor="car-plate-input" className="text-[13px] font-medium text-on-surface">
                Car plate number
              </label>
              <span className="text-[11px] font-semibold text-secondary">Optional • Gate camera scan</span>
            </div>
            <div className="relative flex items-center">
              <div className="absolute left-3 flex items-center pointer-events-none">
                <span className="bg-surface-dim text-on-secondary-container text-[11px] px-1.5 py-0.5 rounded font-mono font-bold tracking-widest">
                  VEH
                </span>
              </div>
              <input
                id="car-plate-input"
                type="text"
                value={carPlate}
                onChange={(e) => setCarPlate(e.target.value.toUpperCase())}
                placeholder="e.g. KDA 123A"
                className="w-full bg-surface-container-lowest text-on-surface text-[14px] pl-14 pr-3.5 py-3 rounded-lg shadow-sm uppercase placeholder:normal-case placeholder:text-outline focus:outline-none focus:ring-2 focus:ring-primary/20 font-mono font-semibold tracking-wider"
              />
            </div>
          </div>

          {/* Security & Automated Cleanup Callout */}
          <div className="rounded-xl p-3.5 bg-surface-container-low flex items-start gap-3">
            <div className="p-1.5 rounded-md bg-secondary-container text-on-secondary-container shrink-0 mt-0.5">
              <span className="material-symbols-outlined text-[18px]">verified_user</span>
            </div>
            <div className="flex flex-col gap-1 text-on-surface">
              <span className="text-[13px] font-semibold">Security &amp; Automated Cleanup</span>
              <p className="text-[13px] text-secondary leading-relaxed">
                Generates a one-time QR code and a 6-digit PIN code. Guest name and plate are deleted automatically after 24–48 hours for resident privacy.
              </p>
            </div>
          </div>

          {/* Delivery Channels */}
          <div className="flex flex-col gap-2 pt-1">
            <span className="text-[12px] font-semibold uppercase tracking-wider text-secondary">
              Instant Guest Delivery
            </span>
            <div className="grid grid-cols-2 gap-2.5">
              <label className="flex items-center justify-between p-3 bg-surface-container-lowest rounded-lg shadow-sm cursor-pointer hover:bg-surface-container-low transition-colors">
                <div className="flex items-center gap-2">
                  <span className="material-symbols-outlined text-[20px] text-on-surface">chat</span>
                  <span className="text-[13px] font-medium text-on-surface">WhatsApp</span>
                </div>
                <input
                  type="checkbox"
                  checked={whatsapp}
                  onChange={(e) => setWhatsapp(e.target.checked)}
                  className="w-4 h-4 accent-primary rounded cursor-pointer"
                />
              </label>

              <label className="flex items-center justify-between p-3 bg-surface-container-lowest rounded-lg shadow-sm cursor-pointer hover:bg-surface-container-low transition-colors">
                <div className="flex items-center gap-2">
                  <span className="material-symbols-outlined text-[20px] text-on-surface">sms</span>
                  <span className="text-[13px] font-medium text-on-surface">SMS text</span>
                </div>
                <input
                  type="checkbox"
                  checked={sms}
                  onChange={(e) => setSms(e.target.checked)}
                  className="w-4 h-4 accent-primary rounded cursor-pointer"
                />
              </label>
            </div>
          </div>

          {/* Primary Action CTA */}
          <div className="pt-2 flex flex-col gap-2">
            <button
              type="submit"
              className="w-full bg-primary text-on-primary py-3.5 px-4 rounded-xl text-[15px] font-semibold flex items-center justify-center gap-2 shadow-md hover:bg-primary-container active:scale-[0.99] transition-all cursor-pointer"
            >
              <span>Create pass</span>
              <span className="material-symbols-outlined text-[20px]">arrow_forward</span>
            </button>
            <p className="text-[11px] font-medium text-center text-secondary">
              Security clearance will update at the main guardhouse barrier instantaneously.
            </p>
          </div>
        </form>
      </div>
    </div>
  );
};
