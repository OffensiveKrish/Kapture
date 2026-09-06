import React, { useState } from "react";
import {
  Users,
  ShieldCheck,
  Phone,
  CreditCard,
  Fingerprint,
  ArrowRight,
  CheckCircle2,
  AlertCircle,
  Building,
  KeyRound,
  Mail,
} from "lucide-react";
import {
  getRegisteredFamilies,
  registerMemberToFamily,
} from "../../services/multiFamilyStore";
import { hashAadhaar } from "../../services/cryptoService";

interface FamilyMemberRegisterScreenProps {
  onBack: () => void;
  onSuccess: (familyId: string, memberName: string) => void;
}

export const FamilyMemberRegisterScreen: React.FC<FamilyMemberRegisterScreenProps> = ({
  onBack,
  onSuccess,
}) => {
  const registeredFamilies = getRegisteredFamilies();

  const [step, setStep] = useState<1 | 2>(1);
  const [familyId, setFamilyId] = useState(
    registeredFamilies[0]?.familyId || "FAM-SHARMA-8821"
  );
  const [ownerVerification, setOwnerVerification] = useState("");

  const [name, setName] = useState("");
  const [relation, setRelation] = useState("Spouse");
  const [phone, setPhone] = useState("");
  const [email, setEmail] = useState("");
  const [aadhaarInput, setAadhaarInput] = useState("");
  const [panNumber, setPanNumber] = useState("");

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [registeredSuccess, setRegisteredSuccess] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError("");

    if (!familyId.trim()) {
      setError("Please enter or select a valid Family ID.");
      return;
    }
    if (!ownerVerification.trim()) {
      setError("Please enter the Owner's Mobile Number or PAN to verify family authorization.");
      return;
    }
    if (!name.trim()) {
      setError("Please enter your full name.");
      return;
    }
    if (!phone.trim() || phone.replace(/\D/g, "").length < 10) {
      setError("Please enter your valid 10-digit mobile number.");
      return;
    }
    if (!aadhaarInput.trim() || aadhaarInput.trim().length < 4) {
      setError("Please enter at least the last 4 digits of your Aadhaar.");
      return;
    }

    setLoading(true);
    try {
      const hashedAadhaar = await hashAadhaar(aadhaarInput.trim().slice(-4), familyId.trim().toUpperCase());

      const result = await registerMemberToFamily({
        familyId: familyId.trim().toUpperCase(),
        ownerVerificationContact: ownerVerification.trim(),
        newMember: {
          name: name.trim(),
          relation: relation.trim(),
          phone: phone.trim(),
          email: email.trim(),
          aadhaarHash: hashedAadhaar,
          panNumber: panNumber.trim().toUpperCase() || undefined,
        },
      });

      if (!result.success) {
        setError(result.message);
        setLoading(false);
        return;
      }

      setRegisteredSuccess(name.trim());
      setTimeout(() => {
        onSuccess(familyId.trim().toUpperCase(), name.trim());
      }, 2000);
    } catch (err: any) {
      setError(err.message || "Registration failed. Check Family ID and try again.");
    } finally {
      setLoading(false);
    }
  };

  if (registeredSuccess) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-slate-900 via-slate-800 to-emerald-950 flex flex-col items-center justify-center px-4 py-12">
        <div className="relative w-full max-w-md bg-white/10 backdrop-blur-md rounded-3xl border border-emerald-400/40 p-8 text-center space-y-6 animate-scaleIn">
          <div className="w-16 h-16 rounded-full bg-emerald-500/20 border-2 border-emerald-400 flex items-center justify-center mx-auto text-emerald-400 shadow-lg">
            <CheckCircle2 className="w-8 h-8" />
          </div>
          <div className="space-y-2">
            <span className="text-xs uppercase font-bold tracking-widest px-3 py-1 rounded-full bg-emerald-500/20 text-emerald-300 border border-emerald-400/30">
              Registration Complete
            </span>
            <h2 className="text-2xl font-black text-white">Welcome, {registeredSuccess}!</h2>
            <p className="text-slate-300 text-sm">
              You are now an authorized member under <strong>{familyId}</strong>.
            </p>
          </div>
          <div className="p-4 rounded-2xl bg-emerald-950/60 border border-emerald-500/30 text-emerald-200 text-xs text-left space-y-1">
            <div className="font-bold flex items-center space-x-1.5 text-white">
              <ShieldCheck className="w-4 h-4 text-emerald-400" />
              <span>Aadhaar Credential Stored Securely</span>
            </div>
            <p>
              Your profile is registered. Redirecting to verification login now…
            </p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-slate-800 to-emerald-950 flex flex-col items-center justify-center px-4 py-10">
      <div className="relative w-full max-w-lg space-y-6">
        <div className="text-center space-y-2">
          <div className="inline-flex items-center justify-center w-14 h-14 rounded-2xl bg-blue-600 shadow-lg shadow-blue-900/40">
            <Users className="w-7 h-7 text-white" />
          </div>
          <h1 className="text-2xl font-black text-white tracking-tight">Family Member Registration</h1>
          <p className="text-slate-400 text-xs sm:text-sm">
            Register your verified profile under your family's financial vault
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
            {/* Step 1: Link to Family */}
            <div className="space-y-3 pb-2 border-b border-white/10">
              <div className="flex items-center space-x-2">
                <span className="w-5 h-5 rounded-full bg-blue-600 text-white flex items-center justify-center text-[10px] font-bold shrink-0">
                  1
                </span>
                <span className="text-xs font-bold uppercase tracking-wider text-blue-300">
                  Select Family Vault & Verify Owner
                </span>
              </div>

              <div className="space-y-1">
                <label className="text-xs font-semibold text-slate-300">
                  Unique Family ID <span className="text-rose-400">*</span>
                </label>
                <div className="flex space-x-2">
                  <input
                    type="text"
                    value={familyId}
                    onChange={(e) => setFamilyId(e.target.value.toUpperCase())}
                    placeholder="e.g. FAM-SHARMA-8821"
                    className="flex-1 px-3 py-2 rounded-xl bg-white/10 border border-white/20 text-white font-mono text-sm focus:outline-none focus:border-blue-400"
                  />
                  {registeredFamilies.length > 1 && (
                    <select
                      onChange={(e) => setFamilyId(e.target.value)}
                      value={familyId}
                      className="px-2 py-2 rounded-xl bg-slate-800 border border-white/20 text-white text-xs"
                    >
                      {registeredFamilies.map((f) => (
                        <option key={f.familyId} value={f.familyId}>
                          {f.familyName}
                        </option>
                      ))}
                    </select>
                  )}
                </div>
                <p className="text-[11px] text-slate-400">
                  Default demo family: <strong className="text-emerald-300 font-mono">FAM-SHARMA-8821</strong>
                </p>
              </div>

              <div className="space-y-1">
                <label className="text-xs font-semibold text-slate-300 flex items-center space-x-1">
                  <ShieldCheck className="w-3.5 h-3.5 text-blue-400" />
                  <span>Owner Verification (Mobile Number or PAN) <span className="text-rose-400">*</span></span>
                </label>
                <input
                  type="text"
                  value={ownerVerification}
                  onChange={(e) => setOwnerVerification(e.target.value)}
                  placeholder="e.g. 9876543210 or ABCDE1234F"
                  className="w-full px-3 py-2 rounded-xl bg-white/10 border border-white/20 text-white text-sm focus:outline-none focus:border-blue-400"
                />
                <p className="text-[11px] text-slate-400">
                  Enter the registered mobile or PAN of the account holder to authorize registration.
                </p>
              </div>
            </div>

            {/* Step 2: Member Personal Credentials */}
            <div className="space-y-3 pt-1">
              <div className="flex items-center space-x-2">
                <span className="w-5 h-5 rounded-full bg-emerald-600 text-white flex items-center justify-center text-[10px] font-bold shrink-0">
                  2
                </span>
                <span className="text-xs font-bold uppercase tracking-wider text-emerald-300">
                  Your Personal Identity & Aadhaar Credentials
                </span>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div className="space-y-1">
                  <label className="text-xs font-semibold text-slate-300">
                    Full Name <span className="text-rose-400">*</span>
                  </label>
                  <input
                    type="text"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    placeholder="e.g. Priya Sharma"
                    className="w-full px-3 py-2 rounded-xl bg-white/10 border border-white/20 text-white text-sm focus:outline-none focus:border-emerald-400"
                  />
                </div>

                <div className="space-y-1">
                  <label className="text-xs font-semibold text-slate-300">
                    Relationship to Owner <span className="text-rose-400">*</span>
                  </label>
                  <select
                    value={relation}
                    onChange={(e) => setRelation(e.target.value)}
                    className="w-full px-3 py-2 rounded-xl bg-slate-800 border border-white/20 text-white text-sm focus:outline-none focus:border-emerald-400"
                  >
                    <option value="Spouse">Spouse / Partner</option>
                    <option value="Son">Son</option>
                    <option value="Daughter">Daughter</option>
                    <option value="Father">Father</option>
                    <option value="Mother">Mother</option>
                    <option value="Brother">Brother / Sister</option>
                    <option value="Other Relative">Other Family Relative</option>
                  </select>
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div className="space-y-1">
                  <label className="text-xs font-semibold text-slate-300 flex items-center space-x-1">
                    <Phone className="w-3.5 h-3.5 text-slate-400" />
                    <span>Your Mobile Number <span className="text-rose-400">*</span></span>
                  </label>
                  <input
                    type="tel"
                    value={phone}
                    onChange={(e) => setPhone(e.target.value)}
                    placeholder="9876543211"
                    className="w-full px-3 py-2 rounded-xl bg-white/10 border border-white/20 text-white text-sm focus:outline-none focus:border-emerald-400"
                  />
                </div>

                <div className="space-y-1">
                  <label className="text-xs font-semibold text-slate-300 flex items-center space-x-1">
                    <Fingerprint className="w-3.5 h-3.5 text-slate-400" />
                    <span>Aadhaar (Last 4 Digits) <span className="text-rose-400">*</span></span>
                  </label>
                  <input
                    type="text"
                    value={aadhaarInput}
                    onChange={(e) => setAadhaarInput(e.target.value)}
                    placeholder="4321"
                    maxLength={12}
                    className="w-full px-3 py-2 rounded-xl bg-white/10 border border-white/20 text-white font-mono text-sm focus:outline-none focus:border-emerald-400"
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div className="space-y-1">
                  <label className="text-xs font-semibold text-slate-300 flex items-center space-x-1">
                    <CreditCard className="w-3.5 h-3.5 text-slate-400" />
                    <span>PAN Number (Optional)</span>
                  </label>
                  <input
                    type="text"
                    value={panNumber}
                    onChange={(e) => setPanNumber(e.target.value.toUpperCase())}
                    placeholder="XYZPS5678Q"
                    maxLength={10}
                    className="w-full px-3 py-2 rounded-xl bg-white/10 border border-white/20 text-white font-mono text-sm focus:outline-none focus:border-emerald-400"
                  />
                </div>

                <div className="space-y-1">
                  <label className="text-xs font-semibold text-slate-300 flex items-center space-x-1">
                    <Mail className="w-3.5 h-3.5 text-slate-400" />
                    <span>Email (Optional)</span>
                  </label>
                  <input
                    type="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="priya@example.com"
                    className="w-full px-3 py-2 rounded-xl bg-white/10 border border-white/20 text-white text-sm focus:outline-none focus:border-emerald-400"
                  />
                </div>
              </div>
            </div>

            <button
              type="submit"
              disabled={loading}
              className="w-full py-3 rounded-xl bg-blue-600 hover:bg-blue-500 text-white font-bold text-sm transition-all shadow-lg flex items-center justify-center space-x-2 mt-3"
            >
              {loading ? (
                <span>Registering & Encrypting Credentials…</span>
              ) : (
                <>
                  <Users className="w-4 h-4" />
                  <span>Register Profile Under Family ID</span>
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

