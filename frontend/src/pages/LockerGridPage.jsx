import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { CatalogApi, ReservationApi } from "../api";
import { useApp } from "../App";
import LockerGrid from "../components/LockerGrid";

export default function LockerGridPage() {
  const { flow, setFlow } = useApp();
  const [lockers, setLockers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [selected, setSelected] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    if (!flow.selectedTerminal) {
      navigate("/terminals");
      return;
    }
    let mounted = true;
    CatalogApi.getLockers(flow.selectedTerminal.id)
      .then((res) => {
        if (mounted) setLockers(res.data);
      })
      .catch((err) => setError(err.response?.data?.message || "Failed to load lockers"))
      .finally(() => {
        if (mounted) setLoading(false);
      });
    return () => {
      mounted = false;
    };
  }, [flow.selectedTerminal, navigate]);

  const handleReserve = async () => {
    if (!selected) return;
    setSubmitting(true);
    setError("");
    try {
      const now = new Date();
      const start = now.toISOString().slice(0, 19);
      const end = new Date(now.getTime() + 60 * 60 * 1000).toISOString().slice(0, 19);
      const res = await ReservationApi.reserve({
        terminalId: flow.selectedTerminal.id,
        size: selected.size,
        lockerId: selected.id,
        reservationStart: start,
        reservationEnd: end
      });
      setFlow({ ...flow, reservation: res.data });
      navigate("/confirm");
    } catch (err) {
      setError(err.response?.data?.message || "Failed to create reservation");
    } finally {
      setSubmitting(false);
    }
  };

  if (!flow.selectedTerminal) {
    return null;
  }

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-semibold text-slate-800">Select a locker</h2>
          <p className="text-xs text-slate-500 mt-1">
            Terminal:{" "}
            <span className="font-medium text-blue-600">
              {flow.selectedTerminal.displayName || flow.selectedTerminal.terminalCode}
            </span>{" "}
            · Recommended size:{" "}
            <span className="font-semibold text-emerald-600">
              {flow.recommendedSize || "ANY"}
            </span>
          </p>
        </div>
      </div>

      {loading && <p className="text-sm text-slate-500">Loading lockers...</p>}
      {error && <p className="text-sm text-red-600">{error}</p>}

      <LockerGrid
        lockers={lockers}
        selectedLockerId={selected?.id}
        onSelect={(locker) => setSelected(locker)}
      />

      <div className="flex items-center justify-between pt-4">
        <div className="text-[11px] text-slate-500 space-y-1">
          <p>
            <span className="inline-block w-3 h-3 rounded bg-green-500 mr-1" />
            Available
          </p>
          <p>
            <span className="inline-block w-3 h-3 rounded bg-red-500 mr-1" />
            Reserved
          </p>
          <p>
            <span className="inline-block w-3 h-3 rounded bg-yellow-400 mr-1" />
            Occupied
          </p>
          <p>
            <span className="inline-block w-3 h-3 rounded bg-blue-500 mr-1" />
            Selected
          </p>
        </div>
        <button
          className="primary-btn"
          disabled={!selected || submitting}
          onClick={handleReserve}
        >
          {submitting ? "Reserving..." : "Reserve Locker"}
        </button>
      </div>
    </div>
  );
}

