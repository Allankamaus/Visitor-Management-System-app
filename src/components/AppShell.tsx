import React from 'react';
import { Estate, NotificationItem, ScreenId, UserRole } from '../types/vms';

interface AppShellProps {
  currentScreen: ScreenId;
  onNavigate: (screen: ScreenId) => void;
  selectedEstate: Estate;
  estates: Estate[];
  onSelectEstate: (estateId: string) => void;
  currentRole: UserRole;
  pendingCount: number;
  notifications: NotificationItem[];
  showNotifications: boolean;
  onToggleNotifications: () => void;
  onMarkAllRead: () => void;
  onOpenKotlinSource: () => void;
  children: React.ReactNode;
}

const SCREEN_TITLES: Record<ScreenId, string> = {
  estates: 'Estate Directory',
  auth: 'Portal Auth',
  visitors: 'Visitors',
  'request-pass': 'Request Pass',
  'create-pass': 'Create Pass',
  'pass-created': 'Create Pass',
  pending: 'Pending',
  'gate-verify': 'Gate Verify',
  admin: 'Admin',
};

export const AppShell: React.FC<AppShellProps> = ({
  currentScreen,
  onNavigate,
  selectedEstate,
  estates,
  onSelectEstate,
  currentRole,
  pendingCount,
  notifications,
  showNotifications,
  onToggleNotifications,
  onMarkAllRead,
  onOpenKotlinSource,
  children,
}) => {
  const unreadCount = notifications.filter((n) => n.unread).length;
  const pageTitle = SCREEN_TITLES[currentScreen] || 'Executive VMS';

  const navItems: Array<{ id: ScreenId; icon: string; label: string; badge?: number }> = [
    { id: 'estates', icon: 'location_city', label: 'Estates' },
    { id: 'visitors', icon: 'group', label: 'Visitors', badge: pendingCount > 0 ? pendingCount : undefined },
    { id: 'create-pass', icon: 'add_box', label: 'Create Pass' },
    { id: 'gate-verify', icon: 'qr_code_scanner', label: 'Gate Verify' },
    { id: 'admin', icon: 'shield_person', label: 'Admin' },
  ];

  const isNavActive = (id: ScreenId) => {
    if (currentScreen === id) return true;
    if (id === 'create-pass' && currentScreen === 'pass-created') return true;
    if (id === 'visitors' && (currentScreen === 'request-pass' || currentScreen === 'pending')) return true;
    return false;
  };

  if (currentScreen === 'auth') {
    return (
      <div className="min-h-screen bg-surface flex flex-col">
        {children}
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-surface text-on-surface flex flex-col lg:flex-row">
      {/* Desktop Left Navigation Rail */}
      <aside className="hidden lg:flex lg:w-64 lg:flex-col lg:fixed lg:inset-y-0 bg-primary text-on-primary z-40 border-r border-outline-variant/20">
        <div className="p-5 border-b border-white/10">
          <div className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-lg bg-primary-container border border-outline-variant/30 flex items-center justify-center text-tertiary-fixed">
              <span className="material-symbols-outlined text-[20px]">domain</span>
            </div>
            <div className="min-w-0">
              <div className="text-[11px] font-semibold uppercase tracking-wider text-tertiary-fixed truncate">
                Executive VMS
              </div>
              <div className="text-[13px] font-medium text-white truncate">
                Kotlin + Compose Suite
              </div>
            </div>
          </div>

          <div className="mt-4">
            <label htmlFor="desktop-estate-select" className="block text-[10px] font-semibold uppercase tracking-wider text-on-primary-container mb-1.5">
              Active Property
            </label>
            <select
              id="desktop-estate-select"
              value={selectedEstate.id}
              onChange={(e) => onSelectEstate(e.target.value)}
              className="w-full bg-primary-container text-white text-[13px] font-medium px-3 py-2 rounded-lg border border-outline-variant/30 focus:outline-none cursor-pointer"
            >
              {estates.map((est) => (
                <option key={est.id} value={est.id}>
                  {est.name}
                </option>
              ))}
            </select>
          </div>
        </div>

        <nav className="flex-1 p-3 space-y-1 overflow-y-auto" aria-label="Primary workspace navigation">
          {navItems.map((item) => {
            const active = isNavActive(item.id);
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => onNavigate(item.id)}
                className={`w-full flex items-center justify-between px-3 py-2.5 rounded-lg text-[13px] font-medium transition-colors cursor-pointer whitespace-nowrap ${
                  active
                    ? 'bg-white text-primary font-semibold shadow-sm'
                    : 'text-white/80 hover:bg-white/10 hover:text-white'
                }`}
              >
                <span className="flex items-center gap-3">
                  <span className="material-symbols-outlined text-[20px]">{item.icon}</span>
                  <span>{item.label}</span>
                </span>
                {item.badge !== undefined && (
                  <span
                    className={`px-1.5 py-0.5 rounded text-[11px] font-semibold tabular-nums ${
                      active ? 'bg-primary text-white' : 'bg-white/15 text-white'
                    }`}
                  >
                    {item.badge}
                  </span>
                )}
              </button>
            );
          })}

          <div className="pt-3 mt-3 border-t border-white/10 space-y-1">
            <button
              type="button"
              onClick={() => onNavigate('request-pass')}
              className={`w-full flex items-center gap-3 px-3 py-2.5 rounded-lg text-[13px] font-medium transition-colors cursor-pointer whitespace-nowrap ${
                currentScreen === 'request-pass'
                  ? 'bg-white text-primary font-semibold'
                  : 'text-white/75 hover:bg-white/10 hover:text-white'
              }`}
            >
              <span className="material-symbols-outlined text-[20px]">add_moderator</span>
              <span>Self-Service Request</span>
            </button>
            <button
              type="button"
              onClick={() => onNavigate('pending')}
              className={`w-full flex items-center justify-between px-3 py-2.5 rounded-lg text-[13px] font-medium transition-colors cursor-pointer whitespace-nowrap ${
                currentScreen === 'pending'
                  ? 'bg-white text-primary font-semibold'
                  : 'text-white/75 hover:bg-white/10 hover:text-white'
              }`}
            >
              <span className="flex items-center gap-3">
                <span className="material-symbols-outlined text-[20px]">pending_actions</span>
                <span>Pending Queue</span>
              </span>
              {pendingCount > 0 && (
                <span className="px-1.5 py-0.5 rounded text-[11px] font-semibold bg-error text-white tabular-nums">
                  {pendingCount}
                </span>
              )}
            </button>
          </div>
        </nav>

        <div className="p-3 border-t border-white/10 space-y-2">
          <button
            type="button"
            onClick={onOpenKotlinSource}
            className="w-full flex items-center justify-center gap-2 px-3 py-2.5 rounded-lg bg-primary-container hover:bg-white/15 text-tertiary-fixed text-[12px] font-semibold border border-outline-variant/30 transition-colors cursor-pointer"
          >
            <span className="material-symbols-outlined text-[18px]">code</span>
            <span>View Kotlin Compose Source</span>
          </button>
          <button
            type="button"
            onClick={() => onNavigate('auth')}
            className="w-full flex items-center justify-between px-3 py-2 rounded-lg text-white/80 hover:bg-white/10 transition-colors cursor-pointer"
          >
            <span className="flex items-center gap-2.5 min-w-0">
              <span className="w-7 h-7 rounded-full bg-white/15 flex items-center justify-center shrink-0">
                <span className="material-symbols-outlined text-[16px]">person</span>
              </span>
              <span className="text-left min-w-0">
                <span className="block text-[12px] font-semibold text-white capitalize truncate">
                  {currentRole} Portal
                </span>
                <span className="block text-[10px] text-on-primary-container truncate">
                  Switch role / sign in
                </span>
              </span>
            </span>
            <span className="material-symbols-outlined text-[16px]">swap_horiz</span>
          </button>
        </div>
      </aside>

      {/* Main Content Area */}
      <div className="flex-1 lg:pl-64 flex flex-col min-h-screen">
        {/* Top App Bar (matches the mobile screenshot header & adapts cleanly on desktop) */}
        <header className="sticky top-0 w-full z-40 bg-primary text-on-primary shadow-[0_1px_8px_rgba(0,0,0,0.18)]">
          <div className="h-14 px-4 lg:px-6 flex items-center justify-between gap-2">
            <div className="flex items-center gap-2.5 min-w-0">
              <button
                type="button"
                onClick={() => onNavigate('estates')}
                className="flex items-center gap-1.5 bg-primary-container px-2.5 py-1 rounded border border-outline-variant/30 text-on-primary shrink-0 cursor-pointer hover:bg-white/10 transition-colors"
              >
                <span className="material-symbols-outlined text-[16px] text-tertiary-fixed">domain</span>
                <span className="text-[11px] font-semibold uppercase tracking-wider text-tertiary-fixed whitespace-nowrap">
                  {selectedEstate.shortName}
                </span>
              </button>
              <div className="h-4 w-px bg-outline-variant/30 shrink-0 hidden sm:block" />
              <h1 className="text-[15px] font-medium text-on-primary truncate">{pageTitle}</h1>
            </div>

            <div className="flex items-center gap-1 shrink-0 relative">
              <button
                type="button"
                onClick={onOpenKotlinSource}
                className="lg:hidden px-2.5 h-9 rounded bg-primary-container border border-outline-variant/30 text-tertiary-fixed text-[11px] font-semibold flex items-center gap-1 hover:bg-white/15 transition-colors cursor-pointer"
              >
                <span className="material-symbols-outlined text-[15px]">code</span>
                <span>Kotlin</span>
              </button>

              <button
                type="button"
                aria-label="Notifications"
                onClick={onToggleNotifications}
                className="w-11 h-11 flex items-center justify-center text-on-primary hover:text-tertiary-fixed transition-colors relative cursor-pointer"
              >
                <span className="material-symbols-outlined text-[20px]">notifications</span>
                {unreadCount > 0 && (
                  <span className="absolute top-2.5 right-2.5 w-2 h-2 rounded-full bg-error ring-2 ring-primary" />
                )}
              </button>

              <button
                type="button"
                aria-label="Profile & Role Switcher"
                onClick={() => onNavigate('auth')}
                className="w-11 h-11 flex items-center justify-center text-on-primary hover:text-tertiary-fixed transition-colors cursor-pointer"
              >
                <div className="w-7 h-7 rounded-full bg-primary-container border border-outline-variant/40 flex items-center justify-center">
                  <span className="material-symbols-outlined text-[16px] text-on-primary">person</span>
                </div>
              </button>

              {/* Notifications Popover */}
              {showNotifications && (
                <div className="absolute right-0 top-12 w-80 max-w-[calc(100vw-2rem)] bg-surface-container-lowest text-on-surface rounded-xl shadow-2xl border border-outline-variant/30 overflow-hidden z-50">
                  <div className="px-4 py-3 bg-surface-container-low flex items-center justify-between border-b border-surface-container">
                    <span className="text-[12px] font-semibold uppercase tracking-wider text-secondary">
                      Security Alerts ({unreadCount})
                    </span>
                    <button
                      type="button"
                      onClick={onMarkAllRead}
                      className="text-[11px] font-semibold text-primary hover:underline cursor-pointer"
                    >
                      Mark all read
                    </button>
                  </div>
                  <div className="divide-y divide-surface-container max-h-80 overflow-y-auto">
                    {notifications.map((notif) => (
                      <button
                        key={notif.id}
                        type="button"
                        onClick={() => {
                          onToggleNotifications();
                          if (notif.targetScreen) onNavigate(notif.targetScreen);
                        }}
                        className="w-full text-left px-4 py-3 hover:bg-surface-container-low transition-colors cursor-pointer"
                      >
                        <div className="flex items-center justify-between gap-2">
                          <span className="text-[13px] font-semibold text-on-surface">{notif.title}</span>
                          <span className="text-[10px] text-outline shrink-0">{notif.time}</span>
                        </div>
                        <p className="text-[12px] text-on-surface-variant mt-0.5">{notif.detail}</p>
                      </button>
                    ))}
                  </div>
                </div>
              )}
            </div>
          </div>
        </header>

        {/* Scrollable Viewport */}
        <main className="flex-1 flex flex-col pb-20 lg:pb-8 bg-surface">
          {children}
        </main>

        {/* Fixed Mobile Bottom Navigation Bar */}
        <nav
          aria-label="Mobile bottom navigation"
          className="lg:hidden fixed bottom-0 left-0 right-0 z-40 pb-safe bg-surface/95 backdrop-blur-xl shadow-[0_-2px_12px_rgba(0,0,0,0.06)] border-t border-surface-container"
        >
          <div className="flex justify-around items-center h-16 px-1">
            {navItems.map((item) => {
              const active = isNavActive(item.id);
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => onNavigate(item.id)}
                  aria-current={active ? 'page' : undefined}
                  className={`relative flex flex-col items-center justify-center flex-1 h-12 transition-colors cursor-pointer ${
                    active
                      ? 'text-primary font-semibold'
                      : 'text-on-surface-variant hover:text-on-surface'
                  }`}
                >
                  <span className="material-symbols-outlined text-[20px]">{item.icon}</span>
                  <span className="text-[11px] mt-0.5 tracking-tight whitespace-nowrap">{item.label}</span>
                  {item.badge !== undefined && (
                    <span className="absolute top-1 right-3 min-w-[16px] h-4 px-1 rounded-full bg-error text-white text-[9px] font-bold flex items-center justify-center tabular-nums">
                      {item.badge}
                    </span>
                  )}
                </button>
              );
            })}
          </div>
        </nav>
      </div>
    </div>
  );
};
