import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api/client';
import type { DashboardSummary } from '../api/types';
import { errText } from '../components/format';

function Stat({ label, value, hint, to }: { label: string; value: number | null; hint?: string; to?: string }) {
  const body = (
    <div className="card h-full">
      <div className="text-xs text-slate-500">{label}</div>
      <div className="mt-1 text-2xl font-semibold">{value === null ? <span className="text-base text-slate-400">Chưa có</span> : value}</div>
      {hint && <div className="mt-1 text-xs text-slate-400">{hint}</div>}
    </div>
  );
  return to ? <Link to={to}>{body}</Link> : body;
}

export function DashboardPage() {
  const [d, setD] = useState<DashboardSummary | null>(null);
  const [error, setError] = useState('');

  // Tải khi mở trang và khi bấm "Làm mới" — không tự gọi lặp lại
  const load = useCallback(() => {
    setError('');
    api<DashboardSummary>('/api/dashboard/summary').then(setD).catch((e) => setError(errText(e)));
  }, []);
  useEffect(load, [load]);

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h1 className="text-xl font-semibold">Tổng quan</h1>
        <button className="btn" onClick={load}>Làm mới</button>
      </div>
      {error && <div className="card border-rose-300 text-sm text-rose-600">{error}</div>}
      {d?.systemPaused && (
        <div className="card border-amber-300 bg-amber-50 text-sm text-amber-800 dark:bg-amber-950 dark:text-amber-300">
          Hệ thống đang <b>tạm dừng</b>: không mở được phiên làm việc mới. Quản trị viên vào Cài đặt để tiếp tục.
        </div>
      )}
      {d && d.accountsNeedingAttention > 0 && (
        <div className="card border-rose-300 text-sm text-rose-700 dark:text-rose-300">
          {d.accountsNeedingAttention} tài khoản cần đăng nhập lại hoặc xác minh. <Link className="underline" to="/accounts?connection=NEEDS_LOGIN">Xem</Link>
        </div>
      )}
      {d && (
        <>
          <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">
            <Stat label="Tài khoản" value={d.accounts} to="/accounts" />
            <Stat label="Phiên đang mở" value={d.openSessions} hint={d.pausedSessions ? `${d.pausedSessions} đang tạm dừng` : undefined} to="/accounts?session=OPEN" />
            <Stat label="Cộng đồng đã lưu" value={d.communities} hint="Chấm điểm: Phase 2" />
            <Stat label="Người quan tâm" value={d.leads} hint="Phase 4" />
          </div>
          <div className="card text-sm text-slate-600 dark:text-slate-400">
            <div className="mb-1 font-medium text-slate-800 dark:text-slate-200">Tài nguyên máy chủ (backend)</div>
            Bộ nhớ {d.resources.heapUsedMb} / {d.resources.heapMaxMb} MB · CPU {d.resources.processCpuPercent === null ? 'không đo được' : `${d.resources.processCpuPercent}%`} · {d.resources.threads} luồng
            {d.unreadNotifications > 0 && <> · {d.unreadNotifications} thông báo chưa đọc</>}
          </div>
        </>
      )}
    </div>
  );
}
