import React, { useState } from "react";
import {
  Users,
  Phone,
  Mail,
  PlusCircle,
  Pencil,
  Fingerprint,
  CreditCard,
  ShieldCheck,
  CheckCircle2,
} from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { useAuth } from "../../context/AuthContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { EditModal } from "../common/EditModal";
import { FormField, FormInput, FormTextarea, FormCheckbox } from "../common/FormFields";
import { OwnerBanner } from "../common/OwnerBanner";
import { useMasking } from "../../context/MaskingContext";
import { FamilyMember } from "../../types";

const emptyMember = (): FamilyMember => ({
  id: `fm-${Date.now()}`,
  name: "",
  relation: "",
  phone: "",
  email: "",
  isPrimaryContact: false,
  isEmergencyContact: false,
  notes: "",
  isEligibleForAccess: true,
  aadhaarHash: "",
  panNumber: "",
});

export const FamilyInfoView: React.FC = () => {
  const { data, updateData } = useFamilyData();
  const { isOwnerAuthenticated } = useAuth();
  const { maskAadhaar, maskPan, maskPhone, maskEmail } = useMasking();

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<FamilyMember | null>(null);
  const [form, setForm] = useState<FamilyMember>(emptyMember());

  const openAdd = () => {
    const m = emptyMember();
    setEditing(null);
    setForm(m);
    setModalOpen(true);
  };

  const openEdit = (member: FamilyMember) => {
    setEditing(member);
    setForm({
      ...member,
      isEligibleForAccess: member.isEligibleForAccess !== false,
      aadhaarHash: member.aadhaarHash || "",
      panNumber: member.panNumber || "",
    });
    setModalOpen(true);
  };

  const handleSave = () => {
    if (!form.name.trim()) return alert("Name is required.");
    updateData((prev) => ({
      ...prev,
      familyMembers: editing
        ? prev.familyMembers.map((m) => (m.id === editing.id ? form : m))
        : [...prev.familyMembers, form],
    }));
    setModalOpen(false);
  };

  const handleDelete = () => {
    if (!editing) return;
    if (!window.confirm(`Remove ${editing.name} from family members?`)) return;
    updateData((prev) => ({
      ...prev,
      familyMembers: prev.familyMembers.filter((m) => m.id !== editing.id),
    }));
    setModalOpen(false);
  };

  const set = (field: keyof FamilyMember, value: string | boolean) =>
    setForm((f) => ({ ...f, [field]: value }));

  return (
    <div className="space-y-8 animate-fadeIn">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-6 mb-6 border-b border-slate-200">
        <SectionHeader
          title="3. 👨‍👩‍👧 Family Information"
          subtitle="Core family members, primary contacts, and verified credentials for guide access"
          icon={<Users className="w-7 h-7 text-emerald-600" />}
        />
        {isOwnerAuthenticated && (
          <button
            onClick={openAdd}
            className="inline-flex items-center space-x-2 px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-bold shadow-sm transition-all shrink-0"
          >
            <PlusCircle className="w-4 h-4" />
            <span>Add Member</span>
          </button>
        )}
      </div>

      <OwnerBanner />

      {/* Reassuring Context */}
      <div className="p-5 rounded-2xl bg-emerald-50/70 border border-emerald-200 text-emerald-950 text-sm leading-relaxed space-y-1.5">
        <p className="font-semibold text-emerald-900">
          This section lists the key family members, who holds primary nominee responsibilities, and who to contact first in any emergency.
        </p>
        <p className="text-xs text-emerald-800">
          🔒 <strong>Family Access Security:</strong> To log in, eligible family members must verify their identity using their registered Mobile Number and Aadhaar credentials configured here.
        </p>
      </div>

      {/* Family Member Cards */}
      <div className="grid md:grid-cols-2 gap-5">
        {data.familyMembers.map((member) => (
          <div
            key={member.id}
            className="p-6 rounded-2xl bg-white border border-slate-200 shadow-sm space-y-4 hover:border-slate-300 transition-all flex flex-col justify-between"
          >
            <div className="space-y-4">
              <div className="flex items-start justify-between">
                <div className="space-y-1">
                  <div className="flex items-center space-x-2 flex-wrap gap-y-1">
                    <h3 className="text-xl font-bold text-slate-900">{member.name}</h3>
                    {member.isPrimaryContact && (
                      <span className="text-[10px] uppercase font-bold tracking-wider px-2 py-0.5 rounded-full bg-emerald-100 text-emerald-800 border border-emerald-200">
                        Primary
                      </span>
                    )}
                    {member.isEmergencyContact && (
                      <span className="text-[10px] uppercase font-bold tracking-wider px-2 py-0.5 rounded-full bg-rose-100 text-rose-800 border border-rose-200">
                        Emergency Lead
                      </span>
                    )}
                    {member.isEligibleForAccess !== false && (
                      <span className="text-[10px] uppercase font-bold tracking-wider px-2 py-0.5 rounded-full bg-blue-50 text-blue-800 border border-blue-200 flex items-center space-x-1">
                        <CheckCircle2 className="w-3 h-3 text-blue-600" />
                        <span>Login Eligible</span>
                      </span>
                    )}
                  </div>
                  <p className="text-sm font-semibold text-emerald-700">{member.relation}</p>
                </div>

                {isOwnerAuthenticated && (
                  <button
                    onClick={() => openEdit(member)}
                    className="p-2 rounded-xl text-slate-400 hover:text-emerald-700 hover:bg-emerald-50 border border-transparent hover:border-emerald-200 transition-all"
                    title="Edit member & access credentials"
                  >
                    <Pencil className="w-4 h-4" />
                  </button>
                )}
              </div>

              {/* Security Credentials Badges */}
              <div className="p-3 bg-slate-50/80 rounded-xl border border-slate-100 space-y-1.5 text-xs text-slate-700">
                <div className="flex items-center justify-between">
                  <span className="text-slate-500 flex items-center space-x-1">
                    <Fingerprint className="w-3.5 h-3.5 text-blue-600" />
                    <span>Aadhaar:</span>
                  </span>
                  <span className="font-mono font-bold text-slate-900">
                    {maskAadhaar(member.aadhaarHash)}
                  </span>
                </div>
                {member.panNumber && (
                  <div className="flex items-center justify-between">
                    <span className="text-slate-500 flex items-center space-x-1">
                      <CreditCard className="w-3.5 h-3.5 text-slate-500" />
                      <span>PAN Card:</span>
                    </span>
                    <span className="font-mono font-bold text-slate-900">
                      {maskPan(member.panNumber)}
                    </span>
                  </div>
                )}
              </div>

              {member.notes && (
                <p className="text-xs sm:text-sm text-slate-600 bg-slate-50 p-3 rounded-xl border border-slate-100 leading-relaxed">
                  {member.notes}
                </p>
              )}
            </div>

            <div className="pt-2 border-t border-slate-100 flex flex-wrap gap-3 text-xs sm:text-sm">
              {member.phone && (
                <span className="inline-flex items-center space-x-1.5 px-3 py-1.5 rounded-lg bg-emerald-50 text-emerald-800 font-semibold border border-emerald-200">
                  <Phone className="w-3.5 h-3.5 text-emerald-600" />
                  <span>{maskPhone(member.phone)}</span>
                </span>
              )}
              {member.email && (
                <span className="inline-flex items-center space-x-1.5 px-3 py-1.5 rounded-lg bg-slate-50 text-slate-700 border border-slate-200">
                  <Mail className="w-3.5 h-3.5 text-slate-500" />
                  <span>{maskEmail(member.email)}</span>
                </span>
              )}
            </div>
          </div>
        ))}

        {/* Empty state */}
        {data.familyMembers.length === 0 && (
          <div className="md:col-span-2 flex flex-col items-center justify-center py-16 border-2 border-dashed border-slate-200 rounded-2xl text-slate-400 space-y-3">
            <Users className="w-10 h-10" />
            <p className="text-sm font-medium">No family members added yet.</p>
            {isOwnerAuthenticated && (
              <button onClick={openAdd} className="text-emerald-700 text-sm font-bold hover:underline">
                + Add your first family member
              </button>
            )}
          </div>
        )}
      </div>

      <SectionFooter
        rememberText="Designate at least one primary nominee for all financial accounts, and ensure at least one emergency contact is always reachable."
        nextSectionId="bank_accounts"
        nextSectionLabel="Bank Accounts"
      />

      {/* Edit / Add Modal */}
      <EditModal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        onSave={handleSave}
        title={editing ? "Edit Family Member & Verification" : "Add Family Member"}
        subtitle="Configure member profile, emergency roles, and Aadhaar verification credentials"
        saveLabel={editing ? "Save Changes" : "Add Member"}
        onDelete={editing ? handleDelete : undefined}
        deleteLabel="Remove Member"
      >
        <FormField label="Full Name" required>
          <FormInput
            value={form.name}
            onChange={(e) => set("name", e.target.value)}
            placeholder="e.g. Priya Sharma"
          />
        </FormField>

        <FormField label="Relation" required>
          <FormInput
            value={form.relation}
            onChange={(e) => set("relation", e.target.value)}
            placeholder="e.g. Spouse, Son, Daughter, Mother…"
          />
        </FormField>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Phone (Used for login)">
            <FormInput
              value={form.phone}
              onChange={(e) => set("phone", e.target.value)}
              placeholder="+91 98765 43211"
              type="tel"
            />
          </FormField>
          <FormField label="Email (Used for login)">
            <FormInput
              value={form.email}
              onChange={(e) => set("email", e.target.value)}
              placeholder="priya@example.com"
              type="email"
            />
          </FormField>
        </div>

        {/* Verification Credentials */}
        <div className="grid grid-cols-2 gap-4 p-3 bg-blue-50/60 rounded-xl border border-blue-100">
          <FormField
            label="Aadhaar (Last 4 Digits)"
            hint="Used for family member verification"
          >
            <FormInput
              value={form.aadhaarHash || ""}
              onChange={(e) => set("aadhaarHash", e.target.value)}
              placeholder="4321"
              maxLength={12}
            />
          </FormField>

          <FormField label="PAN Card Number" hint="Optional identity proof">
            <FormInput
              value={form.panNumber || ""}
              onChange={(e) => set("panNumber", e.target.value.toUpperCase())}
              placeholder="XYZPS5678Q"
              maxLength={10}
            />
          </FormField>
        </div>

        <FormField label="Notes / Role">
          <FormTextarea
            value={form.notes}
            onChange={(e) => set("notes", e.target.value)}
            placeholder="e.g. Primary nominee for HDFC account. Has joint access to SBI savings account…"
          />
        </FormField>

        <div className="space-y-2 pt-2 border-t border-slate-100">
          <FormCheckbox
            label="Eligible for Guide Access (can verify and log in with Aadhaar)"
            checked={form.isEligibleForAccess !== false}
            onChange={(e) => set("isEligibleForAccess", e.target.checked)}
          />
          <FormCheckbox
            label="Primary Contact (financial & estate matters)"
            checked={form.isPrimaryContact}
            onChange={(e) => set("isPrimaryContact", e.target.checked)}
          />
          <FormCheckbox
            label="Emergency Contact (medical emergencies, hospitalization)"
            checked={form.isEmergencyContact}
            onChange={(e) => set("isEmergencyContact", e.target.checked)}
          />
        </div>
      </EditModal>
    </div>
  );
};

