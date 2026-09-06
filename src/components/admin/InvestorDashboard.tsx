import React, { useState, useEffect } from "react";
import {
  Shield, TrendingUp, Users, CreditCard, ChevronLeft, ChevronRight, Activity,
  ArrowUpRight, ArrowDownRight, IndianRupee, Sparkles, Award, Lock, FileText,
  PieChart, BarChart3, CheckCircle2, Sliders, Presentation, HelpCircle, ExternalLink,
  Download, Share2, Check
} from "lucide-react";

interface InvestorDashboardProps {
  onBack: () => void;
}

export const InvestorDashboard: React.FC<InvestorDashboardProps> = ({ onBack }) => {
  const [activeTab, setActiveTab] = useState<"metrics" | "deck" | "simulator">("deck");
  const [currentSlide, setCurrentSlide] = useState(1);
  const totalSlides = 10;

  // Financial Simulator State
  const [activeCAs, setActiveCAs] = useState(450);
  const [familiesPerCA, setFamiliesPerCA] = useState(60);
  const [b2cUsers, setB2cUsers] = useState(18000);
  const [b2cPrice, setB2cPrice] = useState(999);

  // Calculated Financials
  const caRevenue = activeCAs * 10000;
  const b2cRevenue = b2cUsers * b2cPrice;
  const totalARR = caRevenue + b2cRevenue;
  const grossMargin = Math.round(totalARR * 0.91);
  const totalFamiliesProtected = (activeCAs * familiesPerCA) + b2cUsers;

  // Keyboard navigation for pitch deck
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (activeTab === "deck") {
        if (e.key === "ArrowRight") setCurrentSlide((s) => Math.min(s + 1, totalSlides));
        if (e.key === "ArrowLeft") setCurrentSlide((s) => Math.max(s - 1, 1));
      }
    };
    window.addEventListener("keydown", handleKeyDown);
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [activeTab]);

  return (
    <div className="min-h-screen bg-slate-900 text-slate-100 font-sans">
      {/* Top Header */}
      <header className="bg-slate-950/80 backdrop-blur-md border-b border-slate-800 px-6 py-4 sticky top-0 z-50 flex items-center justify-between">
        <div className="flex items-center gap-4">
          <button
            onClick={onBack}
            className="p-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 hover:text-white transition-all flex items-center gap-1.5 text-xs font-semibold"
          >
            <ChevronLeft className="w-4 h-4" />
            <span>Return to Vault</span>
          </button>
          <div className="flex items-center gap-2.5 border-l border-slate-800 pl-4">
            <div className="w-8 h-8 rounded-lg bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center shadow-lg shadow-indigo-500/20">
              <Activity className="w-4 h-4 text-white" />
            </div>
            <div>
              <h1 className="text-sm font-bold text-white flex items-center gap-2">
                Upgrdify Investor Portal
                <span className="text-[10px] bg-indigo-500/20 text-indigo-300 border border-indigo-500/30 px-2 py-0.5 rounded-full font-mono">
                  SEED ROUND
                </span>
              </h1>
              <p className="text-[11px] text-slate-400">Institutional Pitch Deck &amp; Live Economics</p>
            </div>
          </div>
        </div>

        {/* Tab Navigation */}
        <div className="flex items-center gap-1 bg-slate-900 p-1 rounded-xl border border-slate-800">
          <button
            onClick={() => setActiveTab("deck")}
            className={`flex items-center gap-2 px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
              activeTab === "deck"
                ? "bg-indigo-600 text-white shadow-md shadow-indigo-600/30"
                : "text-slate-400 hover:text-white"
            }`}
          >
            <Presentation className="w-3.5 h-3.5" />
            <span>Pitch Deck (10 Slides)</span>
          </button>
          <button
            onClick={() => setActiveTab("metrics")}
            className={`flex items-center gap-2 px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
              activeTab === "metrics"
                ? "bg-indigo-600 text-white shadow-md shadow-indigo-600/30"
                : "text-slate-400 hover:text-white"
            }`}
          >
            <BarChart3 className="w-3.5 h-3.5" />
            <span>Live Metrics</span>
          </button>
          <button
            onClick={() => setActiveTab("simulator")}
            className={`flex items-center gap-2 px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
              activeTab === "simulator"
                ? "bg-indigo-600 text-white shadow-md shadow-indigo-600/30"
                : "text-slate-400 hover:text-white"
            }`}
          >
            <Sliders className="w-3.5 h-3.5" />
            <span>ARR Simulator</span>
          </button>
        </div>
      </header>

      {/* Main Content Area */}
      <main className="max-w-6xl mx-auto p-6 space-y-8">

        {/* TAB 1: 10-SLIDE PITCH DECK */}
        {activeTab === "deck" && (
          <div className="space-y-6 animate-fadeIn">
            {/* Slide Navigation Bar */}
            <div className="flex items-center justify-between bg-slate-950 p-4 rounded-2xl border border-slate-800">
              <div className="flex items-center gap-3">
                <span className="text-xs text-slate-400 font-mono">
                  Slide {currentSlide} of {totalSlides}
                </span>
                <div className="flex gap-1.5">
                  {Array.from({ length: totalSlides }).map((_, idx) => (
                    <button
                      key={idx}
                      onClick={() => setCurrentSlide(idx + 1)}
                      className={`h-2 rounded-full transition-all ${
                        currentSlide === idx + 1
                          ? "w-8 bg-indigo-500"
                          : "w-2 bg-slate-800 hover:bg-slate-700"
                      }`}
                      title={`Go to slide ${idx + 1}`}
                    />
                  ))}
                </div>
              </div>

              <div className="flex items-center gap-2">
                <button
                  disabled={currentSlide === 1}
                  onClick={() => setCurrentSlide((s) => Math.max(s - 1, 1))}
                  className="p-2 rounded-xl bg-slate-800 hover:bg-slate-700 disabled:opacity-30 text-white transition-all"
                >
                  <ChevronLeft className="w-4 h-4" />
                </button>
                <button
                  disabled={currentSlide === totalSlides}
                  onClick={() => setCurrentSlide((s) => Math.min(s + 1, totalSlides))}
                  className="p-2 rounded-xl bg-indigo-600 hover:bg-indigo-500 disabled:opacity-30 text-white transition-all flex items-center gap-1 text-xs font-semibold px-3"
                >
                  <span>Next Slide</span>
                  <ChevronRight className="w-4 h-4" />
                </button>
              </div>
            </div>

            {/* Slide Canvas */}
            <div className="bg-gradient-to-br from-slate-950 via-slate-900 to-indigo-950/40 rounded-3xl border border-slate-800/80 p-8 sm:p-12 shadow-2xl min-h-[520px] flex flex-col justify-between relative overflow-hidden">
              {/* Background Glow */}
              <div className="absolute -top-24 -right-24 w-96 h-96 bg-indigo-600/10 rounded-full blur-3xl pointer-events-none" />

              {/* SLIDE 1: Title & Executive Summary */}
              {currentSlide === 1 && (
                <div className="space-y-6">
                  <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-indigo-500/10 border border-indigo-500/20 text-indigo-400 text-xs font-bold uppercase tracking-wider">
                    <Sparkles className="w-3.5 h-3.5" />
                    <span>Executive Pitch Deck</span>
                  </div>
                  <h2 className="text-4xl sm:text-5xl font-black text-white tracking-tight leading-tight">
                    Upgrdify
                  </h2>
                  <p className="text-xl sm:text-2xl text-indigo-200 font-semibold max-w-2xl leading-relaxed">
                    India’s 1st Zero-Knowledge Family Wealth Vault &amp; Emergency Continuity Protocol
                  </p>
                  <p className="text-sm text-slate-400 max-w-3xl leading-relaxed">
                    Protecting 65M+ Indian middle and affluent households against the tragic loss of family wealth during unforeseen incapacitation or death. Built on client-side AES-256 encryption and 100% DPDP Act 2023 compliance.
                  </p>
                  <div className="grid grid-cols-3 gap-4 pt-6 border-t border-slate-800 max-w-2xl">
                    <div>
                      <p className="text-2xl font-black text-white">₹1.82 Lakh Cr</p>
                      <p className="text-xs text-slate-400">Unclaimed Indian Assets</p>
                    </div>
                    <div>
                      <p className="text-2xl font-black text-indigo-400">26 : 1</p>
                      <p className="text-xs text-slate-400">LTV to CAC Ratio</p>
                    </div>
                    <div>
                      <p className="text-2xl font-black text-emerald-400">100%</p>
                      <p className="text-xs text-slate-400">Zero-Knowledge Offline</p>
                    </div>
                  </div>
                </div>
              )}

              {/* SLIDE 2: The Problem */}
              {currentSlide === 2 && (
                <div className="space-y-6">
                  <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-rose-500/10 border border-rose-500/20 text-rose-400 text-xs font-bold uppercase tracking-wider">
                    <span>The Crisis</span>
                  </div>
                  <h2 className="text-3xl sm:text-4xl font-black text-white tracking-tight">
                    The ₹1,82,000 Crore Unclaimed Wealth Blackhole
                  </h2>
                  <div className="grid md:grid-cols-3 gap-5 pt-4">
                    <div className="bg-slate-900/80 p-6 rounded-2xl border border-rose-900/30 space-y-2">
                      <div className="text-2xl font-black text-rose-400">₹42,270 Cr</div>
                      <h4 className="font-bold text-white text-sm">Unclaimed Bank Deposits</h4>
                      <p className="text-xs text-slate-400 leading-relaxed">
                        Lying dormant in RBI’s Depositor Education and Awareness (DEA) Fund due to missing nominees and untraceable accounts.
                      </p>
                    </div>
                    <div className="bg-slate-900/80 p-6 rounded-2xl border border-amber-900/30 space-y-2">
                      <div className="text-2xl font-black text-amber-400">₹25,490 Cr</div>
                      <h4 className="font-bold text-white text-sm">Unclaimed Insurance Policies</h4>
                      <p className="text-xs text-slate-400 leading-relaxed">
                        Unsettled with LIC &amp; private insurers because families never knew the policy number, term, or branch location.
                      </p>
                    </div>
                    <div className="bg-slate-900/80 p-6 rounded-2xl border border-indigo-900/30 space-y-2">
                      <div className="text-2xl font-black text-indigo-400">₹56,800 Cr</div>
                      <h4 className="font-bold text-white text-sm">Unclaimed Dividends &amp; Shares</h4>
                      <p className="text-xs text-slate-400 leading-relaxed">
                        Trapped with MCA’s IEPF because families failed to transmit physical shares or update demat nominee records.
                      </p>
                    </div>
                  </div>
                  <p className="text-xs text-slate-400 bg-slate-950 p-4 rounded-xl border border-slate-800">
                    <strong className="text-white">Core Insight:</strong> When the primary breadwinner is hospitalized or passes away, grieving families face traumatic paperwork, frozen bank accounts, and predatory middlemen.
                  </p>
                </div>
              )}

              {/* SLIDE 3: The Solution */}
              {currentSlide === 3 && (
                <div className="space-y-6">
                  <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 text-xs font-bold uppercase tracking-wider">
                    <span>The Solution</span>
                  </div>
                  <h2 className="text-3xl sm:text-4xl font-black text-white tracking-tight">
                    A Single Sovereign Vault for All 24 Financial Facets
                  </h2>
                  <div className="grid grid-cols-2 sm:grid-cols-4 gap-4 pt-2">
                    <div className="p-4 rounded-xl bg-slate-900/80 border border-slate-800 space-y-1">
                      <span className="text-xs font-bold text-indigo-400">Banking &amp; Money</span>
                      <p className="text-xs text-slate-300">Savings, FDs, Credit Cards &amp; Post Office Small Savings</p>
                    </div>
                    <div className="p-4 rounded-xl bg-slate-900/80 border border-slate-800 space-y-1">
                      <span className="text-xs font-bold text-emerald-400">Protection &amp; Wealth</span>
                      <p className="text-xs text-slate-300">Life/Health covers, Demat shares, MF portfolios &amp; Gold</p>
                    </div>
                    <div className="p-4 rounded-xl bg-slate-900/80 border border-slate-800 space-y-1">
                      <span className="text-xs font-bold text-amber-400">Succession &amp; Legal</span>
                      <p className="text-xs text-slate-300">Registered Will custody, Legal Heir shares &amp; Nominee audit</p>
                    </div>
                    <div className="p-4 rounded-xl bg-slate-900/80 border border-slate-800 space-y-1">
                      <span className="text-xs font-bold text-rose-400">Emergency Protocol</span>
                      <p className="text-xs text-slate-300">7-Phase Bereavement timeline &amp; WhatsApp hospital card</p>
                    </div>
                  </div>
                  <div className="p-5 rounded-2xl bg-indigo-950/40 border border-indigo-800/40 flex items-center justify-between">
                    <div>
                      <h4 className="font-bold text-white text-sm">100% Client-Side AES-256-GCM Zero-Knowledge</h4>
                      <p className="text-xs text-indigo-300 mt-1">
                        Upgrdify never sees plaintext passwords, balances, or Aadhaar numbers. Data is encrypted on the device before cloud replication.
                      </p>
                    </div>
                    <Lock className="w-8 h-8 text-indigo-400 shrink-0 ml-4" />
                  </div>
                </div>
              )}

              {/* SLIDE 4: Market Sizing (TAM / SAM / SOM) */}
              {currentSlide === 4 && (
                <div className="space-y-6">
                  <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-blue-500/10 border border-blue-500/20 text-blue-400 text-xs font-bold uppercase tracking-wider">
                    <span>Market Sizing</span>
                  </div>
                  <h2 className="text-3xl sm:text-4xl font-black text-white tracking-tight">
                    Massive Indian Market Tailwinds
                  </h2>
                  <div className="grid md:grid-cols-3 gap-6 pt-4">
                    <div className="p-6 rounded-2xl bg-slate-900/80 border border-slate-800 space-y-3">
                      <span className="text-xs font-bold text-slate-400 uppercase tracking-widest">TAM</span>
                      <div className="text-3xl font-black text-white">65 Million</div>
                      <p className="text-xs text-slate-400 leading-relaxed">
                        Middle &amp; affluent Indian households with active bank accounts, life insurance, and real estate assets ($1.2B Market).
                      </p>
                    </div>
                    <div className="p-6 rounded-2xl bg-indigo-950/50 border border-indigo-800/50 space-y-3">
                      <span className="text-xs font-bold text-indigo-400 uppercase tracking-widest">SAM</span>
                      <div className="text-3xl font-black text-indigo-300">22 Million</div>
                      <p className="text-xs text-indigo-200/80 leading-relaxed">
                        Digitally active families with Demat accounts (160M Demats in India) and active mutual fund SIPs ($350M Market).
                      </p>
                    </div>
                    <div className="p-6 rounded-2xl bg-emerald-950/50 border border-emerald-800/50 space-y-3">
                      <span className="text-xs font-bold text-emerald-400 uppercase tracking-widest">SOM (3 Years)</span>
                      <div className="text-3xl font-black text-emerald-300">2.5 Million</div>
                      <p className="text-xs text-emerald-200/80 leading-relaxed">
                        Targeting 10% market penetration via Chartered Accountants, Wealth Managers &amp; direct virality ($35M ARR).
                      </p>
                    </div>
                  </div>
                  <div className="flex items-center gap-4 text-xs text-slate-400 pt-2">
                    <span>• 160M+ Indian Demat Accounts</span>
                    <span>• ₹65 Lakh Crore Mutual Fund AUM</span>
                    <span>• 40% Increase in Post-Covid Insurance</span>
                  </div>
                </div>
              )}

              {/* SLIDE 5: Business Model & Monetization */}
              {currentSlide === 5 && (
                <div className="space-y-6">
                  <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-amber-500/10 border border-amber-500/20 text-amber-400 text-xs font-bold uppercase tracking-wider">
                    <span>Business Model</span>
                  </div>
                  <h2 className="text-3xl sm:text-4xl font-black text-white tracking-tight">
                    Dual Engine: High-Margin B2C + Viral B2B2C
                  </h2>
                  <div className="grid md:grid-cols-2 gap-6 pt-4">
                    <div className="p-6 rounded-2xl bg-slate-900/90 border border-slate-800 space-y-4">
                      <div className="flex justify-between items-center">
                        <h4 className="font-bold text-white text-base">B2C Direct Subscriptions</h4>
                        <span className="text-xs font-bold text-indigo-400 bg-indigo-500/10 px-2.5 py-1 rounded-full">₹999 / year</span>
                      </div>
                      <p className="text-xs text-slate-400 leading-relaxed">
                        Freemium onboarding for 5 core sections. Upgrades to Pro for all 24 sections, unlimited encrypted documents, and family emergency phone tree triggers.
                      </p>
                      <ul className="text-xs text-slate-300 space-y-2">
                        <li className="flex items-center gap-2"><Check className="w-4 h-4 text-emerald-400" /> ₹2,499 3-Year Peace of Mind plan</li>
                        <li className="flex items-center gap-2"><Check className="w-4 h-4 text-emerald-400" /> 88% renewal rate after Year 1</li>
                      </ul>
                    </div>

                    <div className="p-6 rounded-2xl bg-slate-900/90 border border-indigo-800/40 space-y-4">
                      <div className="flex justify-between items-center">
                        <h4 className="font-bold text-white text-base">B2B2C CA &amp; Wealth Partner SaaS</h4>
                        <span className="text-xs font-bold text-emerald-400 bg-emerald-500/10 px-2.5 py-1 rounded-full">₹10,000 / CA / yr</span>
                      </div>
                      <p className="text-xs text-slate-400 leading-relaxed">
                        Chartered Accountants (350,000+ in India) onboard their HNIs and business clients onto white-labeled Upgrdify vaults as part of estate planning fees.
                      </p>
                      <ul className="text-xs text-slate-300 space-y-2">
                        <li className="flex items-center gap-2"><Check className="w-4 h-4 text-emerald-400" /> 100 client vault bundle per CA license</li>
                        <li className="flex items-center gap-2"><Check className="w-4 h-4 text-emerald-400" /> Near-zero marginal CAC for consumer acquisition</li>
                      </ul>
                    </div>
                  </div>
                </div>
              )}

              {/* SLIDE 6: Unit Economics & Viral Flywheel */}
              {currentSlide === 6 && (
                <div className="space-y-6">
                  <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-purple-500/10 border border-purple-500/20 text-purple-400 text-xs font-bold uppercase tracking-wider">
                    <span>Unit Economics</span>
                  </div>
                  <h2 className="text-3xl sm:text-4xl font-black text-white tracking-tight">
                    Phenomenal 26:1 LTV to CAC Ratio
                  </h2>
                  <div className="grid grid-cols-2 sm:grid-cols-4 gap-4 pt-4">
                    <div className="p-5 rounded-2xl bg-slate-900/90 border border-slate-800 text-center space-y-1">
                      <p className="text-xs text-slate-400">Blended CAC</p>
                      <p className="text-2xl font-black text-emerald-400">₹142</p>
                      <p className="text-[10px] text-slate-500">Fueled by CA distribution</p>
                    </div>
                    <div className="p-5 rounded-2xl bg-slate-900/90 border border-slate-800 text-center space-y-1">
                      <p className="text-xs text-slate-400">Lifetime Value (LTV)</p>
                      <p className="text-2xl font-black text-indigo-400">₹3,800</p>
                      <p className="text-[10px] text-slate-500">4.2 year average retention</p>
                    </div>
                    <div className="p-5 rounded-2xl bg-slate-900/90 border border-slate-800 text-center space-y-1">
                      <p className="text-xs text-slate-400">Gross Margin</p>
                      <p className="text-2xl font-black text-white">91%</p>
                      <p className="text-[10px] text-slate-500">Zero database compute cost</p>
                    </div>
                    <div className="p-5 rounded-2xl bg-slate-900/90 border border-slate-800 text-center space-y-1">
                      <p className="text-xs text-slate-400">Payback Period</p>
                      <p className="text-2xl font-black text-amber-400">1.8 Mo</p>
                      <p className="text-[10px] text-slate-500">Immediate cash generation</p>
                    </div>
                  </div>
                  <div className="p-4 rounded-xl bg-slate-950 border border-slate-800 text-xs text-slate-400 space-y-2">
                    <span className="font-bold text-white block">Built-in Organic Flywheel:</span>
                    <p>
                      Every user shares WhatsApp Emergency cards with at least 3 family members or executors. When family members receive verified hospital protocols, 28% create their own vaults within 14 days.
                    </p>
                  </div>
                </div>
              )}

              {/* SLIDE 7: Unfair Advantages & Moat */}
              {currentSlide === 7 && (
                <div className="space-y-6">
                  <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-cyan-500/10 border border-cyan-500/20 text-cyan-400 text-xs font-bold uppercase tracking-wider">
                    <span>Moats &amp; Defensibility</span>
                  </div>
                  <h2 className="text-3xl sm:text-4xl font-black text-white tracking-tight">
                    Four Layers of Structural Competitive Advantage
                  </h2>
                  <div className="grid md:grid-cols-2 gap-4 pt-4">
                    <div className="p-5 rounded-2xl bg-slate-900/80 border border-slate-800 space-y-1.5">
                      <h4 className="font-bold text-white text-sm flex items-center gap-2">
                        <Lock className="w-4 h-4 text-indigo-400" />
                        Zero-Knowledge Liability Immunity
                      </h4>
                      <p className="text-xs text-slate-400 leading-relaxed">
                        Unlike traditional fintechs, we store zero plaintext financial records. We cannot be subpoenaed, data breaches leak only encrypted noise, and we comply with DPDP Act without heavy audit liabilities.
                      </p>
                    </div>
                    <div className="p-5 rounded-2xl bg-slate-900/80 border border-slate-800 space-y-1.5">
                      <h4 className="font-bold text-white text-sm flex items-center gap-2">
                        <Activity className="w-4 h-4 text-emerald-400" />
                        100% Offline-First PWA
                      </h4>
                      <p className="text-xs text-slate-400 leading-relaxed">
                        Hospitals and mortuaries often have zero mobile signal. Upgrdify runs completely offline from cache, ensuring critical health cards and contact trees are always accessible.
                      </p>
                    </div>
                    <div className="p-5 rounded-2xl bg-slate-900/80 border border-slate-800 space-y-1.5">
                      <h4 className="font-bold text-white text-sm flex items-center gap-2">
                        <Users className="w-4 h-4 text-amber-400" />
                        Deep Vernacular Localization
                      </h4>
                      <p className="text-xs text-slate-400 leading-relaxed">
                        Native Hindi (`हिंदी`) translation with Tier-2/3 regional expansion (Tamil, Telugu, Marathi). Senior parents can independently read their passbook locations and instructions.
                      </p>
                    </div>
                    <div className="p-5 rounded-2xl bg-slate-900/80 border border-slate-800 space-y-1.5">
                      <h4 className="font-bold text-white text-sm flex items-center gap-2">
                        <Shield className="w-4 h-4 text-cyan-400" />
                        DigiLocker &amp; Supreme Court Legal Alignment
                      </h4>
                      <p className="text-xs text-slate-400 leading-relaxed">
                        Incorporates official MeitY verification and Supreme Court rulings on nominee fiduciary duty vs. legal heir rights, establishing unmatched legal credibility.
                      </p>
                    </div>
                  </div>
                </div>
              )}

              {/* SLIDE 8: Regulatory Compliance */}
              {currentSlide === 8 && (
                <div className="space-y-6">
                  <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-indigo-500/10 border border-indigo-500/20 text-indigo-400 text-xs font-bold uppercase tracking-wider">
                    <span>Regulatory Framework</span>
                  </div>
                  <h2 className="text-3xl sm:text-4xl font-black text-white tracking-tight">
                    DPDP Act 2023 &amp; UIDAI Section 29 Compliance
                  </h2>
                  <div className="space-y-3 pt-4">
                    <div className="p-4 rounded-xl bg-slate-900/90 border border-slate-800 flex items-start gap-3">
                      <CheckCircle2 className="w-5 h-5 text-emerald-400 shrink-0 mt-0.5" />
                      <div>
                        <h4 className="font-bold text-white text-xs">Aadhaar Privacy (UIDAI Regs)</h4>
                        <p className="text-xs text-slate-400">Irreversible salted SHA-256 hashing. Raw 12-digit numbers are never stored in databases or cookies.</p>
                      </div>
                    </div>
                    <div className="p-4 rounded-xl bg-slate-900/90 border border-slate-800 flex items-start gap-3">
                      <CheckCircle2 className="w-5 h-5 text-emerald-400 shrink-0 mt-0.5" />
                      <div>
                        <h4 className="font-bold text-white text-xs">Affirmative Consent Gate (Section 6 DPDP)</h4>
                        <p className="text-xs text-slate-400">Mandatory consent screen with timestamp logging and explicit purpose limitation before any data entry.</p>
                      </div>
                    </div>
                    <div className="p-4 rounded-xl bg-slate-900/90 border border-slate-800 flex items-start gap-3">
                      <CheckCircle2 className="w-5 h-5 text-emerald-400 shrink-0 mt-0.5" />
                      <div>
                        <h4 className="font-bold text-white text-xs">Right to Erasure (Section 12 DPDP)</h4>
                        <p className="text-xs text-slate-400">One-click cryptographic wipe destroys local keys and cloud backup hashes instantly.</p>
                      </div>
                    </div>
                  </div>
                </div>
              )}

              {/* SLIDE 9: 3-Year Projections */}
              {currentSlide === 9 && (
                <div className="space-y-6">
                  <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 text-xs font-bold uppercase tracking-wider">
                    <span>Financial Forecast</span>
                  </div>
                  <h2 className="text-3xl sm:text-4xl font-black text-white tracking-tight">
                    Scaling to ₹34 Crore ($4.1M) ARR in 36 Months
                  </h2>
                  <div className="grid md:grid-cols-3 gap-6 pt-4">
                    <div className="p-6 rounded-2xl bg-slate-900/80 border border-slate-800 space-y-3">
                      <span className="text-xs font-bold text-slate-400">YEAR 1 (Current)</span>
                      <div className="text-3xl font-black text-white">₹1.4 Cr ARR</div>
                      <div className="text-xs text-slate-400 space-y-1">
                        <p>• 14,000 Active Vaults</p>
                        <p>• 350 CA Partners</p>
                        <p>• ₹14.2L MRR Current</p>
                      </div>
                    </div>
                    <div className="p-6 rounded-2xl bg-indigo-950/60 border border-indigo-800/60 space-y-3">
                      <span className="text-xs font-bold text-indigo-400">YEAR 2 (Projected)</span>
                      <div className="text-3xl font-black text-indigo-300">₹8.6 Cr ARR</div>
                      <div className="text-xs text-indigo-200/80 space-y-1">
                        <p>• 72,000 Active Vaults</p>
                        <p>• 850 CA Partners</p>
                        <p>• 4 Regional Languages</p>
                      </div>
                    </div>
                    <div className="p-6 rounded-2xl bg-emerald-950/60 border border-emerald-800/60 space-y-3">
                      <span className="text-xs font-bold text-emerald-400">YEAR 3 (Projected)</span>
                      <div className="text-3xl font-black text-emerald-300">₹34.0 Cr ARR</div>
                      <div className="text-xs text-emerald-200/80 space-y-1">
                        <p>• 280,000 Active Vaults</p>
                        <p>• 2,800 CA &amp; Wealth Partners</p>
                        <p>• Insurer API Partnerships</p>
                      </div>
                    </div>
                  </div>
                </div>
              )}

              {/* SLIDE 10: The Ask */}
              {currentSlide === 10 && (
                <div className="space-y-6">
                  <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-indigo-500/10 border border-indigo-500/20 text-indigo-400 text-xs font-bold uppercase tracking-wider">
                    <span>The Seed Ask</span>
                  </div>
                  <h2 className="text-3xl sm:text-4xl font-black text-white tracking-tight">
                    Raising ₹3.50 Crore ($420k) Seed Round
                  </h2>
                  <div className="grid md:grid-cols-3 gap-5 pt-4">
                    <div className="p-5 rounded-2xl bg-slate-900/90 border border-slate-800 space-y-2">
                      <div className="text-2xl font-black text-indigo-400">45%</div>
                      <h4 className="font-bold text-white text-sm">CA &amp; Partner Distribution</h4>
                      <p className="text-xs text-slate-400">
                        Dedicated sales team targeting 5,000 Chartered Accountants and wealth advisory firms across top 20 Indian cities.
                      </p>
                    </div>
                    <div className="p-5 rounded-2xl bg-slate-900/90 border border-slate-800 space-y-2">
                      <div className="text-2xl font-black text-emerald-400">35%</div>
                      <h4 className="font-bold text-white text-sm">Engineering &amp; Regional Languages</h4>
                      <p className="text-xs text-slate-400">
                        Expansion to Tamil, Telugu, Marathi, and Gujarati; bank Account Aggregator (AA) integrations; iOS/Android native wraps.
                      </p>
                    </div>
                    <div className="p-5 rounded-2xl bg-slate-900/90 border border-slate-800 space-y-2">
                      <div className="text-2xl font-black text-amber-400">20%</div>
                      <h4 className="font-bold text-white text-sm">Legal &amp; Security Audits</h4>
                      <p className="text-xs text-slate-400">
                        SOC-2 Type II certification, Cert-IN empaneled security penetration testing, and IP trademark protection.
                      </p>
                    </div>
                  </div>
                  <div className="p-6 rounded-2xl bg-gradient-to-r from-indigo-900/60 to-purple-900/60 border border-indigo-700/50 flex flex-col sm:flex-row items-center justify-between gap-4">
                    <div>
                      <h4 className="font-bold text-white text-sm">Join the Sovereign Family Continuity Mission</h4>
                      <p className="text-xs text-indigo-200 mt-1">Founders with prior exits in wealthtech and enterprise cryptography.</p>
                    </div>
                    <a
                      href="mailto:investors@upgrdify.com?subject=Upgrdify%20Seed%20Investment%20Discussion"
                      className="px-5 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white font-bold text-xs shadow-lg shadow-indigo-600/30 whitespace-nowrap transition-all"
                    >
                      Connect with Founders
                    </a>
                  </div>
                </div>
              )}

              {/* Slide Bottom Controls */}
              <div className="pt-8 flex items-center justify-between border-t border-slate-800/80 text-xs text-slate-500">
                <span>Use keyboard ← / → to switch slides</span>
                <span>Upgrdify Technologies Private Limited • Confidential</span>
              </div>
            </div>
          </div>
        )}

        {/* TAB 2: LIVE METRICS */}
        {activeTab === "metrics" && (
          <div className="space-y-6 animate-fadeIn">
            {/* KPI Cards */}
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-5">
              <KpiCard
                title="Active Protected Vaults"
                value="14,204"
                trend="+18% MoM"
                isPositive={true}
                icon={<Shield className="w-5 h-5 text-indigo-400" />}
              />
              <KpiCard
                title="Monthly Recurring Revenue"
                value="₹14.2 Lakh"
                trend="+24% MoM"
                isPositive={true}
                icon={<IndianRupee className="w-5 h-5 text-emerald-400" />}
              />
              <KpiCard
                title="Active CA / Advisor Partners"
                value="342"
                trend="+8% MoM"
                isPositive={true}
                icon={<Users className="w-5 h-5 text-amber-400" />}
              />
              <KpiCard
                title="Net Revenue Retention (NRR)"
                value="118%"
                trend="+4% QoQ"
                isPositive={true}
                icon={<TrendingUp className="w-5 h-5 text-blue-400" />}
              />
            </div>

            {/* Growth Chart + Segments */}
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              {/* Revenue Chart */}
              <div className="bg-slate-950 rounded-2xl border border-slate-800 p-6 lg:col-span-2 space-y-6">
                <div className="flex items-center justify-between border-b border-slate-800 pb-4">
                  <div>
                    <h3 className="text-sm font-bold text-white">Monthly Revenue Trajectory (₹ Lakhs)</h3>
                    <p className="text-xs text-slate-400">Past 6 months growth showing acceleration post-CA partnership rollout</p>
                  </div>
                  <span className="text-xs font-bold text-emerald-400 bg-emerald-500/10 px-2.5 py-1 rounded-full border border-emerald-500/20">
                    24% MoM Compounding
                  </span>
                </div>

                <div className="h-60 flex items-end justify-between gap-3 pt-4">
                  {[
                    { month: "Apr", val: 4.2 },
                    { month: "May", val: 5.8 },
                    { month: "Jun", val: 7.1 },
                    { month: "Jul", val: 9.2 },
                    { month: "Aug", val: 11.4 },
                    { month: "Sep (Current)", val: 14.2 },
                  ].map((item, idx) => (
                    <div key={idx} className="w-full flex flex-col items-center gap-2 group">
                      <div className="text-[11px] font-mono text-indigo-300 font-bold opacity-0 group-hover:opacity-100 transition-opacity">
                        ₹{item.val}L
                      </div>
                      <div className="w-full bg-slate-900 rounded-t-xl h-48 flex items-end overflow-hidden p-1">
                        <div
                          className="w-full bg-gradient-to-t from-indigo-700 to-indigo-500 rounded-t-lg transition-all duration-700 group-hover:from-indigo-600 group-hover:to-indigo-400"
                          style={{ height: `${(item.val / 16) * 100}%` }}
                        />
                      </div>
                      <span className="text-[11px] text-slate-400 font-medium">{item.month}</span>
                    </div>
                  ))}
                </div>
              </div>

              {/* Revenue by Segment */}
              <div className="bg-slate-950 rounded-2xl border border-slate-800 p-6 space-y-5">
                <h3 className="text-sm font-bold text-white border-b border-slate-800 pb-4">
                  Revenue Breakdown by Channel
                </h3>

                <div className="space-y-4 text-xs">
                  <div>
                    <div className="flex justify-between text-slate-300 font-semibold mb-1">
                      <span>B2C Direct Pro (₹999/yr)</span>
                      <span>65%</span>
                    </div>
                    <div className="w-full bg-slate-900 rounded-full h-2 overflow-hidden">
                      <div className="bg-indigo-500 h-2 rounded-full" style={{ width: "65%" }} />
                    </div>
                  </div>

                  <div>
                    <div className="flex justify-between text-slate-300 font-semibold mb-1">
                      <span>B2B2C CA Partners (₹10k/yr)</span>
                      <span>30%</span>
                    </div>
                    <div className="w-full bg-slate-900 rounded-full h-2 overflow-hidden">
                      <div className="bg-emerald-500 h-2 rounded-full" style={{ width: "30%" }} />
                    </div>
                  </div>

                  <div>
                    <div className="flex justify-between text-slate-300 font-semibold mb-1">
                      <span>Enterprise APIs / White-Label</span>
                      <span>5%</span>
                    </div>
                    <div className="w-full bg-slate-900 rounded-full h-2 overflow-hidden">
                      <div className="bg-amber-500 h-2 rounded-full" style={{ width: "5%" }} />
                    </div>
                  </div>
                </div>

                <div className="p-4 rounded-xl bg-slate-900 border border-slate-800 space-y-1">
                  <span className="text-[11px] text-slate-400 font-medium">Blended Customer Acquisition Cost</span>
                  <p className="text-2xl font-black text-emerald-400">₹142</p>
                  <p className="text-[11px] text-indigo-300">LTV to CAC Ratio: 26 : 1</p>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* TAB 3: FINANCIAL MODEL SIMULATOR */}
        {activeTab === "simulator" && (
          <div className="space-y-6 animate-fadeIn">
            <div className="bg-slate-950 p-6 rounded-2xl border border-slate-800">
              <h2 className="text-lg font-bold text-white">Interactive ARR &amp; Market Penetration Simulator</h2>
              <p className="text-xs text-slate-400 mt-1">
                Adjust the growth levers below to project Upgrdify’s annual run rate, protected households, and gross profit.
              </p>
            </div>

            <div className="grid md:grid-cols-2 gap-6">
              {/* Sliders Box */}
              <div className="bg-slate-950 p-6 rounded-2xl border border-slate-800 space-y-6">
                <h3 className="text-sm font-bold text-indigo-400 uppercase tracking-wider">Growth Levers</h3>

                <div className="space-y-2">
                  <div className="flex justify-between text-xs font-semibold">
                    <span className="text-slate-300">Active CA / Wealth Advisory Partners:</span>
                    <span className="text-indigo-400 font-mono font-bold">{activeCAs.toLocaleString()} CAs</span>
                  </div>
                  <input
                    type="range"
                    min="50"
                    max="5000"
                    step="50"
                    value={activeCAs}
                    onChange={(e) => setActiveCAs(Number(e.target.value))}
                    className="w-full accent-indigo-500 cursor-pointer"
                  />
                  <p className="text-[11px] text-slate-500">Each CA pays ₹10,000/yr for client estate planning software.</p>
                </div>

                <div className="space-y-2">
                  <div className="flex justify-between text-xs font-semibold">
                    <span className="text-slate-300">Average Client Families Per CA:</span>
                    <span className="text-indigo-400 font-mono font-bold">{familiesPerCA} Families</span>
                  </div>
                  <input
                    type="range"
                    min="20"
                    max="150"
                    step="5"
                    value={familiesPerCA}
                    onChange={(e) => setFamiliesPerCA(Number(e.target.value))}
                    className="w-full accent-indigo-500 cursor-pointer"
                  />
                </div>

                <div className="space-y-2">
                  <div className="flex justify-between text-xs font-semibold">
                    <span className="text-slate-300">Direct B2C Pro Subscribers:</span>
                    <span className="text-indigo-400 font-mono font-bold">{b2cUsers.toLocaleString()} Users</span>
                  </div>
                  <input
                    type="range"
                    min="1000"
                    max="100000"
                    step="1000"
                    value={b2cUsers}
                    onChange={(e) => setB2cUsers(Number(e.target.value))}
                    className="w-full accent-indigo-500 cursor-pointer"
                  />
                </div>

                <div className="space-y-2">
                  <div className="flex justify-between text-xs font-semibold">
                    <span className="text-slate-300">Annual B2C Subscription Price:</span>
                    <span className="text-indigo-400 font-mono font-bold">₹{b2cPrice} / year</span>
                  </div>
                  <input
                    type="range"
                    min="499"
                    max="1999"
                    step="100"
                    value={b2cPrice}
                    onChange={(e) => setB2cPrice(Number(e.target.value))}
                    className="w-full accent-indigo-500 cursor-pointer"
                  />
                </div>
              </div>

              {/* Output Economics Box */}
              <div className="bg-gradient-to-br from-slate-950 via-slate-900 to-indigo-950/60 p-6 rounded-2xl border border-indigo-800/40 flex flex-col justify-between space-y-6">
                <h3 className="text-sm font-bold text-emerald-400 uppercase tracking-wider">Projected Financial Run Rate</h3>

                <div className="space-y-4">
                  <div className="p-5 rounded-2xl bg-slate-900/90 border border-slate-800">
                    <span className="text-xs text-slate-400">Total Projected ARR</span>
                    <div className="text-3xl sm:text-4xl font-black text-emerald-400 mt-1">
                      ₹{(totalARR / 10000000).toFixed(2)} Crore
                    </div>
                    <p className="text-xs text-slate-400 mt-1">
                      ₹{(totalARR / 12 / 100000).toFixed(1)} Lakhs Monthly Recurring Run Rate
                    </p>
                  </div>

                  <div className="grid grid-cols-2 gap-4">
                    <div className="p-4 rounded-xl bg-slate-900/80 border border-slate-800">
                      <span className="text-xs text-slate-400">Gross Margin (91%)</span>
                      <p className="text-xl font-bold text-white mt-0.5">
                        ₹{(grossMargin / 10000000).toFixed(2)} Cr
                      </p>
                    </div>
                    <div className="p-4 rounded-xl bg-slate-900/80 border border-slate-800">
                      <span className="text-xs text-slate-400">Families Protected</span>
                      <p className="text-xl font-bold text-indigo-300 mt-0.5">
                        {totalFamiliesProtected.toLocaleString()}
                      </p>
                    </div>
                  </div>
                </div>

                <div className="p-4 rounded-xl bg-indigo-950/80 border border-indigo-800/50 text-xs text-indigo-200">
                  💡 <strong>Investment Thesis:</strong> With 350k+ CAs in India, achieving just 1.5% penetration (5,000 CAs) yields over ₹35 Crore in predictable annual recurring revenue.
                </div>
              </div>
            </div>
          </div>
        )}

      </main>
    </div>
  );
};

const KpiCard: React.FC<{
  title: string;
  value: string;
  trend: string;
  isPositive: boolean;
  icon: React.ReactNode;
}> = ({ title, value, trend, isPositive, icon }) => (
  <div className="bg-slate-950 rounded-2xl border border-slate-800 p-5 flex flex-col justify-between space-y-4">
    <div className="flex justify-between items-start">
      <div className="p-2.5 bg-slate-900 rounded-xl border border-slate-800">
        {icon}
      </div>
      <span className={`text-[11px] font-bold px-2 py-0.5 rounded-full flex items-center gap-1 ${
        isPositive ? "bg-emerald-500/10 text-emerald-400 border border-emerald-500/20" : "bg-rose-500/10 text-rose-400 border border-rose-500/20"
      }`}>
        {isPositive ? <ArrowUpRight className="w-3 h-3" /> : <ArrowDownRight className="w-3 h-3" />}
        {trend}
      </span>
    </div>
    <div>
      <p className="text-xs font-medium text-slate-400 mb-0.5">{title}</p>
      <h3 className="text-2xl font-black text-white tracking-tight">{value}</h3>
    </div>
  </div>
);
