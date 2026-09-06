import React, { useState, useEffect } from "react";
import { Shield, CheckSquare, Square, ExternalLink, Lock, CheckCircle2 } from "lucide-react";
import { TermsOfServiceModal } from "./TermsOfServiceModal";
import { PrivacyPolicyModal } from "./PrivacyPolicyModal";

const CONSENT_KEY = "upgrdify_dpdp_consent";
const CURRENT_VERSION = "1.0";

interface ConsentRecord {
  consented: boolean;
  version: string;
  agreedAt: string;
}

export function hasUserConsented(): boolean {
  try {
    const raw = localStorage.getItem(CONSENT_KEY);
    if (!raw) return false;
    const data: ConsentRecord = JSON.parse(raw);
    return data.consented === true && data.version === CURRENT_VERSION;
  } catch {
    return false;
  }
}

export function saveUserConsent(): void {
  try {
    const record: ConsentRecord = {
      consented: true,
      version: CURRENT_VERSION,
      agreedAt: new Date().toISOString(),
    };
    localStorage.setItem(CONSENT_KEY, JSON.stringify(record));
  } catch (e) {
    console.error("Failed to save consent record", e);
  }
}

interface ConsentGateProps {
  children: React.ReactNode;
}

export const ConsentGate: React.FC<ConsentGateProps> = ({ children }) => {
  const [consented, setConsented] = useState<boolean>(true); // default true to avoid flash
  const [checkedTerms, setCheckedTerms] = useState(false);
  const [checkedAdvisory, setCheckedAdvisory] = useState(false);
  const [checkedEncryption, setCheckedEncryption] = useState(false);
  const [termsOpen, setTermsOpen] = useState(false);
  const [privacyOpen, setPrivacyOpen] = useState(false);

  useEffect(() => {
    setConsented(hasUserConsented());
  }, []);

  const handleAgree = () => {
    saveUserConsent();
    setConsented(true);
  };

  if (consented) {
    return <>{children}</>;
  }

  const canProceed = checkedTerms && checkedAdvisory && checkedEncryption;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/80 backdrop-blur-md">
      <div className="bg-white rounded-3xl shadow-2xl max-w-lg w-full border border-slate-100 overflow-hidden">
        {/* Banner */}
        <div className="bg-gradient-to-br from-indigo-700 via-indigo-800 to-slate-900 p-6 text-white text-center relative">
          <div className="w-14 h-14 bg-white/10 rounded-2xl flex items-center justify-center mx-auto mb-3 shadow-inner border border-white/20">
            <Shield className="w-8 h-8 text-emerald-400" />
          </div>
          <h2 className="text-xl font-bold tracking-tight">Welcome to Upgrdify Vault</h2>
          <p className="text-xs text-indigo-200 mt-1 max-w-sm mx-auto">
            India&apos;s Zero-Knowledge Family Financial &amp; Emergency Guide
          </p>
        </div>

        {/* Content */}
        <div className="p-6 space-y-4">
          <div className="text-xs text-slate-500 bg-slate-50 p-3 rounded-xl border border-slate-200 flex items-center gap-2">
            <Lock className="w-4 h-4 text-emerald-600 shrink-0" />
            <span>DPDP Act 2023 Compliance &amp; Regulatory Consent Notice</span>
          </div>

          <div className="space-y-3 text-sm text-slate-700">
            {/* Checkbox 1: Terms & Privacy */}
            <label className="flex items-start gap-3 p-3 rounded-xl hover:bg-slate-50 cursor-pointer border border-transparent hover:border-slate-200 transition-colors">
              <input
                type="checkbox"
                className="hidden"
                checked={checkedTerms}
                onChange={(e) => setCheckedTerms(e.target.checked)}
              />
              <div className="mt-0.5 text-indigo-600">
                {checkedTerms ? (
                  <CheckSquare className="w-5 h-5 fill-indigo-50 text-indigo-600" />
                ) : (
                  <Square className="w-5 h-5 text-slate-400" />
                )}
              </div>
              <div className="text-xs">
                <span>I have read and agree to the </span>
                <button
                  type="button"
                  onClick={(e) => {
                    e.stopPropagation();
                    setTermsOpen(true);
                  }}
                  className="font-semibold text-indigo-600 hover:underline inline-flex items-center gap-0.5"
                >
                  Terms of Service <ExternalLink className="w-3 h-3" />
                </button>
                <span> and </span>
                <button
                  type="button"
                  onClick={(e) => {
                    e.stopPropagation();
                    setPrivacyOpen(true);
                  }}
                  className="font-semibold text-emerald-600 hover:underline inline-flex items-center gap-0.5"
                >
                  Privacy Policy <ExternalLink className="w-3 h-3" />
                </button>
                .
              </div>
            </label>

            {/* Checkbox 2: Not a Financial Advisor */}
            <label className="flex items-start gap-3 p-3 rounded-xl hover:bg-slate-50 cursor-pointer border border-transparent hover:border-slate-200 transition-colors">
              <input
                type="checkbox"
                className="hidden"
                checked={checkedAdvisory}
                onChange={(e) => setCheckedAdvisory(e.target.checked)}
              />
              <div className="mt-0.5 text-indigo-600">
                {checkedAdvisory ? (
                  <CheckSquare className="w-5 h-5 fill-indigo-50 text-indigo-600" />
                ) : (
                  <Square className="w-5 h-5 text-slate-400" />
                )}
              </div>
              <div className="text-xs">
                <span>I understand that Upgrdify is an <strong>informational record-keeping tool</strong>, and not a SEBI/RBI registered financial advisor, tax planner, or legal counselor.</span>
              </div>
            </label>

            {/* Checkbox 3: Encryption & Device Storage */}
            <label className="flex items-start gap-3 p-3 rounded-xl hover:bg-slate-50 cursor-pointer border border-transparent hover:border-slate-200 transition-colors">
              <input
                type="checkbox"
                className="hidden"
                checked={checkedEncryption}
                onChange={(e) => setCheckedEncryption(e.target.checked)}
              />
              <div className="mt-0.5 text-indigo-600">
                {checkedEncryption ? (
                  <CheckSquare className="w-5 h-5 fill-indigo-50 text-indigo-600" />
                ) : (
                  <Square className="w-5 h-5 text-slate-400" />
                )}
              </div>
              <div className="text-xs">
                <span>I consent to my data being encrypted with <strong>AES-256-GCM</strong> on this device. I understand I am responsible for holding my master passwords and recovery keys.</span>
              </div>
            </label>
          </div>

          <button
            type="button"
            disabled={!canProceed}
            onClick={handleAgree}
            className={`w-full py-3 px-4 rounded-xl font-semibold text-sm flex items-center justify-center gap-2 shadow-sm transition-all ${
              canProceed
                ? "bg-indigo-600 hover:bg-indigo-700 text-white cursor-pointer shadow-indigo-200"
                : "bg-slate-200 text-slate-400 cursor-not-allowed"
            }`}
          >
            <CheckCircle2 className="w-4 h-4" />
            Accept &amp; Access Vault
          </button>
        </div>
      </div>

      <TermsOfServiceModal isOpen={termsOpen} onClose={() => setTermsOpen(false)} />
      <PrivacyPolicyModal isOpen={privacyOpen} onClose={() => setPrivacyOpen(false)} />
    </div>
  );
};
