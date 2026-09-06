import React, { useState } from "react";
import {
  Compass, AlertTriangle, Search, ShieldCheck, Calendar, User,
  ArrowRight, Sparkles, FileText, Landmark, KeyRound, Lock,
  Fingerprint, Globe, Printer, Heart, TrendingUp, Zap,
  IndianRupee, Users, Eye, FileCheck2, Bell, CheckCircle2
} from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { useAuth } from "../../context/AuthContext";
import { SectionFooter } from "../common/SectionFooter";
import { OnboardingTour } from "../onboarding/OnboardingTour";
import { checkUpcomingRenewals } from "../../services/notificationService";

interface WelcomeViewProps {
  onOpenSearch: () => void;
}

// ── Vault Health Score Calculator ────────────────────────────────────────────
const getVaultScore = (data: any) => {
  const checks = [
    { label: "Bank accounts added", done: data.bankAccounts.length > 0, weight: 15 },
    { label: "Insurance policies added", done: data.insurancePolicies.length > 0, weight: 15 },
    { label: "Emergency contacts set", done: data.emergencyContacts?.length > 0, weight: 10 },
    { label: "Family members registered", done: data.family?.length > 0, weight: 15 },
    { label: "Investments documented", done: data.investments?.length > 0, weight: 10 },
    { label: "Fixed deposits recorded", done: data.fixedDeposits?.length > 0, weight: 10 },
    { label: "Documents indexed", done: data.documents?.length > 0, weight: 10 },
    { label: "Loans & liabilities listed", done: data.loans?.length > 0, weight: 5 },
    { label: "Nominee status verified", done: data.bankAccounts?.some((b: any) => b.nomineeStatus === "recorded"), weight: 10 },
  ];
  const score = checks.filter(c => c.done).reduce((sum, c) => sum + c.weight, 0);
  return { score, checks };
};

const scoreColor = (score: number) => {
  if (score >= 80) return { ring: "text-emerald-600", bg: "bg-emerald-50", bar: "bg-emerald-500", label: "Excellent", badge: "bg-emerald-100 text-emerald-800 border-emerald-200" };
  if (score >= 50) return { ring: "text-amber-600", bg: "bg-amber-50", bar: "bg-amber-500", label: "Good", badge: "bg-amber-100 text-amber-800 border-amber-200" };
  return { ring: "text-rose-600", bg: "bg-rose-50", bar: "bg-rose-500", label: "Incomplete", badge: "bg-rose-100 text-rose-800 border-rose-200" };
};

// ── Security Trust Bar ────────────────────────────────────────────────────────
const TrustBadge: React.FC<{ icon: React.ReactNode; label: string; sub: string }> = ({ icon, label, sub }) => (
  <div className="flex items-start gap-3 p-3">
    <div className="w-8 h-8 rounded-lg bg-indigo-100 flex items-center justify-center shrink-0 text-indigo-600">
      {icon}
    </div>
    <div>
      <div className="text-xs font-bold text-slate-800">{label}</div>
      <div className="text-xs text-slate-400 leading-tight">{sub}</div>
    </div>
  </div>
);

