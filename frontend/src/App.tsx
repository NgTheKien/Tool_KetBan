import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './auth/AuthContext';
import { Layout } from './components/Layout';
import { ToastProvider } from './components/Toast';
import { AccountsPage } from './pages/AccountsPage';
import { DashboardPage } from './pages/DashboardPage';
import { LoginPage } from './pages/LoginPage';
import { NotBuiltPage } from './pages/NotBuiltPage';
import { SettingsPage } from './pages/SettingsPage';

function Routed() {
  const { user, loading } = useAuth();
  if (loading) return <div className="p-6 text-sm text-slate-500">Đang tải…</div>;
  if (!user) return <LoginPage />;
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<DashboardPage />} />
        <Route path="accounts" element={<AccountsPage />} />
        <Route path="discovery" element={<NotBuiltPage title="Tìm kiếm nhóm" phase={2} note="Mở trang tìm kiếm Facebook theo bộ từ khoá; bạn vào nhóm và bấm Lưu nhóm này qua tiện ích Chrome. Facebook đã gỡ Groups API nên không có tìm kiếm tự động." />} />
        <Route path="communities" element={<NotBuiltPage title="Cộng đồng" phase={3} note="Theo dõi nhóm đã lưu: kiểm tra địa chỉ còn truy cập được, lịch kiểm tra có giới hạn tần suất, thông báo." />} />
        <Route path="leads" element={<NotBuiltPage title="Người quan tâm" phase={4} note="Biểu mẫu đăng ký tự nguyện, ghi nhận đồng ý, phân loại, điểm ưu tiên, phân công tư vấn." />} />
        <Route path="campaigns" element={<NotBuiltPage title="Chiến dịch" phase={4} note="Lập kế hoạch và công việc. Không tự đăng bài, nhắn tin hay gửi lời mời." />} />
        <Route path="analytics" element={<NotBuiltPage title="Phân tích" phase={5} note="Báo cáo theo ngày/tuần/tháng từ dữ liệu thật, xuất CSV." />} />
        <Route path="settings" element={<SettingsPage />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  );
}

export function App() {
  return (
    <BrowserRouter>
      <ToastProvider>
        <AuthProvider>
          <Routed />
        </AuthProvider>
      </ToastProvider>
    </BrowserRouter>
  );
}
