import React from "react";
import { TrendingUp, HelpCircle, FileText, Phone, ExternalLink, ShieldCheck, PieChart } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { StatusBadge } from "../common/StatusBadge";

export const InvestmentsView: React.FC = () => {
  const { data } = useFamilyData();

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="8. 📈 Investments & Demat"
        subtitle="Mutual funds, shares, and gold bonds — how to identify and safely transmit holdings"
        sectionKey="investments"
        icon={<TrendingUp className="w-7 h-7 text-indigo-600" />}
      />

      {/* Educational Concept */}
      <div className="p-5 rounded-2xl bg-indigo-50/70 border border-indigo-200 text-slate-800 space-y-2">
        <h3 className="font-bold text-indigo-950 text-base flex items-center space-x-2">
          <HelpCircle className="w-4 h-4 text-indigo-700" />
          <span>What are Mutual Funds & Demat Accounts?</span>
        </h3>
        <p className="text-sm text-slate-700 leading-relaxed">
          When we invest money in shares of India's best companies (like TCS, Infosys, and HDFC Bank) or in Mutual Funds, we own tiny pieces of those companies. They are held electronically in a <strong>Demat Account</strong> (just like money is held in a bank account). If the account holder is unavailable, these investments do not vanish — the nominee can transfer them directly to their own name!
        </p>
      </div>

      {/* Reassuring Golden Rule */}
      <div className="p-4 rounded-2xl bg-amber-50 border border-amber-200 text-amber-900 text-xs sm:text-sm flex items-start space-x-3">
        <ShieldCheck className="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
        <div>
          <span className="font-bold block">Golden Family Rule for Investments:</span>
          <span>
            <strong>DO NOT PANIC SELL.</strong> Do not sell or withdraw these investments in a hurry. Submitting a simple "Transmission Request Form" transfers the units into Priya's name so your wealth continues to grow safely.
          </span>
        </div>
      </div>

      {/* Investment Cards */}
      <div className="space-y-6">
        {data.investments.map((inv) => (
          <div
            key={inv.id}
            className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 sm:p-7 space-y-5 hover:border-slate-300 transition-all"
          >
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-slate-100 pb-4">
              <div className="space-y-1">
                <div className="flex items-center space-x-2">
                  <h3 className="text-xl font-bold text-slate-900">{inv.platformOrBroker}</h3>
                  <span className="text-xs font-semibold px-2.5 py-0.5 rounded-full bg-indigo-50 text-indigo-800 border border-indigo-200">
                    {inv.categoryLabel}
                  </span>
                </div>
                <p className="text-xs text-slate-500 font-mono">
                  Folio / Account: {inv.accountOrFolioNumber}
                </p>
              </div>

              <div className="text-left sm:text-right">
                <span className="text-xs text-slate-400 font-bold uppercase tracking-wider block">
                  Approx Portfolio Value
                </span>
                <span className="text-2xl font-black text-indigo-700">
                  {inv.approxValue}
                </span>
              </div>
            </div>

            {/* Holdings Description */}
            <div className="p-4 rounded-xl bg-slate-50 text-sm text-slate-800 space-y-1 border border-slate-100">
              <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block">
                Holdings Overview
              </span>
              <p className="font-medium text-slate-800">{inv.holdingSummary}</p>
            </div>

            {/* Nominee and Contact Row */}
            <div className="grid sm:grid-cols-2 gap-4 text-xs sm:text-sm">
              <div className="p-3 bg-slate-50 rounded-xl">
                <span className="text-slate-400 font-bold block uppercase text-[10px] mb-1">
                  Registered Nominee
                </span>
                <span className="font-bold text-slate-900">{inv.nominee}</span>
                <div className="mt-1">
                  <StatusBadge status={inv.nomineeStatus} label="Verified 100% on CDSL" />
                </div>
              </div>

              <div className="p-3 bg-slate-50 rounded-xl">
                <span className="text-slate-400 font-bold block uppercase text-[10px] mb-1">
                  Official Investor Helpline
                </span>
                <span className="font-bold text-slate-900 block">{inv.contact.phone}</span>
                <a
                  href={inv.contact.website}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="text-indigo-600 hover:underline inline-flex items-center space-x-1 mt-0.5"
                >
                  <span>Visit Portal</span>
                  <ExternalLink className="w-3 h-3" />
                </a>
              </div>
            </div>

            {/* How to Transfer / Claim */}
            <div className="p-4 rounded-xl bg-slate-50 border border-slate-200 text-xs sm:text-sm space-y-2">
              <span className="font-bold text-slate-900 block">
                How can the family transfer or claim this investment?
              </span>
              <div className="space-y-1 text-slate-600">
                {inv.howToClaim.map((step, idx) => (
                  <p key={idx} className="leading-relaxed">• {step}</p>
                ))}
              </div>
            </div>
          </div>
        ))}
      </div>

      <SectionFooter
        rememberText="To see all mutual funds at once, simply visit camsonline.com and request a free CAS statement using PAN ABCDE1234F. Every fund will arrive in your email within 5 minutes."
        nextSectionId="retirement"
        nextSectionLabel="Retirement & Pension"
      />
    </div>
  );
};
