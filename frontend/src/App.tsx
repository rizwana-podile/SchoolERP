import React from "react";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext";
import { LandingPage } from "./pages/LandingPage";
import { LoginPage, RecoveryPage, RegisterPage } from "./features/auth/AuthPages";
import { PortalPage } from "./pages/PortalPage";

export function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<LandingPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/forgot-password" element={<RecoveryPage mode="forgot" />} />
          <Route path="/reset-password" element={<RecoveryPage mode="reset" />} />
          <Route path="/:roleSlug/:module" element={<PortalPage />} />
          <Route path="/:roleSlug" element={<PortalPage />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
