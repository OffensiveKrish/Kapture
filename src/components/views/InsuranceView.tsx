import React, { useState } from "react";
import { Shield, HeartPulse, HelpCircle, ChevronDown, ChevronUp, ShieldAlert, PlusCircle, Pencil } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { useAuth } from "../../context/AuthContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { EditModal } from "../common/EditModal";
import { FormField, FormInput, FormSelect, FormTextarea } from "../common/FormFields";
import { useMasking } from "../../context/MaskingContext";
import { InsurancePolicy } from "../../types";

const emptyPolicy = (): InsurancePolicy => ({
  id: `ins-${Date.now()}`,
  category: "health",
  categoryLabel: "Health Insurance",
  provider: "",
  policyName: "",
  policyNumber: "",
  insuredPerson: "",
  sumAssured: "",
  premiumAmount: "",
  premiumFrequency: "Annual",
  renewalDate: "",
  nominee: "",
  claimInstructions: [],
  contact: { phone: "", email: "", website: "", tpaHelpDesk: "" },
  documents: [],
  physicalLocation: "",
});

const categoryLabels: Record<string, string> = {
  life: "Life / Term Insurance",
  health: "Health Insurance",
  motor: "Motor / Vehicle Insurance",
  other: "Other Insurance",
};

export const InsuranceView: React.FC = () => {
  const { data, updateData } = useFamilyData();
  const { isOwnerAuthenticated } = useAuth();
  const { maskCurrency, maskPolicyNumber } = useMasking();
  const [activeTab, setActiveTab] = useState<"all" | "life" | "health" | "motor">("all");
  const [expandedPolicyId, setExpandedPolicyId] = useState<string | null>(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<InsurancePolicy | null>(null);
  const [form, setForm] = useState<InsurancePolicy>(emptyPolicy());
  const [claimText, setClaimText] = useState("");
  const [docsText, setDocsText] = useState("");

  const filteredPolicies =
    activeTab === "all" ? data.insurancePolicies : data.insurancePolicies.filter((p) => p.category === activeTab);

  const openAdd = () => {
    setEditing(null);
    const p = emptyPolicy();
    setForm(p);
    setClaimText("");
    setDocsText("");
    setModalOpen(true);
  };

  const openEdit = (policy: InsurancePolicy) => {
    setEditing(policy);
    setForm({ ...policy, contact: { ...policy.contact } });
    setClaimText(policy.claimInstructions.join("\n"));
    setDocsText(policy.documents.join("\n"));
    setModalOpen(true);
  };

  const handleSave = () => {
    if (!form.provider.trim()) return alert("Provider / Insurer name is required.");
    const finalForm: InsurancePolicy = {
      ...form,
      categoryLabel: categoryLabels[form.category] || form.category,
      claimInstructions: claimText.split("\n").map((s) => s.trim()).filter(Boolean),
      documents: docsText.split("\n").map((s) => s.trim()).filter(Boolean),
    };
    updateData((prev) => ({
      ...prev,
      insurancePolicies: editing
        ? prev.insurancePolicies.map((p) => (p.id === editing.id ? finalForm : p))
        : [...prev.insurancePolicies, finalForm],
    }));
    setModalOpen(false);
  };

  const handleDelete = () => {
    if (!editing) return;
    if (!window.confirm(`Remove ${editing.provider} – ${editing.policyName}?`)) return;
    updateData((prev) => ({
      ...prev,
      insurancePolicies: prev.insurancePolicies.filter((p) => p.id !== editing.id),
    }));
    setModalOpen(false);
  };

  const setF = (field: keyof InsurancePolicy, value: string) =>
    setForm((f) => ({ ...f, [field]: value }));
  const setC = (field: keyof InsurancePolicy["contact"], value: string) =>
    setForm((f) => ({ ...f, contact: { ...f.contact, [field]: value } }));

  return (
    <div className="space-y-8 animate-fadeIn">
      <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-4 pb-6 mb-6 border-b border-slate-200">
        <SectionHeader
          title="7. 🛡 Insurance Policies"
          subtitle="Life cover, family health mediclaim, and comprehensive motor protection"
          sectionKey="insurance"
          icon={<Shield className="w-7 h-7 text-teal-600" />}
        />
        {isOwnerAuthenticated && (
          <button
            onClick={openAdd}
            className="inline-flex items-center space-x-2 px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-bold shadow-sm transition-all shrink-0"
          >
            <PlusCircle className="w-4 h-4" />
            <span>Add Policy</span>
          </button>
        )}
      </div>

      {/* Educational Concept */}
      <div className="p-5 rounded-2xl bg-teal-50/70 border border-teal-200 text-slate-800 space-y-2">
        <h3 className="font-bold text-teal-950 text-base flex items-center space-x-2">
          <HelpCircle className="w-4 h-4 text-teal-700" />
          <span>What is Insurance? (In Simple Words)</span>
        </h3>
        <p className="text-sm text-slate-700 leading-relaxed">
          Insurance is a promise by an insurance company: we pay a small premium every year, and in return, if someone falls seriously ill, is hospitalized, meets with an accident, or passes away, the company pays a large sum of money so the family does not face financial ruin.
        </p>
      </div>

      {/* Filter Tabs */}
      <div className="flex items-center space-x-2 border-b border-slate-200 pb-3 overflow-x-auto">
        {[
          { id: "all", label: "All Policies" },
          { id: "life", label: "Life / Term / LIC" },
          { id: "health", label: "Health (Mediclaim)" },
          { id: "motor", label: "Motor Vehicle" },
        ].map((tab) => (
          <button
            key={tab.id}
            onClick={() => setActiveTab(tab.id as any)}
            className={`px-4 py-2 rounded-xl text-xs sm:text-sm font-semibold transition-all whitespace-nowrap ${
              activeTab === tab.id
                ? "bg-teal-700 text-white shadow-sm"
                : "bg-slate-100 text-slate-600 hover:bg-slate-200"
            }`}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {/* Policies List */}
      <div className="space-y-6">
        {filteredPolicies.map((policy) => {
          const isExpanded = expandedPolicyId === policy.id;
          const isHealth = policy.category === "health";

          return (
            <div
              key={policy.id}
              className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden hover:border-slate-300 transition-all"
            >
              {/* Policy Header */}
              <div className="p-6 sm:p-7 border-b border-slate-100 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div className="space-y-1">
                  <div className="flex items-center space-x-3">
                    <span className="text-xl sm:text-2xl font-black text-slate-900">{policy.provider}</span>
                    <span className="text-xs font-bold uppercase tracking-wider px-2.5 py-0.5 rounded-full bg-teal-50 text-teal-800 border border-teal-200">
                      {policy.categoryLabel}
                    </span>
                    {isOwnerAuthenticated && (
                      <button
                        onClick={() => openEdit(policy)}
                        className="p-1.5 rounded-lg text-slate-400 hover:text-emerald-700 hover:bg-emerald-50 transition-all"
                        title="Edit policy"
                      >
                        <Pencil className="w-4 h-4" />
                      </button>
                    )}
                  </div>
                  <p className="text-sm font-semibold text-slate-700">{policy.policyName}</p>
                  <p className="text-xs text-slate-500 font-mono">
                    Policy No: {maskPolicyNumber(policy.policyNumber)} • Insured: {policy.insuredPerson}
                  </p>
                </div>

                <div className="flex flex-col sm:items-end">
                  <span className="text-xs text-slate-500 uppercase tracking-wider font-semibold">Sum Assured / Coverage</span>
                  <span className="text-xl sm:text-2xl font-black text-teal-700">{maskCurrency(policy.sumAssured)}</span>
                  <span className="text-xs text-slate-500">
                    Premium: {maskCurrency(policy.premiumAmount)} ({policy.premiumFrequency})
                  </span>
                  <span className={`text-xs font-bold mt-1 ${policy.renewalDate.toLowerCase().includes("due") ? "text-rose-600" : "text-slate-600"}`}>
                    Renewal: {policy.renewalDate}
                  </span>
                </div>
              </div>

              {/* Quick Info Grid */}
              <div className="p-6 sm:p-7 grid grid-cols-1 md:grid-cols-3 gap-5 bg-slate-50/50 text-sm">
                <div>
                  <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-1">Registered Nominee</span>
                  <span className="font-semibold text-slate-900 block">{policy.nominee}</span>
                  <span className="text-xs text-emerald-700 font-medium">✓ Verified on Policy Records</span>
                </div>
                <div>
                  <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-1">Original Document Location</span>
                  <span className="text-xs font-semibold text-slate-800 block leading-snug">{policy.physicalLocation}</span>
                </div>
                <div>
                  <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-1">Emergency Helpline</span>
                  <span className="text-xs text-slate-900 font-bold block">{policy.contact.phone}</span>
                  <span className="text-[11px] text-slate-500 block">{policy.contact.email}</span>
                </div>
              </div>

              {/* Cashless Hospital Guide for Health Policies */}
              {isHealth && policy.tpaCashlessHospitalGuide && (
                <div className="px-6 sm:px-7 py-4 bg-rose-50/50 border-t border-rose-100 text-xs sm:text-sm text-slate-800 space-y-2">
                  <span className="font-bold text-rose-900 flex items-center space-x-1.5">
                    <HeartPulse className="w-4 h-4 text-rose-600" />
                    <span>Immediate Hospitalization Guide (Cashless TPA):</span>
                  </span>
                  <div className="space-y-1 pl-1 text-slate-700">
                    {policy.tpaCashlessHospitalGuide.map((step, idx) => (
                      <p key={idx} className="leading-relaxed">{step}</p>
                    ))}
                  </div>
                </div>
              )}

              {/* Expandable Claim Instructions */}
              {policy.claimInstructions.length > 0 && (
                <div className="border-t border-slate-200 bg-slate-50/80 p-4 sm:px-7 sm:py-4">
                  <button
                    onClick={() => setExpandedPolicyId(isExpanded ? null : policy.id)}
                    className="w-full flex items-center justify-between font-bold text-sm text-teal-900 hover:text-teal-950 transition-colors"
                  >
                    <div className="flex items-center space-x-2">
                      <ShieldAlert className="w-5 h-5 text-teal-600" />
                      <span>If something happens, what should my family do?</span>
                    </div>
                    {isExpanded ? <ChevronUp className="w-5 h-5" /> : <ChevronDown className="w-5 h-5" />}
                  </button>

                  {isExpanded && (
                    <div className="mt-4 pt-4 border-t border-slate-200 space-y-2.5 animate-fadeIn">
                      {policy.claimInstructions.map((instruction, idx) => (
                        <div key={idx} className="flex items-start space-x-3 p-3 rounded-xl bg-white border border-slate-200 text-sm">
                          <span className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-teal-100 text-teal-800 font-bold text-xs">
                            {idx + 1}
                          </span>
                          <span className="text-slate-700 leading-relaxed">{instruction}</span>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>
          );
        })}

        {/* Empty state */}
        {filteredPolicies.length === 0 && (
          <div className="flex flex-col items-center justify-center py-16 border-2 border-dashed border-slate-200 rounded-2xl text-slate-400 space-y-3">
            <Shield className="w-10 h-10" />
            <p className="text-sm font-medium">No insurance policies in this category.</p>
            {isOwnerAuthenticated && activeTab === "all" && (
              <button onClick={openAdd} className="text-emerald-700 text-sm font-bold hover:underline">
                + Add your first insurance policy
              </button>
            )}
          </div>
        )}
      </div>

      <SectionFooter
        rememberText="In any medical emergency, show the health insurance e-card at the hospital desk for immediate cashless treatment."
        nextSectionId="investments"
        nextSectionLabel="Investments & Demat"
      />

      {/* Edit / Add Modal */}
      <EditModal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        onSave={handleSave}
        title={editing ? "Edit Insurance Policy" : "Add Insurance Policy"}
        subtitle="Life, health, motor — record all policies for family reference"
        saveLabel={editing ? "Save Changes" : "Add Policy"}
        onDelete={editing ? handleDelete : undefined}
        deleteLabel="Remove Policy"
      >
        <FormField label="Insurance Category">
          <FormSelect
            value={form.category}
            onChange={(e) => setF("category", e.target.value)}
            options={[
              { value: "life", label: "Life / Term Insurance" },
              { value: "health", label: "Health / Mediclaim" },
              { value: "motor", label: "Motor / Vehicle Insurance" },
              { value: "other", label: "Other Insurance" },
            ]}
          />
        </FormField>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Insurance Provider" required>
            <FormInput value={form.provider} onChange={(e) => setF("provider", e.target.value)} placeholder="LIC / Star Health / HDFC Life" />
          </FormField>
          <FormField label="Policy Name">
            <FormInput value={form.policyName} onChange={(e) => setF("policyName", e.target.value)} placeholder="Jeevan Anand / Family Floater" />
          </FormField>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Policy Number">
            <FormInput value={form.policyNumber} onChange={(e) => setF("policyNumber", e.target.value)} placeholder="123456789" />
          </FormField>
          <FormField label="Insured Person">
            <FormInput value={form.insuredPerson} onChange={(e) => setF("insuredPerson", e.target.value)} placeholder="Rajesh Sharma" />
          </FormField>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Sum Assured / Coverage">
            <FormInput value={form.sumAssured} onChange={(e) => setF("sumAssured", e.target.value)} placeholder="₹1,00,00,000" />
          </FormField>
          <FormField label="Premium Amount">
            <FormInput value={form.premiumAmount} onChange={(e) => setF("premiumAmount", e.target.value)} placeholder="₹25,000" />
          </FormField>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Premium Frequency">
            <FormSelect
              value={form.premiumFrequency}
              onChange={(e) => setF("premiumFrequency", e.target.value)}
              options={[
                { value: "Annual", label: "Annual" },
                { value: "Half-Yearly", label: "Half-Yearly" },
                { value: "Monthly", label: "Monthly" },
              ]}
            />
          </FormField>
          <FormField label="Next Renewal Date">
            <FormInput value={form.renewalDate} onChange={(e) => setF("renewalDate", e.target.value)} placeholder="15 Nov 2025" />
          </FormField>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Nominee Name">
            <FormInput value={form.nominee} onChange={(e) => setF("nominee", e.target.value)} placeholder="Priya Sharma" />
          </FormField>
          <FormField label="Physical Document Location">
            <FormInput value={form.physicalLocation} onChange={(e) => setF("physicalLocation", e.target.value)} placeholder="Blue folder, top shelf of safe" />
          </FormField>
        </div>

        <FormField label="Helpline Phone">
          <FormInput value={form.contact.phone} onChange={(e) => setC("phone", e.target.value)} placeholder="1800-200-7727" />
        </FormField>

        <FormField label="Claim Instructions for Family" hint="Enter one step per line">
          <FormTextarea
            value={claimText}
            onChange={(e) => setClaimText(e.target.value)}
            rows={4}
            placeholder={"Call the helpline immediately.\nSubmit claim form with policy number.\nProvide death certificate / discharge summary."}
          />
        </FormField>

        <FormField label="Required Documents (one per line)">
          <FormTextarea
            value={docsText}
            onChange={(e) => setDocsText(e.target.value)}
            rows={3}
            placeholder={"Policy Bond (Original)\nNominee ID Proof\nDeath Certificate"}
          />
        </FormField>
      </EditModal>
    </div>
  );
};
