export type ScreenId =
  | 'estates'
  | 'auth'
  | 'visitors'
  | 'request-pass'
  | 'create-pass'
  | 'pass-created'
  | 'pending'
  | 'gate-verify'
  | 'admin';

export type UserRole = 'resident' | 'guard' | 'admin';

export type PassType = 'One-time' | 'Multi-day' | 'Delivery';

export type PassStatus = 'Pending Gate Arrival' | 'Checked In' | 'Completed' | 'Flagged' | 'Scrubbed';

export interface Estate {
  id: string;
  name: string;
  shortName: string;
  subtitle: string;
  category: 'residential' | 'corporate' | 'luxury';
  gateInfo: string;
  waitMetric: string;
  badges: [string, string];
  featureLabel: string;
  unitLabel: string;
  icon: string;
  activeVisitors: number;
}

export interface VisitorPass {
  id: string;
  pin: string;
  estateId: string;
  estateName: string;
  unit: string;
  guestName: string;
  passType: PassType;
  arrivalDate: string;
  expectedTime: string;
  arrivalDisplay: string;
  carPlate: string;
  status: PassStatus;
  hostName: string;
  deliveryChannels: {
    whatsapp: boolean;
    sms: boolean;
  };
  createdAt: string;
  checkedInAt?: string;
  anonCode?: string;
}

export interface PendingRequest {
  id: string;
  firstName: string;
  lastName: string;
  fullName: string;
  roleTitle?: string;
  email: string;
  mobile: string;
  purpose: string;
  purposeDetail?: string;
  dateTime: string;
  vehiclePlate?: string;
  submittedAgo: string;
  category: 'host' | 'security';
  statusLabel: string;
  badgeLabel: string;
  avatarUrl?: string;
  signatureDataUrl?: string;
  host: {
    name: string;
    empId?: string;
    email?: string;
    mobile?: string;
    department?: string;
    jobTitle?: string;
    workLocation?: string;
    address?: string;
  };
  hardwareAssets?: string;
  internalNotes: string[];
}

export interface ClearanceLogEntry {
  id: string;
  visitorName: string;
  categoryLabel: string;
  unitLabel: string;
  time: string;
  status: 'authorized' | 'flagged';
  plate?: string;
  hostName?: string;
}

export interface DailyTrafficStat {
  day: string;
  count: number;
  highlight?: boolean;
}

export type RetentionHours = 24 | 48 | 168;

export interface NotificationItem {
  id: string;
  title: string;
  detail: string;
  time: string;
  unread: boolean;
  targetScreen?: ScreenId;
}
