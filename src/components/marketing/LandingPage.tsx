import React, { useState } from "react";
import {
  Lock, Shield, Heart, ChevronRight, Activity, Check,
  Zap, Fingerprint, AlertTriangle, BookOpen,
  FileText, IndianRupee, Printer,
  ArrowRight, Globe, Star, TrendingUp, Database, Cpu,
  Sparkles, Share2, Menu, X
} from "lucide-react";

interface LandingPageProps {
  onEnterApp: () => void;
  onOpenInvestor: () => void;
}

// ─── Reusable Pill Badge ─────────────────────────────────────────────────────
const Pill: React.FC<{ children: React.ReactNode; color?: string }> = ({
  children, color = "bg-indigo-100 text-indigo-700 border-indigo-200"
}) => (
  <span className={`inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-bold border ${color}`}>
    {children}
  </span>
);

// ─── Trust Badge ─────────────────────────────────────────────────────────────
const TrustBadge: React.FC<{ icon: React.ReactNode; label: string }> = ({ icon, label }) => (
  <div className="flex items-center gap-2 text-slate-300 text-xs font-medium">
    <span className="text-indigo-400">{icon}</span>
    {label}
  </div>
);

// ─── USP Feature Card ────────────────────────────────────────────────────────
const FeatureCard: React.FC<{
  icon: React.ReactNode;
  color: string;
  title: string;
  desc: string;
  tag?: string;
}> = ({ icon, color, title, desc, tag }) => (
  <div className="bg-white p-7 rounded-2xl border border-slate-100 shadow-sm hover:shadow-lg transition-all hover:-translate-y-1 group flex flex-col justify-between">
    <div>
      <div className={`w-12 h-12 rounded-xl flex items-center justify-center mb-5 ${color}`}>
        {icon}
      </div>
      {tag && (
        <span className="text-[10px] font-black uppercase tracking-widest text-indigo-500 mb-2 block">{tag}</span>
      )}
      <h3 className="text-lg font-bold text-slate-900 mb-2 group-hover:text-indigo-700 transition-colors">{title}</h3>
      <p className="text-slate-500 text-sm leading-relaxed">{desc}</p>
    </div>
  </div>
);

// ─── Problem Stat Card ───────────────────────────────────────────────────────
const StatCard: React.FC<{ value: string; label: string; source: string; accent: string }> = ({
  value, label, source, accent
}) => (
  <div className={`bg-white rounded-2xl p-6 border-l-4 ${accent} shadow-sm`}>
    <div className="text-3xl font-black text-slate-900 mb-1">{value}</div>
    <div className="text-sm font-semibold text-slate-700 mb-1">{label}</div>
    <div className="text-xs text-slate-400">{source}</div>
  </div>
);

// ─── Comparison Row ──────────────────────────────────────────────────────────
const CompRow: React.FC<{ feature: string; upgrdify: boolean; others: boolean }> = ({
  feature, upgrdify, others
}) => (
  <tr className="border-b border-slate-100 last:border-0">
    <td className="py-3 px-4 text-sm text-slate-700 font-medium">{feature}</td>
    <td className="py-3 px-6 text-center">
      {upgrdify
        ? <Check className="w-5 h-5 text-emerald-500 mx-auto" />
        : <span className="text-slate-300 text-lg mx-auto block text-center">—</span>}
    </td>
    <td className="py-3 px-6 text-center">
      {others
        ? <Check className="w-5 h-5 text-slate-400 mx-auto" />
        : <span className="text-slate-300 text-lg mx-auto block text-center">—</span>}
    </td>
  </tr>
);

