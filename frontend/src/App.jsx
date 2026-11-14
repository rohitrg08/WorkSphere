import { Routes, Route, Navigate } from 'react-router-dom';

// ============================================================
// WorkSphere — Root Application Component
// ============================================================
// This file will be expanded in Phase 7 with:
//   - AuthContext and NotificationContext providers
//   - ProtectedRoute component for role-based access
//   - Lazy-loaded page components
//   - Layout components (Sidebar + Navbar wrapper)

function App() {
  return (
    <div className="min-h-screen bg-slate-100">
      <Routes>
        {/* Public Routes */}
        <Route path="/login" element={<PlaceholderPage title="Login" />} />
        <Route path="/register" element={<PlaceholderPage title="Register" />} />

        {/* Dashboard Routes (will be protected) */}
        <Route path="/dashboard" element={<PlaceholderPage title="Dashboard" />} />

        {/* Default redirect */}
        <Route path="/" element={<Navigate to="/login" replace />} />

        {/* 404 */}
        <Route path="*" element={<PlaceholderPage title="404 — Page Not Found" />} />
      </Routes>
    </div>
  );
}

// Temporary placeholder — replaced with real pages in Phase 7
function PlaceholderPage({ title }) {
  return (
    <div className="flex items-center justify-center min-h-screen">
      <div className="text-center">
        <h1 className="text-3xl font-bold text-slate-800 mb-2">WorkSphere</h1>
        <p className="text-lg text-slate-500">{title}</p>
        <p className="text-sm text-slate-400 mt-4">
          This page will be built in Phase 7 — Frontend Development
        </p>
      </div>
    </div>
  );
}

export default App;
