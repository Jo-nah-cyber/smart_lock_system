import React from "react";

const statusToColorClass = (status, isSelected) => {
  if (isSelected) return "bg-blue-500 text-white";
  switch (status) {
    case "AVAILABLE":
      return "bg-green-500 text-white";
    case "RESERVED":
      return "bg-red-500 text-white";
    case "OCCUPIED":
      return "bg-yellow-400 text-slate-900";
    default:
      return "bg-slate-300 text-slate-900";
  }
};

export default function LockerGrid({ lockers, selectedLockerId, onSelect }) {
  // Simple 3-column grid; labels like A1, A2... are visual only
  return (
    <div className="grid grid-cols-3 gap-3">
      {lockers.map((locker, index) => {
        const rowChar = String.fromCharCode("A".charCodeAt(0) + Math.floor(index / 3));
        const colNum = (index % 3) + 1;
        const label = `${rowChar}${colNum}`;
        const isSelected = locker.id === selectedLockerId;
        const colorClass = statusToColorClass(locker.status, isSelected);
        const disabled = locker.status !== "AVAILABLE";

        return (
          <button
            key={locker.id}
            disabled={disabled}
            onClick={() => onSelect?.(locker)}
            className={`flex flex-col items-center justify-center rounded-xl px-3 py-4 text-sm font-semibold shadow ${
              disabled && !isSelected ? "opacity-70 cursor-not-allowed" : "cursor-pointer hover:shadow-md"
            } ${colorClass}`}
          >
            <span>{label}</span>
            <span className="text-[10px] uppercase tracking-wide mt-1">{locker.size}</span>
            <span className="text-[9px] mt-0.5">{locker.status}</span>
          </button>
        );
      })}
    </div>
  );
}

