import React from "react";
import {
  AlertTriangle, Search, Menu, X, Printer, LogOut,
  ShieldCheck, Users, Eye, EyeOff, Lock, Zap, SunMoon
} from "lucide-react";
import { useAccessibility } from "../../context/AccessibilityContext";
import { useFamilyData } from "../../context/FamilyDataContext";
import { useAuth } from "../../context/AuthContext";
import { useMasking } from "../../context/MaskingContext";
import { LanguageSwitcher } from "../common/LanguageSwitcher";

interface HeaderProps {
  onOpenSearch: () => void;
  mobileMenuOpen: boolean;
  setMobileMenuOpen: (open: boolean | ((prev: boolean) => boolean)) => void;
}

export const Header: React.FC<HeaderProps> = ({
  onOpenSearch,
  mobileMenuOpen,
  setMobileMenuOpen,
}) => {
  const { fontSize, setFontSize, highContrast, setHighContrast } = useAccessibility();
  const { setActiveSection } = useFamilyData();
  const { isOwnerAuthenticated, isFamilyVerified, verifiedFamilyMemberName, ownerLogout, familyLogout } = useAuth();
  const { isMasked, toggleMasking } = useMasking();

  const handleSignOut = () => {
    const label = isOwnerAuthenticated ? "owner mode" : "family member access";
    if (window.confirm(`Sign out from ${label}? You'll be returned to the access screen.`)) {
      if (isOwnerAuthenticated) ownerLogout();
      else familyLogout();
    }
  };

  return (
    <header className="sticky top-0 z-30 bg-white/98 backdrop-blur-md border-b border-slate-200 shadow-sm no-print">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16">

          {/* Left: Logo + Mobile Menu */}
          <div className="flex items-center gap-3">
            <button
              onClick={() => setMobileMenuOpen((o) => !o)}
              className="lg:hidden p-2 rounded-lg text-slate-600 hover:bg-slate-100 transition-colors"
              aria-label="Toggle navigation menu"
            >
              {mobileMenuOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
            </button>

            <button
              onClick={() => { setActiveSection("welcome"); window.scrollTo({ top: 0, behavior: "smooth" }); }}
              className="flex items-center gap-3 group"
            >
              <img src="/upgrdify-logo.png" alt="Upgrdify" className="h-7 w-auto object-contain" />
              <span className="hidden sm:block text-[10px] font-bold text-slate-400 uppercase tracking-widest">
                Family Vault
              </span>
            </button>

            {/* Session Role Badge */}
            {isOwnerAuthenticated ? (
              <span className="hidden sm:inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-indigo-600 text-white text-[10px] font-bold uppercase tracking-wide shadow-sm shadow-indigo-200">
                <ShieldCheck className="w-3 h-3" /> Owner
              </span>
            ) : isFamilyVerified ? (
              <span className="hidden sm:inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-blue-500 text-white text-[10px] font-bold uppercase tracking-wide shadow-sm">
                <Users className="w-3 h-3" /> {verifiedFamilyMemberName || "Family"}
              </span>
            ) : null}
          </div>

          {/* Right: Actions */}
          <div className="flex items-center gap-2">

            {/* 🔴 Emergency – Always visible and prominent */}
            <button
              onClick={() => { setActiveSection("emergency"); window.scrollTo({ top: 0, behavior: "smooth" }); }}
              className="flex items-center gap-1.5 px-3 py-2 rounded-xl bg-rose-600 hover:bg-rose-700 text-white font-bold text-xs shadow-md shadow-rose-200 transition-all"
              title="Open Emergency Guide"
            >
              <AlertTriangle className="w-3.5 h-3.5 shrink-0" />
              <span className="hidden sm:block uppercase tracking-wide">Emergency</span>
            </button>

            {/* Search */}
            <button
              onClick={onOpenSearch}
              className="hidden md:flex items-center gap-2 px-3 py-2 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-600 text-xs border border-slate-200 transition-colors"
              title="Search (Ctrl+K)"
            >
              <Search className="w-3.5 h-3.5 text-slate-400" />
              <span className="text-slate-500">Search</span>
              <kbd className="text-[10px] bg-white border border-slate-300 px-1.5 py-0.5 rounded text-slate-400 font-mono">⌘K</kbd>
            </button>
            <button onClick={onOpenSearch} className="md:hidden p-2 rounded-lg text-slate-600 hover:bg-slate-100">
              <Search className="w-4 h-4" />
            </button>

            {/* PII Masking Toggle */}
            <button
              onClick={toggleMasking}
              className={`flex items-center gap-1.5 px-2.5 py-2 rounded-xl border text-[11px] font-bold transition-all ${
                isMasked
                  ? "bg-indigo-50 border-indigo-300 text-indigo-700 shadow-sm shadow-indigo-100"
                  : "bg-slate-100 border-slate-200 text-slate-600 hover:bg-slate-200"
              }`}
              title={isMasked ? "PII Masking ON — click to reveal" : "Click to mask sensitive data"}
            >
              {isMasked ? <EyeOff className="w-3.5 h-3.5" /> : <Eye className="w-3.5 h-3.5" />}
              <span className="hidden xl:block">{isMasked ? "Masked" : "Visible"}</span>
            </button>

            {/* Font Size Picker */}
            <div className="hidden lg:flex items-center gap-0.5 bg-slate-100 p-1 rounded-xl border border-slate-200">
              {(["normal", "large", "xlarge"] as const).map((size, i) => (
                <button
                  key={size}
                  onClick={() => setFontSize(size)}
                  className={`px-2 py-1 rounded-lg text-[11px] font-bold transition-colors ${
                    fontSize === size
                      ? "bg-white text-slate-900 shadow-sm"
                      : "text-slate-500 hover:text-slate-800"
                  }`}
                >
                  {["A", "A+", "A++"][i]}
                </button>
              ))}
            </div>

            {/* Language Switcher */}
            <LanguageSwitcher />

            {/* High Contrast */}
            <button
              onClick={() => setHighContrast((c) => !c)}
              className={`p-2 rounded-xl border transition-colors ${
                highContrast
                  ? "bg-slate-900 text-white border-slate-900"
                  : "bg-slate-100 text-slate-600 border-slate-200 hover:bg-slate-200"
              }`}
              title="High Contrast"
            >
              <SunMoon className="w-3.5 h-3.5" />
            </button>

            {/* Print */}
            <button
              onClick={() => window.print()}
              className="hidden sm:block p-2 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-600 border border-slate-200 transition-colors"
              title="Print Emergency Binder"
            >
              <Printer className="w-3.5 h-3.5" />
            </button>

            {/* Sign Out */}
            <button
              onClick={handleSignOut}
              className="flex items-center gap-1.5 px-3 py-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-white text-[11px] font-bold transition-colors"
            >
              <LogOut className="w-3.5 h-3.5" />
              <span className="hidden sm:block">Sign Out</span>
            </button>
          </div>
        </div>
      </div>

      {/* Encryption Status Bar */}
      <div className="bg-gradient-to-r from-indigo-600 via-purple-600 to-pink-600 px-4 py-0.5 flex items-center justify-center gap-3 text-[10px] font-bold text-white/90 uppercase tracking-widest">
        <Lock className="w-2.5 h-2.5" /> AES-256-GCM Encrypted
        <span className="opacity-40">•</span>
        <Zap className="w-2.5 h-2.5" /> Zero-Knowledge Vault
        <span className="opacity-40">•</span>
        <span>100% Offline-First</span>
        <span className="opacity-40">•</span>
        <span>upgrdify.com</span>
      </div>
    </header>
  );
};
