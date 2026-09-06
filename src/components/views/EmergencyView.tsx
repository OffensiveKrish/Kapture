import React, { useState } from "react";
import {
  AlertTriangle,
  Clock,
  HeartPulse,
  ShieldAlert,
  Search,
  FileText,
  UserX,
  HelpCircle,
  PhoneCall,
  Check,
  ChevronRight,
  Info
} from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { WhatsAppShareModal } from "../emergency/WhatsAppShareModal";
import { Share2, Phone } from "lucide-react";

export const EmergencyView: React.FC = () => {
  const { data, toggleEmergencyStep, setActiveSection } = useFamilyData();
  const [selectedScenarioId, setSelectedScenarioId] = useState<string>("em-6"); // Default to bereavement scenario for easy inspection
  const [whatsAppModalOpen, setWhatsAppModalOpen] = useState(false);

  const selectedScenario = data.emergencyScenarios.find((s) => s.id === selectedScenarioId) || data.emergencyScenarios[0];

  const getScenarioIcon = (iconName: string) => {
    switch (iconName) {
      case "Clock":
        return <Clock className="w-5 h-5 text-amber-600" />;
      case "HeartPulse":
        return <HeartPulse className="w-5 h-5 text-rose-600" />;
      case "ShieldAlert":
        return <ShieldAlert className="w-5 h-5 text-indigo-600" />;
      case "Search":
        return <Search className="w-5 h-5 text-blue-600" />;
      case "FileText":
        return <FileText className="w-5 h-5 text-emerald-600" />;
      case "UserX":
        return <UserX className="w-5 h-5 text-rose-700" />;
      default:
        return <HelpCircle className="w-5 h-5 text-purple-600" />;
    }
  };

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="2. 🚨 Emergency Guide"
        subtitle="Step-by-step action blueprints for immediate peace of mind during urgent situations"
        icon={<AlertTriangle className="w-7 h-7 text-rose-600" />}
        badge="Critical Action Hub"
      />

      {/* Prominent Header Banner */}
      <div className="p-6 sm:p-8 rounded-3xl bg-rose-50 border-2 border-rose-300 text-rose-950 shadow-sm space-y-3">
        <div className="flex items-center space-x-2">
          <span className="px-3 py-1 bg-rose-600 text-white font-black text-xs uppercase tracking-wider rounded-lg shadow-sm">
            🚨 WHAT SHOULD I DO?
          </span>
          <span className="text-xs font-semibold text-rose-800">
            Select your situation below for an immediate step-by-step action plan
          </span>
        </div>
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <h2 className="text-2xl sm:text-3xl font-extrabold text-slate-900">
            Why are you accessing this guide today?
          </h2>
          <button
            type="button"
            onClick={() => setWhatsAppModalOpen(true)}
            className="inline-flex items-center gap-2 px-4 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-xs rounded-xl shadow transition-colors cursor-pointer shrink-0"
          >
            <Share2 className="w-4 h-4" />
            <span>Share Cards via WhatsApp</span>
          </button>
        </div>
        <p className="text-sm sm:text-base text-slate-700 max-w-3xl leading-relaxed">
          Take a slow, deep breath. Nothing in family finances needs to be solved in the next 10 minutes. Everything is written down right here, so you do not have to guess.
        </p>
      </div>

      {/* 7 Crisis Scenario Selector Cards (from prompt) */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-3.5">
        {data.emergencyScenarios.map((scenario) => {
          const isSelected = scenario.id === selectedScenarioId;
          const completedCount = scenario.steps.filter((st) => st.completed).length;
          const totalCount = scenario.steps.length;

          return (
            <button
              key={scenario.id}
              onClick={() => setSelectedScenarioId(scenario.id)}
              className={`text-left p-4 rounded-2xl border-2 transition-all flex flex-col justify-between ${
                isSelected
                  ? "bg-white border-rose-600 shadow-md ring-2 ring-rose-600/20"
                  : "bg-slate-50/70 border-slate-200 hover:border-slate-300 hover:bg-white"
              }`}
            >
              <div className="space-y-2">
                <div className="flex items-center justify-between">
                  <div className="p-2 rounded-xl bg-white border border-slate-200/80 shadow-xs">
                    {getScenarioIcon(scenario.iconName)}
                  </div>
                  <span className="text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded bg-slate-100 text-slate-600">
                    {scenario.badge}
                  </span>
                </div>
                <h3 className="font-bold text-slate-900 text-sm leading-snug">
                  {scenario.title}
                </h3>
              </div>
              <div className="mt-4 pt-2 border-t border-slate-100 flex items-center justify-between text-xs">
                <span className="text-slate-500 font-medium">
                  {completedCount}/{totalCount} steps done
                </span>
                <ChevronRight className={`w-4 h-4 ${isSelected ? "text-rose-600" : "text-slate-400"}`} />
              </div>
            </button>
          );
        })}
      </div>

      {/* Active Scenario Detailed Action Plan */}
      <div className="bg-white rounded-3xl border-2 border-slate-200 p-6 sm:p-10 shadow-sm space-y-8">
        {/* Scenario Header */}
        <div className="border-b border-slate-100 pb-6 space-y-3">
          <div className="flex flex-wrap items-center gap-2">
            <span className="px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wider bg-rose-100 text-rose-800 border border-rose-200">
              Active Action Blueprint
            </span>
            <span className="text-xs text-slate-500 font-medium">
              • {selectedScenario.badge}
            </span>
          </div>
          <h2 className="text-2xl sm:text-3xl font-extrabold text-slate-900">
            {selectedScenario.title}
          </h2>
          <p className="text-base text-slate-600 leading-relaxed">
            {selectedScenario.subtitle}
          </p>

          {/* Urgent Guidance Alert */}
          <div className="p-4 rounded-2xl bg-amber-50 border border-amber-200 text-amber-900 text-sm flex items-start space-x-3">
            <Info className="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
            <div className="space-y-1">
              <span className="font-bold block">Immediate Advice:</span>
              <span className="leading-relaxed">{selectedScenario.urgentGuidance}</span>
            </div>
          </div>
        </div>

        {/* Step-by-Step Interactive Checklist */}
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <h3 className="text-lg font-bold text-slate-900">
              Step-by-Step Action Checklist
            </h3>
            <span className="text-xs text-slate-500 italic">
              Click checkboxes to record your progress
            </span>
          </div>

          <div className="space-y-3">
            {selectedScenario.steps.map((st) => {
              const isDone = !!st.completed;
              return (
                <div
                  key={st.stepNumber}
                  onClick={() => toggleEmergencyStep(selectedScenario.id, st.stepNumber)}
                  className={`cursor-pointer p-4 sm:p-5 rounded-2xl border transition-all flex items-start space-x-4 ${
                    isDone
                      ? "bg-emerald-50/70 border-emerald-300 text-slate-800"
                      : "bg-slate-50/70 hover:bg-slate-50 border-slate-200 text-slate-900"
                  }`}
                >
                  <button
                    type="button"
                    className={`flex h-7 w-7 shrink-0 items-center justify-center rounded-lg border transition-colors mt-0.5 ${
                      isDone
                        ? "bg-emerald-600 border-emerald-600 text-white"
                        : "border-slate-300 bg-white"
                    }`}
                  >
                    {isDone ? <Check className="w-4 h-4" /> : <span className="text-xs font-bold text-slate-500">{st.stepNumber}</span>}
                  </button>
                  <div className="space-y-1 flex-1">
                    <div className="flex items-center justify-between">
                      <h4 className={`font-bold text-base ${isDone ? "line-through text-slate-500" : "text-slate-900"}`}>
                        Step {st.stepNumber}: {st.title}
                      </h4>
                      {isDone && (
                        <span className="text-xs text-emerald-700 font-semibold bg-emerald-100 px-2 py-0.5 rounded">
                          Done
                        </span>
                      )}
                    </div>
                    <p className={`text-sm leading-relaxed ${isDone ? "text-slate-500" : "text-slate-600"}`}>
                      {st.detail}
                    </p>
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        {/* 2 Critical Panels: Contacts to Call & Key Documents Required */}
        <div className="grid md:grid-cols-2 gap-6 pt-4 border-t border-slate-100">
          {/* Contacts to Call */}
          <div className="space-y-3">
            <h4 className="text-sm font-bold uppercase tracking-wider text-slate-500 flex items-center space-x-2">
              <PhoneCall className="w-4 h-4 text-emerald-600" />
              <span>Critical Contacts to Call for this Situation</span>
            </h4>
            <div className="space-y-2.5">
              {selectedScenario.criticalContactsToCall.map((c, i) => (
                <div key={i} className="p-3.5 rounded-xl bg-slate-50 border border-slate-200 flex items-center justify-between">
                  <div>
                    <div className="font-bold text-slate-900 text-sm">{c.name}</div>
                    <div className="text-xs text-slate-500">{c.role}</div>
                  </div>
                  <a
                    href={`tel:${c.phone}`}
                    className="inline-flex items-center space-x-1 px-3 py-1.5 rounded-lg bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-xs shadow-xs"
                  >
                    <PhoneCall className="w-3.5 h-3.5" />
                    <span>{c.phone}</span>
                  </a>
                </div>
              ))}
            </div>
          </div>

          {/* Key Documents Required */}
          <div className="space-y-3">
            <h4 className="text-sm font-bold uppercase tracking-wider text-slate-500 flex items-center space-x-2">
              <FileText className="w-4 h-4 text-blue-600" />
              <span>Documents to Have Ready</span>
            </h4>
            <div className="space-y-2">
              {selectedScenario.keyDocumentsRequired.map((doc, i) => (
                <div key={i} className="p-3 rounded-xl bg-slate-50 border border-slate-200 text-xs sm:text-sm text-slate-800 flex items-center space-x-2">
                  <div className="w-2 h-2 rounded-full bg-blue-500 shrink-0" />
                  <span>{doc}</span>
                </div>
              ))}
              <button
                onClick={() => {
                  setActiveSection("documents");
                  window.scrollTo({ top: 0, behavior: "smooth" });
                }}
                className="text-xs text-blue-600 font-semibold hover:underline inline-block pt-1"
              >
                Go to Document Center (Section 15) to check physical locations →
              </button>
            </div>
          </div>
        </div>

        {/* 7-Phase Bereavement Settlement Roadmap (Only for em-6) */}
        {selectedScenario.id === "em-6" && (
          <div className="space-y-4 pt-6 border-t border-slate-100">
            <div className="flex items-center gap-2">
              <span className="px-3 py-1 bg-indigo-100 text-indigo-800 rounded-full text-xs font-bold uppercase tracking-wider">
                Full 7-Phase Roadmap
              </span>
              <h4 className="text-base font-bold text-slate-900">
                Chronological Bereavement Settlement Timeline
              </h4>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3 text-xs">
              <div className="p-4 rounded-2xl bg-amber-50/70 border border-amber-200 space-y-1">
                <span className="font-extrabold text-amber-800 uppercase tracking-wide block">Phase 1: Days 1–3</span>
                <strong className="text-slate-900 font-bold block text-sm">Death Certificates</strong>
                <p className="text-slate-600 leading-relaxed">
                  Obtain medical certificate of death from hospital. Apply for 10–15 original copies of official Death Certificate at Municipal Ward Office (BBMP).
                </p>
              </div>

              <div className="p-4 rounded-2xl bg-slate-50 border border-slate-200 space-y-1">
                <span className="font-extrabold text-indigo-700 uppercase tracking-wide block">Phase 2: Week 1</span>
                <strong className="text-slate-900 font-bold block text-sm">Employer &amp; Loans</strong>
                <p className="text-slate-600 leading-relaxed">
                  Notify employer HR for PF &amp; Gratuity claim. Inform HDFC Home Loan officer to trigger Loan Protection Term Cover (clears balance).
                </p>
              </div>

              <div className="p-4 rounded-2xl bg-slate-50 border border-slate-200 space-y-1">
                <span className="font-extrabold text-indigo-700 uppercase tracking-wide block">Phase 3: Week 2</span>
                <strong className="text-slate-900 font-bold block text-sm">Legal Heir Certificate</strong>
                <p className="text-slate-600 leading-relaxed">
                  Apply for Legal Heir (Varisu) Certificate at local Tehsildar / Taluk office through Adv. N. Raman. Essential for immovable property.
                </p>
              </div>

              <div className="p-4 rounded-2xl bg-slate-50 border border-slate-200 space-y-1">
                <span className="font-extrabold text-indigo-700 uppercase tracking-wide block">Phase 4: Month 1</span>
                <strong className="text-slate-900 font-bold block text-sm">Bank Transmissions</strong>
                <p className="text-slate-600 leading-relaxed">
                  Operate SBI Joint Account under survivor rights. Submit Form DA-2 for single accounts (HDFC) to release funds directly to nominee.
                </p>
              </div>

              <div className="p-4 rounded-2xl bg-slate-50 border border-slate-200 space-y-1">
                <span className="font-extrabold text-indigo-700 uppercase tracking-wide block">Phase 5: Months 2–3</span>
                <strong className="text-slate-900 font-bold block text-sm">Demat &amp; Mutual Funds</strong>
                <p className="text-slate-600 leading-relaxed">
                  Submit CDSL/NSDL Transmission Form 7 to Zerodha. Submit CAMS &amp; KFintech nominee transmission requests for mutual funds.
                </p>
              </div>

              <div className="p-4 rounded-2xl bg-slate-50 border border-slate-200 space-y-1">
                <span className="font-extrabold text-indigo-700 uppercase tracking-wide block">Phase 6: Months 3–6</span>
                <strong className="text-slate-900 font-bold block text-sm">Insurance Payout &amp; Khata</strong>
                <p className="text-slate-600 leading-relaxed">
                  Collect life insurance payouts (HDFC Life &amp; LIC). Apply for BBMP Khata mutation of apartment into legal heirs&apos; names.
                </p>
              </div>
            </div>

            {/* Direct Helplines */}
            <div className="p-4 rounded-2xl bg-slate-900 text-white space-y-2 text-xs">
              <span className="font-bold text-slate-300 uppercase tracking-wider flex items-center gap-1.5">
                <Phone className="w-4 h-4 text-emerald-400" />
                <span>Direct Institutional Death Claim Priority Numbers</span>
              </span>
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 pt-1">
                <div>
                  <span className="text-slate-400 block text-[11px]">HDFC Life Priority</span>
                  <a href="tel:1800227227" className="font-bold text-white hover:text-emerald-400">1800 227 227</a>
                </div>
                <div>
                  <span className="text-slate-400 block text-[11px]">LIC Death Claims</span>
                  <a href="tel:1800334433" className="font-bold text-white hover:text-emerald-400">1800 33 4433</a>
                </div>
                <div>
                  <span className="text-slate-400 block text-[11px]">SBI Claims Desk</span>
                  <a href="tel:18001234" className="font-bold text-white hover:text-emerald-400">1800 1234</a>
                </div>
                <div>
                  <span className="text-slate-400 block text-[11px]">EPFO National Helpdesk</span>
                  <a href="tel:1800115446" className="font-bold text-white hover:text-emerald-400">1800 115 446</a>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* Legal Disclaimer Required by Prompt */}
        <div className="p-5 rounded-2xl bg-slate-100 border border-slate-200 text-xs text-slate-600 space-y-1">
          <span className="font-bold text-slate-800 uppercase tracking-wide block">
            Important Legal &amp; Statutory Notice:
          </span>
          <p className="leading-relaxed">
            This guide provides organizational assistance, educational context, and step-by-step guidance for your family.
            Legal ownership, succession, claims, account transmission, and account closure must follow the applicable institution&apos;s official process and applicable statutory laws.
          </p>
        </div>
      </div>

      <WhatsAppShareModal isOpen={whatsAppModalOpen} onClose={() => setWhatsAppModalOpen(false)} />

      {/* Section Footer */}
      <SectionFooter
        rememberText="In any sudden crisis, always prioritize family safety, calm communication, and contacting our trusted advisors (CA Ramesh Iyer & Adv. N. Raman) before taking hurried financial actions."
        nextSectionId="family_info"
        nextSectionLabel="Family Information"
      />
    </div>
  );
};
