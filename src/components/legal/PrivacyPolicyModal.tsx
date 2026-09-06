import React from "react";
import { X, ShieldCheck, Lock, Database, Trash2, EyeOff } from "lucide-react";

interface PrivacyPolicyModalProps {
  isOpen: boolean;
  onClose: () => void;
}

export const PrivacyPolicyModal: React.FC<PrivacyPolicyModalProps> = ({
  isOpen,
  onClose,
}) => {
  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/70 backdrop-blur-sm">
      <div className="bg-white rounded-2xl shadow-2xl max-w-2xl w-full max-h-[85vh] flex flex-col border border-slate-200">
        {/* Header */}
        <div className="flex items-center justify-between p-5 border-b border-slate-100">
          <div className="flex items-center gap-2 text-emerald-700">
            <ShieldCheck className="w-5 h-5" />
            <h2 className="text-lg font-bold text-slate-900">Privacy Policy (DPDP Act 2023 Compliant)</h2>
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
          <p className="text-xs text-slate-500 font-mono">
            Effective Date: April 2026 | Version 1.0 (India DPDP Act 2023 Compliant)
          </p>

          <section className="space-y-2">
            <div className="flex items-center gap-2 font-bold text-slate-900 text-base">
              <Lock className="w-4 h-4 text-emerald-600" />
              <h3>1. Zero-Knowledge Architecture</h3>
            </div>
            <p>
              Under Section 6 of the DPDP Act 2023, data processing must be transparent and limited to lawful purposes. Upgrdify implements client-side encryption before data touches storage. Your plaintext financials, credentials, and family documents are converted to AES-256-GCM ciphertext on your device. Upgrdify servers and database administrators cannot read, index, sell, or advertise against your information.
            </p>
          </section>

          <section className="space-y-2">
            <div className="flex items-center gap-2 font-bold text-slate-900 text-base">
              <EyeOff className="w-4 h-4 text-emerald-600" />
              <h3>2. Government Identity &amp; UIDAI Compliance</h3>
            </div>
            <p>
              In adherence to Section 29 of the Aadhaar Act 2016 and UIDAI guidelines, Upgrdify strictly avoids storing raw Aadhaar numbers or unencrypted last-4 digits. Any verification checks are performed using irreversible salted SHA-256 hashes generated locally.
            </p>
          </section>

          <section className="space-y-2">
            <div className="flex items-center gap-2 font-bold text-slate-900 text-base">
              <Database className="w-4 h-4 text-emerald-600" />
              <h3>3. Data Storage &amp; Cloud Synchronization</h3>
            </div>
            <p>
              By default, all vault files are stored within your browser&apos;s sandboxed local storage. If you opt into encrypted cloud backup, only ciphertext blobs keyed to your anonymous Family ID are synced. You hold the decryption key.
            </p>
          </section>

          <section className="space-y-2">
            <div className="flex items-center gap-2 font-bold text-slate-900 text-base">
              <Trash2 className="w-4 h-4 text-emerald-600" />
              <h3>4. Your Rights under the DPDP Act 2023</h3>
            </div>
            <ul className="list-disc pl-5 space-y-1 text-slate-600">
              <li><strong>Right to Access:</strong> View and export your complete information at any time.</li>
              <li><strong>Right to Correction:</strong> Edit or update any record instantly.</li>
              <li><strong>Right to Erasure (Wipe):</strong> Permanently delete all local and cloud vault records with one click.</li>
              <li><strong>Right to Withdraw Consent:</strong> Revoke DPDP consent and discontinue use without penalty.</li>
            </ul>
          </section>

          <section className="space-y-2">
            <h3 className="font-bold text-slate-900 text-base">5. Grievance Redressal</h3>
            <p>
              In accordance with DPDP rules, questions or concerns regarding privacy practices can be directed to our Data Protection Officer at <code className="text-xs bg-slate-100 px-2 py-0.5 rounded text-indigo-700">privacy@upgrdify.com</code>.
            </p>
          </section>
        </div>

        {/* Footer */}
        <div className="p-4 border-t border-slate-100 flex justify-end">
          <button
            onClick={onClose}
            className="px-5 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-semibold rounded-xl transition-colors"
          >
            Close Privacy Policy
          </button>
        </div>
      </div>
    </div>
  );
};
