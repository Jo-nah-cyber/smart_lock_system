import React, { createContext, useContext, useState } from "react";
import { Routes, Route, Navigate, useNavigate } from "react-router-dom";
import LoginPage from "./pages/LoginPage";
import LocationSelectionPage from "./pages/LocationSelectionPage";
import TerminalSelectionPage from "./pages/TerminalSelectionPage";
import ItemTypeSelectionPage from "./pages/ItemTypeSelectionPage";
import LockerGridPage from "./pages/LockerGridPage";
import ReservationConfirmationPage from "./pages/ReservationConfirmationPage";
import QrCodeScreen from "./pages/QrCodeScreen";
import AdminDashboard from "./pages/AdminDashboard";

const AppContext = createContext(null);
export const useApp = () => useContext(AppContext);

function AppProvider({ children }) {
  const [auth, setAuth] = useState(() => {
    const token = window.localStorage.getItem("authToken");
    const phone = window.localStorage.getItem("authPhone");
    return token ? { token, phone } : { token: null, phone: null };
  });

  const [flow, setFlow] = useState({
    selectedLocation: null,
    selectedTerminal: null,
    itemType: null,
    recommendedSize: null,
    reservation: null
  });

  const login = (phone, token) => {
    window.localStorage.setItem("authToken", token);
    window.localStorage.setItem("authPhone", phone);
    setAuth({ token, phone });
  };

  const logout = () => {
    window.localStorage.removeItem("authToken");
    window.localStorage.removeItem("authPhone");
    setAuth({ token: null, phone: null });
    setFlow({
      selectedLocation: null,
      selectedTerminal: null,
      itemType: null,
      recommendedSize: null,
      reservation: null
    });
  };

  return (
    <AppContext.Provider value={{ auth, flow, setFlow, login, logout }}>{children}</AppContext.Provider>
  );
}

function ProtectedRoute({ children }) {
  const { auth } = useApp();
  if (!auth.token) {
    return <Navigate to="/login" replace />;
  }
  return children;
}

function AppShell({ children, showBack = false }) {
  const navigate = useNavigate();
  const { auth, logout } = useApp();
  return (
    <div className="min-h-screen bg-slate-100">
      <header className="flex items-center justify-between px-4 py-3 shadow bg-white">
        <div className="flex items-center gap-2">
          {showBack && (
            <button
              onClick={() => navigate(-1)}
              className="rounded-full border border-slate-300 px-3 py-1 text-sm hover:bg-slate-50"
            >
              Back
            </button>
          )}
          <h1 className="font-semibold text-slate-800">Smart Locker</h1>
        </div>
        <div className="flex items-center gap-2 text-sm">
          {auth.phone && <span className="text-slate-500">{auth.phone}</span>}
          {auth.token && (
            <button onClick={logout} className="secondary-btn">
              Logout
            </button>
          )}
        </div>
      </header>
      <main className="px-4 py-6 max-w-4xl mx-auto">{children}</main>
    </div>
  );
}

export default function App() {
  return (
    <AppProvider>
      <Routes>
        <Route
          path="/login"
          element={
            <AppShell>
              <LoginPage />
            </AppShell>
          }
        />
        <Route
          path="/locations"
          element={
            <ProtectedRoute>
              <AppShell showBack>
                <LocationSelectionPage />
              </AppShell>
            </ProtectedRoute>
          }
        />
        <Route
          path="/terminals"
          element={
            <ProtectedRoute>
              <AppShell showBack>
                <TerminalSelectionPage />
              </AppShell>
            </ProtectedRoute>
          }
        />
        <Route
          path="/item-type"
          element={
            <ProtectedRoute>
              <AppShell showBack>
                <ItemTypeSelectionPage />
              </AppShell>
            </ProtectedRoute>
          }
        />
        <Route
          path="/lockers"
          element={
            <ProtectedRoute>
              <AppShell showBack>
                <LockerGridPage />
              </AppShell>
            </ProtectedRoute>
          }
        />
        <Route
          path="/confirm"
          element={
            <ProtectedRoute>
              <AppShell showBack>
                <ReservationConfirmationPage />
              </AppShell>
            </ProtectedRoute>
          }
        />
        <Route
          path="/qr"
          element={
            <ProtectedRoute>
              <AppShell showBack>
                <QrCodeScreen />
              </AppShell>
            </ProtectedRoute>
          }
        />
        <Route
          path="/admin"
          element={
            <ProtectedRoute>
              <AppShell showBack>
                <AdminDashboard />
              </AppShell>
            </ProtectedRoute>
          }
        />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </AppProvider>
  );
}

