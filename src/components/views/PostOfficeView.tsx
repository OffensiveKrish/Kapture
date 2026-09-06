import React, { useState } from "react";
import {
  Mail,
  Plus,
  Trash2,
  MapPin,
  Award,
  CheckCircle2,
} from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { PostOfficeScheme } from "../../types";

export const PostOfficeView: React.FC = () => {
  const { data, updateData } = useFamilyData();
  const schemes: PostOfficeScheme[] = data.postOfficeSchemes || [];

  const [showAddModal, setShowAddModal] = useState(false);
  const [newScheme, setNewScheme] = useState<Partial<PostOfficeScheme>>({
    schemeName: "National Savings Certificate (NSC)",
    schemeCode: "NSC",
    depositAmount: "₹1,00,000",
    interestRate: "7.7%",
    maturityDate: "2029",
    nominee: data.familyMembers[0]?.name || "Nominee",
    nomineeStatus: "recorded",
    taxBenefit: "Section 80C Tax Deduction Eligible",
    passbookLocation: "Folder #4 in Master Bedroom Safe",
    beneficiaryName: data.meta.informationOwner || "Owner",
    postOfficeBranch: "Head Post Office",
    accountOrCertNumber: "",
  });

  const handleAdd = (e: React.FormEvent) => {
    e.preventDefault();
    if (!newScheme.accountOrCertNumber) {
      alert("Please enter account / certificate number");
      return;
    }

    const scheme: PostOfficeScheme = {
      id: `po-${Date.now()}`,
      schemeName: newScheme.schemeName || "Govt Scheme",
      schemeCode: newScheme.schemeCode || "SCHEME",
      accountOrCertNumber: newScheme.accountOrCertNumber,
      postOfficeBranch: newScheme.postOfficeBranch || "Local Post Office",
      depositAmount: newScheme.depositAmount || "₹0",
      interestRate: newScheme.interestRate || "Govt Standard",
      maturityDate: newScheme.maturityDate || "-",
      nominee: newScheme.nominee || "Recorded",
      nomineeStatus: newScheme.nomineeStatus || "recorded",
      taxBenefit: newScheme.taxBenefit || "Govt Sovereign Guarantee",
      passbookLocation: newScheme.passbookLocation || "Home Safe",
      beneficiaryName: newScheme.beneficiaryName || "Family Member",
    };

    updateData((prev) => ({
      ...prev,
      postOfficeSchemes: [...(prev.postOfficeSchemes || []), scheme],
    }));

    setShowAddModal(false);
    setNewScheme({
      schemeName: "National Savings Certificate (NSC)",
      accountOrCertNumber: "",
      depositAmount: "",
      interestRate: "",
    });
  };

  const handleDelete = (id: string) => {
    if (confirm("Are you sure you want to remove this scheme record?")) {
      updateData((prev) => ({
        ...prev,
        postOfficeSchemes: (prev.postOfficeSchemes || []).filter((s) => s.id !== id),
      }));
    }
  };

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="23. 📮 Post Office & Government Schemes"
        subtitle="Sovereign-backed small savings, social security pensions, and India Post schemes"
        icon={<Mail className="w-7 h-7 text-amber-600" />}
        badge="Sovereign Guarantee"
      />

      {/* Hero Stat Banner */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="p-5 rounded-3xl bg-amber-50 border border-amber-200">
          <span className="text-xs font-bold text-amber-800 uppercase tracking-wider">Active Schemes</span>
          <p className="text-2xl font-black text-amber-950 mt-1">{schemes.length} Registered</p>
          <span className="text-[11px] text-amber-700 mt-1 block">India Post &amp; National Savings</span>
        </div>

        <div className="p-5 rounded-3xl bg-emerald-50 border border-emerald-200">
          <span className="text-xs font-bold text-emerald-800 uppercase tracking-wider">Security Level</span>
          <p className="text-2xl font-black text-emerald-950 mt-1">100% Sovereign</p>
          <span className="text-[11px] text-emerald-700 mt-1 block">Backed directly by Govt of India</span>
        </div>

        <div className="p-5 rounded-3xl bg-indigo-50 border border-indigo-200">
          <span className="text-xs font-bold text-indigo-800 uppercase tracking-wider">Tax Highlights</span>
          <p className="text-2xl font-black text-indigo-950 mt-1">Section 80C &amp; EEE</p>
          <span className="text-[11px] text-indigo-700 mt-1 block">PPF, SSY &amp; NSC Eligible</span>
        </div>
      </div>

      {/* Schemes Grid */}
      <div className="space-y-4">
        <div className="flex items-center justify-between">
          <h3 className="text-lg font-bold text-slate-900">Recorded Post Office &amp; Small Savings Accounts</h3>
          <button
            type="button"
            onClick={() => setShowAddModal(true)}
            className="inline-flex items-center gap-1.5 px-4 py-2 bg-amber-600 hover:bg-amber-700 text-white font-semibold text-xs rounded-xl shadow transition-colors cursor-pointer"
          >
            <Plus className="w-4 h-4" />
            <span>Add Government Scheme</span>
          </button>
        </div>

        {schemes.length === 0 ? (
          <div className="p-12 text-center rounded-3xl bg-white border border-slate-200 text-slate-400">
            <Mail className="w-12 h-12 mx-auto text-slate-300 mb-2" />
            <p className="font-bold text-slate-700">No Post Office Schemes added yet</p>
            <p className="text-xs text-slate-500 mt-1">
              Record Sukanya Samriddhi (SSY), NSC, PPF, SCSS, or PM Social Security schemes here.
            </p>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
            {schemes.map((scheme) => (
              <div
                key={scheme.id}
                className="p-6 rounded-3xl bg-white border border-slate-200/90 hover:border-amber-400/50 transition-all shadow-xs hover:shadow-md flex flex-col justify-between space-y-4"
              >
                <div className="space-y-2">
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <span className="px-2.5 py-0.5 rounded-full text-[10px] font-extrabold uppercase tracking-wide bg-amber-100 text-amber-800 border border-amber-200">
                        {scheme.schemeCode || "POST OFFICE"}
                      </span>
                      <h4 className="text-base font-bold text-slate-900 mt-1">{scheme.schemeName}</h4>
                      <p className="text-xs text-slate-500 font-mono mt-0.5">
                        A/C or Cert: <strong className="text-slate-800">{scheme.accountOrCertNumber}</strong>
                      </p>
                    </div>
                    <button
                      onClick={() => handleDelete(scheme.id)}
                      className="p-1.5 text-slate-300 hover:text-rose-500 transition-colors rounded-lg hover:bg-rose-50"
                      title="Remove scheme"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>

                  <div className="grid grid-cols-2 gap-2 pt-2 text-xs border-t border-slate-100">
                    <div>
                      <span className="text-slate-400 text-[11px] block">Deposit / Balance</span>
                      <strong className="text-slate-800 font-bold">{scheme.depositAmount}</strong>
                    </div>
                    <div>
                      <span className="text-slate-400 text-[11px] block">Interest / Return</span>
                      <strong className="text-emerald-700 font-bold">{scheme.interestRate}</strong>
                    </div>
                    <div>
                      <span className="text-slate-400 text-[11px] block">Beneficiary / Holder</span>
                      <strong className="text-slate-700">{scheme.beneficiaryName}</strong>
                    </div>
                    <div>
                      <span className="text-slate-400 text-[11px] block">Maturity / Tenure</span>
                      <strong className="text-slate-700">{scheme.maturityDate}</strong>
                    </div>
                  </div>
                </div>

                <div className="pt-3 border-t border-slate-100 space-y-2 text-xs">
                  <div className="flex items-center justify-between text-[11px]">
                    <span className="text-slate-500">Nominee:</span>
                    <span className="font-semibold text-slate-800 flex items-center gap-1">
                      <CheckCircle2 className="w-3 h-3 text-emerald-600" />
                      {scheme.nominee}
                    </span>
                  </div>

                  <div className="flex items-center justify-between text-[11px]">
                    <span className="text-slate-500">Tax Benefit:</span>
                    <span className="text-indigo-700 font-semibold">{scheme.taxBenefit}</span>
                  </div>

                  <div className="flex items-center gap-1.5 text-[11px] text-slate-500 bg-slate-50 p-2 rounded-xl">
                    <MapPin className="w-3.5 h-3.5 text-slate-400 shrink-0" />
                    <span className="truncate">{scheme.passbookLocation}</span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Educational India Post small savings overview */}
      <div className="p-6 rounded-3xl bg-amber-500/10 border border-amber-300 text-amber-950 text-xs space-y-2">
        <span className="font-bold uppercase tracking-wider flex items-center gap-1.5">
          <Award className="w-4 h-4 text-amber-700" />
          <span>Why Post Office &amp; Govt Schemes Matter in Family Wealth Planning</span>
        </span>
        <p className="leading-relaxed text-slate-700">
          Unlike private bank deposits (which are insured only up to ₹5 Lakh by DICGC), investments in Post Office schemes like NSC, SCSS, PPF, and Kisan Vikas Patra carry an unconditional <strong>Sovereign Guarantee of the Government of India</strong>. They are especially critical for elderly parents (SCSS @ 8.2%) and girl children (Sukanya Samriddhi Yojana @ 8.2% tax-free).
        </p>
      </div>

      <SectionFooter
        rememberText="Always keep physical Post Office passbooks and NSC certificates inside Safe Folder #4. For claims, the original certificate must be surrendered to the issuing Post Office branch."
        nextSectionId="succession"
        nextSectionLabel="Next: 24. Will & Succession Guide"
      />

      {/* Add Modal */}
      {showAddModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/70 backdrop-blur-sm">
          <div className="bg-white rounded-3xl shadow-2xl max-w-md w-full p-6 border border-slate-200">
            <h3 className="text-lg font-bold text-slate-900 mb-4">Add Post Office / Govt Scheme</h3>
            <form onSubmit={handleAdd} className="space-y-3 text-xs">
              <div>
                <label className="block font-semibold text-slate-700 mb-1">Scheme Name</label>
                <select
                  value={newScheme.schemeName}
                  onChange={(e) => {
                    const name = e.target.value;
                    let code = "SCHEME";
                    let rate = "7.7%";
                    if (name.includes("Sukanya")) { code = "SSY"; rate = "8.2% EEE"; }
                    else if (name.includes("Senior Citizen")) { code = "SCSS"; rate = "8.2% Quarterly"; }
                    else if (name.includes("NSC")) { code = "NSC"; rate = "7.7% Compounded"; }
                    else if (name.includes("Monthly Income")) { code = "POMIS"; rate = "7.4% Monthly"; }
                    else if (name.includes("PMJJBY")) { code = "PMJJBY"; rate = "₹2 Lakh Life"; }
                    else if (name.includes("PMSBY")) { code = "PMSBY"; rate = "₹2 Lakh Accident"; }
                    setNewScheme({ ...newScheme, schemeName: name, schemeCode: code, interestRate: rate });
                  }}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                >
                  <option value="Sukanya Samriddhi Yojana (SSY)">Sukanya Samriddhi Yojana (SSY)</option>
                  <option value="National Savings Certificate (NSC VIII Issue)">National Savings Certificate (NSC)</option>
                  <option value="Senior Citizen Savings Scheme (SCSS)">Senior Citizen Savings Scheme (SCSS)</option>
                  <option value="Post Office Monthly Income Scheme (POMIS)">Post Office Monthly Income Scheme (POMIS)</option>
                  <option value="Public Provident Fund (PPF)">Public Provident Fund (PPF)</option>
                  <option value="Kisan Vikas Patra (KVP)">Kisan Vikas Patra (KVP)</option>
                  <option value="PM Jeevan Jyoti Bima Yojana (PMJJBY)">PM Jeevan Jyoti Bima Yojana (PMJJBY)</option>
                  <option value="PM Suraksha Bima Yojana (PMSBY)">PM Suraksha Bima Yojana (PMSBY)</option>
                </select>
              </div>

              <div>
                <label className="block font-semibold text-slate-700 mb-1">Account / Certificate Number</label>
                <input
                  type="text"
                  required
                  value={newScheme.accountOrCertNumber}
                  onChange={(e) => setNewScheme({ ...newScheme, accountOrCertNumber: e.target.value })}
                  placeholder="e.g. NSC-991204 or SSY-IND-4819"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                />
              </div>

              <div className="grid grid-cols-2 gap-2">
                <div>
                  <label className="block font-semibold text-slate-700 mb-1">Deposit / Balance</label>
                  <input
                    type="text"
                    value={newScheme.depositAmount}
                    onChange={(e) => setNewScheme({ ...newScheme, depositAmount: e.target.value })}
                    placeholder="e.g. ₹5,00,000"
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                </div>
                <div>
                  <label className="block font-semibold text-slate-700 mb-1">Interest / Return Rate</label>
                  <input
                    type="text"
                    value={newScheme.interestRate}
                    onChange={(e) => setNewScheme({ ...newScheme, interestRate: e.target.value })}
                    placeholder="e.g. 8.2%"
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                </div>
              </div>

              <div>
                <label className="block font-semibold text-slate-700 mb-1">Beneficiary / Holder Name</label>
                <input
                  type="text"
                  value={newScheme.beneficiaryName}
                  onChange={(e) => setNewScheme({ ...newScheme, beneficiaryName: e.target.value })}
                  placeholder="e.g. Daughter Ananya / Mother Shanti"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                />
              </div>

              <div>
                <label className="block font-semibold text-slate-700 mb-1">Passbook / Certificate Physical Location</label>
                <input
                  type="text"
                  value={newScheme.passbookLocation}
                  onChange={(e) => setNewScheme({ ...newScheme, passbookLocation: e.target.value })}
                  placeholder="e.g. Safe Folder #4 in Bedroom"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                />
              </div>

              <div className="flex gap-2 pt-3">
                <button
                  type="submit"
                  className="flex-1 py-2.5 bg-amber-600 hover:bg-amber-700 text-white font-semibold rounded-xl"
                >
                  Save Scheme Record
                </button>
                <button
                  type="button"
                  onClick={() => setShowAddModal(false)}
                  className="px-4 py-2.5 bg-slate-100 hover:bg-slate-200 text-slate-700 font-semibold rounded-xl"
                >
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
