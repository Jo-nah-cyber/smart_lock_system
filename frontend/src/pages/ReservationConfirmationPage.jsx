import React from "react";
import { useNavigate } from "react-router-dom";
import { useApp } from "../App";

export default function ReservationConfirmationPage() {
  const { flow } = useApp();
  const navigate = useNavigate();

  if (!flow.reservation) {
    navigate("/locations");
    return null;
  }

  const { reservation } = flow;

  return (
    <div className="page-shell">
      <div className="card space-y-4">
        <h2 className="text-lg font-semibold text-slate-800">Reservation confirmed</h2>
        <div className="space-y-2 text-sm text-slate-700">
          <p>
            <span className="font-medium">Reservation ID:</span> {reservation.reservationId}
          </p>
          <p>
            <span className="font-medium">Locker:</span> #{reservation.lockerNumber}
          </p>
          <p>
            <span className="font-medium">Start:</span> {reservation.reservationStart}
          </p>
          <p>
            <span className="font-medium">End:</span> {reservation.reservationEnd}
          </p>
          <p className="text-xs text-slate-500">
            Your QR code will be used to unlock the locker at the terminal.
          </p>
        </div>
        <button
          className="primary-btn w-full"
          onClick={() => {
            navigate("/qr");
          }}
        >
          View QR Code
        </button>
      </div>
    </div>
  );
}

