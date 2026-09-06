import React from "react";
import { Building2, HelpCircle, ShieldCheck, FileText, Phone, ExternalLink } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";

export const RetirementView: React.FC = () => {
  const { data } = useFamilyData();

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="9. 🏛 Retirement & Pension"
        subtitle="EPFO Provident Fund, National Pension System (NPS), and Public Provident Fund (PPF)"
        sectionKey="retirement"
        icon={<Building2 className="w-7 h-7 text-emerald-700" />}
      />

      {/* Educational Concept */}
      <div className="p-5 rounded-2xl bg-emerald-50/70 border border-emerald-200 text-slate-800 space-y-2">
        <h3 className="font-bold text-emerald-950 text-base flex items-center space-x-2">
          <HelpCircle className="w-4 h-4 text-emerald-700" />
          <span>What are Retirement Accounts?</span>
        </h3>
        <p className="text-sm text-slate-700 leading-relaxed">
          These are long-term, government-regulated wealth funds built during our working careers. They provide both large lump-sum family payouts and regular monthly lifelong pensions for the spouse.
        </p>
      </div>

      {/* Retirement Cards */}
      <div className="space-y-6">
        {data.retirementAccounts.map((account) => (
          <div
            key={account.id}
            className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 sm:p-7 space-y-5 hover:border-slate-300 transition-all"
          >
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-slate-100 pb-4">
              <div className="space-y-1">
                <div className="flex items-center space-x-2">
                  <span className="text-xl font-bold text-slate-900">{account.name}</span>
                  <span className="text-xs font-bold uppercase tracking-wider px-2.5 py-0.5 rounded-full bg-emerald-100 text-emerald-800">
                    {account.type}
                  </span>
                </div>
                <p className="text-xs text-slate-500 font-mono font-semibold">
                  {account.referenceNumber} • {account.institutionOrPOP}
                </p>
              </div>

              <div className="text-left sm:text-right">
                <span className="text-xs text-slate-400 font-bold uppercase tracking-wider block">
                  Current Accumulated Value
                </span>
                <span className="text-2xl font-black text-emerald-700">
                  {account.approxValue}
                </span>
              </div>
            </div>

            {/* Questions Grid Required by Prompt */}
            <div className="grid sm:grid-cols-2 gap-4 text-xs sm:text-sm">
              <div className="p-4 rounded-xl bg-slate-50 border border-slate-100 space-y-1">
                <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block">
                  Who is the Nominee?
                </span>
                <p className="font-bold text-slate-900 text-base">{account.nominee}</p>
                <span className="text-xs text-emerald-700 font-medium block">
                  ✓ Recorded on Official Government Central Records
                </span>
              </div>

              <div className="p-4 rounded-xl bg-slate-50 border border-slate-100 space-y-1">
                <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block">
                  What Documents Exist?
                </span>
                <div className="flex flex-wrap gap-1.5 pt-1">
                  {account.documents.map((doc, i) => (
                    <span key={i} className="text-xs bg-white border border-slate-200 px-2.5 py-0.5 rounded text-slate-700 font-medium">
                      {doc}
                    </span>
                  ))}
                </div>
              </div>
            </div>

            {/* What should the family do? */}
            <div className="p-4 rounded-xl bg-slate-50 border border-slate-200 text-xs sm:text-sm space-y-2">
              <span className="font-bold text-slate-900 block">
                What should the family do to claim or manage this?
              </span>
              <div className="space-y-1.5 text-slate-700">
                {account.claimInstructions.map((instruction, idx) => (
                  <p key={idx} className="leading-relaxed">{instruction}</p>
                ))}
              </div>
            </div>

            {/* Official Contact */}
            <div className="pt-2 border-t border-slate-100 flex flex-wrap items-center justify-between gap-3 text-xs text-slate-600">
              <div className="flex items-center space-x-2">
                <Phone className="w-3.5 h-3.5 text-emerald-600" />
                <span className="font-bold text-slate-800">{account.contact.phone}</span>
                {account.contact.email && <span>• {account.contact.email}</span>}
              </div>
              <a
                href={account.contact.website}
                target="_blank"
                rel="noopener noreferrer"
                className="text-emerald-700 font-semibold hover:underline inline-flex items-center space-x-1"
              >
                <span>Official Portal</span>
                <ExternalLink className="w-3 h-3" />
              </a>
            </div>
          </div>
        ))}
      </div>

      <SectionFooter
        rememberText="Under Employees' Provident Fund (EPF), the spouse is entitled to lifelong monthly family pension under EPS 95, in addition to the full lump-sum PF withdrawal."
        nextSectionId="property"
        nextSectionLabel="Property & Real Estate"
      />
    </div>
  );
};
