import React, { useState } from "react";
import {
  Scale,
  FileCheck,
  Users,
  HeartHandshake,
  AlertTriangle,
  Phone,
  MapPin,
  CheckCircle2,
  FileText,
  Save,
  Info,
  Shield,
  BookOpen,
} from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { SuccessionDetails } from "../../types";

export const SuccessionView: React.FC = () => {
  const { data, updateData } = useFamilyData();
  const succession: SuccessionDetails = data.successionDetails || {
    willDetails: {
      hasWill: true,
      isRegistered: true,
      registrationNumber: "Doc No. 618 / Book 3 / 2024",
      subRegistrarOffice: "Sub-Registrar Office, Indiranagar, Bengaluru",
      registrationDate: "14th October 2024",
      advocateName: "Adv. N. Raman (Senior Advocate)",
      advocatePhone: "+91 98451 99887",
      originalLocation: "Folder #7 in Master Bedroom Safe",
      witnesses: ["Dr. Sunita Kulkarni", "Mr. Arvind Rao"],
    },
    executor: {
      name: "Priya Sharma & Adv. N. Raman",
      relationship: "Spouse & Estate Counsel",
      phone: "+91 98451 99887",
      email: "raman.legal@blrbar.org",
      address: "Indiranagar, Bengaluru",
    },
    legalHeirs: [],
    letterToFamily: {
      title: "My Personal Letter & Guidance to Family",
      content: "Everything is organized for your security and peace of mind.",
      lastUpdated: new Date().toISOString().split("T")[0],
    },
    funeralWishes: {
      organDonation: true,
      preferredRites: "Simple, serene rites in accordance with traditional family values.",
      specialInstructions: "Organ donation pledge registered with NOTTO.",
    },
  };

  const [letterContent, setLetterContent] = useState(
    succession.letterToFamily?.content || ""
  );
  const [savedSuccess, setSavedSuccess] = useState(false);

  const handleSaveLetter = () => {
    updateData((prev) => ({
      ...prev,
      successionDetails: {
        ...(prev.successionDetails || succession),
        letterToFamily: {
          title: succession.letterToFamily?.title || "My Personal Letter to Family",
          content: letterContent,
          lastUpdated: new Date().toISOString().split("T")[0],
        },
      },
    }));
    setSavedSuccess(true);
    setTimeout(() => setSavedSuccess(false), 2500);
  };

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="24. ⚖️ Will & Succession Guide"
        subtitle="Estate planning, registered will custody, legal heir declarations, and personal letters"
        icon={<Scale className="w-7 h-7 text-indigo-600" />}
        badge="Legal & Estate"
      />

      {/* Supreme Court Nominee != Legal Heir Notice */}
      <div className="p-6 rounded-3xl bg-indigo-50 border-2 border-indigo-200 text-indigo-950 shadow-xs space-y-2">
        <div className="flex items-center gap-2">
          <span className="px-2.5 py-0.5 rounded-full text-[10px] font-extrabold uppercase tracking-wide bg-indigo-600 text-white">
            Crucial Indian Legal Principle
          </span>
          <span className="text-xs font-bold text-indigo-900">
            Supreme Court Jurisprudence: Nominee ≠ Legal Heir
          </span>
        </div>
        <h3 className="text-base font-bold text-slate-900">
          A Nominee is only a Trustee, NOT the Owner of the Asset
        </h3>
        <p className="text-xs text-slate-700 leading-relaxed">
          Under Indian law (upheld by Supreme Court in <em>Smt. Sarbati Devi vs Usha Devi</em> and subsequent rulings for bank accounts, demat accounts, and mutual funds), a <strong>Nominee</strong> is merely a fiduciary custodian appointed to receive proceeds quickly from the financial institution without dispute. The ultimate legal title and beneficial ownership belongs to the <strong>Legal Heirs</strong> specified in the deceased person&apos;s Will (or succession laws). Having an unambiguous registered Will ensures your exact wishes prevail without dispute.
        </p>
      </div>

      {/* Will Custody & Registration Card */}
      <div className="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-6">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-slate-100 pb-4">
          <div>
            <div className="flex items-center gap-2">
              <span className="px-3 py-1 bg-emerald-100 text-emerald-800 rounded-full text-xs font-bold flex items-center gap-1">
                <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600" />
                {succession.willDetails.isRegistered ? "Registered Will Executed" : "Unregistered Will"}
              </span>
              <span className="text-xs text-slate-500 font-mono">
                {succession.willDetails.registrationNumber}
              </span>
            </div>
            <h3 className="text-lg font-bold text-slate-900 mt-2">Will Custody &amp; Execution Details</h3>
          </div>
          <a
            href={`tel:${succession.willDetails.advocatePhone.replace(/\s+/g, "")}`}
            className="inline-flex items-center gap-2 px-4 py-2.5 bg-slate-900 hover:bg-slate-800 text-white font-semibold text-xs rounded-xl shadow transition-colors shrink-0"
          >
            <Phone className="w-3.5 h-3.5" />
            <span>Call Custodian Lawyer</span>
          </a>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5 text-xs">
          <div className="space-y-1 p-4 rounded-2xl bg-slate-50 border border-slate-200/80">
            <span className="text-slate-400 text-[11px] font-medium block">Sub-Registrar Office</span>
            <strong className="text-slate-800 font-bold text-sm block">
              {succession.willDetails.subRegistrarOffice}
            </strong>
            <span className="text-slate-500 text-[11px]">Registered: {succession.willDetails.registrationDate}</span>
          </div>

          <div className="space-y-1 p-4 rounded-2xl bg-slate-50 border border-slate-200/80">
            <span className="text-slate-400 text-[11px] font-medium block">Family Legal Counsel / Custodian</span>
            <strong className="text-slate-800 font-bold text-sm block">
              {succession.willDetails.advocateName}
            </strong>
            <span className="text-slate-500 text-[11px]">Phone: {succession.willDetails.advocatePhone}</span>
          </div>

          <div className="space-y-1 p-4 rounded-2xl bg-slate-50 border border-slate-200/80">
            <span className="text-slate-400 text-[11px] font-medium block">Designated Executor(s)</span>
            <strong className="text-slate-800 font-bold text-sm block">
              {succession.executor.name}
            </strong>
            <span className="text-slate-500 text-[11px]">Authority: Execute probate &amp; distribution</span>
          </div>
        </div>

        <div className="p-4 rounded-2xl bg-amber-50/70 border border-amber-200 flex items-start gap-3 text-xs text-amber-900">
          <MapPin className="w-4 h-4 text-amber-600 shrink-0 mt-0.5" />
          <div>
            <strong>Physical Will Storage Location:</strong>
            <p className="mt-0.5 text-slate-700">{succession.willDetails.originalLocation}</p>
          </div>
        </div>
      </div>

      {/* Class I Legal Heirs Declaration */}
      <div className="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-4">
        <h3 className="text-lg font-bold text-slate-900 flex items-center gap-2">
          <Users className="w-5 h-5 text-indigo-600" />
          <span>Class I Legal Heirs Declaration</span>
        </h3>
        <p className="text-xs text-slate-600">
          Under the Hindu Succession Act / Indian Succession Act, Class I heirs have the primary legal right of inheritance in the absence of a contradictory registered will.
        </p>

        <div className="overflow-x-auto">
          <table className="w-full text-xs text-left border-collapse">
            <thead>
              <tr className="border-b border-slate-200 bg-slate-50 text-slate-600 font-bold">
                <th className="p-3">Legal Heir Name</th>
                <th className="p-3">Relationship</th>
                <th className="p-3">Category</th>
                <th className="p-3">Share / Allocation</th>
                <th className="p-3">Key Asset Provision</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {succession.legalHeirs.map((heir) => (
                <tr key={heir.id} className="hover:bg-slate-50/70 transition-colors">
                  <td className="p-3 font-bold text-slate-900">{heir.name}</td>
                  <td className="p-3 text-slate-700">{heir.relation}</td>
                  <td className="p-3">
                    <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-indigo-50 text-indigo-700 border border-indigo-200">
                      {heir.category}
                    </span>
                  </td>
                  <td className="p-3 font-semibold text-emerald-700">{heir.sharePercentage || "-"}</td>
                  <td className="p-3 text-slate-500">{heir.notes || "-"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Letter to Family (Personal Message Editor) */}
      <div className="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-4">
        <div className="flex items-center justify-between">
          <div>
            <h3 className="text-lg font-bold text-slate-900 flex items-center gap-2">
              <FileText className="w-5 h-5 text-purple-600" />
              <span>Personal Letter &amp; Instructions to Family</span>
            </h3>
            <p className="text-xs text-slate-500 mt-0.5">
              Personal values, moral wishes, emotional guidance, and direct words from the information owner.
            </p>
          </div>
          <button
            type="button"
            onClick={handleSaveLetter}
            className="inline-flex items-center gap-1.5 px-4 py-2 bg-purple-600 hover:bg-purple-700 text-white font-semibold text-xs rounded-xl shadow transition-colors cursor-pointer shrink-0"
          >
            <Save className="w-3.5 h-3.5" />
            <span>Save Letter</span>
          </button>
        </div>

        {savedSuccess && (
          <div className="p-3 rounded-xl bg-emerald-50 border border-emerald-200 text-emerald-800 text-xs flex items-center gap-2">
            <CheckCircle2 className="w-4 h-4 text-emerald-600" />
            <span>Letter to family updated and encrypted successfully in local vault.</span>
          </div>
        )}

        <textarea
          rows={8}
          value={letterContent}
          onChange={(e) => setLetterContent(e.target.value)}
          placeholder="Write your personal message, advice on debt settlements, family unity, and life values..."
          className="w-full p-4 rounded-2xl bg-slate-50 border border-slate-200 text-sm text-slate-800 leading-relaxed focus:outline-none focus:ring-2 focus:ring-purple-500 font-sans"
        />
      </div>

      {/* Funeral Wishes & Organ Donation Directive */}
      <div className="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-4">
        <h3 className="text-lg font-bold text-slate-900 flex items-center gap-2">
          <HeartHandshake className="w-5 h-5 text-rose-600" />
          <span>Last Wishes &amp; Organ Donation Directive</span>
        </h3>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-xs">
          <div className="p-4 rounded-2xl bg-rose-50/60 border border-rose-200 space-y-2">
            <span className="font-bold text-rose-900 uppercase tracking-wide flex items-center gap-1">
              <CheckCircle2 className="w-4 h-4 text-rose-600" />
              <span>Organ Donation Pledge</span>
            </span>
            <p className="text-slate-700 leading-relaxed">
              {succession.funeralWishes.organDonation
                ? "Yes — The account holder has formally pledged organs under NOTTO (National Organ & Tissue Transplant Organisation). Inform doctors immediately at the hospital."
                : "No specific organ donation directive recorded."}
            </p>
          </div>

          <div className="p-4 rounded-2xl bg-slate-50 border border-slate-200 space-y-2">
            <span className="font-bold text-slate-800 uppercase tracking-wide flex items-center gap-1">
              <BookOpen className="w-4 h-4 text-slate-600" />
              <span>Funeral &amp; Memorial Wishes</span>
            </span>
            <p className="text-slate-700 leading-relaxed">
              {succession.funeralWishes.preferredRites} {succession.funeralWishes.specialInstructions}
            </p>
          </div>
        </div>
      </div>

      {/* Non-valid legal Will disclaimer */}
      <div className="p-5 rounded-3xl bg-slate-100 border border-slate-300 text-[11px] text-slate-600 space-y-1">
        <strong className="text-slate-900 block">⚠️ Legal Disclaimer Regarding Wills in India:</strong>
        <p className="leading-relaxed">
          Upgrdify provides an organization and record-keeping tool. It does NOT automatically generate or execute a legally binding will under the Indian Succession Act 1925. A legally enforceable will requires physical signature in the presence of at least two independent adult witnesses and is strongly recommended to be registered at the Sub-Registrar&apos;s office. Consult a certified advocate for estate drafting.
        </p>
      </div>

      <SectionFooter
        rememberText="Always keep a signed, certified copy of your Will with your family lawyer and the original copy in Folder #7 of your master home safe."
        nextSectionId="welcome"
        nextSectionLabel="Back to Home Dashboard"
      />
    </div>
  );
};
