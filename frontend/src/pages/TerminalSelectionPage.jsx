import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { CatalogApi } from "../api";
import { useApp } from "../App";

export default function TerminalSelectionPage() {
  const { flow, setFlow } = useApp();
  const [terminals, setTerminals] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const navigate = useNavigate();

  useEffect(() => {
    if (!flow.selectedLocation) {
      navigate("/locations");
      return;
    }
    let mounted = true;
    CatalogApi.getTerminals(flow.selectedLocation.id)
      .then((res) => {
        if (mounted) setTerminals(res.data);
      })
      .catch((err) => setError(err.response?.data?.message || "Failed to load terminals"))
      .finally(() => {
        if (mounted) setLoading(false);
      });
    return () => {
      mounted = false;
    };
  }, [flow.selectedLocation, navigate]);

  const selectTerminal = (terminal) => {
    setFlow({ ...flow, selectedTerminal: terminal });
    navigate("/item-type");
  };

  if (!flow.selectedLocation) {
    return null;
  }

  return (
    <div className="space-y-4">
      <h2 className="text-lg font-semibold text-slate-800">
        Choose a terminal at <span className="text-blue-600">{flow.selectedLocation.name}</span>
      </h2>
      {loading && <p className="text-sm text-slate-500">Loading terminals...</p>}
      {error && <p className="text-sm text-red-600">{error}</p>}
      <div className="grid gap-3 md:grid-cols-2">
        {terminals.map((t) => (
          <button
            key={t.id}
            onClick={() => selectTerminal(t)}
            className="bg-white rounded-xl border border-slate-200 px-4 py-3 text-left shadow-sm hover:border-blue-500 hover:shadow-md"
          >
            <div className="font-medium text-slate-800">{t.displayName || t.terminalCode}</div>
            <div className="text-xs text-slate-500 mt-1">{t.terminalCode}</div>
          </button>
        ))}
      </div>
    </div>
  );
}

