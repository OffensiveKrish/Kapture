import React from "react";
import { KeyRound, ShieldAlert, Lock, Smartphone, Cloud, HelpCircle, ShieldCheck } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";

export const DigitalLegacyView: React.FC = () => {
  const { data } = useFamilyData();

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="19. 🔐 Digital Accounts & Digital Legacy"
        subtitle="Secure credential custody locations, inactive account managers, and digital estate continuity"
        icon={<KeyRound className="w-7 h-7 text-purple-600" />}
      />

      {/* Critical Concept: Financial Info vs Digital Accounts vs Credentials (Required by prompt) */}
      <div className="p-6 rounded-3xl bg-slate-900 text-white shadow-lg space-y-4">
        <div className="inline-flex items-center space-x-2 px-3 py-1 rounded-full bg-purple-500/20 text-purple-300 text-xs font-semibold border border-purple-500/30">
          <Lock className="w-3.5 h-3.5" />
          <span>Core Security Philosophy</span>
        </div>
        <h2 className="text-xl sm:text-2xl font-bold">
          Understanding the 3 Layers of Your Family's Information
        </h2>
        <div className="grid md:grid-cols-3 gap-4 pt-2">
          <div className="p-4 rounded-xl bg-slate-800/80 border border-slate-700 space-y-2">
            <span className="text-xs font-bold uppercase tracking-wider text-emerald-400">Layer 1</span>
            <h4 className="font-bold text-slate-100 text-base">Financial Information</h4>
            <p className="text-xs text-slate-300 leading-relaxed">
              What accounts exist, which bank, nominee names, and what the family should do. (Contained right here in this guide).
            </p>
          </div>

          <div className="p-4 rounded-xl bg-slate-800/80 border border-slate-700 space-y-2">
            <span className="text-xs font-bold uppercase tracking-wider text-blue-400">Layer 2</span>
            <h4 className="font-bold text-slate-100 text-base">Digital Accounts</h4>
            <p className="text-xs text-slate-300 leading-relaxed">
              Where primary email, Google drive, cloud photos, and devices are hosted, and which legacy contacts are configured.
            </p>
          </div>

          <div className="p-4 rounded-xl bg-slate-800/80 border border-slate-700 space-y-2">
            <span className="text-xs font-bold uppercase tracking-wider text-purple-400">Layer 3</span>
            <h4 className="font-bold text-slate-100 text-base">Credentials & Secrets</h4>
            <p className="text-xs text-slate-300 leading-relaxed">
              Master passwords, PINs, and recovery keys. <strong>NEVER stored in this application.</strong> Kept only in physical sealed safe envelopes.
            </p>
          </div>
        </div>
      </div>

      {/* Strict Security Alert (from prompt) */}
      <div className="p-4 rounded-2xl bg-purple-50 border border-purple-200 text-purple-950 text-xs sm:text-sm flex items-start space-x-3">
        <ShieldCheck className="w-5 h-5 text-purple-600 shrink-0 mt-0.5" />
        <div>
          <span className="font-bold block">No Secrets Stored Here:</span>
          <span>
            This application stores <strong>instructions on where secure credentials are kept</strong>, but never the credentials themselves. No passwords, OTPs, PINs, or recovery codes are saved here.
          </span>
        </div>
      </div>

      {/* Digital Legacy Accounts Grid */}
      <div className="space-y-6">
        {data.digitalLegacy.map((item) => (
          <div
            key={item.id}
            className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 sm:p-7 space-y-4 hover:border-slate-300 transition-all"
          >
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 border-b border-slate-100 pb-4">
              <div>
                <h3 className="text-xl font-bold text-slate-900">{item.accountName}</h3>
                <span className="text-xs text-slate-500 font-mono">
                  {item.identifierMasked} • Category: {item.accountCategory}
                </span>
              </div>
              <span className="text-xs font-bold px-3 py-1 rounded-full bg-purple-100 text-purple-900 border border-purple-200">
                {item.legacyFeature}
              </span>
            </div>

            <div className="p-4 rounded-xl bg-slate-50 border border-slate-100 text-xs sm:text-sm text-slate-800 space-y-1">
              <span className="font-bold text-slate-900 block">
                Secure Credential Location & Family Instructions:
              </span>
              <p className="text-slate-700 leading-relaxed font-medium">
                {item.instruction}
              </p>
            </div>
          </div>
        ))}
      </div>

      <SectionFooter
        rememberText="The physical sealed envelope labeled 'EMERGENCY DIGITAL KIT' is stored in the master bedroom safe (Folder #7). It contains the emergency recovery kit for our password manager."
        nextSectionId="checklist"
        nextSectionLabel="Family Checklist"
      />
    </div>
  );
};
