import React from "react";
import { BookOpen, Heart, Scale, Phone, ShieldCheck, Calendar, User } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";

export const InstructionsView: React.FC = () => {
  const { data } = useFamilyData();
  const inst = data.instructions;

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="21. 📖 Important Instructions & Wishes"
        subtitle="Personal guidance, registered will details, and special wishes from the family head"
        icon={<BookOpen className="w-7 h-7 text-emerald-700" />}
      />

      {/* Prominent Quote Required by Prompt */}
      <div className="p-8 sm:p-10 rounded-3xl bg-gradient-to-r from-emerald-800 to-teal-900 text-white shadow-lg space-y-4 text-center">
        <Heart className="w-10 h-10 text-emerald-300 mx-auto" />
        <h2 className="text-2xl sm:text-3xl font-extrabold max-w-2xl mx-auto leading-relaxed">
          "You don't need to remember everything. This guide is here so your family doesn't have to guess."
        </h2>
        <div className="pt-3 flex flex-wrap items-center justify-center gap-6 text-xs text-emerald-200">
          <span><strong>Last reviewed:</strong> {data.meta.lastUpdated}</span>
          <span><strong>Next review:</strong> {data.meta.nextReview}</span>
          <span><strong>Information owner:</strong> {data.meta.informationOwner}</span>
        </div>
      </div>

      {/* Personal Message Card */}
      <div className="p-6 sm:p-8 rounded-3xl bg-white border border-slate-200 shadow-sm space-y-3">
        <h3 className="text-xl font-bold text-slate-900 flex items-center space-x-2">
          <Heart className="w-5 h-5 text-rose-500" />
          <span>A Personal Message to My Family</span>
        </h3>
        <p className="text-base text-slate-700 leading-relaxed italic bg-slate-50 p-5 rounded-2xl border border-slate-100">
          "{inst.personalMessage}"
        </p>
      </div>

      {/* Will & Succession Details */}
      <div className="p-6 sm:p-8 rounded-3xl bg-white border border-slate-200 shadow-sm space-y-4">
        <div className="flex items-center space-x-2">
          <Scale className="w-5 h-5 text-indigo-600" />
          <h3 className="text-xl font-bold text-slate-900">
            Registered Last Will & Testament
          </h3>
        </div>

        <div className="grid md:grid-cols-2 gap-4 text-xs sm:text-sm">
          <div className="p-4 rounded-xl bg-slate-50 border border-slate-100 space-y-1">
            <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block">
              Registration & Status
            </span>
            <p className="font-bold text-slate-900">
              {inst.willDetails.registered ? "✓ Registered Legal Will" : "Unregistered"}
            </p>
            <p className="text-xs text-slate-600">Location: {inst.willDetails.location}</p>
          </div>

          <div className="p-4 rounded-xl bg-slate-50 border border-slate-100 space-y-1">
            <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400 block">
              Appointed Executor & Legal Counsel
            </span>
            <p className="font-bold text-slate-900">{inst.willDetails.executorName}</p>
            <p className="text-xs text-slate-600">Counsel: {inst.willDetails.lawyerContact}</p>
          </div>
        </div>
      </div>

      {/* Special Wishes / Funeral Rites */}
      <div className="p-6 sm:p-8 rounded-3xl bg-white border border-slate-200 shadow-sm space-y-3">
        <h3 className="text-lg font-bold text-slate-900">
          Personal Wishes & Organ Donation
        </h3>
        <p className="text-sm text-slate-700 leading-relaxed bg-slate-50 p-4 rounded-xl border border-slate-100">
          {inst.funeralRitesWishes}
        </p>
      </div>

      {/* Trusted Advisors Grid */}
      <div className="space-y-4">
        <h3 className="text-lg font-bold text-slate-900">
          Trusted Advisors You Can Lean On
        </h3>
        <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
          {inst.trustedAdvisors.map((adv, idx) => (
            <div key={idx} className="p-4 rounded-2xl bg-white border border-slate-200 shadow-sm space-y-2">
              <div className="font-bold text-slate-900 text-base">{adv.name}</div>
              <div className="text-xs text-emerald-700 font-semibold">{adv.role}</div>
              <a
                href={`tel:${adv.phone}`}
                className="inline-flex items-center space-x-1 text-xs text-slate-700 font-bold bg-slate-100 px-2.5 py-1 rounded-lg hover:bg-slate-200 transition-colors"
              >
                <Phone className="w-3 h-3 text-emerald-600" />
                <span>{adv.phone}</span>
              </a>
            </div>
          ))}
        </div>
      </div>

      <SectionFooter
        rememberText="Support each other, remain calm, and never feel pressured to make hurried financial decisions. Everything is in order."
        nextSectionId="settings"
        nextSectionLabel="Settings & Data Management"
      />
    </div>
  );
};
