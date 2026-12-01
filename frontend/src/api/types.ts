export type Role = 'ADMIN' | 'MEMBER';
export type User = { id: number; username: string; displayName: string; role: Role; enabled: boolean };

export type Platform = 'FACEBOOK' | 'ZALO' | 'OTHER';
export type ConnectionStatus = 'UNKNOWN' | 'CONNECTED' | 'NEEDS_LOGIN' | 'NEEDS_VERIFICATION';
export type SessionStatus = 'CLOSED' | 'OPEN' | 'PAUSED';

export type Account = {
  id: number; displayName: string; platform: Platform; browserProfile: string | null; note: string | null;
  connectionStatus: ConnectionStatus; sessionStatus: SessionStatus; sessionExpired: boolean;
  needsVerification: boolean; paused: boolean; lastActiveAt: string | null; sessionStartedAt: string | null;
  createdAt: string; updatedAt: string; version: number;
};

export type DashboardSummary = {
  systemPaused: boolean; accounts: number; openSessions: number; pausedSessions: number; accountsNeedingAttention: number;
  communities: number; relevantCommunities: number | null; newCommunities7d: number | null;
  leads: number | null; leadsPendingVerification: number | null; unreadNotifications: number;
  resources: { heapUsedMb: number; heapMaxMb: number; processCpuPercent: number | null; threads: number };
};

export type Settings = Record<string, string>;

export const PLATFORM_VI: Record<Platform, string> = { FACEBOOK: 'Facebook', ZALO: 'Zalo', OTHER: 'Khác' };
export const CONNECTION_VI: Record<ConnectionStatus, string> = {
  UNKNOWN: 'Chưa kiểm tra', CONNECTED: 'Đã đăng nhập', NEEDS_LOGIN: 'Cần đăng nhập lại', NEEDS_VERIFICATION: 'Cần xác minh',
};
export const SESSION_VI: Record<SessionStatus, string> = { CLOSED: 'Đã đóng', OPEN: 'Đang mở', PAUSED: 'Tạm dừng' };
