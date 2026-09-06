import React, { useState } from "react";
import { X, ShieldCheck, CheckCircle2, ArrowRight, ExternalLink, RefreshCw, Smartphone } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";

interface DigiLockerModalProps {
  isOpen: boolean;
  onClose: () => void;
}

export const DigiLockerModal: React.FC<DigiLockerModalProps> = ({ isOpen, onClose }) => {
  const { updateData } = useFamilyData();
  const [step, setStep] = useState<"connect" | "auth" | "synced">("connect");
  const [loading, setLoading] = useState(false);

  if (!isOpen) return null;

  const handleSimulateOAuth = () => {
    setLoading(true);
    setTimeout(() => {
      setStep("auth");
      setLoading(false);
    }, 800);
  };

  const handleAuthorize = () => {
    setLoading(true);
    setTimeout(() => {
      // Mark documents as verified via DigiLocker
      updateData((prev) => ({
        ...prev,
        documents: prev.documents.map((d) => {
          if (
            d.category === "identity" ||
            d.documentName.includes("PAN") ||
            d.documentName.includes("Driving") ||
            d.documentName.includes("RC")
          ) {
            return {
              ...d,
              isDigiLockerVerified: true,
              digitalBackupExists: true,
              lastUpdated: new Date().toISOString().split("T")[0],
            };
          }
          return d;
        }),
      }));
      setStep("synced");
      setLoading(false);
    }, 1200);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/70 backdrop-blur-sm">
      <div className="bg-white rounded-3xl shadow-2xl max-w-md w-full border border-slate-200 overflow-hidden flex flex-col">
        {/* Header */}
        <div className="bg-gradient-to-r from-blue-700 to-indigo-800 p-5 text-white flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <div className="p-2 bg-white/10 rounded-xl">
              <ShieldCheck className="w-5 h-5 text-blue-200" />
            </div>
            <div>
              <h2 className="text-base font-bold">DigiLocker Direct Connect</h2>
              <p className="text-xs text-blue-100">National Digital Locker System (MeitY, Govt of India)</p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-1 rounded-lg text-white/80 hover:text-white hover:bg-white/10 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Content */}
        <div className="p-6 space-y-4 text-xs">
          {step === "connect" && (
            <div className="space-y-4 text-slate-700">
              <div className="p-4 rounded-2xl bg-blue-50 border border-blue-200 text-blue-950 space-y-1">
                <span className="font-bold block text-sm">Govt Document Verification</span>
                <p className="leading-relaxed">
                  DigiLocker provides digitally signed, legally valid certificates under Section 9A of the IT Act. Upgrdify verifies your records without storing unencrypted raw Aadhaar digits.
                </p>
              </div>

              <div className="space-y-2">
                <span className="font-semibold text-slate-900 block">Available Digital Issuer Connectors:</span>
                <div className="space-y-1.5">
                  <div className="p-2.5 rounded-xl bg-slate-50 border border-slate-200 flex items-center justify-between">
                    <span>Aadhaar Metadata (UIDAI)</span>
                    <span className="text-[10px] font-bold text-emerald-700 bg-emerald-50 px-2 py-0.5 rounded">Ready</span>
                  </div>
                  <div className="p-2.5 rounded-xl bg-slate-50 border border-slate-200 flex items-center justify-between">
                    <span>PAN Card Record (Income Tax Dept)</span>
                    <span className="text-[10px] font-bold text-emerald-700 bg-emerald-50 px-2 py-0.5 rounded">Ready</span>
                  </div>
                  <div className="p-2.5 rounded-xl bg-slate-50 border border-slate-200 flex items-center justify-between">
                    <span>Driving License &amp; Vehicle RC (MoRTH)</span>
                    <span className="text-[10px] font-bold text-emerald-700 bg-emerald-50 px-2 py-0.5 rounded">Ready</span>
                  </div>
                </div>
              </div>

              <button
                type="button"
                disabled={loading}
                onClick={handleSimulateOAuth}
                className="w-full py-3 bg-blue-700 hover:bg-blue-800 text-white font-semibold rounded-xl shadow flex items-center justify-center gap-2 transition-colors cursor-pointer"
              >
                {loading ? <RefreshCw className="w-4 h-4 animate-spin" /> : <Smartphone className="w-4 h-4" />}
                <span>{loading ? "Connecting to MeitY Gateway..." : "Connect DigiLocker via OTP"}</span>
              </button>
            </div>
          )}

          {step === "auth" && (
            <div className="space-y-4 text-slate-700">
              <div className="p-4 rounded-2xl bg-amber-50 border border-amber-200 text-amber-900">
                <span className="font-bold block">Consent Request (Section 6 DPDP Act)</span>
                <p className="mt-1 leading-relaxed text-[11px]">
                  You are consenting to verify document issuance metadata for Rajesh Sharma. Upgrdify does NOT download full unencrypted biological biometric records.
                </p>
              </div>

              <div className="p-3 bg-slate-50 rounded-xl border border-slate-200 text-center font-mono">
                <span className="text-slate-400 block text-[10px]">OTP Sent to Registered Mobile</span>
                <span className="text-base font-bold text-slate-900 tracking-widest mt-1 block">
                  •• •• 73
                </span>
              </div>

              <button
                type="button"
                disabled={loading}
                onClick={handleAuthorize}
                className="w-full py-3 bg-emerald-600 hover:bg-emerald-700 text-white font-semibold rounded-xl shadow flex items-center justify-center gap-2 transition-colors cursor-pointer"
              >
                {loading ? <RefreshCw className="w-4 h-4 animate-spin" /> : <CheckCircle2 className="w-4 h-4" />}
                <span>{loading ? "Verifying Official Certificates..." : "Authorize & Sync Metadata"}</span>
              </button>
            </div>
          )}

          {step === "synced" && (
            <div className="space-y-4 text-center py-4">
              <div className="w-14 h-14 rounded-full bg-emerald-100 text-emerald-600 flex items-center justify-center mx-auto">
                <CheckCircle2 className="w-8 h-8" />
              </div>
              <div>
                <h4 className="font-bold text-slate-900 text-base">DigiLocker Records Verified ✓</h4>
                <p className="text-slate-600 mt-1">
                  Identity documents, Driving License, and Vehicle RC metadata are verified with official digital signatures.
                </p>
              </div>
              <button
                type="button"
                onClick={onClose}
                className="w-full py-2.5 bg-slate-900 hover:bg-slate-800 text-white font-semibold rounded-xl text-xs"
              >
                Close &amp; Return to Document Center
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
