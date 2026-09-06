import React from "react";
import { ShieldCheck, PenLine, Zap } from "lucide-react";
import { useAuth } from "../../context/AuthContext";

export const OwnerBanner: React.FC = () => {
  const { isOwnerAuthenticated } = useAuth();
  if (!isOwnerAuthenticated) return null;

  return (
    <div className="flex items-center gap-3 px-4 py-3 rounded-2xl bg-gradient-to-r from-indigo-600/10 to-purple-600/10 border border-indigo-200 animate-fadeIn">
      <div className="w-8 h-8 rounded-xl bg-gradient-to-br from-indigo-600 to-purple-600 flex items-center justify-center shrink-0 shadow-sm">
        <ShieldCheck className="w-4 h-4 text-white" />
      </div>
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-1.5 mb-0.5">
          <Zap className="w-3 h-3 text-indigo-600" />
          <span className="text-xs font-black text-indigo-900 uppercase tracking-wide">Owner Mode Active</span>
        </div>
        <p className="text-xs text-indigo-700 leading-tight">
          You can add, edit, and delete records. Use the{" "}
          <span className="inline-flex items-center gap-0.5 bg-white border border-indigo-200 rounded px-1.5 py-0.5 font-bold">
            <PenLine className="w-3 h-3" /> edit
          </span>{" "}
          buttons on each card, or the <strong>Add</strong> button to create new records.
        </p>
      </div>
    </div>
  );
};
