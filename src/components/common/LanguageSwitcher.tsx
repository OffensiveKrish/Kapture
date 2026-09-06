import React from "react";
import { Globe } from "lucide-react";
import { useLanguage } from "../../context/LanguageContext";

interface LanguageSwitcherProps {
  compact?: boolean;
}

export const LanguageSwitcher: React.FC<LanguageSwitcherProps> = ({ compact = false }) => {
  const { language, setLanguage } = useLanguage();

  return (
    <div className="inline-flex items-center bg-slate-100 dark:bg-slate-800 p-0.5 rounded-xl border border-slate-200 dark:border-slate-700 text-xs font-semibold">
      {!compact && (
        <div className="px-2 py-1 text-slate-400 flex items-center gap-1">
          <Globe className="w-3.5 h-3.5" />
        </div>
      )}
      <button
        type="button"
        onClick={() => setLanguage("en")}
        className={`px-2.5 py-1 rounded-lg transition-all ${
          language === "en"
            ? "bg-white dark:bg-slate-900 text-indigo-600 dark:text-indigo-400 font-bold shadow-xs"
            : "text-slate-500 hover:text-slate-800 dark:text-slate-400"
        }`}
        title="English"
      >
        EN
      </button>
      <button
        type="button"
        onClick={() => setLanguage("hi")}
        className={`px-2.5 py-1 rounded-lg transition-all ${
          language === "hi"
            ? "bg-white dark:bg-slate-900 text-indigo-600 dark:text-indigo-400 font-bold shadow-xs"
            : "text-slate-500 hover:text-slate-800 dark:text-slate-400"
        }`}
        title="हिंदी (Hindi)"
      >
        हिंदी
      </button>
    </div>
  );
};
