import { useCallback, useEffect, useState } from 'react';
import { api } from '../api/client';
import type { Role, Settings, User } from '../api/types';
import { useAuth } from '../auth/AuthContext';
import { Badge } from '../components/Badge';
import { Modal } from '../components/Modal';
import { useToast } from '../components/Toast';
import { errText } from '../components/format';

const FIELDS: { key: string; label: string; min: number; max: number; hint: string }[] = [
  { key: 'accounts.max', label: 'Số tài khoản tối đa', min: 1, max: 10, hint: 'Giai đoạn đầu: 3–10' },
  { key: 'sessions.maxHours', label: 'Phiên tự hết hạn sau (giờ)', min: 1, max: 72, hint: 'Phiên mở quá lâu phải mở lại' },
  { key: 'leads.retentionMonths', label: 'Giữ hồ sơ người quan tâm (tháng)', min: 1, max: 120, hint: 'Dùng từ Phase 4' },
  { key: 'audit.retentionDays', label: 'Giữ nhật ký thay đổi (ngày)', min: 30, max: 3650, hint: 'Dọn tự động từ Phase 3' },
  { key: 'monitor.minFrequencyHours', label: 'Tần suất theo dõi nhóm tối thiểu (giờ)', min: 6, max: 168, hint: 'Dùng từ Phase 3' },
];

