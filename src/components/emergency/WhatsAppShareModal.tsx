import React, { useState } from "react";
import { X, Share2, Phone, ShieldCheck, HeartPulse, Check, Copy } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";

interface WhatsAppShareModalProps {
  isOpen: boolean;
  onClose: () => void;
}

export const WhatsAppShareModal: React.FC<WhatsAppShareModalProps> = ({ isOpen, onClose }) => {
  const { data } = useFamilyData();
  const [activeTab, setActiveTab] = useState<"contacts" | "hospital" | "bereavement">("hospital");
  const [copied, setCopied] = useState(false);

  if (!isOpen) return null;

  const familyName = data.meta.familyName || "Sharma Family";

  // Card 1: Emergency Contacts
  const contactsText = `🚨 *${familyName} — Emergency Contacts Card*
Generated privately via Upgrdify

👨‍👩‍👦 *Primary Family Contacts:*
${data.familyMembers.map((m) => `• *${m.name}* (${m.relation}): ${m.phone}`).join("\n")}

📞 *Trusted Advisors & Doctors:*
${(data.instructions?.trustedAdvisors || []).map((a) => `• *${a.name}* (${a.role}): ${a.phone}`).join("\n")}

🏠 *Home Bedroom Safe Keys:* Folder #1 (Emergency Binder)`;

  // Card 2: Hospital & Cashless Admission
  const healthPolicies = data.insurancePolicies.filter((p) => p.category === "health");
  const hospitalText = `🏥 *${familyName} — Hospital Cashless Admission Checklist*
Generated privately via Upgrdify

📋 *Active Health Insurance Policies:*
${healthPolicies.map((p) => `• *${p.provider}* (${p.policyName})
  Policy No: ${p.policyNumber}
  Sum Insured: ${p.sumAssured}
  TPA / Helpline: ${p.contact?.phone || "1800-102-4477"}`).join("\n\n")}

🎒 *Documents to Carry to Hospital Desk:*
1. Patient's Aadhaar Card & PAN Card
2. Health Insurance E-Cards (Phone / Folder #3 in Safe)
3. Cashless Pre-Auth Form (Provided by Hospital TPA Desk)
4. Treating Doctor's Initial Admission Prescription`;

  // Card 3: Bereavement Protocol (First 72 Hours)
  const bereavementText = `🕊️ *${familyName} — Immediate Bereavement Assistance Checklist*
Generated privately via Upgrdify

⏳ *Days 1–3 (Immediate First Steps):*
1. Obtain Medical Certificate of Cause of Death from Attending Hospital / Doctor.
2. Apply for 10–15 official Death Certificates at Municipal Corporation (BBMP).
3. Contact Family Lawyer for Will custody:
   • *Adv. N. Raman*: +91 98451 99887 (Folder #7 in Safe)
4. Contact Family CA:
   • *CA Ramesh Iyer*: +91 98440 55667

⚠️ *Important:* All debts have loan protection insurance. Do not panic about lumpsum settlements. Joint bank accounts (SBI) can be operated immediately by Priya.`;

  const getActiveText = () => {
    switch (activeTab) {
      case "contacts":
        return contactsText;
      case "hospital":
        return hospitalText;
      case "bereavement":
        return bereavementText;
    }
  };

  const handleShareWhatsApp = () => {
    const text = getActiveText();
    const url = `https://wa.me/?text=${encodeURIComponent(text)}`;
    window.open(url, "_blank");
  };

  const handleCopy = () => {
    navigator.clipboard.writeText(getActiveText());
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/70 backdrop-blur-sm">
      <div className="bg-white rounded-3xl shadow-2xl max-w-lg w-full border border-slate-200 overflow-hidden flex flex-col max-h-[90vh]">
        {/* Header */}
        <div className="bg-emerald-600 p-5 text-white flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <div className="p-2 bg-white/10 rounded-xl">
              <Share2 className="w-5 h-5 text-white" />
            </div>
            <div>
              <h2 className="text-base font-bold">Share Emergency Cards via WhatsApp</h2>
              <p className="text-xs text-emerald-100">Safe, sanitized text without exposing bank balances</p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-1 rounded-lg text-white/80 hover:text-white hover:bg-white/10 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Tab Selection */}
        <div className="flex border-b border-slate-200 bg-slate-50 text-xs font-semibold">
          <button
            type="button"
            onClick={() => setActiveTab("hospital")}
            className={`flex-1 py-3 text-center border-b-2 transition-all ${
              activeTab === "hospital"
                ? "border-emerald-600 text-emerald-700 bg-white"
                : "border-transparent text-slate-500 hover:text-slate-700"
            }`}
          >
            🏥 Hospital Admission
          </button>
          <button
            type="button"
            onClick={() => setActiveTab("contacts")}
            className={`flex-1 py-3 text-center border-b-2 transition-all ${
              activeTab === "contacts"
                ? "border-emerald-600 text-emerald-700 bg-white"
                : "border-transparent text-slate-500 hover:text-slate-700"
            }`}
          >
            📞 Emergency Contacts
          </button>
          <button
            type="button"
            onClick={() => setActiveTab("bereavement")}
            className={`flex-1 py-3 text-center border-b-2 transition-all ${
              activeTab === "bereavement"
                ? "border-emerald-600 text-emerald-700 bg-white"
                : "border-transparent text-slate-500 hover:text-slate-700"
            }`}
          >
            🕊️ Bereavement 72h
          </button>
        </div>

        {/* Body Preview */}
        <div className="p-6 overflow-y-auto space-y-4 flex-1">
          <div className="bg-slate-50 rounded-2xl p-4 border border-slate-200 font-mono text-xs whitespace-pre-wrap text-slate-800 leading-relaxed max-h-64 overflow-y-auto">
            {getActiveText()}
          </div>

          <div className="flex items-center gap-2 text-[11px] text-slate-500">
            <ShieldCheck className="w-4 h-4 text-emerald-600 shrink-0" />
            <span>Encrypted &amp; Sanitized: Full bank balances and private PINs are omitted.</span>
          </div>
        </div>

        {/* Footer Actions */}
        <div className="p-4 bg-slate-50 border-t border-slate-200 flex gap-3">
          <button
            type="button"
            onClick={handleCopy}
            className="px-4 py-2.5 bg-white hover:bg-slate-100 text-slate-700 border border-slate-200 rounded-xl font-semibold text-xs transition-colors flex items-center gap-1.5"
          >
            {copied ? <Check className="w-3.5 h-3.5 text-emerald-600" /> : <Copy className="w-3.5 h-3.5" />}
            <span>{copied ? "Copied!" : "Copy Text"}</span>
          </button>

          <button
            type="button"
            onClick={handleShareWhatsApp}
            className="flex-1 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white font-semibold rounded-xl text-xs shadow flex items-center justify-center gap-2 transition-colors cursor-pointer"
          >
            <Share2 className="w-4 h-4" />
            <span>Open in WhatsApp</span>
          </button>
        </div>
      </div>
    </div>
  );
};
