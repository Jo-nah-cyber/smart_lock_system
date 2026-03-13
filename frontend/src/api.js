import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8080",
  headers: {
    "Content-Type": "application/json"
  }
});

api.interceptors.request.use((config) => {
  const token = window.localStorage.getItem("authToken");
  if (token) {
    config.headers["X-Auth-Token"] = token;
  }
  return config;
});

export const AuthApi = {
  login: (phone) => api.post("/api/auth/login", { phone }),
  verifyOtp: (phone, otp) => api.post("/api/auth/verify-otp", { phone, otp })
};

export const CatalogApi = {
  getLocations: () => api.get("/locations"),
  getTerminals: (locationId) => api.get(`/terminals/${locationId}`),
  getLockers: (terminalId) => api.get(`/lockers/${terminalId}`)
};

export const ReservationApi = {
  reserve: (body) => api.post("/reserve", body),
  unlockByQr: (qrCodeData) => api.post("/unlock/qr", { qrCodeData })
};

export const AdminApi = {
  analytics: () => api.get("/admin/analytics")
};

export default api;

