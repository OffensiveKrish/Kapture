import React, { useState } from "react";
import { Landmark, ShieldCheck, ChevronDown, ChevronUp, HelpCircle, PlusCircle, Pencil } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { useAuth } from "../../context/AuthContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { StatusBadge } from "../common/StatusBadge";
import { EditModal } from "../common/EditModal";
import { FormField, FormInput, FormSelect, FormTextarea } from "../common/FormFields";
import { OwnerBanner } from "../common/OwnerBanner";
import { useMasking } from "../../context/MaskingContext";
import { BankAccount } from "../../types";

const emptyAccount = (): BankAccount => ({
  id: `ba-${Date.now()}`,
  bankName: "",
  accountType: "Savings",
  last4: "",
  holderName: "",
  branch: "",
  ifsc: "",
  nominee: "",
  nomineeStatus: "recorded",
  approxBalance: "",
  lastUpdated: new Date().toLocaleDateString("en-GB", { day: "2-digit", month: "short", year: "numeric" }),
  linkedDebitCardLast4: "",
  documents: [],
  contact: { phone: "", email: "", website: "", branchManager: "" },
  familyInstructions: [],
  whatShouldFamilyDo: [],
});

export const BankAccountsView: React.FC = () => {
  const { data, updateData } = useFamilyData();
  const { isOwnerAuthenticated } = useAuth();
  const { maskCurrency, maskPhone, maskEmail } = useMasking();
  const [expandedActionId, setExpandedActionId] = useState<string | null>(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<BankAccount | null>(null);
  const [form, setForm] = useState<BankAccount>(emptyAccount());
  const [instructionsText, setInstructionsText] = useState("");
  const [actionsText, setActionsText] = useState("");

  const openAdd = () => {
    const a = emptyAccount();
    setEditing(null);
    setForm(a);
    setInstructionsText("");
    setActionsText("");
    setModalOpen(true);
  };

  const openEdit = (acc: BankAccount) => {
    setEditing(acc);
    setForm({ ...acc, contact: { ...acc.contact } });
    setInstructionsText(acc.familyInstructions.join("\n"));
    setActionsText(acc.whatShouldFamilyDo.join("\n"));
    setModalOpen(true);
  };

  const handleSave = () => {
    if (!form.bankName.trim()) return alert("Bank name is required.");
    const finalForm: BankAccount = {
      ...form,
      familyInstructions: instructionsText.split("\n").map((s) => s.trim()).filter(Boolean),
      whatShouldFamilyDo: actionsText.split("\n").map((s) => s.trim()).filter(Boolean),
    };
    updateData((prev) => ({
      ...prev,
      bankAccounts: editing
        ? prev.bankAccounts.map((a) => (a.id === editing.id ? finalForm : a))
        : [...prev.bankAccounts, finalForm],
    }));
    setModalOpen(false);
  };

  const handleDelete = () => {
    if (!editing) return;
    if (!window.confirm(`Remove ${editing.bankName} account ending in ${editing.last4}?`)) return;
    updateData((prev) => ({
      ...prev,
      bankAccounts: prev.bankAccounts.filter((a) => a.id !== editing.id),
    }));
    setModalOpen(false);
  };

  const setF = (field: keyof BankAccount, value: string) =>
    setForm((f) => ({ ...f, [field]: value }));
  const setC = (field: keyof BankAccount["contact"], value: string) =>
    setForm((f) => ({ ...f, contact: { ...f.contact, [field]: value } }));

  return (
    <div className="space-y-8 animate-fadeIn">
      <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-4 pb-6 mb-6 border-b border-slate-200">
        <SectionHeader
          title="4. 🏦 Bank Accounts"
          subtitle="Where family funds, salary, and routine standing instructions reside"
          sectionKey="bank_accounts"
          icon={<Landmark className="w-7 h-7 text-emerald-600" />}
        />
        {isOwnerAuthenticated && (
          <button
            onClick={openAdd}
            className="inline-flex items-center space-x-2 px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-bold shadow-sm transition-all shrink-0"
          >
            <PlusCircle className="w-4 h-4" />
            <span>Add Account</span>
          </button>
        )}
      </div>

      <OwnerBanner />

      {/* Educational Callout */}
      <div className="p-5 rounded-2xl bg-emerald-50/70 border border-emerald-200 text-slate-800 space-y-2">
        <h3 className="font-bold text-emerald-950 text-base flex items-center space-x-2">
          <HelpCircle className="w-4 h-4 text-emerald-700" />
          <span>What is a Bank Account? (In Simple Words)</span>
        </h3>
        <p className="text-sm text-slate-700 leading-relaxed">
          A bank account is where family money is safely stored by regulated banks for daily living expenses, household groceries, utility bill payments, and receiving income. In an emergency, your family may need to access these accounts or present nominee proof to the branch.
        </p>
      </div>

      {/* Bank Account Cards List */}
      <div className="space-y-6">
        {data.bankAccounts.map((account) => {
          const isExpanded = expandedActionId === account.id;
          return (
            <div
              key={account.id}
              className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden hover:border-slate-300 transition-all"
            >
              {/* Account Card Header */}
              <div className="p-6 sm:p-7 border-b border-slate-100 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div className="space-y-1">
                  <div className="flex items-center space-x-3">
                    <span className="text-xl sm:text-2xl font-black text-slate-900">
                      {account.bankName}
                    </span>
                    <span className="text-xs font-bold uppercase tracking-wider px-2.5 py-0.5 rounded-full bg-slate-100 text-slate-700 border border-slate-200">
                      {account.accountType}
                    </span>
                    {isOwnerAuthenticated && (
                      <button
                        onClick={() => openEdit(account)}
                        className="p-1.5 rounded-lg text-slate-400 hover:text-emerald-700 hover:bg-emerald-50 transition-all"
                        title="Edit account"
                      >
                        <Pencil className="w-4 h-4" />
                      </button>
                    )}
                  </div>
                  <p className="text-xs text-slate-500 font-mono">
                    Account Ending: •••• {account.last4} • IFSC: {account.ifsc || "Available at branch"}
                  </p>
                </div>

                <div className="flex flex-col sm:items-end">
                  <span className="text-xs text-slate-500 uppercase tracking-wider font-semibold">
                    Approx Recorded Balance
                  </span>
                  <span className="text-xl sm:text-2xl font-black text-emerald-700">
                    {maskCurrency(account.approxBalance)}
                  </span>
                  <span className="text-[11px] text-slate-400">
                    Last reviewed: {account.lastUpdated}
                  </span>
                </div>
              </div>

              {/* Account Metadata Grid */}
              <div className="p-6 sm:p-7 grid grid-cols-1 md:grid-cols-3 gap-5 bg-slate-50/50 text-sm">
                <div>
                  <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-1">Account Holder</span>
                  <span className="font-semibold text-slate-900 block">{account.holderName}</span>
                  <span className="text-xs text-slate-500">Branch: {account.branch}</span>
                </div>
                <div>
                  <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-1">Nominee Status</span>
                  <div className="flex items-center space-x-2">
                    <StatusBadge status={account.nomineeStatus} label="Nominee Verified" />
                  </div>
                  <span className="text-xs text-slate-700 font-medium block mt-1">{account.nominee}</span>
                </div>
                <div>
                  <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-1">Official Contact</span>
                  <span className="text-xs text-slate-800 font-medium block">
                    {account.contact.branchManager || maskPhone(account.contact.phone)}
                  </span>
                  <span className="text-[11px] text-slate-500 block">{maskEmail(account.contact.email)}</span>
                </div>
              </div>

              {/* Family Instructions */}
              {account.familyInstructions.length > 0 && (
                <div className="px-6 sm:px-7 py-4 bg-white border-t border-slate-100 text-xs sm:text-sm text-slate-700 space-y-2">
                  <span className="font-bold text-slate-900 block">Family Instructions:</span>
                  <ul className="list-disc pl-5 space-y-1 text-slate-600">
                    {account.familyInstructions.map((inst, i) => (
                      <li key={i}>{inst}</li>
                    ))}
                  </ul>
                </div>
              )}

              {/* Expandable drawer */}
              {account.whatShouldFamilyDo.length > 0 && (
                <div className="border-t border-slate-200 bg-slate-50/80 p-4 sm:px-7 sm:py-4">
                  <button
                    onClick={() => setExpandedActionId(isExpanded ? null : account.id)}
                    className="w-full flex items-center justify-between font-bold text-sm text-emerald-800 hover:text-emerald-950 transition-colors"
                  >
                    <div className="flex items-center space-x-2">
                      <ShieldCheck className="w-5 h-5 text-emerald-600" />
                      <span>What should my family do if I am unavailable?</span>
                    </div>
                    {isExpanded ? <ChevronUp className="w-5 h-5" /> : <ChevronDown className="w-5 h-5" />}
                  </button>

                  {isExpanded && (
                    <div className="mt-4 pt-4 border-t border-slate-200 space-y-3 animate-fadeIn">
                      <div className="space-y-2">
                        {account.whatShouldFamilyDo.map((step, idx) => (
                          <div key={idx} className="flex items-start space-x-3 p-3 rounded-xl bg-white border border-slate-200 text-sm">
                            <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-emerald-100 text-emerald-800 font-bold text-xs">
                              {idx + 1}
                            </span>
                            <span className="text-slate-700 leading-relaxed">{step}</span>
                          </div>
                        ))}
                      </div>
                      {account.documents.length > 0 && (
                        <div className="pt-2 flex flex-wrap gap-2 text-xs text-slate-600">
                          <span className="font-semibold">Associated Documents:</span>
                          {account.documents.map((d, di) => (
                            <span key={di} className="bg-white border border-slate-200 px-2 py-0.5 rounded text-slate-700">
                              {d}
                            </span>
                          ))}
                        </div>
                      )}
                    </div>
                  )}
                </div>
              )}
            </div>
          );
        })}

        {/* Empty state */}
        {data.bankAccounts.length === 0 && (
          <div className="flex flex-col items-center justify-center py-16 border-2 border-dashed border-slate-200 rounded-2xl text-slate-400 space-y-3">
            <Landmark className="w-10 h-10" />
            <p className="text-sm font-medium">No bank accounts added yet.</p>
            {isOwnerAuthenticated && (
              <button onClick={openAdd} className="text-emerald-700 text-sm font-bold hover:underline">
                + Add your first bank account
              </button>
            )}
          </div>
        )}
      </div>

      <SectionFooter
        rememberText="In an emergency, family members can contact the bank branch with nominee proof and death certificate to access funds."
        nextSectionId="credit_cards"
        nextSectionLabel="Credit Cards"
      />

      {/* Edit / Add Modal */}
      <EditModal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        onSave={handleSave}
        title={editing ? "Edit Bank Account" : "Add Bank Account"}
        subtitle="Enter account details for family reference (no PINs or passwords)"
        saveLabel={editing ? "Save Changes" : "Add Account"}
        onDelete={editing ? handleDelete : undefined}
        deleteLabel="Remove Account"
      >
        <div className="grid grid-cols-2 gap-4">
          <FormField label="Bank Name" required>
            <FormInput value={form.bankName} onChange={(e) => setF("bankName", e.target.value)} placeholder="HDFC Bank" />
          </FormField>
          <FormField label="Account Type">
            <FormSelect
              value={form.accountType}
              onChange={(e) => setF("accountType", e.target.value)}
              options={[
                { value: "Savings", label: "Savings" },
                { value: "Current", label: "Current" },
                { value: "Salary", label: "Salary" },
              ]}
            />
          </FormField>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Account Last 4 Digits">
            <FormInput value={form.last4} onChange={(e) => setF("last4", e.target.value)} placeholder="1234" maxLength={4} />
          </FormField>
          <FormField label="IFSC Code">
            <FormInput value={form.ifsc || ""} onChange={(e) => setF("ifsc", e.target.value)} placeholder="HDFC0001234" />
          </FormField>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Account Holder Name">
            <FormInput value={form.holderName} onChange={(e) => setF("holderName", e.target.value)} placeholder="Rajesh Sharma" />
          </FormField>
          <FormField label="Branch">
            <FormInput value={form.branch} onChange={(e) => setF("branch", e.target.value)} placeholder="Koramangala, Bengaluru" />
          </FormField>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Approx Balance" hint="Just a reference amount, not live balance">
            <FormInput value={form.approxBalance} onChange={(e) => setF("approxBalance", e.target.value)} placeholder="₹1,50,000" />
          </FormField>
          <FormField label="Nominee Name">
            <FormInput value={form.nominee} onChange={(e) => setF("nominee", e.target.value)} placeholder="Priya Sharma" />
          </FormField>
        </div>

        <FormField label="Nominee Status">
          <FormSelect
            value={form.nomineeStatus}
            onChange={(e) => setF("nomineeStatus", e.target.value)}
            options={[
              { value: "recorded", label: "✅ Recorded & Verified" },
              { value: "needs_verification", label: "⚠️ Needs Verification" },
              { value: "missing", label: "❌ Missing / Not Updated" },
            ]}
          />
        </FormField>

        <FormField label="Bank Contact Phone">
          <FormInput value={form.contact.phone} onChange={(e) => setC("phone", e.target.value)} placeholder="1800-258-3838" />
        </FormField>

        <FormField label="Bank Contact Email">
          <FormInput value={form.contact.email} onChange={(e) => setC("email", e.target.value)} placeholder="support@hdfc.com" />
        </FormField>

        <FormField label="Family Instructions" hint="Enter one instruction per line — what family should know about this account">
          <FormTextarea
            value={instructionsText}
            onChange={(e) => setInstructionsText(e.target.value)}
            rows={4}
            placeholder={"This is the primary salary account.\nDo not close this account without consulting a CA.\nEMI for home loan is deducted on the 5th."}
          />
        </FormField>

        <FormField label="What Should Family Do?" hint="Enter one step per line — emergency action steps for family">
          <FormTextarea
            value={actionsText}
            onChange={(e) => setActionsText(e.target.value)}
            rows={4}
            placeholder={"1. Visit the home branch with Death Certificate.\n2. Present original Passbook and nominee ID.\n3. Contact branch manager."}
          />
        </FormField>
      </EditModal>
    </div>
  );
};
