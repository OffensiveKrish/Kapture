import React from "react";
import { Building, MapPin, FileText, Phone, ShieldCheck, HelpCircle } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";

export const PropertyView: React.FC = () => {
  const { data } = useFamilyData();

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="10. 🏠 Property & Real Estate"
        subtitle="Family residences, title deed custody, and municipal property records"
        icon={<Building className="w-7 h-7 text-amber-700" />}
      />

      {/* Educational Concept */}
      <div className="p-5 rounded-2xl bg-amber-50/70 border border-amber-200 text-slate-800 space-y-2">
        <h3 className="font-bold text-amber-950 text-base flex items-center space-x-2">
          <HelpCircle className="w-4 h-4 text-amber-700" />
          <span>Understanding Real Estate Ownership</span>
        </h3>
        <p className="text-sm text-slate-700 leading-relaxed">
          Real estate properties are governed by registered sale deeds and municipal katha records. For properties with active home loans, the bank holds the original sale deed until the mortgage is fully paid off.
        </p>
      </div>

      {/* Property Cards */}
      <div className="space-y-6">
        {data.properties.map((prop) => (
          <div
            key={prop.id}
            className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 sm:p-7 space-y-5 hover:border-slate-300 transition-all"
          >
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 border-b border-slate-100 pb-4">
              <div>
                <div className="flex items-center space-x-2">
                  <h3 className="text-xl font-bold text-slate-900">{prop.name}</h3>
                  <span className="text-xs font-semibold px-2.5 py-0.5 rounded-full bg-slate-100 text-slate-700">
                    {prop.type}
                  </span>
                </div>
                <p className="text-xs text-slate-500 flex items-center space-x-1 mt-1">
                  <MapPin className="w-3.5 h-3.5 text-slate-400" />
                  <span>{prop.address}</span>
                </p>
              </div>

              <span
                className={`text-xs font-bold px-3 py-1 rounded-full ${
                  prop.loanStatus.includes("Active")
                    ? "bg-amber-100 text-amber-900 border border-amber-300"
                    : "bg-emerald-100 text-emerald-900 border border-emerald-300"
                }`}
              >
                {prop.loanStatus}
              </span>
            </div>

            <div className="grid md:grid-cols-2 gap-4 text-xs sm:text-sm">
              <div className="p-4 rounded-xl bg-slate-50 border border-slate-100 space-y-1">
                <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block">
                  Ownership Structure
                </span>
                <p className="font-semibold text-slate-900">{prop.ownership}</p>
                <p className="text-xs text-slate-600 mt-1">{prop.nomineeOrLegalNotes}</p>
              </div>

              <div className="p-4 rounded-xl bg-slate-50 border border-slate-100 space-y-1">
                <span className="text-xs font-bold uppercase tracking-wider text-slate-400 block">
                  Original Title Deed Location
                </span>
                <p className="text-slate-800 leading-relaxed font-medium">{prop.documentsLocation}</p>
              </div>
            </div>

            <div className="pt-2 border-t border-slate-100 text-xs text-slate-600 flex items-center justify-between">
              <span><strong>Key Contact:</strong> {prop.contact}</span>
            </div>
          </div>
        ))}
      </div>

      <SectionFooter
        rememberText="The original sale deed for Flat 402 is held by HDFC Home Loans. The mortgage has loan-protection insurance that pays off the entire loan upon borrower demise, releasing the original deed to Priya."
        nextSectionId="vehicles"
        nextSectionLabel="Vehicles"
      />
    </div>
  );
};
