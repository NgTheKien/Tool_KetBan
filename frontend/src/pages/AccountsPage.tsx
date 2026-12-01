import { useCallback, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api, qs, type Page } from '../api/client';
import {
  CONNECTION_VI, PLATFORM_VI, SESSION_VI,
  type Account, type ConnectionStatus, type Platform,
} from '../api/types';
import { useAuth } from '../auth/AuthContext';
import { Badge } from '../components/Badge';
import { Modal } from '../components/Modal';
import { Pagination } from '../components/Pagination';
import { useToast } from '../components/Toast';
import { errText, fmtTime } from '../components/format';

type Form = { id?: number; version?: number; displayName: string; platform: Platform; browserProfile: string; note: string; connectionStatus?: ConnectionStatus };
type SessionRow = { id: number; startedAt: string; endedAt: string | null; endReason: string | null };
const EMPTY: Form = { displayName: '', platform: 'FACEBOOK', browserProfile: '', note: '' };
const SORTS: [string, string][] = [['displayName', 'Tên'], ['connectionStatus', 'Kết nối'], ['sessionStatus', 'Phiên'], ['lastActiveAt', 'Hoạt động gần nhất']];

function connTone(s: ConnectionStatus) { return s === 'CONNECTED' ? 'green' : s === 'UNKNOWN' ? 'gray' : 'red'; }