// ─── Pricing Card ─────────────────────────────────────────────────────────────
const PricingCard: React.FC<{
  name: string; price: string; period: string;
  features: string[]; cta: string; featured?: boolean;
  onCta: () => void; accent?: string;
}> = ({ name, price, period, features, cta, featured, onCta, accent = "text-indigo-500" }) => (
  <div className={`relative rounded-3xl p-8 flex flex-col ${featured
    ? "bg-gradient-to-b from-indigo-600 to-purple-700 text-white shadow-2xl shadow-indigo-300 md:-translate-y-4"
    : "bg-white border border-slate-200 shadow-sm"}`}
  >
    {featured && (
      <div className="absolute -top-3 left-1/2 -translate-x-1/2 bg-amber-400 text-amber-900 text-[10px] font-black px-4 py-1.5 rounded-full uppercase tracking-wider shadow">
        ⭐ Most Popular
      </div>
    )}
    <h3 className={`text-base font-bold mb-2 ${featured ? "text-indigo-200" : "text-slate-500"}`}>{name}</h3>
    <div className="flex items-baseline gap-1 mb-6">
      <span className={`text-4xl font-black ${featured ? "text-white" : "text-slate-900"}`}>{price}</span>
      <span className={`text-sm font-medium ${featured ? "text-indigo-200" : "text-slate-400"}`}>{period}</span>
    </div>
    <ul className="space-y-3 mb-8 flex-1">
      {features.map((f, i) => (
        <li key={i} className={`flex items-start gap-3 text-sm ${featured ? "text-white" : "text-slate-700"}`}>
          <Check className={`w-4 h-4 shrink-0 mt-0.5 ${featured ? "text-amber-400" : accent}`} />
          {f}
        </li>
      ))}
    </ul>
    <button
      onClick={onCta}
      className={`w-full font-bold py-3 rounded-xl transition-all ${featured
        ? "bg-white text-indigo-700 hover:bg-indigo-50 shadow-sm"
        : "bg-slate-100 hover:bg-slate-200 text-slate-800"}`}
    >
      {cta}
    </button>
  </div>
);

