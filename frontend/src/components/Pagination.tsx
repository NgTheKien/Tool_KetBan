export function Pagination({ page, totalPages, total, onPage }: { page: number; totalPages: number; total: number; onPage: (p: number) => void }) {
  return (
    <div className="flex items-center justify-between px-3 py-2 text-sm text-slate-500">
      <span>{total} kết quả</span>
      <div className="flex items-center gap-2">
        <button className="btn" disabled={page <= 0} onClick={() => onPage(page - 1)}>‹ Trước</button>
        <span>Trang {totalPages === 0 ? 0 : page + 1}/{totalPages}</span>
        <button className="btn" disabled={page + 1 >= totalPages} onClick={() => onPage(page + 1)}>Sau ›</button>
      </div>
    </div>
  );
}