export function AccountsPage() {
  const { user } = useAuth();
  const toast = useToast();
  const [params] = useSearchParams();
  const [q, setQ] = useState('');
  const [platform, setPlatform] = useState('');
  const [session, setSession] = useState(params.get('session') || '');
  const [connection, setConnection] = useState(params.get('connection') || '');
  const [sort, setSort] = useState('createdAt,desc');
  const [page, setPage] = useState(0);
  const [data, setData] = useState<Page<Account> | null>(null);
  const [selected, setSelected] = useState<Set<number>>(new Set());
  const [form, setForm] = useState<Form | null>(null);
  const [formErr, setFormErr] = useState<Record<string, string>>({});
  const [history, setHistory] = useState<{ name: string; rows: SessionRow[] } | null>(null);
  const [confirmDelete, setConfirmDelete] = useState<Account | null>(null);
  const [busy, setBusy] = useState(false);

  const load = useCallback(() => {
    api<Page<Account>>('/api/accounts' + qs({ q, platform, session, connection, sort, page, size: 20 }))
      .then((d) => { setData(d); setSelected(new Set()); })
      .catch((e) => toast('error', errText(e)));
  }, [q, platform, session, connection, sort, page, toast]);

  // Gõ tìm kiếm: chờ 300 ms rồi mới gọi máy chủ
  useEffect(() => { const t = window.setTimeout(load, 300); return () => window.clearTimeout(t); }, [load]);

  async function act(a: Account, action: 'open' | 'close' | 'pause' | 'resume' | 'check') {
    setBusy(true);
    try {
      if (action === 'check') {
        const r = await api<{ result: string; message: string }>(`/api/accounts/${a.id}/check`, { method: 'POST' });
        toast(r.result === 'NOT_INTEGRATED' ? 'info' : 'ok', r.message);
      } else {
        await api(`/api/accounts/${a.id}/session/${action}`, { method: 'POST' });
        toast('ok', { open: 'Đã mở phiên', close: 'Đã đóng phiên', pause: 'Đã tạm dừng phiên', resume: 'Đã tiếp tục phiên' }[action]);
      }
    } catch (e) { toast('error', errText(e)); }
    setBusy(false);
    load();
  }

  async function bulk(action: 'close' | 'pause') {
    const rows = (data?.items || []).filter((a) => selected.has(a.id) && (action === 'close' ? a.sessionStatus !== 'CLOSED' : a.sessionStatus === 'OPEN'));
    if (!rows.length) { toast('info', 'Không có tài khoản phù hợp trong các mục đã chọn.'); return; }
    setBusy(true);
    let ok = 0;
    for (const a of rows) {
      try { await api(`/api/accounts/${a.id}/session/${action}`, { method: 'POST' }); ok++; } catch (e) { toast('error', `${a.displayName}: ${errText(e)}`); }
    }
    setBusy(false);
    toast('ok', `Đã ${action === 'close' ? 'đóng' : 'tạm dừng'} ${ok}/${rows.length} phiên`);
    load();
  }

  async function save() {
    if (!form) return;
    setBusy(true);
    setFormErr({});
    try {
      const body = { displayName: form.displayName, platform: form.platform, browserProfile: form.browserProfile, note: form.note };
      if (form.id) await api(`/api/accounts/${form.id}`, { method: 'PATCH', json: { ...body, connectionStatus: form.connectionStatus, version: form.version } });
      else await api('/api/accounts', { method: 'POST', json: body });
      toast('ok', form.id ? 'Đã lưu tài khoản' : 'Đã thêm tài khoản');
      setForm(null);
      load();
    } catch (e) {
      const fields = (e as { fields?: Record<string, string> }).fields;
      if (fields && Object.keys(fields).length) setFormErr(fields);
      toast('error', errText(e));
    }
    setBusy(false);
  }

  async function doDelete() {
    if (!confirmDelete) return;
    try { await api(`/api/accounts/${confirmDelete.id}`, { method: 'DELETE' }); toast('ok', 'Đã xoá khỏi hệ thống'); }
    catch (e) { toast('error', errText(e)); }
    setConfirmDelete(null);
    load();
  }

  async function showHistory(a: Account) {
    try { setHistory({ name: a.displayName, rows: await api<SessionRow[]>(`/api/accounts/${a.id}/sessions`) }); }
    catch (e) { toast('error', errText(e)); }
  }

  function toggleSort(field: string) {
    setSort((s) => (s.startsWith(field + ',') ? `${field},${s.endsWith('asc') ? 'desc' : 'asc'}` : `${field},asc`));
    setPage(0);
  }
  const sortMark = (f: string) => (sort.startsWith(f + ',') ? (sort.endsWith('asc') ? ' ↑' : ' ↓') : '');
  const items = data?.items || [];
  const allChecked = items.length > 0 && items.every((a) => selected.has(a.id));

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h1 className="text-xl font-semibold">Tài khoản</h1>
        <button className="btn btn-primary" onClick={() => { setFormErr({}); setForm({ ...EMPTY }); }}>+ Thêm tài khoản</button>
      </div>
      <p className="text-sm text-slate-500">
        Mỗi tài khoản nên dùng một <b>hồ sơ Chrome riêng</b>. Các tab trong cùng một hồ sơ dùng chung phiên đăng nhập.
        Ứng dụng không lưu mật khẩu và không tự đăng nhập: bạn tự đăng nhập trong hồ sơ đó rồi cập nhật trạng thái tại đây.
      </p>

      <div className="card flex flex-wrap items-end gap-3">
        <div className="min-w-48 flex-1"><label className="label">Tìm kiếm</label>
          <input className="input" placeholder="Tên hoặc ghi chú" value={q} onChange={(e) => { setQ(e.target.value); setPage(0); }} /></div>
        <div><label className="label">Nền tảng</label>
          <select className="input" value={platform} onChange={(e) => { setPlatform(e.target.value); setPage(0); }}>
            <option value="">Tất cả</option>{Object.entries(PLATFORM_VI).map(([k, v]) => <option key={k} value={k}>{v}</option>)}</select></div>
        <div><label className="label">Phiên</label>
          <select className="input" value={session} onChange={(e) => { setSession(e.target.value); setPage(0); }}>
            <option value="">Tất cả</option>{Object.entries(SESSION_VI).map(([k, v]) => <option key={k} value={k}>{v}</option>)}</select></div>
        <div><label className="label">Kết nối</label>
          <select className="input" value={connection} onChange={(e) => { setConnection(e.target.value); setPage(0); }}>
            <option value="">Tất cả</option>{Object.entries(CONNECTION_VI).map(([k, v]) => <option key={k} value={k}>{v}</option>)}</select></div>
      </div>

      {selected.size > 0 && (
        <div className="flex items-center gap-2 text-sm">
          <span>Đã chọn {selected.size}</span>
          <button className="btn" disabled={busy} onClick={() => bulk('pause')}>Tạm dừng phiên</button>
          <button className="btn" disabled={busy} onClick={() => bulk('close')}>Đóng phiên</button>
        </div>
      )}

      <div className="card overflow-x-auto p-0">
        <table className="w-full">
          <thead><tr>
            <th className="th w-8"><input type="checkbox" aria-label="Chọn tất cả" checked={allChecked}
              onChange={() => setSelected(allChecked ? new Set() : new Set(items.map((a) => a.id)))} /></th>
            {SORTS.map(([f, l]) => <th key={f} className="th cursor-pointer select-none" onClick={() => toggleSort(f)}>{l}{sortMark(f)}</th>)}
            <th className="th">Ghi chú</th><th className="th text-right">Thao tác</th>
          </tr></thead>
          <tbody>
            {items.map((a) => (
              <tr key={a.id}>
                <td className="td"><input type="checkbox" aria-label={`Chọn ${a.displayName}`} checked={selected.has(a.id)}
                  onChange={() => setSelected((s) => { const n = new Set(s); if (n.has(a.id)) n.delete(a.id); else n.add(a.id); return n; })} /></td>
                <td className="td"><div className="font-medium">{a.displayName}</div>
                  <div className="text-xs text-slate-500">{PLATFORM_VI[a.platform]}{a.browserProfile ? ` · hồ sơ: ${a.browserProfile}` : ''}</div></td>
                <td className="td"><Badge tone={connTone(a.connectionStatus)}>{CONNECTION_VI[a.connectionStatus]}</Badge></td>
                <td className="td">
                  <Badge tone={a.sessionStatus === 'OPEN' ? (a.sessionExpired ? 'amber' : 'green') : a.sessionStatus === 'PAUSED' ? 'amber' : 'gray'}>
                    {a.sessionExpired ? 'Hết hạn' : SESSION_VI[a.sessionStatus]}</Badge>
                  {a.sessionStartedAt && <div className="text-xs text-slate-400">từ {fmtTime(a.sessionStartedAt)}</div>}
                </td>
                <td className="td text-xs">{fmtTime(a.lastActiveAt)}</td>
                <td className="td max-w-48 truncate text-xs text-slate-500" title={a.note || ''}>{a.note || '—'}</td>
                <td className="td whitespace-nowrap text-right">
                  <div className="inline-flex flex-wrap justify-end gap-1">
                    {(a.sessionStatus === 'CLOSED' || a.sessionExpired) && <button className="btn" disabled={busy} onClick={() => act(a, 'open')}>Mở phiên</button>}
                    {a.sessionStatus === 'OPEN' && !a.sessionExpired && <button className="btn" disabled={busy} onClick={() => act(a, 'pause')}>Tạm dừng</button>}
                    {a.sessionStatus === 'PAUSED' && <button className="btn" disabled={busy} onClick={() => act(a, 'resume')}>Tiếp tục</button>}
                    {a.sessionStatus !== 'CLOSED' && <button className="btn" disabled={busy} onClick={() => act(a, 'close')}>Đóng</button>}
                    <button className="btn" disabled={busy} onClick={() => act(a, 'check')}>Kiểm tra</button>
                    <button className="btn" onClick={() => showHistory(a)}>Lịch sử</button>
                    <button className="btn" onClick={() => { setFormErr({}); setForm({ id: a.id, version: a.version, displayName: a.displayName, platform: a.platform, browserProfile: a.browserProfile || '', note: a.note || '', connectionStatus: a.connectionStatus }); }}>Sửa</button>
                    {user?.role === 'ADMIN' && <button className="btn" onClick={() => setConfirmDelete(a)}>Xoá</button>}
                  </div>
                </td>
              </tr>
            ))}
            {data && items.length === 0 && <tr><td className="td py-8 text-center text-slate-500" colSpan={7}>Chưa có tài khoản nào khớp bộ lọc.</td></tr>}
          </tbody>
        </table>
        {data && <Pagination page={data.page} totalPages={data.totalPages} total={data.total} onPage={setPage} />}
      </div>

      {form && (
        <Modal title={form.id ? 'Sửa tài khoản' : 'Thêm tài khoản'} onClose={() => setForm(null)}
          footer={<><button className="btn" onClick={() => setForm(null)}>Huỷ</button><button className="btn btn-primary" disabled={busy || !form.displayName.trim()} onClick={save}>Lưu</button></>}>
          <div className="space-y-3">
            <div><label className="label">Tên hiển thị *</label><input className="input" maxLength={100} value={form.displayName} onChange={(e) => setForm({ ...form, displayName: e.target.value })} />
              {formErr.displayName && <p className="text-xs text-rose-600">{formErr.displayName}</p>}</div>
            <div><label className="label">Nền tảng</label><select className="input" value={form.platform} onChange={(e) => setForm({ ...form, platform: e.target.value as Platform })}>
              {Object.entries(PLATFORM_VI).map(([k, v]) => <option key={k} value={k}>{v}</option>)}</select></div>
            <div><label className="label">Hồ sơ Chrome dùng cho tài khoản này</label><input className="input" maxLength={100} placeholder="Ví dụ: Profile 2 – Trang Sale" value={form.browserProfile} onChange={(e) => setForm({ ...form, browserProfile: e.target.value })} /></div>
            {form.id && <div><label className="label">Trạng thái kết nối (bạn tự kiểm tra rồi chọn)</label>
              <select className="input" value={form.connectionStatus} onChange={(e) => setForm({ ...form, connectionStatus: e.target.value as ConnectionStatus })}>
                {Object.entries(CONNECTION_VI).map(([k, v]) => <option key={k} value={k}>{v}</option>)}</select></div>}
            <div><label className="label">Ghi chú</label><textarea className="input" rows={3} maxLength={1000} value={form.note} onChange={(e) => setForm({ ...form, note: e.target.value })} /></div>
            <p className="text-xs text-slate-500">Không nhập mật khẩu hay mã đăng nhập vào đây.</p>
          </div>
        </Modal>
      )}

      {confirmDelete && (
        <Modal title="Xoá tài khoản khỏi hệ thống?" onClose={() => setConfirmDelete(null)}
          footer={<><button className="btn" onClick={() => setConfirmDelete(null)}>Huỷ</button><button className="btn btn-danger" onClick={doDelete}>Xoá</button></>}>
          <p className="text-sm">Xoá <b>{confirmDelete.displayName}</b> và lịch sử phiên khỏi China Connect. Tài khoản thật trên {PLATFORM_VI[confirmDelete.platform]} không bị ảnh hưởng.</p>
        </Modal>
      )}

      {history && (
        <Modal title={`Lịch sử phiên — ${history.name}`} onClose={() => setHistory(null)}>
          {history.rows.length === 0 ? <p className="text-sm text-slate-500">Chưa có phiên nào.</p> : (
            <table className="w-full"><thead><tr><th className="th">Bắt đầu</th><th className="th">Kết thúc</th><th className="th">Lý do</th></tr></thead>
              <tbody>{history.rows.map((r) => <tr key={r.id}><td className="td">{fmtTime(r.startedAt)}</td><td className="td">{fmtTime(r.endedAt)}</td><td className="td">{r.endReason || (r.endedAt ? '—' : 'Đang mở')}</td></tr>)}</tbody></table>
          )}
          <p className="mt-2 text-xs text-slate-400">Hiện 20 phiên gần nhất.</p>
        </Modal>
      )}
    </div>
  );
}
