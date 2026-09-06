import React from "react";
import { FileCheck2, AlertCircle, ShieldAlert, Scale, CheckCircle2, HelpCircle } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { StatusBadge } from "../common/StatusBadge";

export const NomineeCenterView: React.FC = () => {
  const { data } = useFamilyData();

  const recordedCount = data.nominees.filter((n) => n.status === "recorded").length;
  const verifyCount = data.nominees.filter((n) => n.status === "needs_verification").length;
  const missingCount = data.nominees.filter((n) => n.status === "missing").length;

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="14. 👥 Nominees & Beneficiaries"
        subtitle="Who will be contacted or considered according to official financial institution records"
        icon={<FileCheck2 className="w-7 h-7 text-emerald-600" />}
        badge="Nominee Audit"
      />

      {/* Crucial Legal Clarification Alert (Required verbatim by prompt) */}
      <div className="p-6 rounded-3xl bg-amber-50 border-2 border-amber-300 text-amber-950 shadow-sm space-y-3">
        <div className="flex items-center space-x-2">
          <Scale className="w-5 h-5 text-amber-700 shrink-0" />
          <span className="text-xs font-bold uppercase tracking-wider text-amber-900 bg-amber-100 px-2 py-0.5 rounded">
            Vital Legal & Estate Distinction
          </span>
        </div>
        <h3 className="text-xl font-bold text-slate-900">
          Nomination vs Legal Succession (Inheritance)
        </h3>
        <p className="text-sm sm:text-base leading-relaxed text-amber-950/90 font-medium">
          "Nomination and inheritance/succession are not necessarily the same legal concept. Families should follow applicable law and professional/legal advice where necessary."
        </p>
        <p className="text-xs sm:text-sm text-slate-700 leading-relaxed">
          <strong>In simple words:</strong> A nominee is an authorized custodian who receives funds quickly from the bank or insurer to avoid delays. However, under succession law, the funds ultimately belong to the legal heirs specified in the registered Will. (In our family, Priya is both the primary nominee AND the primary heir in the Will, ensuring zero conflict!).
        </p>
      </div>

      {/* Audit Stats */}
      <div className="grid grid-cols-3 gap-4">
        <div className="p-4 rounded-2xl bg-emerald-50 border border-emerald-200 flex items-center space-x-3">
          <span className="w-3 h-3 rounded-full bg-emerald-500 shrink-0" />
          <div>
            <div className="text-xl sm:text-2xl font-black text-emerald-900">{recordedCount}</div>
            <div className="text-xs text-emerald-700 font-semibold">Nominee Recorded 🟢</div>
          </div>
        </div>

        <div className="p-4 rounded-2xl bg-amber-50 border border-amber-200 flex items-center space-x-3">
          <span className="w-3 h-3 rounded-full bg-amber-500 shrink-0" />
          <div>
            <div className="text-xl sm:text-2xl font-black text-amber-900">{verifyCount}</div>
            <div className="text-xs text-amber-700 font-semibold">Needs Verification 🟡</div>
          </div>
        </div>

        <div className="p-4 rounded-2xl bg-rose-50 border border-rose-200 flex items-center space-x-3">
          <span className="w-3 h-3 rounded-full bg-rose-500 shrink-0" />
          <div>
            <div className="text-xl sm:text-2xl font-black text-rose-900">{missingCount}</div>
            <div className="text-xs text-rose-700 font-semibold">Action Required 🔴</div>
          </div>
        </div>
      </div>

      {/* Nominees Table (Required by prompt) */}
      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-50 border-b border-slate-200 text-xs font-bold uppercase tracking-wider text-slate-500">
              <tr>
                <th className="py-4 px-6">Asset / Account</th>
                <th className="py-4 px-6">Nominee Name</th>
                <th className="py-4 px-6">Relationship</th>
                <th className="py-4 px-6">Share</th>
                <th className="py-4 px-6">Status</th>
                <th className="py-4 px-6">Action Notes</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {data.nominees.map((row) => (
                <tr key={row.id} className="hover:bg-slate-50/80 transition-colors">
                  <td className="py-4 px-6">
                    <span className="font-bold text-slate-900 block">{row.assetName}</span>
                    <span className="text-xs text-slate-500">{row.assetCategory}</span>
                  </td>
                  <td className="py-4 px-6 font-semibold text-slate-800">
                    {row.nomineeName}
                  </td>
                  <td className="py-4 px-6 text-slate-600">
                    {row.relationship}
                  </td>
                  <td className="py-4 px-6 font-mono text-slate-700">
                    {row.sharePercentage || "100%"}
                  </td>
                  <td className="py-4 px-6">
                    <StatusBadge status={row.status} />
                  </td>
                  <td className="py-4 px-6 text-xs text-slate-600">
                    {row.actionRequired || "None"}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <SectionFooter
        rememberText="Always keep nominations updated after major life events. Check that your nominated person matches the beneficiaries outlined in your registered Will."
        nextSectionId="documents"
        nextSectionLabel="Document Center"
      />
    </div>
  );
};
