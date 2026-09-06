import React, { useState, useEffect } from "react";
import {
  X,
  ChevronRight,
  ChevronLeft,
  Shield,
  Landmark,
  FileCheck2,
  AlertTriangle,
  Cloud,
  CheckCircle2,
  Sparkles,
} from "lucide-react";

const ONBOARDING_KEY = "upgrdify_onboarding_completed_v1";

export function hasCompletedOnboarding(): boolean {
  try {
    return localStorage.getItem(ONBOARDING_KEY) === "true";
  } catch {
    return false;
  }
}

export function setOnboardingCompleted(): void {
  try {
    localStorage.setItem(ONBOARDING_KEY, "true");
  } catch (e) {
    console.error("Failed to save onboarding state", e);
  }
}

interface OnboardingTourProps {
  isOpen: boolean;
  onClose: () => void;
  onNavigateToSection?: (sectionId: string) => void;
}

export const OnboardingTour: React.FC<OnboardingTourProps> = ({
  isOpen,
  onClose,
  onNavigateToSection,
}) => {
  const [step, setStep] = useState(0);

  useEffect(() => {
    if (isOpen) {
      setStep(0);
    }
  }, [isOpen]);

  if (!isOpen) return null;

  const steps = [
    {
      icon: <Shield className="w-8 h-8 text-indigo-400" />,
      title: "Welcome to Upgrdify Vault",
      tag: "Zero-Knowledge & Private",
      description:
        "Upgrdify is built specifically for Indian families to organize, protect, and pass on complete financial records. Everything is encrypted with AES-256-GCM directly on your device. We never store unencrypted master passwords or sell your data.",
      actionLabel: "Next: Essential Accounts",
      sectionId: "welcome",
    },
    {
      icon: <Landmark className="w-8 h-8 text-blue-400" />,
      title: "Start with Your Primary Accounts",
      tag: "Core Foundations",
      description:
        "Begin by recording your primary Salary/Savings accounts, Fixed Deposits, and Health/Term Insurance policies. Record account endings (last 4 digits), branch locations, and customer care numbers so your family never has to guess in a crisis.",
      actionLabel: "Explore Bank Accounts",
      sectionId: "bank_accounts",
    },
    {
      icon: <FileCheck2 className="w-8 h-8 text-emerald-400" />,
      title: "Audit Your Nominees (Nominee ≠ Legal Heir)",
      tag: "Crucial Legal Check",
      description:
        "Ensure every single bank account, demat folio, and insurance policy has an active nominee registered. Use our Nominee Health Tracker to fix gaps. In Indian law, nominees are trustees who receive funds; having a clear Will ensures final inheritance.",
      actionLabel: "View Nominee Center",
      sectionId: "nominees",
    },
    {
      icon: <AlertTriangle className="w-8 h-8 text-rose-400" />,
      title: "Emergency Blueprints & Succession",
      tag: "Crisis Peace of Mind",
      description:
        "The Emergency Guide (Section 2) contains instant checklists for Hospitalization, Stolen Wallets, Demise, and Will execution. Share critical contact cards via WhatsApp with one click so relatives can act without panic.",
      actionLabel: "Inspect Emergency Guide",
      sectionId: "emergency",
    },
    {
      icon: <Cloud className="w-8 h-8 text-sky-400" />,
      title: "Activate Encrypted Cloud Backup",
      tag: "Zero-Loss Protection",
      description:
        "Browser cache can be cleared or phones can be reset. Protect your family's vault by setting an encrypted Cloud Backup password in Settings. Your data is encrypted with AES-256 before upload and can be restored onto any new phone.",
      actionLabel: "Go to Settings & Backup",
      sectionId: "settings",
    },
  ];

  const current = steps[step];

  const handleNext = () => {
    if (step < steps.length - 1) {
      setStep(step + 1);
    } else {
      setOnboardingCompleted();
      onClose();
    }
  };

  const handlePrev = () => {
    if (step > 0) {
      setStep(step - 1);
    }
  };

  const handleJumpToSection = () => {
    setOnboardingCompleted();
    onClose();
    if (onNavigateToSection && current.sectionId) {
      onNavigateToSection(current.sectionId);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/80 backdrop-blur-md">
      <div className="bg-white rounded-3xl shadow-2xl max-w-lg w-full border border-slate-200 overflow-hidden flex flex-col">
        {/* Banner */}
        <div className="bg-gradient-to-br from-indigo-900 via-slate-900 to-indigo-950 p-6 text-white text-center relative">
          <button
            onClick={() => {
              setOnboardingCompleted();
              onClose();
            }}
            className="absolute top-4 right-4 p-1 rounded-lg text-slate-400 hover:text-white hover:bg-white/10 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>

          <div className="w-16 h-16 bg-white/10 rounded-2xl flex items-center justify-center mx-auto mb-3 shadow-inner border border-white/20">
            {current.icon}
          </div>

          <span className="px-2.5 py-0.5 rounded-full text-[10px] font-bold uppercase tracking-wider bg-white/15 text-indigo-200 border border-white/10">
            {current.tag} • Step {step + 1} of {steps.length}
          </span>
          <h2 className="text-xl font-bold tracking-tight mt-2">{current.title}</h2>
        </div>

        {/* Content */}
        <div className="p-6 space-y-5 text-sm text-slate-700 flex-1">
          <p className="leading-relaxed">{current.description}</p>

          {/* Stepper Dots */}
          <div className="flex items-center justify-center gap-1.5 pt-2">
            {steps.map((_, i) => (
              <button
                key={i}
                type="button"
                onClick={() => setStep(i)}
                className={`h-2 rounded-full transition-all ${
                  i === step ? "w-6 bg-indigo-600" : "w-2 bg-slate-200 hover:bg-slate-300"
                }`}
              />
            ))}
          </div>
        </div>

        {/* Footer Buttons */}
        <div className="p-4 bg-slate-50 border-t border-slate-200 flex items-center justify-between gap-3 text-xs">
          <button
            type="button"
            disabled={step === 0}
            onClick={handlePrev}
            className="px-4 py-2 text-slate-600 hover:text-slate-900 disabled:opacity-30 font-semibold transition-colors flex items-center gap-1"
          >
            <ChevronLeft className="w-4 h-4" />
            <span>Previous</span>
          </button>

          <div className="flex gap-2">
            <button
              type="button"
              onClick={handleJumpToSection}
              className="px-3 py-2 text-indigo-600 hover:bg-indigo-50 rounded-xl font-semibold transition-colors"
            >
              Open Section
            </button>
            <button
              type="button"
              onClick={handleNext}
              className="px-5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl shadow transition-colors flex items-center gap-1 cursor-pointer"
            >
              <span>{step === steps.length - 1 ? "Get Started" : "Next"}</span>
              <ChevronRight className="w-4 h-4" />
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
