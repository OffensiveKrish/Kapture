import React from "react";
import { Presentation, Sparkles } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";

interface SectionHeaderProps {
  title: string;
  subtitle: string;
  sectionKey?: string;
  icon?: React.ReactNode;
  badge?: string;
  iconBg?: string;
}

export const SectionHeader: React.FC<SectionHeaderProps> = ({
  title, subtitle, sectionKey, icon, badge, iconBg = "bg-indigo-600"
}) => {
  const { openPresentation } = useFamilyData();

  return (
    <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-4 pb-6 mb-6 border-b border-slate-100">
      <div className="flex items-start gap-4">
        {icon && (
          <div className={`w-12 h-12 rounded-2xl ${iconBg} flex items-center justify-center text-white shadow-md shrink-0`}>
            {icon}
          </div>
        )}
        <div className="space-y-1 min-w-0">
          <div className="flex flex-wrap items-center gap-2">
            <h1 className="text-2xl sm:text-3xl font-extrabold tracking-tight text-slate-900 leading-tight">
              {title}
            </h1>
            {badge && (
              <span className="text-[10px] font-black uppercase tracking-widest px-2.5 py-1 rounded-full bg-indigo-100 text-indigo-700 border border-indigo-200">
                {badge}
              </span>
            )}
          </div>
          <p className="text-slate-500 text-sm leading-relaxed">{subtitle}</p>
        </div>
      </div>

      {sectionKey && (
        <button
          onClick={() => openPresentation(sectionKey)}
          className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl text-sm font-bold bg-gradient-to-r from-indigo-600 to-purple-600 text-white hover:from-indigo-700 hover:to-purple-700 shadow-md shadow-indigo-200 transition-all shrink-0"
          title="Start guided presentation for this section"
        >
          <Sparkles className="w-4 h-4" />
          <span>Guided Presentation</span>
        </button>
      )}
    </div>
  );
};
