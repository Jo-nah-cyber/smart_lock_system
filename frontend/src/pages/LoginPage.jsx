import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { AuthApi } from "../api";
import { useApp } from "../App";

export default function LoginPage() {
  const [phone, setPhone] = useState("+15550000002");
  const [otp, setOtp] = useState("");
  const [step, setStep] = useState("phone");
  const [serverOtp, setServerOtp] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const { login } = useApp();
  const navigate = useNavigate();

  const sendOtp = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      const res = await AuthApi.login(phone);
      setServerOtp(res.data.otpCode);
      setStep("otp");
    } catch (err) {
      setError(err.response?.data?.message || "Failed to send OTP");
    } finally {
      setLoading(false);
    }
  };

  const verifyOtp = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      const res = await AuthApi.verifyOtp(phone, otp);
      login(phone, res.data.token);
      navigate("/locations");
    } catch (err) {
      setError(err.response?.data?.message || "Failed to verify OTP");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page-shell">
      <div className="card space-y-4">
        <h2 className="text-lg font-semibold text-slate-800">Login</h2>
        {step === "phone" && (
          <form onSubmit={sendOtp} className="space-y-3">
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Phone number</label>
              <input
                type="tel"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                required
              />
            </div>
            {error && <p className="text-sm text-red-600">{error}</p>}
            <button type="submit" className="primary-btn w-full" disabled={loading}>
              {loading ? "Sending..." : "Send OTP"}
            </button>
          </form>
        )}

        {step === "otp" && (
          <form onSubmit={verifyOtp} className="space-y-3">
            <p className="text-sm text-slate-600">
              Enter the OTP sent to <span className="font-medium">{phone}</span>.
            </p>
            {serverOtp && (
              <p className="text-xs text-slate-400">
                Dev mode: server OTP is <span className="font-mono">{serverOtp}</span>
              </p>
            )}
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">OTP</label>
              <input
                type="text"
                value={otp}
                onChange={(e) => setOtp(e.target.value)}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                required
              />
            </div>
            {error && <p className="text-sm text-red-600">{error}</p>}
            <button type="submit" className="primary-btn w-full" disabled={loading}>
              {loading ? "Verifying..." : "Verify & Continue"}
            </button>
          </form>
        )}
      </div>
    </div>
  );
}