// ─── Main Landing Page ────────────────────────────────────────────────────────
export const LandingPage: React.FC<LandingPageProps> = ({ onEnterApp, onOpenInvestor }) => {
  // Interactive Risk Assessment State
  const [calcAnswers, setCalcAnswers] = useState({
    hasWill: false,
    hasNominees: true,
    knowsStorage: false,
    hasOfflineVault: false,
  });

  const toggleCalc = (key: keyof typeof calcAnswers) => {
    setCalcAnswers((prev) => ({ ...prev, [key]: !prev[key] }));
  };
  const scoreYes = Object.values(calcAnswers).filter(Boolean).length;
  const vulnerabilityPercent = Math.round(((4 - scoreYes) / 4) * 100);

  const [menuOpen, setMenuOpen] = useState(false);
  const closeMenu = () => setMenuOpen(false);

  return (
    <div className="min-h-screen bg-white text-slate-900 font-sans">

      {/* ── Sticky Nav ─────────────────────────────────────────────────── */}
      <header className="bg-white/95 backdrop-blur-md border-b border-slate-100 sticky top-0 z-50">
        <div className="px-6 py-3.5 flex items-center justify-between">
          {/* Logo */}
          <div className="flex items-center gap-3">
            <img src="/upgrdify-logo.png" alt="Upgrdify" className="h-14 w-auto object-contain" />
            <div className="w-px h-8 bg-slate-200" />
            <span className="text-sm font-bold text-slate-700 tracking-tight whitespace-nowrap">Family Financial Vault</span>
          </div>

          {/* Desktop Nav */}
          <nav className="hidden md:flex gap-8 text-sm font-medium text-slate-600">
            <a href="#problem" className="hover:text-indigo-600 transition-colors">The Crisis</a>
            <a href="#calculator" className="hover:text-indigo-600 transition-colors">Risk Check</a>
            <a href="#features" className="hover:text-indigo-600 transition-colors">24 Sections</a>
            <a href="#pricing" className="hover:text-indigo-600 transition-colors">Pricing</a>
          </nav>

          {/* Desktop CTA + Hamburger */}
          <div className="flex items-center gap-2.5">
            <button
              onClick={onOpenInvestor}
              className="hidden md:flex items-center gap-1.5 text-xs font-bold text-indigo-700 bg-indigo-50 px-3 py-1.5 rounded-xl border border-indigo-200 hover:bg-indigo-100 transition-all"
            >
              <Activity className="w-3.5 h-3.5 text-indigo-600" />
              <span>Investor Portal</span>
            </button>
            <button
              onClick={onEnterApp}
              className="hidden md:flex bg-indigo-600 hover:bg-indigo-700 text-white px-4 py-2 rounded-xl text-sm font-bold shadow-md shadow-indigo-200 transition-all items-center gap-1"
            >
              <span>Open Vault</span>
              <ChevronRight className="w-4 h-4" />
            </button>

            {/* Mobile: Open Vault + Hamburger */}
            <button
              onClick={onEnterApp}
              className="md:hidden bg-indigo-600 hover:bg-indigo-700 text-white px-3 py-1.5 rounded-xl text-xs font-bold shadow-md shadow-indigo-200 transition-all flex items-center gap-1"
            >
              Open Vault
            </button>
            <button
              onClick={() => setMenuOpen((o) => !o)}
              className="md:hidden p-2 rounded-xl text-slate-700 hover:bg-slate-100 transition-all"
              aria-label="Toggle menu"
            >
              {menuOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
            </button>
          </div>
        </div>

        {/* Mobile Dropdown Menu */}
        {menuOpen && (
          <div className="md:hidden border-t border-slate-100 bg-white px-6 py-4 flex flex-col gap-1 shadow-lg">
            <a href="#problem" onClick={closeMenu} className="flex items-center gap-3 px-3 py-3 rounded-xl text-sm font-semibold text-slate-700 hover:bg-indigo-50 hover:text-indigo-700 transition-all">
              <AlertTriangle className="w-4 h-4 text-indigo-500" /> The Crisis
            </a>
            <a href="#calculator" onClick={closeMenu} className="flex items-center gap-3 px-3 py-3 rounded-xl text-sm font-semibold text-slate-700 hover:bg-indigo-50 hover:text-indigo-700 transition-all">
              <Shield className="w-4 h-4 text-indigo-500" /> Risk Check
            </a>
            <a href="#features" onClick={closeMenu} className="flex items-center gap-3 px-3 py-3 rounded-xl text-sm font-semibold text-slate-700 hover:bg-indigo-50 hover:text-indigo-700 transition-all">
              <BookOpen className="w-4 h-4 text-indigo-500" /> 24 Sections
            </a>
            <a href="#pricing" onClick={closeMenu} className="flex items-center gap-3 px-3 py-3 rounded-xl text-sm font-semibold text-slate-700 hover:bg-indigo-50 hover:text-indigo-700 transition-all">
              <IndianRupee className="w-4 h-4 text-indigo-500" /> Pricing
            </a>
            <div className="border-t border-slate-100 mt-2 pt-3">
              <button
                onClick={() => { closeMenu(); onOpenInvestor(); }}
                className="w-full flex items-center gap-2 px-3 py-3 rounded-xl text-sm font-bold text-indigo-700 bg-indigo-50 border border-indigo-200 hover:bg-indigo-100 transition-all"
              >
                <Activity className="w-4 h-4" /> Investor Portal
              </button>
            </div>
          </div>
        )}
      </header>

      {/* ── Hero ──────────────────────────────────────────────────────── */}
      <section className="relative overflow-hidden bg-gradient-to-br from-slate-950 via-indigo-950 to-purple-950 text-white">
        {/* Background glows */}
        <div className="absolute top-0 left-1/4 w-96 h-96 bg-indigo-500/20 rounded-full blur-3xl pointer-events-none" />
        <div className="absolute bottom-0 right-1/4 w-96 h-96 bg-purple-500/20 rounded-full blur-3xl pointer-events-none" />

        <div className="relative max-w-6xl mx-auto px-6 py-20 md:py-32 text-center">
          <div className="inline-flex items-center gap-2 bg-gradient-to-r from-amber-400/20 to-indigo-400/20 text-amber-300 border border-amber-400/30 px-4 py-1.5 rounded-full text-xs font-bold uppercase tracking-widest mb-8">
            <Zap className="w-3.5 h-3.5" /> India’s 1st Zero-Knowledge Family Vault • DPDP Act 2023 Compliant
          </div>

          <h1 className="text-4xl sm:text-6xl md:text-7xl font-extrabold leading-tight tracking-tight mb-6">
            Your family deserves to know<br />
            <span className="bg-gradient-to-r from-indigo-400 via-purple-400 to-pink-400 bg-clip-text text-transparent">
              what happens to your wealth.
            </span>
          </h1>

          <p className="text-slate-300 text-lg md:text-xl max-w-3xl mx-auto mb-10 leading-relaxed">
            Upgrdify organizes all <strong className="text-white">24 financial facets</strong> — from Bank accounts, Demat, EPF &amp; Post Office schemes to Registered Wills, DigiLocker records, and hospital emergency cards — with <strong className="text-indigo-300">100% offline AES-256 encryption</strong>.
          </p>

          <div className="flex flex-col sm:flex-row gap-4 justify-center mb-12">
            <button
              onClick={onEnterApp}
              className="bg-gradient-to-r from-indigo-500 to-purple-600 hover:from-indigo-600 hover:to-purple-700 text-white px-8 py-4 rounded-2xl font-bold text-base sm:text-lg shadow-xl shadow-indigo-900/40 transition-all flex items-center justify-center gap-2"
            >
              <span>Access Your Free Vault</span>
              <ArrowRight className="w-5 h-5" />
            </button>
            <button
              onClick={onOpenInvestor}
              className="bg-white/10 hover:bg-white/20 text-white border border-white/20 px-8 py-4 rounded-2xl font-bold text-base sm:text-lg transition-all flex items-center justify-center gap-2 backdrop-blur"
            >
              <TrendingUp className="w-5 h-5 text-emerald-400" />
              <span>Pitch Deck &amp; Economics</span>
            </button>
          </div>

          {/* Trust row */}
          <div className="flex flex-wrap items-center justify-center gap-x-8 gap-y-3 pt-4 border-t border-white/10">
            <TrustBadge icon={<Lock className="w-4 h-4" />} label="Client-Side AES-256-GCM Encryption" />
            <TrustBadge icon={<Fingerprint className="w-4 h-4" />} label="Salted SHA-256 UIDAI Compliance" />
            <TrustBadge icon={<Globe className="w-4 h-4" />} label="100% Offline-First PWA" />
            <TrustBadge icon={<Database className="w-4 h-4" />} label="Zero-Knowledge (We Never See Plaintext)" />
          </div>
        </div>
      </section>

      {/* ── The Problem ────────────────────────────────────────────────── */}
      <section id="problem" className="bg-slate-50 py-20 border-b border-slate-100">
        <div className="max-w-6xl mx-auto px-6">
          <div className="text-center mb-14">
            <Pill color="bg-rose-100 text-rose-700 border-rose-200">
              <AlertTriangle className="w-3 h-3" /> The Indian Reality
            </Pill>
            <h2 className="text-3xl md:text-4xl font-extrabold text-slate-900 mt-4 mb-4">
              ₹1.82 Lakh Crore is waiting in dormant accounts.<br />
              <span className="text-rose-600">Families simply don't know it exists.</span>
            </h2>
            <p className="text-slate-500 max-w-2xl mx-auto">
              Every year, thousands of crores in bank accounts, insurance policies, EPF, and demat holdings go unclaimed — because grieving families never received a clear roadmap of what was owned, where physical documents are stored, and who was nominated.
            </p>
          </div>

          <div className="grid md:grid-cols-3 gap-6 mb-10">
            <StatCard
              value="₹42,270 Cr+"
              label="Unclaimed bank deposits in India"
              source="RBI DEA Fund Official Report"
              accent="border-rose-500"
            />
            <StatCard
              value="₹25,490 Cr"
              label="Unclaimed insurance policies"
              source="IRDAI Annual Statistics"
              accent="border-amber-500"
            />
            <StatCard
              value="₹56,800 Cr"
              label="Unclaimed Demat shares & dividends"
              source="MCA Investor Protection (IEPF)"
              accent="border-purple-500"
            />
          </div>

          <div className="bg-white rounded-3xl border border-slate-200 p-8 shadow-sm text-center max-w-3xl mx-auto space-y-2">
            <p className="text-slate-800 text-lg font-semibold leading-relaxed">
              "People use passwords and locks to protect their wealth from strangers.<br />
              In doing so, they accidentally hide it from their own families when it matters most."
            </p>
            <p className="text-xs text-indigo-600 font-bold">— Upgrdify Core Mission</p>
          </div>
        </div>
      </section>

      {/* ── Interactive Risk Calculator ─────────────────────────────────── */}
      <section id="calculator" className="py-20 bg-white border-b border-slate-100">
        <div className="max-w-4xl mx-auto px-6">
          <div className="text-center mb-12">
            <Pill color="bg-indigo-100 text-indigo-700 border-indigo-200">
              <Sparkles className="w-3 h-3" /> Quick Self-Audit
            </Pill>
            <h2 className="text-3xl md:text-4xl font-extrabold text-slate-900 mt-3 mb-2">
              Is Your Family Vulnerable to Frozen Assets?
            </h2>
            <p className="text-sm text-slate-500">Answer 4 quick questions to compute your family's emergency financial preparedness score.</p>
          </div>

          <div className="bg-slate-50 rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
            <div className="space-y-3">
              {[
                { key: "hasWill" as const, q: "Do you have a legally registered Will executed before witnesses?" },
                { key: "hasNominees" as const, q: "Are 100% of your bank accounts, Demat folios, and FDs updated with valid nominees?" },
                { key: "knowsStorage" as const, q: "Does your spouse or child know the exact drawer or safe where original property deeds & insurance bonds reside?" },
                { key: "hasOfflineVault" as const, q: "Does your family have a secure, zero-knowledge offline emergency summary that works without internet?" },
              ].map((item, idx) => {
                const isYes = calcAnswers[item.key];
                return (
                  <div
                    key={item.key}
                    onClick={() => toggleCalc(item.key)}
                    className="p-4 rounded-2xl bg-white border border-slate-200 hover:border-indigo-300 flex items-center justify-between cursor-pointer transition-all shadow-sm"
                  >
                    <div className="flex items-center gap-3 pr-4">
                      <span className="w-6 h-6 rounded-full bg-slate-100 text-slate-600 font-bold text-xs flex items-center justify-center shrink-0">
                        {idx + 1}
                      </span>
                      <span className="text-xs sm:text-sm font-semibold text-slate-800">{item.q}</span>
                    </div>
                    <button
                      type="button"
                      className={`px-3 py-1.5 rounded-xl text-xs font-bold transition-colors shrink-0 ${
                        isYes
                          ? "bg-emerald-600 text-white"
                          : "bg-slate-100 text-slate-500 hover:bg-slate-200"
                      }`}
                    >
                      {isYes ? "Yes ✓" : "No ✕"}
                    </button>
                  </div>
                );
              })}
            </div>

            {/* Assessment Result Output */}
            <div className={`p-6 rounded-2xl border flex flex-col sm:flex-row items-center justify-between gap-4 transition-all ${
              vulnerabilityPercent > 50
                ? "bg-rose-50 border-rose-200 text-rose-950"
                : vulnerabilityPercent > 20
                ? "bg-amber-50 border-amber-200 text-amber-950"
                : "bg-emerald-50 border-emerald-200 text-emerald-950"
            }`}>
              <div>
                <div className="flex items-center gap-2">
                  <span className="text-xs font-bold uppercase tracking-wider">
                    {vulnerabilityPercent > 50 ? "High Family Risk" : vulnerabilityPercent > 20 ? "Moderate Exposure" : "Excellent Preparedness"}
                  </span>
                  <span className="text-xs font-black px-2 py-0.5 rounded-full bg-white border">
                    {vulnerabilityPercent}% Vulnerability Score
                  </span>
                </div>
                <p className="text-xs mt-1 leading-relaxed opacity-90">
                  {vulnerabilityPercent > 50
                    ? "Your family faces severe risks of frozen accounts, legal succession delays (2-3 years), and lost assets in an emergency."
                    : vulnerabilityPercent > 20
                    ? "Good foundation, but missing Will registry or document tracking could cause months of institutional friction."
                    : "You are in the top 5% of prepared Indian households. Upgrdify keeps it synchronized and encrypted."}
                </p>
              </div>
              <button
                onClick={onEnterApp}
                className="px-5 py-2.5 rounded-xl bg-slate-900 hover:bg-slate-800 text-white font-bold text-xs whitespace-nowrap shadow-md transition-all shrink-0"
              >
                Fix in Upgrdify Vault →
              </button>
            </div>
          </div>
        </div>
      </section>

      {/* ── Feature Grid ───────────────────────────────────────────────── */}
      <section id="features" className="py-20 bg-slate-50 border-b border-slate-100">
        <div className="max-w-6xl mx-auto px-6">
          <div className="text-center mb-14">
            <Pill color="bg-purple-100 text-purple-700 border-purple-200">
              <Cpu className="w-3 h-3" /> Complete Product Scope
            </Pill>
            <h2 className="text-3xl md:text-4xl font-extrabold text-slate-900 mt-4 mb-4">
              24 Sections. One Sovereign Vault.
            </h2>
            <p className="text-slate-500 max-w-2xl mx-auto">
              Upgrdify covers every asset class relevant to Indian families — built by engineers and legal scholars who understand the Indian regulatory landscape.
            </p>
          </div>

          <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
            <FeatureCard
              icon={<Lock className="w-6 h-6 text-indigo-600" />}
              color="bg-indigo-100"
              tag="Security Core"
              title="Zero-Knowledge Encryption"
              desc="Client-side AES-256-GCM encryption with PBKDF2 key derivation. Your financial records are encrypted before leaving your browser. Upgrdify servers have zero plaintext knowledge."
            />
            <FeatureCard
              icon={<Globe className="w-6 h-6 text-purple-600" />}
              color="bg-purple-100"
              tag="Localization"
              title="Full Hindi (हिंदी) Support"
              desc="Instant toggle between English and Hindi. Senior parents and family members can read passbook storage locations, emergency instructions, and contacts in their preferred language."
            />
            <FeatureCard
              icon={<Shield className="w-6 h-6 text-blue-600" />}
              color="bg-blue-100"
              tag="Government Integration"
              title="DigiLocker Verified Records"
              desc="Conforming to Section 9A of the IT Act. Synchronize official UIDAI metadata, PAN records, and vehicle registration certificates with verifiable government authenticity."
            />
            <FeatureCard
              icon={<IndianRupee className="w-6 h-6 text-emerald-600" />}
              color="bg-emerald-100"
              tag="Section 23"
              title="Post Office &amp; Small Savings"
              desc="Dedicated tracker for Sukanya Samriddhi Yojana (SSY), National Savings Certificate (NSC), Senior Citizen Savings (SCSS), POMIS, and PMJJBY with 80C/EEE tax badges."
            />
            <FeatureCard
              icon={<FileText className="w-6 h-6 text-amber-600" />}
              color="bg-amber-100"
              tag="Section 24"
              title="Will &amp; Succession Guide"
              desc="Supreme Court 'Nominee ≠ Legal Heir' explainer, SRO registered Will custody, Class I legal heir shares, and confidential personal letters for peace of mind."
            />
            <FeatureCard
              icon={<AlertTriangle className="w-6 h-6 text-rose-600" />}
              color="bg-rose-100"
              tag="Emergency Hub"
              title="7-Phase Death Claim Timeline"
              desc="From immediate 24h hospital procedures to Day 3 municipal death certificates, Week 2 term claims, Month 2 mutual fund transmission, and Month 6 tax returns."
            />
            <FeatureCard
              icon={<Share2 className="w-6 h-6 text-green-600" />}
              color="bg-green-100"
              tag="Hospital Continuity"
              title="WhatsApp Emergency Share"
              desc="One-click sanitized WhatsApp card generator containing patient blood group, health insurance TPA policy numbers, and family doctor contacts for immediate hospital cashless admission."
            />
            <FeatureCard
              icon={<Cpu className="w-6 h-6 text-teal-600" />}
              color="bg-teal-100"
              tag="PWA Architecture"
              title="100% Offline-First PWA"
              desc="Works without network connectivity. Installable directly to home screens on Android & iOS. Access critical medical contacts and policy numbers even inside hospital basements."
            />
            <FeatureCard
              icon={<Printer className="w-6 h-6 text-slate-600" />}
              color="bg-slate-100"
              tag="Physical Backup"
              title="Printable Emergency Binder"
              desc="Generate a beautifully formatted physical binder of your entire 24-section estate. Keep one copy inside your home safe for zero-technology family resilience."
            />
          </div>
        </div>
      </section>

      {/* ── Comparison Table ────────────────────────────────────────────── */}
      <section className="py-20 bg-white border-b border-slate-100">
        <div className="max-w-4xl mx-auto px-6">
          <div className="text-center mb-14">
            <Pill color="bg-emerald-100 text-emerald-700 border-emerald-200">
              <Star className="w-3 h-3" /> Competitive Benchmark
            </Pill>
            <h2 className="text-3xl md:text-4xl font-extrabold text-slate-900 mt-4 mb-4">
              Built Specifically for the Indian Family Reality
            </h2>
            <p className="text-slate-500">Generic password managers and Excel spreadsheets fail Indian succession law and emergency logistics.</p>
          </div>

          <div className="rounded-2xl border border-slate-200 overflow-hidden shadow-sm">
            <table className="w-full">
              <thead>
                <tr className="bg-slate-50 border-b border-slate-200">
                  <th className="text-left py-4 px-4 text-sm font-bold text-slate-700">Capabilities</th>
                  <th className="py-4 px-6 text-center">
                    <span className="bg-indigo-600 text-white text-xs font-bold px-3 py-1.5 rounded-full">Upgrdify</span>
                  </th>
                  <th className="py-4 px-6 text-center text-sm font-bold text-slate-400">Generic Password Managers</th>
                </tr>
              </thead>
              <tbody>
                <CompRow feature="Client-Side AES-256-GCM Encryption" upgrdify={true} others={true} />
                <CompRow feature="India-Specific 24 Categories (EPF, PPF, SSY, NSC)" upgrdify={true} others={false} />
                <CompRow feature="Full Hindi (हिंदी) Localization" upgrdify={true} others={false} />
                <CompRow feature="Supreme Court 'Nominee ≠ Legal Heir' Succession Guide" upgrdify={true} others={false} />
                <CompRow feature="DigiLocker Official MeitY Integration" upgrdify={true} others={false} />
                <CompRow feature="WhatsApp Hospital Cashless Card Share" upgrdify={true} others={false} />
                <CompRow feature="DPDP Act 2023 & UIDAI Section 29 Salted Hashing" upgrdify={true} others={false} />
                <CompRow feature="7-Phase Bereavement Claim Timeline" upgrdify={true} others={false} />
                <CompRow feature="100% Offline-First Progressive Web App" upgrdify={true} others={false} />
                <CompRow feature="Printable Emergency Physical Binder" upgrdify={true} others={false} />
              </tbody>
            </table>
          </div>
        </div>
      </section>

      {/* ── Pricing ────────────────────────────────────────────────────── */}
      <section id="pricing" className="py-20 bg-slate-50 border-b border-slate-100">
        <div className="max-w-6xl mx-auto px-6">
          <div className="text-center mb-14">
            <Pill color="bg-amber-100 text-amber-700 border-amber-200">
              <IndianRupee className="w-3 h-3" /> Transparent Pricing
            </Pill>
            <h2 className="text-3xl md:text-4xl font-extrabold text-slate-900 mt-4 mb-4">
              Less than a Cup of Tea per Month.<br />Peace of Mind for a Lifetime.
            </h2>
            <p className="text-slate-500">Simple, honest pricing — no hidden charges, no auto-renewals without consent.</p>
          </div>

          <div className="grid md:grid-cols-3 gap-8 max-w-5xl mx-auto items-start">
            <PricingCard
              name="Basic Free"
              price="₹0"
              period="/forever"
              features={[
                "Up to 3 bank accounts",
                "Emergency contacts & blood group",
                "1 insurance policy record",
                "Emergency guide access",
                "DPDP Act 2023 compliant",
              ]}
              cta="Start for Free"
              onCta={onEnterApp}
            />
            <PricingCard
              name="Upgrdify Pro"
              price="₹249"
              period="/year · just ₹21/month"
              features={[
                "All 24 financial categories — unlimited entries",
                "AES-256 encrypted document vault",
                "DigiLocker verified documents",
                "Will & Succession legal guide",
                "7-phase bereavement claim timeline",
                "WhatsApp hospital emergency card",
                "Printable emergency binder (PDF)",
                "Offline PWA — works without internet",
              ]}
              cta="Get Full Vault – ₹249/yr"
              featured
              onCta={onEnterApp}
            />
            <PricingCard
              name="CA & Wealth Advisor"
              price="₹2,999"
              period="/year · 50 client vaults"
              features={[
                "50 client family vault licences",
                "White-label advisor branding",
                "Multi-family estate planning desk",
                "Client nominee completeness audit",
                "Priority relationship manager",
              ]}
              cta="Partner with Us"
              accent="text-emerald-500"
              onCta={() => alert("Thank you for your interest! Please contact advisory@upgrdify.com to onboard your CA practice.")}
            />
          </div>

          {/* Value anchor */}
          <p className="text-center text-slate-400 text-xs mt-8">
            ₹249/year = less than one month's mobile recharge. Cancel anytime. Your data stays on your device — always.
          </p>
        </div>
      </section>

      {/* ── CTA Banner ─────────────────────────────────────────────────── */}
      <section className="bg-gradient-to-r from-indigo-600 via-purple-600 to-pink-600 py-20 text-white text-center">
        <div className="max-w-3xl mx-auto px-6">
          <Heart className="w-10 h-10 mx-auto mb-6 text-pink-200" />
          <h2 className="text-3xl md:text-4xl font-extrabold mb-4">
            Protect your family's future in 15 minutes.
          </h2>
          <p className="text-indigo-100 mb-8 text-lg">
            Zero cloud tracking. Zero unencrypted data. 100% peace of mind.
          </p>
          <button
            onClick={onEnterApp}
            className="bg-white text-indigo-700 hover:bg-indigo-50 font-black px-10 py-4 rounded-2xl text-lg shadow-xl shadow-black/20 transition-all flex items-center gap-3 mx-auto"
          >
            Create Your Free Vault Today <ArrowRight className="w-5 h-5" />
          </button>
        </div>
      </section>

      {/* ── Footer ─────────────────────────────────────────────────────── */}
      <footer className="bg-slate-950 text-slate-400 py-14">
        <div className="max-w-6xl mx-auto px-6">
          <div className="flex flex-col md:flex-row justify-between items-start gap-10 mb-10">
            <div>
              <div className="flex items-center gap-3 mb-4">
                <img src="/upgrdify-logo.png" alt="Upgrdify" className="h-14 w-auto object-contain brightness-0 invert" />
                <div className="w-px h-8 bg-slate-700" />
                <span className="text-sm font-bold text-slate-300 tracking-tight whitespace-nowrap">Family Financial Vault</span>
              </div>
              <p className="text-sm max-w-xs leading-relaxed">
                India's first zero-knowledge encrypted Family Financial Vault. Protecting 65M+ Indian households against unclaimed asset loss.
              </p>
            </div>
            <div className="grid grid-cols-2 md:grid-cols-3 gap-8 text-sm">
              <div>
                <div className="font-bold text-white mb-3">Product</div>
                <ul className="space-y-2">
                  <li><a href="#features" className="hover:text-white transition-colors">24 Sections</a></li>
                  <li><a href="#calculator" className="hover:text-white transition-colors">Risk Check</a></li>
                  <li><a href="#pricing" className="hover:text-white transition-colors">Pricing</a></li>
                  <li><button onClick={onEnterApp} className="hover:text-white transition-colors text-left">Open Vault</button></li>
                </ul>
              </div>
              <div>
                <div className="font-bold text-white mb-3">Investors</div>
                <ul className="space-y-2">
                  <li><button onClick={onOpenInvestor} className="hover:text-white transition-colors text-left">Seed Pitch Deck</button></li>
                  <li><button onClick={onOpenInvestor} className="hover:text-white transition-colors text-left">ARR Simulator</button></li>
                  <li><a href="mailto:investors@upgrdify.com" className="hover:text-white transition-colors">Investor Contact</a></li>
                </ul>
              </div>
              <div>
                <div className="font-bold text-white mb-3">Security &amp; Legal</div>
                <ul className="space-y-2 text-xs">
                  <li>AES-256-GCM Client Encrypted</li>
                  <li>DPDP Act 2023 Compliant</li>
                  <li>UIDAI Section 29 Salted Hash</li>
                  <li>100% Offline-First PWA</li>
                </ul>
              </div>
            </div>
          </div>
          <div className="border-t border-slate-800 pt-5 flex flex-col md:flex-row justify-between items-center gap-4 text-xs text-slate-400">
            {/* Left: copyright + version + badge */}
            <div className="flex flex-wrap items-center gap-3">
              <span>© {new Date().getFullYear()} Upgrdify Technologies · GovernanceSuite v3.0.4</span>
              <span className="text-slate-700">|</span>
              <a
                href="https://upgrdify.com/"
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center gap-1.5 bg-slate-800 border border-slate-700 text-white text-[11px] font-bold px-3 py-1.5 rounded-lg hover:bg-indigo-700 hover:border-indigo-500 transition-all"
              >
                <Zap className="w-3 h-3 text-indigo-400" />
                Powered by Upgrdify
              </a>
            </div>

            {/* Right: legal links + compliance + scroll-to-top */}
            <div className="flex items-center gap-4">
              <a href="#" className="hover:text-white transition-colors">Privacy Policy</a>
              <a href="#" className="hover:text-white transition-colors">Terms of Service</a>
              <span className="flex items-center gap-1 text-emerald-400 font-semibold">
                <Lock className="w-3 h-3" /> ISO 27001 · SOC 2 · E2EE
              </span>
              <button
                onClick={() => window.scrollTo({ top: 0, behavior: "smooth" })}
                className="w-9 h-9 rounded-full bg-indigo-600 hover:bg-indigo-500 text-white flex items-center justify-center shadow-lg transition-all"
                aria-label="Scroll to top"
              >
                <ChevronRight className="w-4 h-4 -rotate-90" />
              </button>
            </div>
          </div>
        </div>
      </footer>
    </div>
  );
};
