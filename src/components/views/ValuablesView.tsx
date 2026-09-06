import React from "react";
import { Coins, ShieldCheck, MapPin, FileCheck, HelpCircle } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";

export const ValuablesView: React.FC = () => {
  const { data } = useFamilyData();

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="12. 🪙 Gold & Valuables"
        subtitle="Heirloom jewelry, silver artifacts, and bank locker custody guidance"
        icon={<Coins className="w-7 h-7 text-amber-600" />}
      />

      {/* Security notice (from prompt: avoid exposing sensitive physical security combos) */}
      <div className="p-4 rounded-2xl bg-amber-50 border border-amber-200 text-amber-900 text-xs sm:text-sm flex items-start space-x-3">
        <ShieldCheck className="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
        <div>
          <span className="font-bold block">Physical Security & Privacy Policy:</span>
          <span>
            To maintain household safety, exact safe locker combinations and numerical key codes are never recorded digitally. This guide identifies the institution, locker number, and which family members hold joint access keys.
          </span>
        </div>
      </div>

      <div className="grid md:grid-cols-2 gap-6">
        {data.valuables.map((item) => (
          <div
            key={item.id}
            className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 sm:p-7 space-y-4 hover:border-slate-300 transition-all flex flex-col justify-between"
          >
            <div className="space-y-3">
              <div className="flex items-start justify-between border-b border-slate-100 pb-3">
                <div>
                  <h3 className="text-lg font-bold text-slate-900">{item.item}</h3>
                  <span className="text-xs text-emerald-700 font-semibold">{item.ownership}</span>
                </div>
                <div className="text-right">
                  <span className="text-[10px] uppercase font-bold text-slate-400 block">
                    Estimated Value
                  </span>
                  <span className="text-lg font-black text-amber-700">{item.approxValue}</span>
                </div>
              </div>

              <p className="text-xs sm:text-sm text-slate-600 leading-relaxed">
                {item.description}
              </p>

              <div className="p-3.5 rounded-xl bg-slate-50 border border-slate-100 space-y-1 text-xs">
                <span className="font-bold text-slate-700 block flex items-center space-x-1.5">
                  <MapPin className="w-3.5 h-3.5 text-slate-400" />
                  <span>Storage Location:</span>
                </span>
                <p className="text-slate-800 leading-relaxed font-medium">
                  {item.storageLocationDesc}
                </p>
              </div>
            </div>

            <div className="pt-2 border-t border-slate-100 text-xs text-slate-500 flex items-center space-x-1.5">
              <FileCheck className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
              <span>{item.supportingDocs}</span>
            </div>
          </div>
        ))}
      </div>

      <SectionFooter
        rememberText="SBI Bank Locker #142 is held jointly by Rajesh and Priya. Priya can visit the SBI MG Road branch with her Aadhaar card and the physical locker key to access the contents at any time."
        nextSectionId="loans"
        nextSectionLabel="Loans & Liabilities"
      />
    </div>
  );
};
