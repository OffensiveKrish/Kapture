import React, { useState } from "react";
import { CreditCard as CreditCardIcon, ShieldAlert, ShieldCheck, ChevronDown, ChevronUp, HelpCircle, Gift, PlusCircle, Pencil } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { useAuth } from "../../context/AuthContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { EditModal } from "../common/EditModal";
import { FormField, FormInput, FormSelect, FormTextarea } from "../common/FormFields";
import { useMasking } from "../../context/MaskingContext";
import { CreditCard } from "../../types";

const emptyCard = (): CreditCard => ({
  id: `cc-${Date.now()}`,
  bank: "",
  cardName: "",
  cardType: "Visa",
  last4: "",
  billingDate: "",
  paymentDueDate: "",
  outstandingAmount: "₹0",
  autoPayStatus: "Not Enabled",
  linkedBankAccount: "",
  rewardPoints: "",
  familyInstruction: "",
  emergencySteps: [],
});

export const CreditCardsView: React.FC = () => {
  const { data, updateData } = useFamilyData();
  const { isOwnerAuthenticated } = useAuth();
  const { maskCurrency } = useMasking();
  const [expandedCardId, setExpandedCardId] = useState<string | null>(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<CreditCard | null>(null);
  const [form, setForm] = useState<CreditCard>(emptyCard());
  const [emergencyText, setEmergencyText] = useState("");

  const openAdd = () => {
    setEditing(null);
    setForm(emptyCard());
    setEmergencyText("");
    setModalOpen(true);
  };

  const openEdit = (card: CreditCard) => {
    setEditing(card);
    setForm({ ...card });
    setEmergencyText(card.emergencySteps.join("\n"));
    setModalOpen(true);
  };

  const handleSave = () => {
    if (!form.cardName.trim()) return alert("Card name is required.");
    const finalForm: CreditCard = {
      ...form,
      emergencySteps: emergencyText.split("\n").map((s) => s.trim()).filter(Boolean),
    };
    updateData((prev) => ({
      ...prev,
      creditCards: editing
        ? prev.creditCards.map((c) => (c.id === editing.id ? finalForm : c))
        : [...prev.creditCards, finalForm],
    }));
    setModalOpen(false);
  };

  const handleDelete = () => {
    if (!editing) return;
    if (!window.confirm(`Remove ${editing.cardName}?`)) return;
    updateData((prev) => ({
      ...prev,
      creditCards: prev.creditCards.filter((c) => c.id !== editing.id),
    }));
    setModalOpen(false);
  };

  const setF = (field: keyof CreditCard, value: string) =>
    setForm((f) => ({ ...f, [field]: value }));

  return (
    <div className="space-y-8 animate-fadeIn">
      <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-4 pb-6 mb-6 border-b border-slate-200">
        <SectionHeader
          title="5. 💳 Credit Cards"
          subtitle="Borrowed spending, payment cycles, and cancellation safety"
          sectionKey="credit_cards"
          icon={<CreditCardIcon className="w-7 h-7 text-blue-600" />}
        />
        {isOwnerAuthenticated && (
          <button
            onClick={openAdd}
            className="inline-flex items-center space-x-2 px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-bold shadow-sm transition-all shrink-0"
          >
            <PlusCircle className="w-4 h-4" />
            <span>Add Card</span>
          </button>
        )}
      </div>

      {/* Educational Concept */}
      <div className="p-5 rounded-2xl bg-blue-50/70 border border-blue-200 text-slate-800 space-y-2">
        <h3 className="font-bold text-blue-950 text-base flex items-center space-x-2">
          <HelpCircle className="w-4 h-4 text-blue-700" />
          <span>What is a Credit Card? (In Simple Words)</span>
        </h3>
        <p className="text-sm text-slate-700 leading-relaxed">
          A credit card gives short-term credit from the bank to make purchases today. If the cardholder is unavailable, the family must ensure payments are made on time to prevent huge interest charges, or block the cards to prevent fraud.
        </p>
      </div>

      {/* Strict Security Alert */}
      <div className="p-4 rounded-2xl bg-amber-50 border border-amber-200 text-amber-900 text-xs sm:text-sm flex items-start space-x-3">
        <ShieldCheck className="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
        <div>
          <span className="font-bold block">Strict Zero-Secret Security Rule:</span>
          <span>
            This application never stores CVV, ATM PINs, OTPs, or passwords. Only the last 4 digits, billing dates, and family repayment instructions are shown.
          </span>
        </div>
      </div>

      {/* Credit Card List */}
      <div className="space-y-6">
        {data.creditCards.map((card) => {
          const isExpanded = expandedCardId === card.id;
          return (
            <div
              key={card.id}
              className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden hover:border-slate-300 transition-all"
            >
              {/* Card Header */}
              <div className="p-6 sm:p-7 border-b border-slate-100 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div className="space-y-1">
                  <div className="flex items-center space-x-3">
                    <span className="text-xl sm:text-2xl font-black text-slate-900">{card.cardName}</span>
                    <span className="text-xs font-bold uppercase tracking-wider px-2.5 py-0.5 rounded-full bg-blue-50 text-blue-800 border border-blue-200">
                      {card.cardType}
                    </span>
                    {isOwnerAuthenticated && (
                      <button
                        onClick={() => openEdit(card)}
                        className="p-1.5 rounded-lg text-slate-400 hover:text-emerald-700 hover:bg-emerald-50 transition-all"
                        title="Edit card"
                      >
                        <Pencil className="w-4 h-4" />
                      </button>
                    )}
                  </div>
                  <p className="text-xs text-slate-500 font-mono">
                    {card.bank} • Number Ending: •••• {card.last4}
                  </p>
                </div>

                <div className="flex flex-col sm:items-end">
                  <span className="text-xs text-slate-500 uppercase tracking-wider font-semibold">
                    Current Outstanding
                  </span>
                  <span className="text-xl sm:text-2xl font-black text-slate-900">{maskCurrency(card.outstandingAmount)}</span>
                  <div className="flex items-center space-x-1.5 mt-0.5">
                    <span className={`w-2 h-2 rounded-full ${card.autoPayStatus === "Active" ? "bg-emerald-500" : "bg-amber-500"}`} />
                    <span className="text-xs font-medium text-slate-600">
                      Auto-Pay: {card.autoPayStatus}
                    </span>
                  </div>
                </div>
              </div>

              {/* Billing Cycle Details Grid */}
              <div className="p-6 sm:p-7 grid grid-cols-1 sm:grid-cols-3 gap-5 bg-slate-50/50 text-sm">
                <div>
                  <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-1">Monthly Billing Cycle</span>
                  <span className="font-semibold text-slate-900 block">Statement Date: {card.billingDate}</span>
                  <span className="text-xs text-rose-600 font-bold block mt-0.5">Due Date: {card.paymentDueDate}</span>
                </div>
                <div>
                  <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-1">Payment Method</span>
                  <span className="font-semibold text-slate-900 block">{card.linkedBankAccount}</span>
                  <span className="text-xs text-emerald-700 font-medium block mt-0.5">
                    {card.autoPayStatus === "Active" ? "✓ Fully Automated" : "Manual Transfer Needed"}
                  </span>
                </div>
                <div>
                  <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-1">Rewards & Cashbacks</span>
                  <div className="flex items-center space-x-1.5 text-slate-800 font-medium">
                    <Gift className="w-4 h-4 text-amber-500 shrink-0" />
                    <span className="text-xs sm:text-sm">{card.rewardPoints}</span>
                  </div>
                </div>
              </div>

              {/* Family Instruction Note */}
              {card.familyInstruction && (
                <div className="px-6 sm:px-7 py-3 bg-white border-t border-slate-100 text-xs sm:text-sm text-slate-600">
                  <span className="font-bold text-slate-900">Family Note: </span>
                  <span>{card.familyInstruction}</span>
                </div>
              )}

              {/* Expandable Emergency Action Drawer */}
              {card.emergencySteps.length > 0 && (
                <div className="border-t border-slate-200 bg-slate-50/80 p-4 sm:px-7 sm:py-4">
                  <button
                    onClick={() => setExpandedCardId(isExpanded ? null : card.id)}
                    className="w-full flex items-center justify-between font-bold text-sm text-blue-900 hover:text-blue-950 transition-colors"
                  >
                    <div className="flex items-center space-x-2">
                      <ShieldAlert className="w-5 h-5 text-blue-600" />
                      <span>If the cardholder is unavailable → What should the family do?</span>
                    </div>
                    {isExpanded ? <ChevronUp className="w-5 h-5" /> : <ChevronDown className="w-5 h-5" />}
                  </button>

                  {isExpanded && (
                    <div className="mt-4 pt-4 border-t border-slate-200 space-y-2.5 animate-fadeIn">
                      {card.emergencySteps.map((step, idx) => (
                        <div key={idx} className="flex items-start space-x-3 p-3 rounded-xl bg-white border border-slate-200 text-sm">
                          <span className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-blue-100 text-blue-800 font-bold text-xs">
                            {idx + 1}
                          </span>
                          <span className="text-slate-700 leading-relaxed">{step}</span>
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
        {data.creditCards.length === 0 && (
          <div className="flex flex-col items-center justify-center py-16 border-2 border-dashed border-slate-200 rounded-2xl text-slate-400 space-y-3">
            <CreditCardIcon className="w-10 h-10" />
            <p className="text-sm font-medium">No credit cards added yet.</p>
            {isOwnerAuthenticated && (
              <button onClick={openAdd} className="text-emerald-700 text-sm font-bold hover:underline">
                + Add your first credit card
              </button>
            )}
          </div>
        )}
      </div>

      <SectionFooter
        rememberText="Our primary cards have Auto-Pay enabled. As long as funds are in the savings accounts, credit cards will never default."
        nextSectionId="fixed_deposits"
        nextSectionLabel="Fixed Deposits"
      />

      {/* Edit / Add Modal */}
      <EditModal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        onSave={handleSave}
        title={editing ? "Edit Credit Card" : "Add Credit Card"}
        subtitle="No CVV, PIN, or OTP. Only family-visible reference information."
        saveLabel={editing ? "Save Changes" : "Add Card"}
        onDelete={editing ? handleDelete : undefined}
        deleteLabel="Remove Card"
      >
        <div className="grid grid-cols-2 gap-4">
          <FormField label="Card Name" required>
            <FormInput value={form.cardName} onChange={(e) => setF("cardName", e.target.value)} placeholder="HDFC Regalia" />
          </FormField>
          <FormField label="Issuing Bank">
            <FormInput value={form.bank} onChange={(e) => setF("bank", e.target.value)} placeholder="HDFC Bank" />
          </FormField>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Card Type">
            <FormSelect
              value={form.cardType}
              onChange={(e) => setF("cardType", e.target.value)}
              options={[
                { value: "Visa", label: "Visa" },
                { value: "Mastercard", label: "Mastercard" },
                { value: "RuPay", label: "RuPay" },
                { value: "Amex", label: "Amex" },
              ]}
            />
          </FormField>
          <FormField label="Card Last 4 Digits">
            <FormInput value={form.last4} onChange={(e) => setF("last4", e.target.value)} placeholder="5432" maxLength={4} />
          </FormField>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Statement/Billing Date">
            <FormInput value={form.billingDate} onChange={(e) => setF("billingDate", e.target.value)} placeholder="5th of every month" />
          </FormField>
          <FormField label="Payment Due Date">
            <FormInput value={form.paymentDueDate} onChange={(e) => setF("paymentDueDate", e.target.value)} placeholder="25th of every month" />
          </FormField>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Outstanding Amount">
            <FormInput value={form.outstandingAmount} onChange={(e) => setF("outstandingAmount", e.target.value)} placeholder="₹45,000" />
          </FormField>
          <FormField label="Auto-Pay Status">
            <FormSelect
              value={form.autoPayStatus}
              onChange={(e) => setF("autoPayStatus", e.target.value)}
              options={[
                { value: "Active", label: "✅ Auto-Pay Active" },
                { value: "Not Enabled", label: "⚠️ Manual Payment Required" },
              ]}
            />
          </FormField>
        </div>

        <FormField label="Linked Bank Account (for Auto-Pay)">
          <FormInput value={form.linkedBankAccount} onChange={(e) => setF("linkedBankAccount", e.target.value)} placeholder="HDFC Savings ••••1234" />
        </FormField>

        <FormField label="Family Instruction Note">
          <FormInput value={form.familyInstruction} onChange={(e) => setF("familyInstruction", e.target.value)} placeholder="e.g. This card has no outstanding. Block immediately if needed." />
        </FormField>

        <FormField label="Emergency Steps for Family" hint="Enter one step per line">
          <FormTextarea
            value={emergencyText}
            onChange={(e) => setEmergencyText(e.target.value)}
            rows={4}
            placeholder={"Call 1800-102-4332 to block the card immediately.\nReport card as lost at nearest HDFC branch.\nCheck last 3 months statements for unauthorized charges."}
          />
        </FormField>
      </EditModal>
    </div>
  );
};