export const WelcomeView: React.FC<WelcomeViewProps> = ({ onOpenSearch }) => {
  const { data, setActiveSection, openPresentation } = useFamilyData();
  const { isOwnerAuthenticated, verifiedFamilyMemberName } = useAuth();
  const [tourOpen, setTourOpen] = useState(false);

  const totalBankBalance = data.bankAccounts.length;
  const totalInsurances = data.insurancePolicies.length;
  const totalDocuments = data.documents.length;
  const completedChecklist = data.masterChecklist.filter((c) => c.completed).length;
  const totalChecklist = data.masterChecklist.length;
  const progressPercent = Math.round((completedChecklist / totalChecklist) * 100);

  const { score, checks } = getVaultScore(data);
  const colors = scoreColor(score);

  // Nominee Completeness Calculation (P1-11)
  const allAccounts = [
    ...data.bankAccounts.map((b) => ({
      name: `${b.bankName} (...${b.last4})`,
      category: "Bank Account",
      nominee: b.nominee,
      status: b.nomineeStatus,
      section: "bank_accounts" as const,
    })),
    ...data.fixedDeposits.map((f) => ({
      name: `${f.bank} FD`,
      category: "Fixed Deposit",
      nominee: f.nominee,
      status: f.nominee ? "recorded" : "missing",
      section: "fixed_deposits" as const,
    })),
    ...data.insurancePolicies.map((i) => ({
      name: `${i.provider} (${i.policyName})`,
      category: "Insurance",
      nominee: i.nominee,
      status: i.nominee ? "recorded" : "missing",
      section: "insurance" as const,
    })),
    ...data.investments.map((inv) => ({
      name: inv.platformOrBroker,
      category: "Investment",
      nominee: inv.nominee,
      status: inv.nomineeStatus,
      section: "investments" as const,
    })),
  ];
  const accountsWithNominees = allAccounts.filter((a) => a.status === "recorded").length;
  const missingNominees = allAccounts.filter((a) => a.status !== "recorded");
  const nomineePercent =
    allAccounts.length > 0
      ? Math.round((accountsWithNominees / allAccounts.length) * 100)
      : 100;

  const renewalAlerts = checkUpcomingRenewals(data);

  const greeting = isOwnerAuthenticated
    ? `Welcome back, ${data.meta.informationOwner?.split(" ")[0] || "Owner"}`
    : `Welcome, ${verifiedFamilyMemberName || "Family Member"}`;

  return (
    <div className="space-y-8 animate-fadeIn">

      {/* ── Hero Banner ───────────────────────────────────────────────── */}
      <div className="relative overflow-hidden rounded-3xl bg-gradient-to-br from-slate-950 via-indigo-950 to-purple-950 text-white p-6 sm:p-10 shadow-2xl">
        {/* Glows */}
        <div className="absolute -right-16 -top-16 w-72 h-72 rounded-full bg-indigo-500/20 blur-3xl pointer-events-none" />
        <div className="absolute -left-8 -bottom-8 w-56 h-56 rounded-full bg-purple-500/15 blur-3xl pointer-events-none" />

        <div className="relative z-10 flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
          <div className="space-y-3 max-w-2xl">
            <div className="flex items-center gap-2">
              <img src="/upgrdify-logo.png" alt="Upgrdify" className="h-6 w-auto brightness-0 invert opacity-80" />
              <span className="text-indigo-300 text-xs font-bold">— Family Financial Vault</span>
            </div>
            <h1 className="text-2xl sm:text-4xl font-extrabold tracking-tight leading-tight">
              {greeting} 👋
            </h1>
            <p className="text-slate-300 text-sm sm:text-base leading-relaxed">
              Your encrypted financial vault is active. Everything your family needs to know — secured, organized, and ready when it matters most.
            </p>
            <div className="flex flex-wrap gap-x-6 gap-y-2 text-xs text-slate-400 pt-1 border-t border-white/10">
              <span className="flex items-center gap-1.5"><Calendar className="w-3.5 h-3.5 text-indigo-400" /> Updated: {data.meta.lastUpdated}</span>
              <span className="flex items-center gap-1.5"><User className="w-3.5 h-3.5 text-indigo-400" /> Owner: {data.meta.informationOwner}</span>
              <span className="flex items-center gap-1.5"><ShieldCheck className="w-3.5 h-3.5 text-emerald-400" /> AES-256-GCM Encrypted</span>
              <span className="flex items-center gap-1.5"><Globe className="w-3.5 h-3.5 text-blue-400" /> Offline-First Vault</span>
            </div>
            <div className="pt-2">
              <button
                type="button"
                onClick={() => setTourOpen(true)}
                className="inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-xl bg-white/10 hover:bg-white/20 text-white font-semibold text-xs border border-white/20 transition-all cursor-pointer"
              >
                <Sparkles className="w-3.5 h-3.5 text-amber-300" />
                <span>Take 2-Min Vault Tour</span>
              </button>
            </div>
          </div>

          {/* Vault Health Score Dial */}
          <div className={`shrink-0 rounded-2xl ${colors.bg} border border-white/10 p-5 text-center min-w-[140px]`}>
            <div className={`text-5xl font-black ${colors.ring}`}>{score}%</div>
            <div className={`text-xs font-bold px-2 py-0.5 rounded-full border inline-block mt-2 ${colors.badge}`}>
              {colors.label}
            </div>
            <div className="text-xs text-slate-500 mt-1.5 font-medium">Vault Health</div>
            <div className="w-full bg-white/30 rounded-full h-1.5 mt-3">
              <div className={`${colors.bar} h-1.5 rounded-full transition-all`} style={{ width: `${score}%` }} />
            </div>
          </div>
        </div>
      </div>

      {/* ── Security Trust Bar ─────────────────────────────────────────── */}
      <div className="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden">
        <div className="bg-slate-900 px-5 py-3 flex items-center gap-2">
          <Lock className="w-4 h-4 text-emerald-400" />
          <span className="text-xs font-bold text-white">Upgrdify Security Guarantees Active</span>
        </div>
        <div className="grid grid-cols-2 md:grid-cols-4 divide-x divide-y md:divide-y-0 divide-slate-100">
          <TrustBadge icon={<Lock className="w-4 h-4" />} label="AES-256-GCM Encryption" sub="Client-side only. We can't see your data." />
          <TrustBadge icon={<Fingerprint className="w-4 h-4" />} label="3-Tier Verification" sub="Aadhaar + PAN + Logic Gate" />
          <TrustBadge icon={<Eye className="w-4 h-4" />} label="PII Masking" sub="Toggle to mask sensitive fields globally" />
          <TrustBadge icon={<Globe className="w-4 h-4" />} label="100% Offline-First" sub="Works without internet. No cloud." />
        </div>
      </div>

      {/* ── Upcoming Renewal Alerts ──────────────────────────────────── */}
      {renewalAlerts.length > 0 && (
        <div className="p-4 rounded-2xl bg-amber-50 border border-amber-200 text-xs flex flex-col sm:flex-row sm:items-center justify-between gap-3 shadow-xs">
          <div className="flex items-center gap-2.5 text-amber-900">
            <Bell className="w-4 h-4 text-amber-600 shrink-0 animate-bounce" />
            <span>
              <strong>Upcoming Renewals:</strong> {renewalAlerts.length} item{renewalAlerts.length === 1 ? "" : "s"} due within the next 30 days ({renewalAlerts.slice(0, 2).map((r) => `${r.title} due ${r.dueDate}`).join(", ")}).
            </span>
          </div>
          <button
            onClick={() => setActiveSection("renewals")}
            className="font-bold text-amber-800 hover:text-amber-950 underline shrink-0"
          >
            View Renewals &rarr;
          </button>
        </div>
      )}

      {/* ── P1-11 Nominee Completeness Tracker ────────────────────────── */}
      <div className="p-6 rounded-3xl bg-white border border-slate-200 shadow-sm space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div>
            <span className="text-[10px] font-bold uppercase tracking-wider text-emerald-700 bg-emerald-50 px-2.5 py-0.5 rounded-full border border-emerald-200">
              Nominee Completeness Health Check
            </span>
            <h3 className="text-lg font-bold text-slate-900 mt-1">
              Nominee Protection: {accountsWithNominees}/{allAccounts.length} Accounts Covered ({nomineePercent}%)
            </h3>
          </div>
          <button
            type="button"
            onClick={() => setActiveSection("nominees")}
            className="inline-flex items-center gap-1.5 px-4 py-2 rounded-xl bg-slate-900 hover:bg-slate-800 text-white text-xs font-semibold shadow transition-colors shrink-0"
          >
            <FileCheck2 className="w-4 h-4" />
            <span>Open Nominee Center</span>
          </button>
        </div>

        <div className="w-full bg-slate-100 rounded-full h-2.5 overflow-hidden">
          <div
            className={`h-2.5 rounded-full transition-all ${
              nomineePercent >= 80 ? "bg-emerald-500" : nomineePercent >= 50 ? "bg-amber-500" : "bg-rose-500"
            }`}
            style={{ width: `${nomineePercent}%` }}
          />
        </div>

        {missingNominees.length > 0 ? (
          <div className="space-y-2 pt-1">
            <span className="text-xs font-semibold text-rose-700 flex items-center gap-1">
              <AlertTriangle className="w-3.5 h-3.5" />
              <span>{missingNominees.length} account{missingNominees.length === 1 ? "" : "s"} require immediate nominee registration:</span>
            </span>
            <div className="flex flex-wrap gap-2">
              {missingNominees.map((acc, idx) => (
                <button
                  key={idx}
                  onClick={() => setActiveSection(acc.section)}
                  className="px-2.5 py-1 rounded-lg bg-rose-50 hover:bg-rose-100 border border-rose-200 text-rose-800 text-xs font-medium transition-colors"
                >
                  {acc.name} &rarr;
                </button>
              ))}
            </div>
          </div>
        ) : (
          <div className="flex items-center gap-2 text-xs text-emerald-700 font-medium">
            <CheckCircle2 className="w-4 h-4 text-emerald-600" />
            <span>All recorded bank accounts, fixed deposits, insurance, and demat folios have registered nominees!</span>
          </div>
        )}
      </div>

      {/* ── 3 Action Cards ────────────────────────────────────────────── */}
      <div>
        <h2 className="text-lg font-bold text-slate-900 mb-4 flex items-center gap-2">
          <Zap className="w-5 h-5 text-indigo-500" /> How would you like to explore?
        </h2>
        <div className="grid md:grid-cols-3 gap-5">
          <button
            onClick={() => openPresentation("bank_accounts")}
            className="group text-left p-6 rounded-2xl bg-gradient-to-br from-indigo-50 to-purple-50 hover:from-indigo-100 hover:to-purple-100 border-2 border-indigo-200 hover:border-indigo-400 shadow-sm hover:shadow-md transition-all flex flex-col justify-between"
          >
            <div className="space-y-3">
              <div className="w-11 h-11 rounded-xl bg-indigo-600 text-white flex items-center justify-center group-hover:scale-105 transition-transform shadow-md shadow-indigo-200">
                <Compass className="w-5 h-5" />
              </div>
              <div>
                <span className="text-[10px] font-black uppercase tracking-widest text-indigo-600">Interactive Presentation</span>
                <h3 className="text-lg font-bold text-slate-900 mt-0.5">🟢 I want to understand everything</h3>
              </div>
              <p className="text-sm text-slate-600 leading-relaxed">
                Step-by-step guided presentation through every financial category. Simple language, no jargon.
              </p>
            </div>
            <div className="mt-5 flex items-center gap-2 text-sm font-bold text-indigo-600 group-hover:text-indigo-800">
              Start Complete Guide <ArrowRight className="w-4 h-4 group-hover:translate-x-1 transition-transform" />
            </div>
          </button>

          <button
            onClick={() => { setActiveSection("emergency"); window.scrollTo({ top: 0, behavior: "smooth" }); }}
            className="group text-left p-6 rounded-2xl bg-gradient-to-br from-rose-50 to-amber-50 hover:from-rose-100 hover:to-amber-100 border-2 border-rose-200 hover:border-rose-400 shadow-sm hover:shadow-md transition-all flex flex-col justify-between"
          >
            <div className="space-y-3">
              <div className="w-11 h-11 rounded-xl bg-rose-600 text-white flex items-center justify-center group-hover:scale-105 transition-transform shadow-md shadow-rose-200">
                <AlertTriangle className="w-5 h-5" />
              </div>
              <div>
                <span className="text-[10px] font-black uppercase tracking-widest text-rose-600">Crisis Action Hub</span>
                <h3 className="text-lg font-bold text-slate-900 mt-0.5">🔴 I need help right now</h3>
              </div>
              <p className="text-sm text-slate-600 leading-relaxed">
                Emergency step-by-step checklists: hospitalization, claims, breadwinner unavailable.
              </p>
            </div>
            <div className="mt-5 flex items-center gap-2 text-sm font-bold text-rose-600 group-hover:text-rose-800">
              Open Emergency Guide <ArrowRight className="w-4 h-4 group-hover:translate-x-1 transition-transform" />
            </div>
          </button>

          <button
            onClick={onOpenSearch}
            className="group text-left p-6 rounded-2xl bg-gradient-to-br from-blue-50 to-teal-50 hover:from-blue-100 hover:to-teal-100 border-2 border-blue-200 hover:border-blue-400 shadow-sm hover:shadow-md transition-all flex flex-col justify-between"
          >
            <div className="space-y-3">
              <div className="w-11 h-11 rounded-xl bg-blue-600 text-white flex items-center justify-center group-hover:scale-105 transition-transform shadow-md shadow-blue-200">
                <Search className="w-5 h-5" />
              </div>
              <div>
                <span className="text-[10px] font-black uppercase tracking-widest text-blue-600">Instant Lookup</span>
                <h3 className="text-lg font-bold text-slate-900 mt-0.5">🔵 I need a specific item</h3>
              </div>
              <p className="text-sm text-slate-600 leading-relaxed">
                Search across all 22 sections — account numbers, policy IDs, document locations, contacts.
              </p>
            </div>
            <div className="mt-5 flex items-center gap-2 text-sm font-bold text-blue-600 group-hover:text-blue-800">
              Search All Records <ArrowRight className="w-4 h-4 group-hover:translate-x-1 transition-transform" />
            </div>
          </button>
        </div>
      </div>

      {/* ── Vault Stats + Checklist Progress ─────────────────────────── */}
      <div className="grid md:grid-cols-2 gap-6">
        {/* Quick Stats */}
        <div className="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm space-y-5">
          <h3 className="text-base font-bold text-slate-900 flex items-center gap-2">
            <TrendingUp className="w-4 h-4 text-indigo-500" /> Vault Snapshot
          </h3>
          <div className="grid grid-cols-2 gap-3">
            {[
              { icon: <Landmark className="w-4 h-4 text-emerald-600" />, value: totalBankBalance, label: "Bank Accounts", section: "bank_accounts" as const },
              { icon: <ShieldCheck className="w-4 h-4 text-blue-600" />, value: totalInsurances, label: "Insurance Policies", section: "insurance" as const },
              { icon: <FileText className="w-4 h-4 text-amber-600" />, value: totalDocuments, label: "Documents Indexed", section: "documents" as const },
              { icon: <KeyRound className="w-4 h-4 text-purple-600" />, value: "🔐", label: "Vault Encrypted", section: "settings" as const },
            ].map(item => (
              <button
                key={item.section}
                onClick={() => setActiveSection(item.section)}
                className="p-4 rounded-xl bg-slate-50 hover:bg-indigo-50 border border-slate-100 hover:border-indigo-200 text-left transition-all group"
              >
                <div className="mb-2">{item.icon}</div>
                <div className="text-2xl font-black text-slate-900 group-hover:text-indigo-700">{item.value}</div>
                <div className="text-xs text-slate-500 font-medium">{item.label}</div>
              </button>
            ))}
          </div>
        </div>

        {/* Vault Health Checklist */}
        <div className="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-base font-bold text-slate-900 flex items-center gap-2">
              <Sparkles className="w-4 h-4 text-amber-500" /> Vault Health Score
            </h3>
            <span className={`text-sm font-black px-3 py-1 rounded-full border ${colors.badge}`}>
              {score}% — {colors.label}
            </span>
          </div>
          <div className="w-full bg-slate-100 rounded-full h-2 mb-4">
            <div className={`${colors.bar} h-2 rounded-full transition-all duration-700`} style={{ width: `${score}%` }} />
          </div>
          <div className="space-y-2 max-h-52 overflow-y-auto pr-1">
            {checks.map((check, i) => (
              <div key={i} className={`flex items-center gap-3 p-2 rounded-lg text-xs ${check.done ? "bg-emerald-50 text-emerald-800" : "bg-slate-50 text-slate-500"}`}>
                <ShieldCheck className={`w-3.5 h-3.5 shrink-0 ${check.done ? "text-emerald-500" : "text-slate-300"}`} />
                {check.label}
                {check.done && <span className="ml-auto text-[10px] font-bold text-emerald-600">+{check.weight}pts</span>}
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* ── India-specific USP Strip ──────────────────────────────────── */}
      <div className="bg-gradient-to-r from-indigo-600 via-purple-600 to-pink-600 rounded-2xl p-6 text-white">
        <div className="flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
          <div>
            <div className="text-xs font-black uppercase tracking-widest text-indigo-200 mb-1">Why Upgrdify?</div>
            <h3 className="text-xl font-extrabold mb-1">Built specifically for Indian families.</h3>
            <p className="text-indigo-100 text-sm leading-relaxed max-w-2xl">
              Banks, FDs, LIC & term insurance, EPF/NPS/PPF, mutual funds, gold, property, PAN, Aadhaar — every Indian financial instrument covered in one encrypted vault.
            </p>
          </div>
          <div className="flex flex-col gap-2 shrink-0">
            <button
              onClick={() => setActiveSection("settings")}
              className="bg-white/20 hover:bg-white/30 text-white text-sm font-bold px-5 py-2.5 rounded-xl transition-colors flex items-center gap-2 backdrop-blur"
            >
              <Users className="w-4 h-4" /> Manage Family Members
            </button>
            <button
              onClick={() => setActiveSection("emergency")}
              className="bg-white text-indigo-700 hover:bg-indigo-50 text-sm font-bold px-5 py-2.5 rounded-xl transition-colors flex items-center gap-2"
            >
              <AlertTriangle className="w-4 h-4" /> Open Emergency Guide
            </button>
          </div>
        </div>

        <div className="grid grid-cols-3 md:grid-cols-6 gap-3 mt-6 pt-5 border-t border-white/20">
          {["🏦 Banks & FDs", "🛡 Insurance", "📈 Investments", "🏠 Property", "💰 EPF/PPF", "📋 Documents"].map(item => (
            <div key={item} className="text-center text-xs font-semibold text-indigo-100">{item}</div>
          ))}
        </div>
      </div>

      {/* ── Checklist Progress ────────────────────────────────────────── */}
      <div className="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-4">
          <div>
            <h3 className="text-base font-bold text-slate-900">Family Preparedness Checklist</h3>
            <p className="text-xs text-slate-500">{completedChecklist} of {totalChecklist} tasks completed</p>
          </div>
          <div className="flex items-center gap-3">
            <span className="text-sm font-bold text-emerald-700">{progressPercent}% Ready</span>
            <div className="w-32 bg-slate-100 h-2.5 rounded-full overflow-hidden">
              <div className="bg-emerald-500 h-full rounded-full transition-all duration-500" style={{ width: `${progressPercent}%` }} />
            </div>
          </div>
        </div>
        <button
          onClick={() => setActiveSection("checklist")}
          className="text-sm font-bold text-indigo-600 hover:text-indigo-800 flex items-center gap-1 transition-colors"
        >
          View Full Checklist <ArrowRight className="w-4 h-4" />
        </button>
      </div>

      <SectionFooter
        rememberText="Upgrdify is built on one belief: your family should never struggle to access wealth that rightfully belongs to them. Every account you add today saves them weeks of confusion tomorrow."
        nextSectionId="emergency"
        nextSectionLabel="Emergency Guide"
      />

      <OnboardingTour
        isOpen={tourOpen}
        onClose={() => setTourOpen(false)}
        onNavigateToSection={(s) => setActiveSection(s as any)}
      />
    </div>
  );
};
