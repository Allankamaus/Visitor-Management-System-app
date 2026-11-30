import React, { useEffect, useRef, useState } from 'react';
import { HOST_DIRECTORY } from '../data/seedData';
import { Estate } from '../types/vms';

interface RequestPassScreenProps {
  selectedEstate: Estate;
  onSubmitRequest: (data: {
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
  }) => void;
  onCancel: () => void;
  onToast: (msg: string) => void;
}

export const RequestPassScreen: React.FC<RequestPassScreenProps> = ({
  selectedEstate,
  onSubmitRequest,
  onCancel,
  onToast,
}) => {
  const [firstName, setFirstName] = useState('Laura');
  const [lastName, setLastName] = useState('Austin');
  const [email, setEmail] = useState('laura@zylker.com');
  const [mobile, setMobile] = useState('3132647934');
  const [hostIdx, setHostIdx] = useState(0);
  const [purpose, setPurpose] = useState('To meet');
  const [dateTime, setDateTime] = useState('18-Jan-2026 16:00:00');
  const [vehiclePlate, setVehiclePlate] = useState('KDA 123A');
  const [hasDrawn, setHasDrawn] = useState(false);

  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const drawingRef = useRef(false);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const resize = () => {
      const rect = canvas.getBoundingClientRect();
      if (rect.width === 0 || rect.height === 0) return;
      canvas.width = rect.width * 2;
      canvas.height = rect.height * 2;
      const ctx = canvas.getContext('2d');
      if (ctx) {
        ctx.scale(2, 2);
        ctx.strokeStyle = '#000000';
        ctx.lineWidth = 2.4;
        ctx.lineCap = 'round';
        ctx.lineJoin = 'round';
      }
    };
    resize();
    window.addEventListener('resize', resize);
    return () => window.removeEventListener('resize', resize);
  }, []);

  const getCoords = (e: React.MouseEvent | React.TouchEvent) => {
    const canvas = canvasRef.current!;
    const rect = canvas.getBoundingClientRect();
    const clientX = 'touches' in e ? e.touches[0].clientX : e.clientX;
    const clientY = 'touches' in e ? e.touches[0].clientY : e.clientY;
    return { x: clientX - rect.left, y: clientY - rect.top };
  };

  const startDraw = (e: React.MouseEvent | React.TouchEvent) => {
    const ctx = canvasRef.current?.getContext('2d');
    if (!ctx) return;
    drawingRef.current = true;
    setHasDrawn(true);
    const { x, y } = getCoords(e);
    ctx.beginPath();
    ctx.moveTo(x, y);
  };

  const moveDraw = (e: React.MouseEvent | React.TouchEvent) => {
    if (!drawingRef.current) return;
    const ctx = canvasRef.current?.getContext('2d');
    if (!ctx) return;
    const { x, y } = getCoords(e);
    ctx.lineTo(x, y);
    ctx.stroke();
  };

  const endDraw = () => {
    drawingRef.current = false;
  };

  const clearSignature = () => {
    const canvas = canvasRef.current;
    const ctx = canvas?.getContext('2d');
    if (canvas && ctx) {
      ctx.clearRect(0, 0, canvas.width, canvas.height);
    }
    setHasDrawn(false);
  };

  const currentHost = HOST_DIRECTORY[hostIdx];

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const signatureDataUrl = hasDrawn ? canvasRef.current?.toDataURL() : undefined;
    onSubmitRequest({
      firstName,
      lastName,
      email,
      mobile: `+1 ${mobile}`,
      hostName: currentHost.name,
      hostRole: currentHost.role,
      purpose,
      dateTime,
      vehiclePlate,
      signatureDataUrl,
    });
  };

  return (
    <div className="flex flex-col w-full pb-8 max-w-4xl mx-auto">
      {/* Facility & Context Banner */}
      <div className="bg-surface-container-high px-4 lg:px-6 py-2.5 flex items-center justify-between lg:mt-4 lg:mx-6 lg:rounded-t-xl">
        <div className="flex items-center gap-1.5">
          <span className="material-symbols-outlined text-[16px] text-secondary">domain</span>
          <span className="text-[11px] font-semibold uppercase tracking-wider text-secondary">
            {selectedEstate.shortName} • GATE B
          </span>
        </div>
        <span className="inline-flex items-center gap-1.5 text-[11px] font-semibold text-on-surface-variant bg-surface-container-lowest px-2.5 py-0.5 rounded-full shadow-sm">
          Self-Service Pass
        </span>
      </div>

      <form onSubmit={handleSubmit} className="flex flex-col lg:mx-6">
        {/* SECTION 1: VISITOR'S OVERVIEW */}
        <div className="bg-surface-container px-4 py-2 flex items-center justify-between">
          <span className="text-[12px] font-semibold text-secondary uppercase tracking-wider">
            Visitor's Overview
          </span>
          <span className="text-[11px] font-semibold text-secondary">* Required info</span>
        </div>

        <div className="bg-surface-container-lowest flex flex-col divide-y divide-surface-container/60 shadow-sm">
          <div className="flex items-start px-4 py-3.5">
            <label className="w-[35%] shrink-0 text-[13px] font-medium text-on-surface-variant pt-2">
              Name <span className="text-error font-bold">*</span>
            </label>
            <div className="w-[65%] flex flex-col sm:flex-row gap-2">
              <div className="relative flex-1">
                <input
                  type="text"
                  required
                  value={firstName}
                  onChange={(e) => setFirstName(e.target.value)}
                  placeholder="First Name"
                  className="w-full bg-surface-container-low px-3 py-2 rounded-lg text-[14px] font-medium text-on-surface focus:outline-none focus:ring-1 focus:ring-primary"
                />
                <span className="absolute right-2.5 top-2.5 text-outline-variant text-[10px] font-semibold uppercase">
                  First
                </span>
              </div>
              <div className="relative flex-1">
                <input
                  type="text"
                  required
                  value={lastName}
                  onChange={(e) => setLastName(e.target.value)}
                  placeholder="Last Name"
                  className="w-full bg-surface-container-low px-3 py-2 rounded-lg text-[14px] font-medium text-on-surface focus:outline-none focus:ring-1 focus:ring-primary"
                />
                <span className="absolute right-2.5 top-2.5 text-outline-variant text-[10px] font-semibold uppercase">
                  Last
                </span>
              </div>
            </div>
          </div>

          <div className="flex items-center px-4 py-3.5">
            <label htmlFor="req-email" className="w-[35%] shrink-0 text-[13px] font-medium text-on-surface-variant">
              Email <span className="text-error font-bold">*</span>
            </label>
            <div className="w-[65%] relative flex items-center">
              <input
                id="req-email"
                type="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="w-full bg-surface-container-low pl-3 pr-8 py-2 rounded-lg text-[14px] font-medium text-on-surface focus:outline-none focus:ring-1 focus:ring-primary"
              />
              <span className="material-symbols-outlined text-secondary absolute right-2.5 text-[18px]">verified</span>
            </div>
          </div>

          <div className="flex items-center px-4 py-3.5">
            <label htmlFor="req-mobile" className="w-[35%] shrink-0 text-[13px] font-medium text-on-surface-variant">
              Mobile <span className="text-error font-bold">*</span>
            </label>
            <div className="w-[65%] flex items-center gap-2">
              <span className="bg-surface-container-low px-2.5 py-2 rounded-lg text-[13px] font-semibold text-on-surface shrink-0">
                +1
              </span>
              <input
                id="req-mobile"
                type="tel"
                required
                value={mobile}
                onChange={(e) => setMobile(e.target.value)}
                className="w-full bg-surface-container-low px-3 py-2 rounded-lg text-[14px] font-medium text-on-surface focus:outline-none focus:ring-1 focus:ring-primary tabular-nums"
              />
            </div>
          </div>
        </div>

        {/* SECTION 2: VISIT SPECIFICATIONS */}
        <div className="bg-surface-container px-4 py-2 flex items-center justify-between mt-3">
          <span className="text-[12px] font-semibold text-secondary uppercase tracking-wider">
            Visit Specifications
          </span>
          <span className="text-[11px] font-semibold text-secondary">Step 2 of 3</span>
        </div>

        <div className="bg-surface-container-lowest flex flex-col divide-y divide-surface-container/60 shadow-sm">
          <div className="flex items-center px-4 py-3.5">
            <span className="w-[35%] shrink-0 text-[13px] font-medium text-on-surface-variant">
              Host / Meet <span className="text-error font-bold">*</span>
            </span>
            <button
              type="button"
              onClick={() => setHostIdx((prev) => (prev + 1) % HOST_DIRECTORY.length)}
              className="w-[65%] flex items-center justify-between bg-surface-container-low hover:bg-surface-container-high/60 px-3 py-2 rounded-lg text-left transition-colors cursor-pointer"
            >
              <div className="flex flex-col min-w-0 pr-1">
                <span className="text-[14px] font-medium text-on-surface truncate">{currentHost.name}</span>
                <span className="text-[11px] font-medium text-secondary truncate">{currentHost.role}</span>
              </div>
              <span className="material-symbols-outlined text-outline text-[16px] shrink-0">arrow_forward_ios</span>
            </button>
          </div>

          <div className="flex items-center px-4 py-3.5">
            <label htmlFor="req-purpose" className="w-[35%] shrink-0 text-[13px] font-medium text-on-surface-variant">
              Purpose <span className="text-error font-bold">*</span>
            </label>
            <div className="w-[65%] relative">
              <select
                id="req-purpose"
                value={purpose}
                onChange={(e) => setPurpose(e.target.value)}
                className="w-full bg-surface-container-low pl-3 pr-8 py-2 rounded-lg text-[14px] font-medium text-on-surface appearance-none focus:outline-none focus:ring-1 focus:ring-primary cursor-pointer"
              >
                <option value="To meet">To meet</option>
                <option value="Executive Review">Executive Review</option>
                <option value="Client Presentation">Client Presentation</option>
                <option value="Vendor / Delivery">Vendor / Delivery</option>
                <option value="Personal Visit">Personal Visit</option>
              </select>
              <span className="material-symbols-outlined text-outline text-[20px] pointer-events-none absolute right-2.5 top-2">
                arrow_drop_down
              </span>
            </div>
          </div>

          <div className="flex items-center px-4 py-3.5">
            <label htmlFor="req-dt" className="w-[35%] shrink-0 text-[13px] font-medium text-on-surface-variant">
              Date &amp; Time <span className="text-error font-bold">*</span>
            </label>
            <div className="w-[65%] relative flex items-center">
              <input
                id="req-dt"
                type="text"
                required
                value={dateTime}
                onChange={(e) => setDateTime(e.target.value)}
                className="w-full bg-surface-container-low pl-9 pr-3 py-2 rounded-lg text-[14px] font-medium text-on-surface focus:outline-none focus:ring-1 focus:ring-primary tabular-nums"
              />
              <span className="material-symbols-outlined text-secondary text-[18px] absolute left-2.5 pointer-events-none">
                calendar_clock
              </span>
            </div>
          </div>

          <div className="flex items-center px-4 py-3.5">
            <label htmlFor="req-plate" className="w-[35%] shrink-0 text-[13px] font-medium text-on-surface-variant flex flex-col">
              <span>Vehicle Plate</span>
              <span className="text-[10px] text-outline">Optional</span>
            </label>
            <div className="w-[65%] relative flex items-center">
              <input
                id="req-plate"
                type="text"
                value={vehiclePlate}
                onChange={(e) => setVehiclePlate(e.target.value.toUpperCase())}
                placeholder="e.g. KDA 123A"
                className="w-full bg-surface-container-low pl-9 pr-3 py-2 rounded-lg text-[14px] font-mono font-semibold text-on-surface uppercase tracking-wider focus:outline-none focus:ring-1 focus:ring-primary"
              />
              <span className="material-symbols-outlined text-secondary text-[18px] absolute left-2.5 pointer-events-none">
                directions_car
              </span>
            </div>
          </div>
        </div>

        {/* SECTION 3: SIGNATURE */}
        <div className="bg-surface-container px-4 py-2 flex items-center justify-between mt-3">
          <span className="text-[12px] font-semibold text-secondary uppercase tracking-wider">
            Verification &amp; Acknowledgment
          </span>
          <span className="text-[11px] font-semibold text-secondary">Step 3 of 3</span>
        </div>

        <div className="bg-surface-container-lowest px-4 py-4 flex flex-col gap-3 shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-[13px] font-medium text-on-surface-variant">
              Signature <span className="text-error font-bold">*</span>
            </span>
            <button
              type="button"
              onClick={clearSignature}
              className="text-[11px] font-semibold text-secondary hover:text-error transition-colors flex items-center gap-1 cursor-pointer"
            >
              <span className="material-symbols-outlined text-[14px]">refresh</span>
              <span>Clear signature</span>
            </button>
          </div>

          <div className="relative w-full h-24 bg-surface-container-low rounded-lg overflow-hidden flex items-center justify-center cursor-crosshair">
            <canvas
              ref={canvasRef}
              onMouseDown={startDraw}
              onMouseMove={moveDraw}
              onMouseUp={endDraw}
              onMouseLeave={endDraw}
              onTouchStart={startDraw}
              onTouchMove={moveDraw}
              onTouchEnd={endDraw}
              className="w-full h-full block relative z-10 touch-none"
            />
            {!hasDrawn && (
              <div className="pointer-events-none absolute inset-0 flex items-center justify-center z-0">
                <svg
                  className="w-48 h-12 text-primary/80"
                  fill="none"
                  stroke="currentColor"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth="2.2"
                  viewBox="0 0 200 60"
                >
                  <path d="M12 42 C 25 38, 30 18, 38 15 C 44 12, 45 42, 52 45 C 58 48, 65 30, 72 32 C 80 34, 88 48, 98 42 C 108 36, 120 18, 128 20 C 135 22, 138 48, 148 44 C 158 40, 175 32, 190 35" />
                </svg>
              </div>
            )}
            <span className="absolute bottom-1.5 right-2 text-[10px] font-medium text-outline pointer-events-none z-20">
              Tap &amp; draw to sign
            </span>
          </div>

          <div className="flex items-start gap-2 pt-1">
            <span className="material-symbols-outlined text-secondary text-[16px] shrink-0 mt-0.5">lock</span>
            <p className="text-[11px] leading-snug text-on-surface-variant">
              By signing, you confirm personal details are accurate and agree to {selectedEstate.name} security protocols. A dynamic QR pass will be routed to your host.
            </p>
          </div>
        </div>

        {/* Submission Controls */}
        <div className="px-4 lg:px-0 pt-5 flex flex-col gap-2">
          <button
            type="submit"
            className="w-full bg-primary hover:bg-primary-container text-on-primary py-3.5 px-4 rounded-xl flex items-center justify-center gap-2 text-[15px] font-semibold shadow-md active:scale-[0.99] transition-all cursor-pointer"
          >
            <span>Submit &amp; Generate Pass</span>
            <span className="material-symbols-outlined text-[18px]">arrow_forward</span>
          </button>

          <div className="flex items-center justify-between pt-1">
            <button
              type="button"
              onClick={() => onToast('Visit request draft saved locally on device.')}
              className="text-[13px] text-secondary hover:text-on-surface py-2 px-1 flex items-center gap-1 transition-colors cursor-pointer"
            >
              <span className="material-symbols-outlined text-[16px]">bookmark_border</span>
              <span>Save Draft</span>
            </button>
            <button
              type="button"
              onClick={onCancel}
              className="text-[13px] text-on-surface-variant hover:text-error py-2 px-1 transition-colors cursor-pointer"
            >
              Cancel
            </button>
          </div>
        </div>
      </form>
    </div>
  );
};
