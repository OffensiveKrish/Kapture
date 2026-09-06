import React from "react";
import { X, Shield, FileText, AlertTriangle } from "lucide-react";

interface TermsOfServiceModalProps {
  isOpen: boolean;
  onClose: () => void;
}

export const TermsOfServiceModal: React.FC<TermsOfServiceModalProps> = ({
  isOpen,
  onClose,
}) => {
  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/70 backdrop-blur-sm">
      <div className="bg-white rounded-2xl shadow-2xl max-w-2xl w-full max-h-[85vh] flex flex-col border border-slate-200">
        {/* Header */}
        <div className="flex items-center justify-between p-5 border-b border-slate-100">
          <div className="flex items-center gap-2 text-indigo-700">
            <FileText className="w-5 h-5" />
            <h2 className="text-lg font-bold text-slate-900">Terms of Service</h2>
          </div>
          <button
            onClick={onClose}
            className="p-1 text-slate-400 hover:text-slate-600 rounded-lg hover:bg-slate-100 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Content */}
        <div className="p-6 overflow-y-auto space-y-5 text-sm text-slate-700 leading-relaxed">
          <div className="bg-amber-50 border-l-4 border-amber-500 p-3 rounded-r-lg flex gap-3 text-amber-900">
            <AlertTriangle className="w-5 h-5 shrink-0 mt-0.5 text-amber-600" />
            <div>
              <p className="font-semibold">Informational Record-Keeping Only</p>
              <p className="text-xs text-amber-800 mt-0.5">
                Upgrdify is an organizational tool. We are not a registered investment advisor (RIA), legal counsel, or tax advisor under SEBI, RBI, or Bar Council regulations.
              </p>
            </div>
          </div>

          <section>
            <h3 className="font-bold text-slate-900 text-base mb-1">1. Introduction & Acceptance</h3>
            <p>
              By accessing, creating, or using the Upgrdify platform (&quot;the Service&quot;), you acknowledge that you have read, understood, and agree to be bound by these Terms of Service and our Privacy Policy.
            </p>
          </section>

          <section>
            <h3 className="font-bold text-slate-900 text-base mb-1">2. Zero-Knowledge &amp; Encryption Guarantee</h3>
            <p>
              Upgrdify utilizes client-side authenticated AES-256-GCM encryption with PBKDF2 key derivation. Your secret encryption master passkeys never leave your local device unencrypted. We do not hold copies of your passwords or plaintext data. Consequently, if you lose your encryption passphrase, Upgrdify cannot recover your encrypted data.
            </p>
          </section>

          <section>
            <h3 className="font-bold text-slate-900 text-base mb-1">3. User Responsibility &amp; Family Access</h3>
            <p>
              You maintain sole custody and responsibility for granting access to family members, nominees, or legal heirs. The verification challenge questions and passwords configured by you govern emergency unlock privileges.
            </p>
          </section>

          <section>
            <h3 className="font-bold text-slate-900 text-base mb-1">4. Compliance with Indian Laws</h3>
            <p>
              Upgrdify operates in compliance with the Digital Personal Data Protection (DPDP) Act 2023, Information Technology Act 2000, and UIDAI security directives. We never store unhashed raw Aadhaar numbers or transmit unencrypted government identifiers.
            </p>
          </section>

          <section>
            <h3 className="font-bold text-slate-900 text-base mb-1">5. Data Portability &amp; Erasure</h3>
            <p>
              You retain the absolute right to export your complete vault into standard formats (PDF, JSON) and perform a permanent one-click data wipe from your local device and cloud backup at any time.
            </p>
          </section>

          <section>
            <h3 className="font-bold text-slate-900 text-base mb-1">6. Limitation of Liability</h3>
            <p>
              To the maximum extent permitted by applicable Indian law, Upgrdify Technologies and its contributors shall not be liable for incidental, special, or consequential damages resulting from lost passkeys, device compromise, or inaccuracies in user-input records.
            </p>
          </section>
        </div>

        {/* Footer */}
        <div className="p-4 border-t border-slate-100 flex justify-end">
          <button
            onClick={onClose}
            className="px-5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-xl transition-colors"
          >
            I Understand &amp; Agree
          </button>
        </div>
      </div>
    </div>
  );
};
