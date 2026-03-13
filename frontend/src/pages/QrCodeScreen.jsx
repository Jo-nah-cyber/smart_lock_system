import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import QRCode from "qrcode.react";
import { useApp } from "../App";
import { ReservationApi } from "../api";

export default function QrCodeScreen() {
  const { flow } = useApp();
  const [unlockMessage, setUnlockMessage] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  if (!flow.reservation) {
    navigate("/locations");
    return null;
  }

  const qrData = flow.reservation.qrCodeData;

  const handleUnlock = async () => {
    setLoading(true);
    setError("");
    setUnlockMessage("");
    try {
      const res = await ReservationApi.unlockByQr(qrData);
      setUnlockMessage(`Locker unlocked! Status: ${res.data.status}`);
    } catch (err) {
      setError(err.response?.data?.message || "Failed to unlock locker");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page-shell">
      <div className="card space-y-4 items-center text-center">
        <h2 className="text-lg font-semibold text-slate-800">Your QR Code</h2>
        <p className="text-sm text-slate-600">
          Scan this code at the locker terminal to unlock your reserved locker.
        </p>
        <div className="flex justify-center">
          <QRCode value={qrData} size={180} />
        </div>
        <p className="text-xs text-slate-400 break-all">{qrData}</p>

        <button className="primary-btn w-full" onClick={handleUnlock} disabled={loading}>
          {loading ? "Unlocking..." : "Simulate Unlock (API)"}
        </button>
        {unlockMessage && <p className="text-sm text-emerald-600">{unlockMessage}</p>}
        {error && <p className="text-sm text-red-600">{error}</p>}
      </div>
    </div>
  );
}

