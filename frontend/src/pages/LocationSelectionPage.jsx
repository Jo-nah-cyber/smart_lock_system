import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { CatalogApi } from "../api";
import { useApp } from "../App";

export default function LocationSelectionPage() {
  const [locations, setLocations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const { flow, setFlow } = useApp();
  const navigate = useNavigate();

  useEffect(() => {
    let mounted = true;
    CatalogApi.getLocations()
      .then((res) => {
        if (mounted) setLocations(res.data);
      })
      .catch((err) => setError(err.response?.data?.message || "Failed to load locations"))
      .finally(() => {
        if (mounted) setLoading(false);
      });
    return () => {
      mounted = false;
    };
  }, []);

  const selectLocation = (loc) => {
    setFlow({ ...flow, selectedLocation: loc, selectedTerminal: null });
    navigate("/terminals");
  };

  return (
    <div className="space-y-4">
      <h2 className="text-lg font-semibold text-slate-800">Choose a location</h2>
      {loading && <p className="text-sm text-slate-500">Loading locations...</p>}
      {error && <p className="text-sm text-red-600">{error}</p>}
      <div className="grid gap-3 md:grid-cols-2">
        {locations.map((loc) => (
          <button
            key={loc.id}
            onClick={() => selectLocation(loc)}
            className="bg-white rounded-xl border border-slate-200 px-4 py-3 text-left shadow-sm hover:border-blue-500 hover:shadow-md"
          >
            <div className="font-medium text-slate-800">{loc.name}</div>
            {loc.address && <div className="text-xs text-slate-500 mt-1">{loc.address}</div>}
          </button>
        ))}
      </div>
    </div>
  );
}

