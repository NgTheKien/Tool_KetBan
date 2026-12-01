export function fmtTime(iso: string | null | undefined): string {
  if (!iso) return '—';
  const d = new Date(iso);
  return Number.isNaN(d.getTime()) ? '—' : d.toLocaleString('vi-VN', { dateStyle: 'short', timeStyle: 'short' });
}

export function errText(e: unknown): string {
  return e instanceof Error ? e.message : 'Có lỗi không xác định';
}
