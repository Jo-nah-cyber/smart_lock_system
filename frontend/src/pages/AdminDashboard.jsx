import React, { useEffect, useMemo, useState } from "react";
import { AdminApi } from "../api";
import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
  PieChart,
  Pie,
  Cell
} from "recharts";

const LOCKER_COLORS = {
  AVAILABLE: "#22c55e",
  RESERVED: "#ef4444",
  OCCUPIED: "#facc15",
  EXPIRED: "#64748b"
};

const RESERVATION_COLORS = {
  RESERVED: "#3b82f6",
  UNLOCKED: "#10b981",
  COMPLETED: "#22c55e",
  CANCELLED: "#ef4444",
  EXPIRED: "#64748b"
};

export default function AdminDashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let mounted = true;
    AdminApi.analytics()
      .then((res) => {
        if (mounted) setData(res.data);
      })
      .catch((err) => setError(err.response?.data?.message || "Failed to load analytics"))
      .finally(() => {
        if (mounted) setLoading(false);
      });
    return () => {
      mounted = false;
    };
  }, []);

  const derived = useMemo(() => {
    if (!data) return null;
    const lockerStatusCounts = data.lockerStatusCounts || {};
    const reservationStatusCounts = data.reservationStatusCounts || {};

    const totalLockers = Object.values(lockerStatusCounts).reduce((sum, v) => sum + v, 0);
    const availableLockers = lockerStatusCounts.AVAILABLE || 0;
    const reservedLockers = lockerStatusCounts.RESERVED || 0;
    const occupiedLockers = lockerStatusCounts.OCCUPIED || 0;

    const activeReservations =
      (reservationStatusCounts.RESERVED || 0) + (reservationStatusCounts.UNLOCKED || 0);

    const lockerChartData = Object.entries(lockerStatusCounts).map(([status, value]) => ({
      status,
      count: value
    }));

    const reservationChartData = Object.entries(reservationStatusCounts).map(
      ([status, value]) => ({
        name: status,
        value
      })
    );

    return {
      totalLockers,
      availableLockers,
      reservedLockers,
      occupiedLockers,
      activeReservations,
      lockerChartData,
      reservationChartData
    };
  }, [data]);

  return (
    <div className="space-y-6">
      <h2 className="text-lg font-semibold text-slate-800">Admin Dashboard</h2>
      {loading && <p className="text-sm text-slate-500">Loading analytics...</p>}
      {error && <p className="text-sm text-red-600">{error}</p>}

      {data && derived && (
        <>
          {/* KPI cards */}
          <div className="grid gap-4 md:grid-cols-5">
            <div className="bg-white rounded-xl shadow p-3 space-y-1">
              <div className="text-xs text-slate-500">Total lockers</div>
              <div className="text-2xl font-bold text-slate-800">{derived.totalLockers}</div>
            </div>
            <div className="bg-white rounded-xl shadow p-3 space-y-1">
              <div className="text-xs text-slate-500">Available lockers</div>
              <div className="text-2xl font-bold text-emerald-600">
                {derived.availableLockers}
              </div>
            </div>
            <div className="bg-white rounded-xl shadow p-3 space-y-1">
              <div className="text-xs text-slate-500">Reserved lockers</div>
              <div className="text-2xl font-bold text-red-500">
                {derived.reservedLockers}
              </div>
            </div>
            <div className="bg-white rounded-xl shadow p-3 space-y-1">
              <div className="text-xs text-slate-500">Occupied lockers</div>
              <div className="text-2xl font-bold text-amber-500">
                {derived.occupiedLockers}
              </div>
            </div>
            <div className="bg-white rounded-xl shadow p-3 space-y-1">
              <div className="text-xs text-slate-500">Active reservations</div>
              <div className="text-2xl font-bold text-blue-600">
                {derived.activeReservations}
              </div>
            </div>
          </div>

          {/* Charts */}
          <div className="grid gap-6 md:grid-cols-2">
            <div className="bg-white rounded-xl shadow p-4">
              <div className="flex items-center justify-between mb-3">
                <h3 className="text-sm font-semibold text-slate-700">Locker status</h3>
              </div>
              <div className="h-64">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={derived.lockerChartData}>
                    <CartesianGrid strokeDasharray="3 3" vertical={false} />
                    <XAxis dataKey="status" />
                    <YAxis allowDecimals={false} />
                    <Tooltip />
                    <Legend />
                    <Bar dataKey="count" name="Lockers">
                      {derived.lockerChartData.map((entry, index) => (
                        <Cell
                          key={`cell-${index}`}
                          fill={LOCKER_COLORS[entry.status] || "#64748b"}
                        />
                      ))}
                    </Bar>
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div className="bg-white rounded-xl shadow p-4">
              <div className="flex items-center justify-between mb-3">
                <h3 className="text-sm font-semibold text-slate-700">Reservation status</h3>
                <span className="text-xs text-slate-500">
                  Total: {data.totalReservations} · Last 24h:{" "}
                  <span className="font-semibold text-emerald-600">
                    {data.reservationsLast24h}
                  </span>
                </span>
              </div>
              <div className="h-64 flex items-center justify-center">
                <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                    <Pie
                      data={derived.reservationChartData}
                      dataKey="value"
                      nameKey="name"
                      outerRadius={80}
                      label
                    >
                      {derived.reservationChartData.map((entry, index) => (
                        <Cell
                          key={`cell-res-${index}`}
                          fill={RESERVATION_COLORS[entry.name] || "#94a3b8"}
                        />
                      ))}
                    </Pie>
                    <Tooltip />
                    <Legend />
                  </PieChart>
                </ResponsiveContainer>
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  );
}

