import React from "react";
import { Scale, HelpCircle, FileText, ExternalLink, ShieldCheck } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";

export const TaxGovView: React.FC = () => {
  const { data } = useFamilyData();

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="18. 🧾 Tax & Government Accounts"
        subtitle="PAN, Income Tax e-filing, DigiLocker, and central government records"
        icon={<Scale className="w-7 h-7 text-indigo-700" />}
      />

      {/* Educational Concept */}
      <div className="p-5 rounded-2xl bg-indigo-50/70 border border-indigo-200 text-slate-800 space-y-2">
        <h3 className="font-bold text-indigo-950 text-base flex items-center space-x-2">
          <HelpCircle className="w-4 h-4 text-indigo-700" />
          <span>Why are Government Records Important to the Family?</span>
        </h3>
        <p className="text-sm text-slate-700 leading-relaxed">
          In India, every bank account, mutual fund, salary, and property transaction is anchored to our Permanent Account Number (PAN) and Aadhaar. The income tax portal tracks all financial assets. In bereavement, the legal heir can easily discover any forgotten assets by viewing the Annual Information Statement (AIS) on the tax portal!
        </p>
      </div>

      {/* Cards List */}
      <div className="space-y-6">
        {data.taxGovAccounts.map((acc) => (
          <div
            key={acc.id}
            className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 sm:p-7 space-y-5 hover:border-slate-300 transition-all"
          >
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 border-b border-slate-100 pb-4">
              <div>
                <h3 className="text-xl font-bold text-slate-900">{acc.name}</h3>
                <span className="text-xs text-slate-500 font-mono font-semibold">
                  {acc.identifierMasked} • Portal: {acc.portal}
                </span>
              </div>
              <a
                href={`https://${acc.portal}`}
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center space-x-1.5 px-3 py-1.5 rounded-lg bg-indigo-50 text-indigo-800 hover:bg-indigo-100 text-xs font-semibold transition-colors"
              >
                <span>Open {acc.portal}</span>
                <ExternalLink className="w-3.5 h-3.5" />
              </a>
            </div>

            {/* Questions Required by Prompt */}
            <div className="grid md:grid-cols-2 gap-4 text-xs sm:text-sm">
              <div className="p-4 rounded-xl bg-slate-50 border border-slate-100 space-y-1">
                <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block">
                  Why Does It Matter?
                </span>
                <p className="text-slate-800 font-medium leading-relaxed">{acc.purpose}</p>
              </div>

              <div className="p-4 rounded-xl bg-slate-50 border border-slate-100 space-y-1">
                <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block">
                  Where is the Document?
                </span>
                <p className="text-slate-800 font-medium leading-relaxed">{acc.whereIsDocument}</p>
              </div>
            </div>

            {/* What should the family do */}
            <div className="p-4 rounded-xl bg-slate-50 border border-slate-200 text-xs sm:text-sm space-y-2">
              <span className="font-bold text-slate-900 block">What should the family do?</span>
              <div className="space-y-1 text-slate-700">
                {acc.instructions.map((inst, idx) => (
                  <p key={idx} className="leading-relaxed">• {inst}</p>
                ))}
              </div>
            </div>
          </div>
        ))}
      </div>

      <SectionFooter
        rememberText="CA Ramesh Iyer (+91 98440 55667) files our annual tax returns. In bereavement, the income tax portal has a 'Register as Legal Heir' service that allows filing returns on behalf of the deceased."
        nextSectionId="digital_legacy"
        nextSectionLabel="Digital Legacy"
      />
    </div>
  );
};