export function SettingsPage() {
  const { user } = useAuth();
  const toast = useToast();
  const isAdmin = user?.role === 'ADMIN';
  const [settings, setSettings] = useState<Settings | null>(null);
  const [draft, setDraft] = useState<Settings>({});
  const [users, setUsers] = useState<User[]>([]);
  const [newUser, setNewUser] = useState<{ username: string; displayName: string; password: string; role: Role } | null>(null);
  const [pw, setPw] = useState({ current: '', next: '' });

  const load = useCallback(() => {
    api<Settings>('/api/settings').then((s) => { setSettings(s); setDraft(s); }).catch((e) => toast('error', errText(e)));
    if (isAdmin) api<User[]>('/api/users').then(setUsers).catch((e) => toast('error', errText(e)));
  }, [isAdmin, toast]);
  useEffect(load, [load]);

  const paused = settings?.['system.paused'] === 'true';

  async function togglePause() {
    try {
      const s = await api<Settings>(paused ? '/api/settings/resume' : '/api/settings/pause', { method: 'POST' });
      setSettings(s); setDraft(s);
      toast('ok', paused ? 'Hệ thống đã tiếp tục' : 'Đã tạm dừng toàn hệ thống');
    } catch (e) { toast('error', errText(e)); }
  }

  async function saveSettings() {
    if (!settings) return;
    const changes: Settings = {};
    for (const f of FIELDS) if (draft[f.key] !== settings[f.key]) changes[f.key] = draft[f.key];
    if (!Object.keys(changes).length) { toast('info', 'Không có thay đổi'); return; }
    try { const s = await api<Settings>('/api/settings', { method: 'PATCH', json: changes }); setSettings(s); setDraft(s); toast('ok', 'Đã lưu cài đặt'); }
    catch (e) { toast('error', errText(e)); }
  }

  async function createUser() {
    if (!newUser) return;
    try { await api('/api/users', { method: 'POST', json: newUser }); toast('ok', 'Đã tạo người dùng'); setNewUser(null); load(); }
    catch (e) { toast('error', errText(e)); }
  }

  async function updateUser(u: User, patch: Partial<Pick<User, 'role' | 'enabled'>>) {
    try { await api(`/api/users/${u.id}`, { method: 'PATCH', json: patch }); load(); }
    catch (e) { toast('error', errText(e)); }
  }

  async function changePassword() {
    try {
      await api('/api/users/me/password', { method: 'POST', json: { currentPassword: pw.current, newPassword: pw.next } });
      setPw({ current: '', next: '' });
      toast('ok', 'Đã đổi mật khẩu');
    } catch (e) { toast('error', errText(e)); }
  }

  return (
    <div className="max-w-3xl space-y-4">
      <h1 className="text-xl font-semibold">Cài đặt</h1>

      <section className="card flex items-center justify-between gap-4">
        <div>
          <div className="font-medium">Trạng thái hệ thống {paused ? <Badge tone="amber">Đang tạm dừng</Badge> : <Badge tone="green">Đang chạy</Badge>}</div>
          <p className="text-sm text-slate-500">Tạm dừng: không mở được phiên làm việc mới; các tác vụ nền (từ Phase 3) cũng dừng. Mọi người đều tạm dừng được, chỉ quản trị viên mới cho tiếp tục.</p>
        </div>
        <button className={paused ? 'btn btn-primary' : 'btn btn-danger'} disabled={paused && !isAdmin} onClick={togglePause}>
          {paused ? 'Tiếp tục' : 'Tạm dừng toàn hệ thống'}</button>
      </section>

      {settings && (
        <section className="card space-y-3">
          <h2 className="font-medium">Giới hạn và lưu trữ</h2>
          <div className="grid gap-3 sm:grid-cols-2">
            {FIELDS.map((f) => (
              <div key={f.key}>
                <label className="label">{f.label}</label>
                <input className="input" type="number" min={f.min} max={f.max} disabled={!isAdmin} value={draft[f.key] ?? ''}
                  onChange={(e) => setDraft({ ...draft, [f.key]: e.target.value })} />
                <p className="mt-0.5 text-xs text-slate-400">{f.hint} · {f.min}–{f.max}</p>
              </div>
            ))}
          </div>
          {isAdmin && <div className="text-right"><button className="btn btn-primary" onClick={saveSettings}>Lưu cài đặt</button></div>}
        </section>
      )}

      {isAdmin && (
        <section className="card space-y-3">
          <div className="flex items-center justify-between">
            <h2 className="font-medium">Người dùng</h2>
            <button className="btn" onClick={() => setNewUser({ username: '', displayName: '', password: '', role: 'MEMBER' })}>+ Thêm người dùng</button>
          </div>
          <table className="w-full"><thead><tr><th className="th">Tên</th><th className="th">Quyền</th><th className="th">Trạng thái</th></tr></thead>
            <tbody>{users.map((u) => (
              <tr key={u.id}>
                <td className="td"><div className="font-medium">{u.displayName}</div><div className="text-xs text-slate-500">{u.username}</div></td>
                <td className="td"><select className="input w-36" value={u.role} onChange={(e) => updateUser(u, { role: e.target.value as Role })}>
                  <option value="ADMIN">Quản trị</option><option value="MEMBER">Thành viên</option></select></td>
                <td className="td"><button className="btn" disabled={u.username === user?.username} onClick={() => updateUser(u, { enabled: !u.enabled })}>
                  {u.enabled ? 'Đang hoạt động · Khoá' : 'Đã khoá · Mở khoá'}</button></td>
              </tr>))}</tbody></table>
        </section>
      )}

      <section className="card space-y-3">
        <h2 className="font-medium">Đổi mật khẩu của bạn</h2>
        <div className="grid gap-3 sm:grid-cols-2">
          <div><label className="label">Mật khẩu hiện tại</label><input className="input" type="password" autoComplete="current-password" value={pw.current} onChange={(e) => setPw({ ...pw, current: e.target.value })} /></div>
          <div><label className="label">Mật khẩu mới (≥ 10 ký tự)</label><input className="input" type="password" autoComplete="new-password" value={pw.next} onChange={(e) => setPw({ ...pw, next: e.target.value })} /></div>
        </div>
        <div className="text-right"><button className="btn" disabled={!pw.current || pw.next.length < 10} onClick={changePassword}>Đổi mật khẩu</button></div>
      </section>

      {newUser && (
        <Modal title="Thêm người dùng" onClose={() => setNewUser(null)}
          footer={<><button className="btn" onClick={() => setNewUser(null)}>Huỷ</button>
            <button className="btn btn-primary" disabled={!newUser.username || !newUser.displayName || newUser.password.length < 10} onClick={createUser}>Tạo</button></>}>
          <div className="space-y-3">
            <div><label className="label">Tên đăng nhập (không dấu)</label><input className="input" value={newUser.username} onChange={(e) => setNewUser({ ...newUser, username: e.target.value })} /></div>
            <div><label className="label">Tên hiển thị</label><input className="input" value={newUser.displayName} onChange={(e) => setNewUser({ ...newUser, displayName: e.target.value })} /></div>
            <div><label className="label">Mật khẩu ban đầu (≥ 10 ký tự)</label><input className="input" type="password" autoComplete="new-password" value={newUser.password} onChange={(e) => setNewUser({ ...newUser, password: e.target.value })} /></div>
            <div><label className="label">Quyền</label><select className="input" value={newUser.role} onChange={(e) => setNewUser({ ...newUser, role: e.target.value as Role })}>
              <option value="MEMBER">Thành viên</option><option value="ADMIN">Quản trị</option></select></div>
          </div>
        </Modal>
      )}
    </div>
  );
}
