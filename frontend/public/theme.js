// Áp chế độ sáng/tối trước khi vẽ để không bị nháy (tệp riêng vì CSP không cho script nội tuyến)
try { if ((localStorage.getItem('cc-theme') || 'light') === 'dark') document.documentElement.classList.add('dark'); } catch (_) {}
