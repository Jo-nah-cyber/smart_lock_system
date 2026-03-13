import React from "react";
import { useNavigate } from "react-router-dom";
import { useApp } from "../App";

const ITEM_TYPES = [
  { id: "phone", label: "Phone / Wallet", value: "Phone / Wallet", recommendedSize: "SMALL" },
  { id: "laptop", label: "Laptop Bag", value: "Laptop Bag", recommendedSize: "MEDIUM" },
  { id: "backpack", label: "Backpack", value: "Backpack", recommendedSize: "MEDIUM" },
  { id: "suitcase", label: "Suitcase", value: "Suitcase", recommendedSize: "LARGE" }
];

export default function ItemTypeSelectionPage() {
  const { flow, setFlow } = useApp();
  const navigate = useNavigate();

  if (!flow.selectedTerminal) {
    navigate("/terminals");
    return null;
  }

  const selectItemType = (item) => {
    setFlow({
      ...flow,
      itemType: item.value,
      recommendedSize: item.recommendedSize
    });
    navigate("/lockers");
  };

  return (
    <div className="space-y-4">
      <h2 className="text-lg font-semibold text-slate-800">What are you storing?</h2>
      <p className="text-sm text-slate-600">
        We&apos;ll recommend a locker size based on your item type.
      </p>
      <div className="grid gap-3 md:grid-cols-2">
        {ITEM_TYPES.map((item) => (
          <button
            key={item.id}
            onClick={() => selectItemType(item)}
            className="bg-white rounded-xl border border-slate-200 px-4 py-3 text-left shadow-sm hover:border-blue-500 hover:shadow-md"
          >
            <div className="font-medium text-slate-800">{item.label}</div>
            <div className="mt-1 text-xs text-slate-500">
              Recommended size:{" "}
              <span className="font-semibold text-blue-600">{item.recommendedSize}</span>
            </div>
          </button>
        ))}
      </div>
    </div>
  );
}

