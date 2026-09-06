import React from "react";
import { CalendarClock, AlertCircle, CheckCircle2, Clock, HelpCircle, ExternalLink } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { StatusBadge } from "../common/StatusBadge";

export const RenewalsView: React.FC = () => {
  const { data } = useFamilyData();

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="16. 📅 Renewals & Payment Timeline"
        subtitle="Chronological calendar of recurring family insurance dues, taxes, and loan repayments"
        icon={<CalendarClock className="w-7 h-7 text-amber-600" />}
      />

      {/* Legend / Status Filter */}
      <div className="flex flex-wrap items-center gap-3 p-4 rounded-2xl bg-slate-50 border border-slate-200 text-xs">
        <span className="font-bold text-slate-700">Payment Status:</span>
        <span className="flex items-center space-x-1.5 font-bold text-rose-700">
          <span className="w-2.5 h-2.5 rounded-full bg-rose-600 animate-pulse" />
          <span>🔴 Due Soon (Needs immediate review)</span>
        </span>
        <span className="flex items-center space-x-1.5 font-semibold text-amber-700">
          <span className="w-2.5 h-2.5 rounded-full bg-amber-500" />
          <span>🟡 Upcoming (Next 30–60 days)</span>
        </span>
        <span className="flex items-center space-x-1.5 font-semibold text-emerald-700">
          <span className="w-2.5 h-2.5 rounded-full bg-emerald-500" />
          <span>🟢 Completed / Active Auto-Debit</span>
        </span>
      </div>

      {/* Timeline List of Dues */}
      <div className="space-y-4">
        {data.renewals.map((item) => (
          <div
            key={item.id}
            className={`rounded-2xl border p-6 transition-all bg-white shadow-sm space-y-4 ${
              item.status === "due_soon"
                ? "border-rose-300 ring-2 ring-rose-500/10"
                : "border-slate-200 hover:border-slate-300"
            }`}
          >
            {/* Header */}
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 border-b border-slate-100 pb-3">
              <div className="space-y-1">
                <div className="flex items-center space-x-2">
                  <h3 className="text-lg font-bold text-slate-900">{item.title}</h3>
                  <StatusBadge status={item.status} />
                </div>
                <span className="text-xs text-slate-500 font-medium">{item.category}</span>
              </div>

              <div className="text-left sm:text-right">
                <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block">
                  Amount Due
                </span>
                <span className="text-xl sm:text-2xl font-black text-slate-900">
                  {item.amount}
                </span>
                <span className="text-xs font-semibold text-rose-600 block">
                  Due: {item.dueDate}
                </span>
              </div>
            </div>

            {/* Questions Required by Prompt: Where to pay & What if missed */}
            <div className="grid md:grid-cols-2 gap-4 text-xs sm:text-sm">
              <div className="p-3.5 rounded-xl bg-slate-50 border border-slate-100 space-y-1">
                <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block">
                  Where & How do I Pay?
                </span>
                <p className="font-semibold text-slate-900">{item.paymentMethod}</p>
                <p className="text-slate-600 text-xs mt-1">{item.payInstructions}</p>
              </div>

              <div className="p-3.5 rounded-xl bg-rose-50/50 border border-rose-100 space-y-1">
                <span className="text-[10px] font-bold uppercase tracking-wider text-rose-800 block">
                  What Happens if it is Missed?
                </span>
                <p className="text-xs text-rose-950 leading-relaxed font-medium">
                  {item.consequenceIfMissed}
                </p>
              </div>
            </div>
          </div>
        ))}
      </div>

      <SectionFooter
        rememberText="Our Star Health Mediclaim renewal is due on 18 Sep (due in 12 days). Always pay health insurance before expiry to protect continuity benefits and cumulative recharge bonus."
        nextSectionId="contacts"
        nextSectionLabel="Important Contacts"
      />
    </div>
  );
};
