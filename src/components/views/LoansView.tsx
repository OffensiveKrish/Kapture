import React from "react";
import { Receipt, ShieldCheck, AlertCircle, Phone, HelpCircle } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { StatusBadge } from "../common/StatusBadge";

export const LoansView: React.FC = () => {
  const { data } = useFamilyData();

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="13. 💸 Loans & Liabilities"
        subtitle="Outstanding debts, monthly EMIs, and critical loan-protection insurance"
        sectionKey="loans"
        icon={<Receipt className="w-7 h-7 text-rose-600" />}
      />

      {/* Educational Concept */}
      <div className="p-5 rounded-2xl bg-rose-50/70 border border-rose-200 text-slate-800 space-y-2">
        <h3 className="font-bold text-rose-950 text-base flex items-center space-x-2">
          <HelpCircle className="w-4 h-4 text-rose-700" />
          <span>Understanding Loans & Liabilities</span>
        </h3>
        <p className="text-sm text-slate-700 leading-relaxed">
          "These are amounts that the family may need to repay or manage." Loans are repaid every month through an Equated Monthly Installment (EMI). The most critical thing to know is that <strong>our home loan has full insurance coverage</strong> so the bank cannot trouble the family if the primary earner passes away.
        </p>
      </div>

      {/* Priority Legend */}
      <div className="flex flex-wrap items-center gap-3 p-4 rounded-xl bg-slate-50 border border-slate-200 text-xs">
        <span className="font-bold text-slate-700">Priority Levels:</span>
        <span className="flex items-center space-x-1.5 font-medium text-rose-700">
          <span className="w-2.5 h-2.5 rounded-full bg-rose-600" />
          <span>🔴 Immediate (Secured Mortgage / Home)</span>
        </span>
        <span className="flex items-center space-x-1.5 font-medium text-amber-700">
          <span className="w-2.5 h-2.5 rounded-full bg-amber-500" />
          <span>🟡 Important (Vehicle / Fixed Tenure)</span>
        </span>
        <span className="flex items-center space-x-1.5 font-medium text-slate-600">
          <span className="w-2.5 h-2.5 rounded-full bg-emerald-500" />
          <span>🟢 Routine (Card / Reversible)</span>
        </span>
      </div>

      {/* Loan Cards */}
      <div className="space-y-6">
        {data.loans.map((loan) => (
          <div
            key={loan.id}
            className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 sm:p-7 space-y-5 hover:border-slate-300 transition-all"
          >
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-slate-100 pb-4">
              <div className="space-y-1">
                <div className="flex items-center space-x-3">
                  <h3 className="text-xl font-bold text-slate-900">{loan.loanType}</h3>
                  <StatusBadge status={loan.priority} />
                </div>
                <p className="text-xs text-slate-500 font-mono">
                  {loan.institution} • Loan Acc: •••• {loan.accountNumberLast4}
                </p>
              </div>

              <div className="text-left sm:text-right">
                <span className="text-xs text-slate-400 font-bold uppercase tracking-wider block">
                  Remaining Outstanding
                </span>
                <span className="text-2xl font-black text-rose-700">
                  {loan.outstandingAmount}
                </span>
              </div>
            </div>

            {/* Loan Terms Grid */}
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs sm:text-sm">
              <div className="p-3 bg-slate-50 rounded-xl">
                <span className="text-slate-400 font-bold block uppercase text-[10px]">Monthly EMI</span>
                <span className="font-bold text-slate-900">{loan.emi}</span>
              </div>
              <div className="p-3 bg-slate-50 rounded-xl">
                <span className="text-slate-400 font-bold block uppercase text-[10px]">Due Date</span>
                <span className="font-bold text-slate-900">{loan.dueDate}</span>
              </div>
              <div className="p-3 bg-slate-50 rounded-xl">
                <span className="text-slate-400 font-bold block uppercase text-[10px]">Tenure Left</span>
                <span className="font-bold text-slate-900">{loan.tenureRemaining}</span>
              </div>
              <div className="p-3 bg-emerald-50 rounded-xl">
                <span className="text-emerald-700 font-bold block uppercase text-[10px]">Insurance Covered?</span>
                <span className="font-bold text-emerald-900">
                  {loan.insuranceCovered ? "✓ YES (Loan Protection)" : "No (Direct EMI)"}
                </span>
              </div>
            </div>

            {/* Crucial Family Action Note */}
            <div className="p-4 rounded-xl bg-emerald-50/70 border border-emerald-200 text-xs sm:text-sm text-emerald-950 leading-relaxed">
              <span className="font-bold block mb-1">What Should the Family Do:</span>
              <p>{loan.familyAction}</p>
            </div>

            <div className="pt-2 border-t border-slate-100 flex items-center justify-between text-xs text-slate-500">
              <span><strong>Documents:</strong> {loan.documents}</span>
              <span><strong>Helpline:</strong> {loan.contact.phone}</span>
            </div>
          </div>
        ))}
      </div>

      <SectionFooter
        rememberText="Our Home Loan is covered by HDFC Life Home Loan Protection Insurance. If anything happens to the earner, the insurance company will pay off the entire remaining loan, leaving our home completely debt-free."
        nextSectionId="nominees"
        nextSectionLabel="Nominees & Beneficiaries"
      />
    </div>
  );
};
