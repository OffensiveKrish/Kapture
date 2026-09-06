import React, { useState } from "react";
import { CheckSquare, CheckCircle2, ShieldCheck, Sparkles } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";

export const FamilyChecklistView: React.FC = () => {
  const { data, toggleChecklistItem } = useFamilyData();
  const [activeCategory, setActiveCategory] = useState<string>("all");

  const categories = [
    { id: "all", label: "All Items" },
    { id: "financial", label: "Financial Accounts" },
    { id: "protection", label: "Family Protection" },
    { id: "assets", label: "Physical Assets" },
    { id: "legal", label: "Legal & Will" },
    { id: "digital", label: "Digital Legacy" },
  ];

  const filteredItems = activeCategory === "all"
    ? data.masterChecklist
    : data.masterChecklist.filter((c) => c.category === activeCategory);

  const completedCount = data.masterChecklist.filter((c) => c.completed).length;
  const totalCount = data.masterChecklist.length;
  const percentage = Math.round((completedCount / totalCount) * 100);

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="20. 📋 Master Family Checklist"
        subtitle="Ensure all critical accounts, insurance covers, and legal documents have been documented and reviewed"
        icon={<CheckSquare className="w-7 h-7 text-emerald-600" />}
      />

      {/* Progress Card */}
      <div className="p-6 sm:p-8 rounded-3xl bg-white border border-slate-200 shadow-sm space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2">
          <div>
            <h3 className="text-xl font-bold text-slate-900">
              Family Readiness Progress
            </h3>
            <p className="text-xs sm:text-sm text-slate-500">
              {completedCount} of {totalCount} items verified by the family
            </p>
          </div>
          <span className="text-3xl font-black text-emerald-700">
            {percentage}%
          </span>
        </div>

        <div className="w-full bg-slate-100 h-3 rounded-full overflow-hidden">
          <div
            className="bg-emerald-600 h-full rounded-full transition-all duration-500"
            style={{ width: `${percentage}%` }}
          />
        </div>
      </div>

      {/* Filter Tabs */}
      <div className="flex items-center space-x-2 border-b border-slate-200 pb-3 overflow-x-auto">
        {categories.map((cat) => (
          <button
            key={cat.id}
            onClick={() => setActiveCategory(cat.id)}
            className={`px-3.5 py-1.5 rounded-xl text-xs sm:text-sm font-semibold transition-all whitespace-nowrap ${
              activeCategory === cat.id
                ? "bg-emerald-600 text-white shadow-sm"
                : "bg-slate-100 text-slate-600 hover:bg-slate-200"
            }`}
          >
            {cat.label}
          </button>
        ))}
      </div>

      {/* Checklist Interactive Items */}
      <div className="space-y-3">
        {filteredItems.map((item) => {
          const isDone = item.completed;
          return (
            <button
              key={item.id}
              onClick={() => toggleChecklistItem(item.id)}
              className={`w-full text-left p-4 sm:p-5 rounded-2xl border transition-all flex items-start space-x-4 ${
                isDone
                  ? "bg-emerald-50/70 border-emerald-300 text-slate-800"
                  : "bg-white hover:bg-slate-50 border-slate-200 text-slate-900"
              }`}
            >
              <div
                className={`flex h-6 w-6 shrink-0 items-center justify-center rounded-lg border transition-colors mt-0.5 ${
                  isDone
                    ? "bg-emerald-600 border-emerald-600 text-white"
                    : "border-slate-300 bg-white"
                }`}
              >
                {isDone && <CheckCircle2 className="w-4 h-4" />}
              </div>

              <div className="space-y-1 flex-1">
                <div className="flex items-center justify-between">
                  <span className={`text-base font-semibold ${isDone ? "line-through text-slate-500" : "text-slate-900"}`}>
                    {item.text}
                  </span>
                  <span className="text-[10px] uppercase font-bold tracking-wider px-2 py-0.5 rounded bg-slate-100 text-slate-500">
                    {item.category}
                  </span>
                </div>
                {item.notes && (
                  <p className={`text-xs ${isDone ? "text-slate-400" : "text-slate-600 font-medium"}`}>
                    {item.notes}
                  </p>
                )}
              </div>
            </button>
          );
        })}
      </div>

      <SectionFooter
        rememberText="Review this checklist with your spouse or adult children twice a year (e.g. every March and September) to ensure new accounts and investments are updated."
        nextSectionId="instructions"
        nextSectionLabel="Important Instructions"
      />
    </div>
  );
};
