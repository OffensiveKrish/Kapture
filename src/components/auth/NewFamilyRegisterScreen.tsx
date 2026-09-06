import React, { useState } from "react";
import {
  Home,
  ShieldCheck,
  KeyRound,
  Eye,
  EyeOff,
  Phone,
  CreditCard,
  Fingerprint,
  Users,
  ArrowRight,
  CheckCircle2,
  AlertCircle,
  Building,
} from "lucide-react";
import { registerNewFamily } from "../../services/multiFamilyStore";

interface NewFamilyRegisterScreenProps {
  onBack: () => void;
  onSuccess: (familyId: string) => void;
}

export const NewFamilyRegisterScreen: React.FC<NewFamilyRegisterScreenProps> = ({
  onBack,
  onSuccess,
}) => {
  const [familyName, setFamilyName] = useState("");
  const [ownerName, setOwnerName] = useState("");
  const [ownerPhone, setOwnerPhone] = useState("");
  const [ownerEmail, setOwnerEmail] = useState("");
  const [ownerPan, setOwnerPan] = useState("");
  const [ownerAadhaarHash, setownerAadhaarHash] = useState("");
  const [masterPassword, setMasterPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [createdFamilyId, setCreatedFamilyId] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError("");

    if (!familyName.trim()) { setError("Family name is required (e.g. 'Verma Family')."); return; }
    if (!ownerName.trim()) { setError("Owner name is required."); return; }
    if (!ownerPhone.trim() || ownerPhone.replace(/\D/g, "").length < 10) {
      setError("Please enter a valid 10-digit owner mobile number.");
      return;
    }
    if (!ownerPan.trim() || ownerPan.trim().length < 10) {
      setError("Please enter a valid 10-character PAN card number.");
      return;
    }
    if (!ownerAadhaarHash.trim() || ownerAadhaarHash.trim().length < 4) {
      setError("Please enter the last 4 digits of owner Aadhaar.");
      return;
    }
    if (masterPassword.length < 6) {
      setError("Master password must be at least 6 characters long.");
      return;
    }
    if (masterPassword !== confirmPassword) {
      setError("Passwords do not match.");
      return;
    }

    setLoading(true);
    try {
      const result = await registerNewFamily({
        familyName: familyName.trim(),
        ownerName: ownerName.trim(),
        ownerPhone: ownerPhone.trim(),
        ownerEmail: ownerEmail.trim(),
        ownerPan: ownerPan.trim().toUpperCase(),
        ownerAadhaarHash: ownerAadhaarHash.trim().slice(-4),
        masterPassword,
      });

      setCreatedFamilyId(result.familyId);
      setTimeout(() => {
        onSuccess(result.familyId);
      }, 2000);
    } catch (err: any) {
      setError(err.message || "Failed to register family vault.");
    } finally {
      setLoading(false);
    }
  };

  if (createdFamilyId) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-slate-900 via-slate-800 to-emerald-950 flex flex-col items-center justify-center px-4 py-12">
        <div className="relative w-full max-w-md bg-white/10 backdrop-blur-md rounded-3xl border border-emerald-400/40 p-8 text-center space-y-6 animate-scaleIn">
          <div className="w-16 h-16 rounded-full bg-emerald-500/20 border-2 border-emerald-400 flex items-center justify-center mx-auto text-emerald-400 shadow-lg">
            <CheckCircle2 className="w-8 h-8" />
          </div>
          <div className="space-y-2">
            <h2 className="text-2xl font-black text-white">Family Registered!</h2>
            <p className="text-slate-300 text-sm">
              Your encrypted multi-tenant family vault has been created.
            </p>
            <div className="p-4 rounded-2xl bg-emerald-950/60 border border-emerald-500/40 text-left space-y-2 mt-4">
              <span className="text-[10px] uppercase tracking-wider font-bold text-emerald-400 block">
                Unique Family ID (Share with Family Members):
              </span>
              <div className="font-mono text-xl font-black text-white bg-black/40 px-3 py-2 rounded-xl border border-white/10 text-center tracking-wider">
                {createdFamilyId}
              </div>
              <p className="text-xs text-slate-300">
                Family members will need this <strong>Family ID</strong> to register and log into this guide.
              </p>
            </div>
          </div>
          <p className="text-xs text-emerald-300 animate-pulse">Loading your family workspace…</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-slate-800 to-emerald-950 flex flex-col items-center justify-center px-4 py-10">
      <div className="relative w-full max-w-lg space-y-6">
        <div className="text-center space-y-2">
          <div className="inline-flex items-center justify-center w-14 h-14 rounded-2xl bg-emerald-600 shadow-lg shadow-emerald-900/40">
            <Building className="w-7 h-7 text-white" />
          </div>
          <h1 className="text-2xl font-black text-white tracking-tight">Register a New Family Vault</h1>
          <p className="text-slate-400 text-xs sm:text-sm">
            Set up an isolated, AES-256 encrypted financial vault for your family
          </p>
        </div>

        <div className="bg-white/10 backdrop-blur-md rounded-3xl border border-white/20 shadow-2xl p-6 sm:p-8 space-y-5">
          {error && (
            <div className="flex items-center space-x-2 p-3.5 rounded-xl bg-rose-500/20 border border-rose-500/40 text-rose-300 text-xs">
              <AlertCircle className="w-4 h-4 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-4">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div className="space-y-1">
                <label className="text-xs font-bold text-slate-300 uppercase tracking-wide">
                  Family Name <span className="text-rose-400">*</span>
                </label>
                <input
                  type="text"
                  value={familyName}
                  onChange={(e) => setFamilyName(e.target.value)}
                  placeholder="e.g. Verma Family"
                  className="w-full px-3 py-2 rounded-xl bg-white/10 border border-white/20 text-white text-sm focus:outline-none focus:border-emerald-400"
                />
              </div>

              <div className="space-y-1">
                <label className="text-xs font-bold text-slate-300 uppercase tracking-wide">
                  Owner (Head) Name <span className="text-rose-400">*</span>
                </label>
                <input
                  type="text"
                  value={ownerName}
                  onChange={(e) => setOwnerName(e.target.value)}
                  placeholder="e.g. Amit Verma"
                  className="w-full px-3 py-2 rounded-xl bg-white/10 border border-white/20 text-white text-sm focus:outline-none focus:border-emerald-400"
                />
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div className="space-y-1">
                <label className="text-xs font-bold text-slate-300 uppercase tracking-wide flex items-center space-x-1">
                  <Phone className="w-3.5 h-3.5 text-slate-400" />
                  <span>Owner Mobile <span className="text-rose-400">*</span></span>
                </label>
                <input
                  type="tel"
                  value={ownerPhone}
                  onChange={(e) => setOwnerPhone(e.target.value)}
                  placeholder="9876543210"
                  className="w-full px-3 py-2 rounded-xl bg-white/10 border border-white/20 text-white text-sm focus:outline-none focus:border-emerald-400"
                />
              </div>

              <div className="space-y-1">
                <label className="text-xs font-bold text-slate-300 uppercase tracking-wide">
                  Owner Email (Optional)
                </label>
                <input
                  type="email"
                  value={ownerEmail}
                  onChange={(e) => setOwnerEmail(e.target.value)}
                  placeholder="amit@example.com"
                  className="w-full px-3 py-2 rounded-xl bg-white/10 border border-white/20 text-white text-sm focus:outline-none focus:border-emerald-400"
                />
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 p-3 rounded-2xl bg-white/5 border border-white/10">
              <div className="space-y-1">
                <label className="text-xs font-bold text-slate-300 uppercase tracking-wide flex items-center space-x-1">
                  <CreditCard className="w-3.5 h-3.5 text-slate-400" />
                  <span>Owner PAN <span className="text-rose-400">*</span></span>
                </label>
                <input
                  type="text"
                  value={ownerPan}
                  onChange={(e) => setOwnerPan(e.target.value.toUpperCase())}
                  placeholder="ABCDE1234F"
                  maxLength={10}
                  className="w-full px-3 py-2 rounded-xl bg-white/10 border border-white/20 text-white text-sm font-mono focus:outline-none focus:border-emerald-400"
                />
              </div>

              <div className="space-y-1">
                <label className="text-xs font-bold text-slate-300 uppercase tracking-wide flex items-center space-x-1">
                  <Fingerprint className="w-3.5 h-3.5 text-slate-400" />
                  <span>Aadhaar (Last 4) <span className="text-rose-400">*</span></span>
                </label>
                <input
                  type="text"
                  value={ownerAadhaarHash}
                  onChange={(e) => setownerAadhaarHash(e.target.value)}
                  placeholder="1234"
                  maxLength={4}
                  className="w-full px-3 py-2 rounded-xl bg-white/10 border border-white/20 text-white text-sm font-mono focus:outline-none focus:border-emerald-400"
                />
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div className="space-y-1">
                <label className="text-xs font-bold text-slate-300 uppercase tracking-wide">
                  Master Password <span className="text-rose-400">*</span>
                </label>
                <div className="relative">
                  <input
                    type={showPassword ? "text" : "password"}
                    value={masterPassword}
                    onChange={(e) => setMasterPassword(e.target.value)}
                    placeholder="Min 6 characters"
                    className="w-full px-3 py-2 pr-9 rounded-xl bg-white/10 border border-white/20 text-white text-sm focus:outline-none focus:border-emerald-400"
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword((v) => !v)}
                    className="absolute right-2.5 top-1/2 -translate-y-1/2 text-slate-400"
                  >
                    {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                  </button>
                </div>
              </div>

              <div className="space-y-1">
                <label className="text-xs font-bold text-slate-300 uppercase tracking-wide">
                  Confirm Password <span className="text-rose-400">*</span>
                </label>
                <input
                  type={showPassword ? "text" : "password"}
                  value={confirmPassword}
                  onChange={(e) => setConfirmPassword(e.target.value)}
                  placeholder="Re-enter password"
                  className="w-full px-3 py-2 rounded-xl bg-white/10 border border-white/20 text-white text-sm focus:outline-none focus:border-emerald-400"
                />
              </div>
            </div>

            <button
              type="submit"
              disabled={loading}
              className="w-full py-3 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white font-bold text-sm transition-all shadow-lg flex items-center justify-center space-x-2 mt-2"
            >
              {loading ? (
                <span>Generating Encrypted Family Vault…</span>
              ) : (
                <>
                  <ShieldCheck className="w-4 h-4" />
                  <span>Register Family Vault & Get Family ID</span>
                  <ArrowRight className="w-4 h-4" />
                </>
              )}
            </button>
          </form>
        </div>

        <div className="text-center">
          <button
            onClick={onBack}
            className="text-slate-400 hover:text-slate-200 text-xs sm:text-sm font-medium transition-colors"
          >
            ← Back to access choice
          </button>
        </div>
      </div>
    </div>
  );
};

