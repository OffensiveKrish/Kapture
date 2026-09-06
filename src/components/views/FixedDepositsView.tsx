import React, { useState } from "react";
import { PiggyBank, Calendar, Percent, HelpCircle, PlusCircle, Pencil } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { useAuth } from "../../context/AuthContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { EditModal } from "../common/EditModal";
import { FormField, FormInput, FormSelect } from "../common/FormFields";
import { useMasking } from "../../context/MaskingContext";
import { FixedDeposit } from "../../types";

const emptyFD = (): FixedDeposit => ({
  id: `fd-${Date.now()}`,
  bank: "",
  fdNumberLast4: "",
  principalAmount: "",
  maturityAmount: "",
  interestRate: "",
  maturityDate: "",
  payoutFrequency: "At Maturity (Cumulative)",
  nominee: "",
  linkedSavingsAccount: "",
  familyInstruction: "",
});

export const FixedDepositsView: React.FC = () => {
  const { data, updateData } = useFamilyData();
  const { isOwnerAuthenticated } = useAuth();
  const { maskCurrency } = useMasking();
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<FixedDeposit | null>(null);
  const [form, setForm] = useState<FixedDeposit>(emptyFD());

  const openAdd = () => {
    setEditing(null);
    setForm(emptyFD());
    setModalOpen(true);
  };

  const openEdit = (fd: FixedDeposit) => {
    setEditing(fd);
    setForm({ ...fd });
    setModalOpen(true);
  };

  const handleSave = () => {
    if (!form.bank.trim()) return alert("Bank name is required.");
    updateData((prev) => ({
      ...prev,
      fixedDeposits: editing
        ? prev.fixedDeposits.map((f) => (f.id === editing.id ? form : f))
        : [...prev.fixedDeposits, form],
    }));
    setModalOpen(false);
  };

  const handleDelete = () => {
    if (!editing) return;
    if (!window.confirm(`Remove FD from ${editing.bank}?`)) return;
    updateData((prev) => ({
      ...prev,
      fixedDeposits: prev.fixedDeposits.filter((f) => f.id !== editing.id),
    }));
    setModalOpen(false);
  };

  const setF = (field: keyof FixedDeposit, value: string) =>
    setForm((f) => ({ ...f, [field]: value }));

  return (
    <div className="space-y-8 animate-fadeIn">
      <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-4 pb-6 mb-6 border-b border-slate-200">
        <SectionHeader
          title="6. 💰 Fixed Deposits"
          subtitle="Guaranteed interest term deposits, maturity dates, and liquidation guidelines"
          icon={<PiggyBank className="w-7 h-7 text-emerald-600" />}
        />
        {isOwnerAuthenticated && (
          <button
            onClick={openAdd}
            className="inline-flex items-center space-x-2 px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-bold shadow-sm transition-all shrink-0"
          >
            <PlusCircle className="w-4 h-4" />
            <span>Add FD</span>
          </button>
        )}
      </div>

      {/* Educational Concept */}
      <div className="p-5 rounded-2xl bg-emerald-50/70 border border-emerald-200 text-slate-800 space-y-2">
        <h3 className="font-bold text-emerald-950 text-base flex items-center space-x-2">
          <HelpCircle className="w-4 h-4 text-emerald-700" />
          <span>What is a Fixed Deposit (FD)?</span>
        </h3>
        <p className="text-sm text-slate-700 leading-relaxed">
          A Fixed Deposit is a safe investment where money is locked with a bank for a specific time period to earn a guaranteed, fixed interest rate. On the maturity date, the bank pays back the full amount along with accumulated interest.
        </p>
      </div>

      {/* FD Cards Grid */}
      <div className="grid md:grid-cols-2 gap-6">
        {data.fixedDeposits.map((fd) => (
          <div
            key={fd.id}
            className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 sm:p-7 space-y-5 hover:border-slate-300 transition-all flex flex-col justify-between"
          >
            <div className="space-y-4">
              <div className="flex items-start justify-between border-b border-slate-100 pb-4">
                <div>
                  <h3 className="text-xl font-black text-slate-900">{fd.bank}</h3>
                  <p className="text-xs text-slate-500 font-mono">FD Ref: •••• {fd.fdNumberLast4}</p>
                </div>
                <div className="flex items-center space-x-2">
                  <div className="text-right">
                    <span className="text-xs text-slate-400 font-bold uppercase tracking-wider block">
                      Interest Rate
                    </span>
                    <span className="text-lg font-black text-emerald-700 flex items-center justify-end space-x-1">
                      <Percent className="w-4 h-4" />
                      <span>{fd.interestRate}</span>
                    </span>
                  </div>
                  {isOwnerAuthenticated && (
                    <button
                      onClick={() => openEdit(fd)}
                      className="p-1.5 rounded-lg text-slate-400 hover:text-emerald-700 hover:bg-emerald-50 transition-all"
                      title="Edit FD"
                    >
                      <Pencil className="w-4 h-4" />
                    </button>
                  )}
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3 text-xs sm:text-sm">
                <div className="p-3 bg-slate-50 rounded-xl">
                  <span className="text-slate-400 font-bold block uppercase text-[10px]">Principal Deposited</span>
                  <span className="font-bold text-slate-900 text-base">{maskCurrency(fd.principalAmount)}</span>
                </div>
                <div className="p-3 bg-emerald-50 rounded-xl">
                  <span className="text-emerald-700 font-bold block uppercase text-[10px]">Maturity Payout</span>
                  <span className="font-bold text-emerald-900 text-base">{maskCurrency(fd.maturityAmount)}</span>
                </div>
              </div>

              <div className="space-y-1.5 text-xs text-slate-600">
                <div className="flex items-center justify-between">
                  <span className="font-semibold text-slate-500">Maturity Date:</span>
                  <span className="font-bold text-slate-900 flex items-center space-x-1">
                    <Calendar className="w-3.5 h-3.5 text-slate-400" />
                    <span>{fd.maturityDate}</span>
                  </span>
                </div>
                <div className="flex items-center justify-between">
                  <span className="font-semibold text-slate-500">Payout Frequency:</span>
                  <span className="text-slate-800">{fd.payoutFrequency}</span>
                </div>
                <div className="flex items-center justify-between">
                  <span className="font-semibold text-slate-500">Registered Nominee:</span>
                  <span className="font-bold text-emerald-800">{fd.nominee}</span>
                </div>
              </div>

              {fd.familyInstruction && (
                <div className="p-3.5 rounded-xl bg-slate-50 text-xs text-slate-700 leading-relaxed border border-slate-100">
                  <strong>Family Instructions:</strong> {fd.familyInstruction}
                </div>
              )}
            </div>
          </div>
        ))}

        {/* Empty state */}
        {data.fixedDeposits.length === 0 && (
          <div className="md:col-span-2 flex flex-col items-center justify-center py-16 border-2 border-dashed border-slate-200 rounded-2xl text-slate-400 space-y-3">
            <PiggyBank className="w-10 h-10" />
            <p className="text-sm font-medium">No fixed deposits added yet.</p>
            {isOwnerAuthenticated && (
              <button onClick={openAdd} className="text-emerald-700 text-sm font-bold hover:underline">
                + Add your first Fixed Deposit
              </button>
            )}
          </div>
        )}
      </div>

      <SectionFooter
        rememberText="Fixed Deposits can be prematurely liquidated at the bank branch in emergencies. Family will need the FD receipt and nominee ID proof."
        nextSectionId="insurance"
        nextSectionLabel="Insurance Policies"
      />

      {/* Edit / Add Modal */}
      <EditModal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        onSave={handleSave}
        title={editing ? "Edit Fixed Deposit" : "Add Fixed Deposit"}
        subtitle="Enter FD details for family reference"
        saveLabel={editing ? "Save Changes" : "Add FD"}
        onDelete={editing ? handleDelete : undefined}
        deleteLabel="Remove FD"
      >
        <div className="grid grid-cols-2 gap-4">
          <FormField label="Bank Name" required>
            <FormInput value={form.bank} onChange={(e) => setF("bank", e.target.value)} placeholder="HDFC Bank" />
          </FormField>
          <FormField label="FD Reference (Last 4)">
            <FormInput value={form.fdNumberLast4} onChange={(e) => setF("fdNumberLast4", e.target.value)} placeholder="5678" maxLength={4} />
          </FormField>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Principal Amount">
            <FormInput value={form.principalAmount} onChange={(e) => setF("principalAmount", e.target.value)} placeholder="₹5,00,000" />
          </FormField>
          <FormField label="Maturity Amount">
            <FormInput value={form.maturityAmount} onChange={(e) => setF("maturityAmount", e.target.value)} placeholder="₹6,23,900" />
          </FormField>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Interest Rate (% p.a.)">
            <FormInput value={form.interestRate} onChange={(e) => setF("interestRate", e.target.value)} placeholder="7.15" />
          </FormField>
          <FormField label="Maturity Date">
            <FormInput value={form.maturityDate} onChange={(e) => setF("maturityDate", e.target.value)} placeholder="15 Mar 2027" />
          </FormField>
        </div>

        <FormField label="Payout Frequency">
          <FormSelect
            value={form.payoutFrequency}
            onChange={(e) => setF("payoutFrequency", e.target.value)}
            options={[
              { value: "At Maturity (Cumulative)", label: "At Maturity (Cumulative)" },
              { value: "Quarterly", label: "Quarterly" },
              { value: "Monthly", label: "Monthly" },
            ]}
          />
        </FormField>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Nominee Name">
            <FormInput value={form.nominee} onChange={(e) => setF("nominee", e.target.value)} placeholder="Priya Sharma" />
          </FormField>
          <FormField label="Linked Savings Account">
            <FormInput value={form.linkedSavingsAccount} onChange={(e) => setF("linkedSavingsAccount", e.target.value)} placeholder="HDFC Savings ••••1234" />
          </FormField>
        </div>

        <FormField label="Family Instructions">
          <FormInput
            value={form.familyInstruction}
            onChange={(e) => setF("familyInstruction", e.target.value)}
            placeholder="e.g. Contact HDFC branch with FD receipt and nominee ID to claim at maturity."
          />
        </FormField>
      </EditModal>
    </div>
  );
};
