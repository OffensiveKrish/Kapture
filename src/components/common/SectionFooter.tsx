import React from "react";
import { ArrowRight, AlertTriangle, Heart } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";

interface SectionFooterProps {
  rememberText: string;
  nextSectionId?: string;
  nextSectionLabel?: string;
}

export const SectionFooter: React.FC<SectionFooterProps> = ({
  rememberText, nextSectionId, nextSectionLabel,
}) => {
  const { setActiveSection } = useFamilyData();

  return (
    <div className="mt-12 space-y-4">
      {/* Insight Box */}
      <div className="relative overflow-hidden rounded-2xl bg-gradient-to-r from-indigo-50 via-purple-50 to-pink-50 border border-indigo-100 p-5">
        <div className="absolute right-4 top-4 opacity-10">
          <Heart className="w-16 h-16 text-indigo-600" />
        </div>
        <div className="flex items-start gap-3 relative z-10">
          <div className="w-8 h-8 rounded-xl bg-indigo-600 flex items-center justify-center shrink-0 shadow-sm shadow-indigo-200 mt-0.5">
            <Heart className="w-4 h-4 text-white" />
          </div>
          <div>
            <h4 className="text-sm font-black text-indigo-900 mb-1 uppercase tracking-wide">
              Upgrdify Reminder
            </h4>
            <p className="text-sm text-indigo-800/90 leading-relaxed">{rememberText}</p>
          </div>
        </div>
      </div>

      {/* Navigation Row */}
      <div className="flex flex-col sm:flex-row items-center justify-between gap-3 pt-2">
        <button
          onClick={() => setActiveSection("emergency")}
          className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl text-sm font-bold text-rose-700 bg-rose-50 border border-rose-200 hover:bg-rose-100 transition-colors"
        >
          <AlertTriangle className="w-4 h-4" />
          Need Help? Open Emergency Guide
        </button>

        {nextSectionId && (
          <button
            onClick={() => { setActiveSection(nextSectionId); window.scrollTo({ top: 0, behavior: "smooth" }); }}
            className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded-xl text-sm font-bold text-white bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-700 hover:to-purple-700 shadow-md shadow-indigo-200 transition-all"
          >
            Next: {nextSectionLabel || "Continue"}
            <ArrowRight className="w-4 h-4" />
          </button>
        )}
      </div>
    </div>
  );
};
