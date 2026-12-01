import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { useTheme } from './useTheme';

const MENU: { to: string; label: string; phase?: number }[] = [
  { to: '/', label: 'Tổng quan' },
  { to: '/accounts', label: 'Tài khoản' },
  { to: '/discovery', label: 'Tìm kiếm nhóm', phase: 2 },
  { to: '/communities', label: 'Cộng đồng', phase: 3 },
  { to: '/leads', label: 'Người quan tâm', phase: 4 },
  { to: '/campaigns', label: 'Chiến dịch', phase: 4 },
  { to: '/analytics', label: 'Phân tích', phase: 5 },
  { to: '/settings', label: 'Cài đặt' },
];

export function Layout() {
  const { user, logout } = useAuth();
  const { theme, toggle } = useTheme();
  return (
    <div className="flex min-h-screen">
      <aside className="flex w-56 shrink-0 flex-col border-r border-slate-200 bg-white dark:border-slate-800 dark:bg-slate-900">
        <div className="px-4 py-4">
          <div className="text-base font-bold text-indigo-600">China Connect</div>
          <div className="text-xs text-slate-500">v1.0.0</div>
        </div>
        <nav className="flex-1 space-y-0.5 px-2">
          {MENU.map((m) => (
            <NavLink key={m.to} to={m.to} end={m.to === '/'}
              className={({ isActive }) => `flex items-center justify-between rounded-lg px-3 py-2 text-sm ${isActive
                ? 'bg-indigo-50 font-medium text-indigo-700 dark:bg-indigo-950 dark:text-indigo-300'
                : 'text-slate-700 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800'}`}>
              <span>{m.label}</span>
              {m.phase && <span className="text-[10px] text-slate-400">P{m.phase}</span>}
            </NavLink>
          ))}
        </nav>
        <div className="border-t border-slate-200 p-3 text-sm dark:border-slate-800">
          <div className="truncate font-medium">{user?.displayName}</div>
          <div className="mb-2 text-xs text-slate-500">{user?.username} · {user?.role === 'ADMIN' ? 'Quản trị' : 'Thành viên'}</div>
          <div className="flex gap-2">
            <button className="btn flex-1 justify-center" onClick={toggle}>{theme === 'dark' ? 'Sáng' : 'Tối'}</button>
            <button className="btn flex-1 justify-center" onClick={logout}>Đăng xuất</button>
          </div>
        </div>
      </aside>
      <main className="min-w-0 flex-1 p-6"><Outlet /></main>
    </div>
  );
}
