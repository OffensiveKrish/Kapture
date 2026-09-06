import React, { useState } from "react";
import { ShieldAlert, ExternalLink } from "lucide-react";
import { TermsOfServiceModal } from "./TermsOfServiceModal";
import { PrivacyPolicyModal } from "./PrivacyPolicyModal";

interface DisclaimerBannerProps {
  variant?: "footer" | "card" | "compact";
}

export const DisclaimerBanner: React.FC<DisclaimerBannerProps> = ({ variant = "footer" }) => {
  const [termsOpen, setTermsOpen] = useState(false);
  const [privacyOpen, setPrivacyOpen] = useState(false);

  if (variant === "compact") {
    return (
      <>
        <div className="text-[11px] text-slate-500 text-center py-2 px-4 border-t border-slate-100 bg-slate-50/70">
          <span>
            <strong>Legal Notice:</strong> Upgrdify is an informational record-keeping tool, not a registered financial or legal advisor.{" "}
          </span>
          <button
            onClick={() => setTermsOpen(true)}
            className="text-indigo-600 hover:underline inline-flex items-center ml-1"
          >
            Terms
          </button>
          {" • "}
          <button
            onClick={() => setPrivacyOpen(true)}
            className="text-indigo-600 hover:underline inline-flex items-center"
          >
            Privacy
          </button>
        </div>
        <TermsOfServiceModal isOpen={termsOpen} onClose={() => setTermsOpen(false)} />
        <PrivacyPolicyModal isOpen={privacyOpen} onClose={() => setPrivacyOpen(false)} />
      </>
    );
  }

  return (
    <>
      <footer className="w-full bg-slate-900 text-slate-400 text-xs py-4 px-4 sm:px-6 border-t border-slate-800 mt-auto no-print">
        <div className="max-w-7xl mx-auto flex flex-col sm:flex-row items-center justify-between gap-3 text-center sm:text-left">
          <div className="flex items-start gap-2.5 max-w-3xl">
            <ShieldAlert className="w-4 h-4 text-amber-400 shrink-0 mt-0.5" />
            <p className="leading-relaxed text-[11px] text-slate-300">
              <strong className="text-white">Regulatory Disclaimer:</strong> Upgrdify is an informational record-keeping tool. It is not a registered financial advisor, investment advisor, or legal advisor under SEBI, RBI, or Bar Council regulations. All decisions should be made in consultation with qualified certified professionals.
            </p>
          </div>

          <div className="flex items-center gap-4 text-xs shrink-0">
            <button
              type="button"
              onClick={() => setTermsOpen(true)}
              className="text-slate-400 hover:text-white transition-colors flex items-center gap-1"
            >
              Terms of Service <ExternalLink className="w-3 h-3" />
            </button>
            <button
              type="button"
              onClick={() => setPrivacyOpen(true)}
              className="text-slate-400 hover:text-white transition-colors flex items-center gap-1"
            >
              Privacy (DPDP) <ExternalLink className="w-3 h-3" />
            </button>
          </div>
        </div>
      </footer>

      <TermsOfServiceModal isOpen={termsOpen} onClose={() => setTermsOpen(false)} />
      <PrivacyPolicyModal isOpen={privacyOpen} onClose={() => setPrivacyOpen(false)} />
    </>
  );
};
