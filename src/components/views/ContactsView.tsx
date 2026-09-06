import React, { useState } from "react";
import { PhoneCall, Mail, ExternalLink, Search, PlusCircle, Pencil } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { useAuth } from "../../context/AuthContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { EditModal } from "../common/EditModal";
import { FormField, FormInput, FormSelect, FormTextarea } from "../common/FormFields";
import { OfficialContact } from "../../types";

const emptyContact = (): OfficialContact => ({
  id: `con-${Date.now()}`,
  category: "bank",
  organization: "",
  purpose: "",
  phone: "",
  email: "",
  website: "",
  notes: "",
});

export const ContactsView: React.FC = () => {
  const { data, updateData } = useFamilyData();
  const { isOwnerAuthenticated } = useAuth();
  const [selectedCategory, setSelectedCategory] = useState<string>("all");
  const [searchFilter, setSearchFilter] = useState<string>("");
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<OfficialContact | null>(null);
  const [form, setForm] = useState<OfficialContact>(emptyContact());

  const categories = [
    { id: "all", label: "All Contacts" },
    { id: "emergency", label: "Emergency & Medical" },
    { id: "bank", label: "Banks & RMs" },
    { id: "insurance", label: "Insurance Claims" },
    { id: "legal", label: "Legal & Will" },
    { id: "advisor", label: "CA & Advisors" },
  ];

  const filtered = data.contacts.filter((c) => {
    const matchesCat = selectedCategory === "all" || c.category === selectedCategory;
    const matchesSearch =
      !searchFilter ||
      c.organization.toLowerCase().includes(searchFilter.toLowerCase()) ||
      c.purpose.toLowerCase().includes(searchFilter.toLowerCase());
    return matchesCat && matchesSearch;
  });

  const openAdd = () => {
    setEditing(null);
    setForm(emptyContact());
    setModalOpen(true);
  };

  const openEdit = (c: OfficialContact) => {
    setEditing(c);
    setForm({ ...c });
    setModalOpen(true);
  };

  const handleSave = () => {
    if (!form.organization.trim()) return alert("Organization name is required.");
    updateData((prev) => ({
      ...prev,
      contacts: editing
        ? prev.contacts.map((c) => (c.id === editing.id ? form : c))
        : [...prev.contacts, form],
    }));
    setModalOpen(false);
  };

  const handleDelete = () => {
    if (!editing) return;
    if (!window.confirm(`Remove ${editing.organization}?`)) return;
    updateData((prev) => ({
      ...prev,
      contacts: prev.contacts.filter((c) => c.id !== editing.id),
    }));
    setModalOpen(false);
  };

  const setF = (field: keyof OfficialContact, value: string) =>
    setForm((f) => ({ ...f, [field]: value }));

  return (
    <div className="space-y-8 animate-fadeIn">
      <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-4 pb-6 mb-6 border-b border-slate-200">
        <SectionHeader
          title="17. 📞 Important Contacts Directory"
          subtitle="Verified official institutions, claim helplines, family doctors, and trusted advisors"
          icon={<PhoneCall className="w-7 h-7 text-emerald-600" />}
        />
        {isOwnerAuthenticated && (
          <button
            onClick={openAdd}
            className="inline-flex items-center space-x-2 px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-bold shadow-sm transition-all shrink-0"
          >
            <PlusCircle className="w-4 h-4" />
            <span>Add Contact</span>
          </button>
        )}
      </div>

      {/* Priority on Official Contacts */}
      <div className="p-5 rounded-2xl bg-emerald-50/70 border border-emerald-200 text-slate-800 text-sm leading-relaxed space-y-1">
        <span className="font-bold text-emerald-950 block">Official Institution Contacts:</span>
        <p className="text-slate-700">
          Always reach out through official channels to protect against impersonation or phishing scams.
        </p>
      </div>

      {/* Filter and Search Bar */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="flex items-center space-x-2 overflow-x-auto pb-2 sm:pb-0">
          {categories.map((cat) => (
            <button
              key={cat.id}
              onClick={() => setSelectedCategory(cat.id)}
              className={`px-3.5 py-1.5 rounded-xl text-xs sm:text-sm font-semibold transition-all whitespace-nowrap ${
                selectedCategory === cat.id
                  ? "bg-emerald-600 text-white shadow-sm"
                  : "bg-slate-100 text-slate-600 hover:bg-slate-200"
              }`}
            >
              {cat.label}
            </button>
          ))}
        </div>

        <div className="relative w-full sm:w-64">
          <input
            type="text"
            value={searchFilter}
            onChange={(e) => setSearchFilter(e.target.value)}
            placeholder="Filter contacts..."
            className="w-full text-xs sm:text-sm bg-white border border-slate-200 rounded-xl px-3 py-2 pl-9 focus:outline-none focus:ring-2 focus:ring-emerald-500"
          />
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
        </div>
      </div>

      {/* Contact Cards Grid */}
      <div className="grid md:grid-cols-2 gap-5">
        {filtered.map((con) => (
          <div
            key={con.id}
            className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 space-y-4 hover:border-slate-300 transition-all flex flex-col justify-between"
          >
            <div className="space-y-2">
              <div className="flex items-start justify-between">
                <div>
                  <h3 className="font-bold text-slate-900 text-base">{con.organization}</h3>
                  <span className="text-xs text-emerald-700 font-medium">{con.purpose}</span>
                </div>
                <div className="flex items-center space-x-2">
                  <span className="text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded bg-slate-100 text-slate-600">
                    {con.category}
                  </span>
                  {isOwnerAuthenticated && (
                    <button
                      onClick={() => openEdit(con)}
                      className="p-1.5 rounded-lg text-slate-400 hover:text-emerald-700 hover:bg-emerald-50 transition-all"
                      title="Edit contact"
                    >
                      <Pencil className="w-3.5 h-3.5" />
                    </button>
                  )}
                </div>
              </div>

              {con.notes && (
                <p className="text-xs text-slate-500 bg-slate-50 p-2.5 rounded-xl border border-slate-100 leading-relaxed">
                  {con.notes}
                </p>
              )}
            </div>

            <div className="pt-3 border-t border-slate-100 space-y-2">
              <div className="flex flex-wrap items-center gap-2">
                <a
                  href={`tel:${con.phone}`}
                  className="inline-flex items-center space-x-1.5 px-3.5 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-xs shadow-sm transition-colors"
                >
                  <PhoneCall className="w-3.5 h-3.5" />
                  <span>{con.phone}</span>
                </a>

                {con.email && (
                  <a
                    href={`mailto:${con.email}`}
                    className="inline-flex items-center space-x-1.5 px-3 py-2 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 font-semibold text-xs transition-colors"
                  >
                    <Mail className="w-3.5 h-3.5 text-slate-500" />
                    <span>Email</span>
                  </a>
                )}

                {con.website && (
                  <a
                    href={con.website}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="inline-flex items-center space-x-1 px-3 py-2 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 font-semibold text-xs transition-colors ml-auto"
                  >
                    <span>Website</span>
                    <ExternalLink className="w-3 h-3" />
                  </a>
                )}
              </div>
            </div>
          </div>
        ))}

        {/* Empty state */}
        {filtered.length === 0 && (
          <div className="md:col-span-2 flex flex-col items-center justify-center py-16 border-2 border-dashed border-slate-200 rounded-2xl text-slate-400 space-y-3">
            <PhoneCall className="w-10 h-10" />
            <p className="text-sm font-medium">No contacts found.</p>
            {isOwnerAuthenticated && selectedCategory === "all" && !searchFilter && (
              <button onClick={openAdd} className="text-emerald-700 text-sm font-bold hover:underline">
                + Add your first contact
              </button>
            )}
          </div>
        )}
      </div>

      <SectionFooter
        rememberText="Save these contacts on your mobile phone today. In a crisis, you should not have to search for any of these numbers."
        nextSectionId="tax_gov"
        nextSectionLabel="Tax & Government Accounts"
      />

      {/* Edit / Add Modal */}
      <EditModal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        onSave={handleSave}
        title={editing ? "Edit Contact" : "Add Contact"}
        subtitle="Official helplines, advisors, legal contacts"
        saveLabel={editing ? "Save Changes" : "Add Contact"}
        onDelete={editing ? handleDelete : undefined}
        deleteLabel="Remove Contact"
      >
        <FormField label="Category">
          <FormSelect
            value={form.category}
            onChange={(e) => setF("category", e.target.value)}
            options={[
              { value: "bank", label: "Bank & Relationship Manager" },
              { value: "insurance", label: "Insurance Claims" },
              { value: "investments", label: "Investments & Broker" },
              { value: "government", label: "Government Office" },
              { value: "tax", label: "CA & Tax Advisor" },
              { value: "legal", label: "Legal & Will" },
              { value: "emergency", label: "Emergency & Medical" },
              { value: "family", label: "Family Member" },
              { value: "advisor", label: "Trusted Advisor" },
            ]}
          />
        </FormField>

        <FormField label="Organization / Name" required>
          <FormInput value={form.organization} onChange={(e) => setF("organization", e.target.value)} placeholder="HDFC Bank – Koramangala Branch" />
        </FormField>

        <FormField label="Purpose / Role">
          <FormInput value={form.purpose} onChange={(e) => setF("purpose", e.target.value)} placeholder="e.g. Loan closure & account access" />
        </FormField>

        <FormField label="Phone Number" required>
          <FormInput value={form.phone} onChange={(e) => setF("phone", e.target.value)} placeholder="1800-258-3838" type="tel" />
        </FormField>

        <div className="grid grid-cols-2 gap-4">
          <FormField label="Email (Optional)">
            <FormInput value={form.email || ""} onChange={(e) => setF("email", e.target.value)} placeholder="support@hdfc.com" type="email" />
          </FormField>
          <FormField label="Website (Optional)">
            <FormInput value={form.website || ""} onChange={(e) => setF("website", e.target.value)} placeholder="https://www.hdfcbank.com" />
          </FormField>
        </div>

        <FormField label="Notes">
          <FormTextarea
            value={form.notes || ""}
            onChange={(e) => setF("notes", e.target.value)}
            placeholder="Any helpful context about this contact..."
          />
        </FormField>
      </EditModal>
    </div>
  );
};
