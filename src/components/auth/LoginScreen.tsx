import React, { useState } from "react";
import {
  Lock,
  Eye,
  EyeOff,
  ShieldCheck,
  Home,
  AlertCircle,
  CheckCircle2,
  KeyRound,
  Users,
  ArrowRight,
  UserPlus,
  Building,
} from "lucide-react";
import { useAuth } from "../../context/AuthContext";
import { FamilyVerifyScreen } from "./FamilyVerifyScreen";
import { FamilyMemberRegisterScreen } from "./FamilyMemberRegisterScreen";
import { NewFamilyRegisterScreen } from "./NewFamilyRegisterScreen";
import {
  getRegisteredFamilies,
  getActiveFamilyId,
  setActiveFamilyId,
} from "../../services/multiFamilyStore";
import { checkLockout, recordFailedAttempt, recordSuccessfulAttempt } from "../../services/accessGuard";
import { addAuditLog } from "../../services/auditLog";
import { DisclaimerBanner } from "../legal/DisclaimerBanner";

type Screen = "choice" | "owner_login" | "family_verify" | "member_register" | "new_family";

export const LoginScreen: React.FC = () => {
  const { hasOwnerPassword, ownerLogin, setOwnerPassword } = useAuth();
  const [screen, setScreen] = useState<Screen>("choice");

  const registeredFamilies = getRegisteredFamilies();
  const [currentFamilyId, setCurrentFamilyId] = useState<string>(getActiveFamilyId());

  // Owner login state
  const isSetup = !hasOwnerPassword;
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(false);

  const passwordStrength = (p: string) => {
    if (p.length === 0) return null;
    if (p.length < 6) return "weak";
    if (p.length < 10) return "medium";
    return "strong";
  };
  const strength = passwordStrength(password);

  const handleOwnerSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError("");
    const guardKey = `owner_login_${currentFamilyId}`;

    if (!isSetup) {
      const currentLock = checkLockout(guardKey);
      if (currentLock.isLocked) {
        setError(`Owner login is locked due to repeated failed attempts. Please wait ${currentLock.lockoutRemainingMinutes} minute(s).`);
        return;
      }
    }

    if (isSetup) {
      if (password.length < 6) { setError("Password must be at least 6 characters long."); return; }
      if (password !== confirmPassword) { setError("Passwords do not match. Please re-enter."); return; }
      setLoading(true);
      await setOwnerPassword(password);
      recordSuccessfulAttempt(guardKey);
      addAuditLog({
        event: "owner_login",
        actor: "Owner",
        details: "Owner set up master password and initialized vault.",
        severity: "info",
        familyId: currentFamilyId,
      });
      setSuccess(true);
    } else {
      if (!password) { setError("Please enter your password."); return; }
      setLoading(true);
      const ok = await ownerLogin(password);
      if (!ok) {
        setLoading(false);
        const updatedLock = recordFailedAttempt(guardKey);
        addAuditLog({
          event: "failed_attempt",
          actor: "Anonymous",
          details: `Failed owner password attempt (${updatedLock.attemptsRemaining} remaining).`,
          severity: "warning",
          familyId: currentFamilyId,
        });
        if (updatedLock.isLocked) {
          setError(`Account locked for 30 minutes due to 5 consecutive failed attempts.`);
        } else {
          setError(`Incorrect password. ${updatedLock.attemptsRemaining} attempt(s) remaining.`);
        }
        setPassword("");
        return;
      }
      recordSuccessfulAttempt(guardKey);
      addAuditLog({
        event: "owner_login",
        actor: "Owner",
        details: "Owner successfully authenticated with master password.",
        severity: "info",
        familyId: currentFamilyId,
      });
      setSuccess(true);
    }
    setLoading(false);
  };

  const handleFamilyChange = (fId: string) => {
    setCurrentFamilyId(fId);
    setActiveFamilyId(fId);
  };

  // Sub-screens
  if (screen === "family_verify") {
    return <FamilyVerifyScreen onBack={() => setScreen("choice")} />;
  }

  if (screen === "member_register") {
    return (
      <FamilyMemberRegisterScreen
        onBack={() => setScreen("choice")}
        onSuccess={(_familyId, _memberName) => {
          setScreen("family_verify");
        }}
      />
    );
  }

  if (screen === "new_family") {
    return (
      <NewFamilyRegisterScreen
        onBack={() => setScreen("choice")}
        onSuccess={(newFamId) => {
          handleFamilyChange(newFamId);
          setScreen("owner_login");
        }}
      />
    );
  }

  const activeFamily = registeredFamilies.find((f) => f.familyId === currentFamilyId) || registeredFamilies[0];

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-slate-800 to-emerald-950 flex flex-col items-center justify-center px-4 py-10">
      {/* Background ambient blurs */}
      <div className="absolute top-0 left-0 w-96 h-96 bg-emerald-500/10 rounded-full blur-3xl pointer-events-none" />
      <div className="absolute bottom-0 right-0 w-96 h-96 bg-teal-500/10 rounded-full blur-3xl pointer-events-none" />

      <div className="relative w-full max-w-md space-y-5">
        {/* Brand */}
        <div className="text-center space-y-2">
          <img src="/upgrdify-logo.png" alt="Upgrdify" className="h-12 w-auto object-contain mx-auto" />
          <div>
            <p className="text-slate-400 text-xs mt-0.5">
              upgrdify.com — Family Financial Vault
            </p>
          </div>
        </div>

        {/* Multi-Family Switcher Indicator */}
        <div className="bg-white/5 border border-white/10 rounded-2xl p-3 flex items-center justify-between text-xs text-slate-300">
          <div className="flex items-center space-x-2">
            <Building className="w-4 h-4 text-emerald-400 shrink-0" />
            <div>
              <span className="text-[10px] uppercase font-bold text-slate-400 block leading-tight">Active Family Vault:</span>
              <span className="font-bold text-white text-xs">{activeFamily?.familyName || "Sharma Family"}</span>
              <span className="font-mono text-[10px] text-emerald-300 ml-1">({activeFamily?.familyId || "FAM-SHARMA-8821"})</span>
            </div>
          </div>

          {registeredFamilies.length > 1 && (
            <select
              value={currentFamilyId}
              onChange={(e) => handleFamilyChange(e.target.value)}
              className="bg-slate-800 border border-white/20 text-white text-xs rounded-lg px-2 py-1"
            >
              {registeredFamilies.map((f) => (
                <option key={f.familyId} value={f.familyId}>
                  {f.familyName}
                </option>
              ))}
            </select>
          )}
        </div>

        {/* === CHOICE SCREEN === */}
        {screen === "choice" && (
          <div className="bg-white/10 backdrop-blur-md rounded-3xl border border-white/20 shadow-2xl p-6 sm:p-7 space-y-3.5">
            <h2 className="text-base font-bold text-white text-center">Select Access Portal</h2>
            <p className="text-slate-400 text-xs text-center pb-1">
              Owner master login, family member verification, or new registration
            </p>

            {/* Option 1: Owner */}
            <button
              onClick={() => setScreen("owner_login")}
              className="w-full group flex items-center space-x-3.5 p-4 rounded-2xl bg-emerald-600/20 hover:bg-emerald-600/30 border border-emerald-500/40 hover:border-emerald-400 transition-all text-left"
            >
              <div className="w-10 h-10 rounded-xl bg-emerald-600 flex items-center justify-center shrink-0 group-hover:scale-105 transition-transform shadow-md">
                <KeyRound className="w-5 h-5 text-white" />
              </div>
              <div className="flex-1 min-w-0">
                <div className="font-bold text-white text-sm">🔑 Owner Login</div>
                <div className="text-[11px] text-slate-300 truncate">
                  Master password access to add & manage all assets
                </div>
              </div>
              <ArrowRight className="w-4 h-4 text-emerald-400 group-hover:translate-x-1 transition-transform shrink-0" />
            </button>

            {/* Option 2: Family Member Verification */}
            <button
              onClick={() => setScreen("family_verify")}
              className="w-full group flex items-center space-x-3.5 p-4 rounded-2xl bg-blue-600/15 hover:bg-blue-600/25 border border-blue-500/40 hover:border-blue-400 transition-all text-left"
            >
              <div className="w-10 h-10 rounded-xl bg-blue-700/50 border border-blue-400/40 flex items-center justify-center shrink-0 group-hover:scale-105 transition-transform shadow-md">
                <Users className="w-5 h-5 text-blue-300" />
              </div>
              <div className="flex-1 min-w-0">
                <div className="font-bold text-white text-sm">👨‍👩‍👧 Family Member Login</div>
                <div className="text-[11px] text-slate-300 truncate">
                  Verify Owner details + your Aadhaar to access
                </div>
              </div>
              <ArrowRight className="w-4 h-4 text-blue-400 group-hover:translate-x-1 transition-transform shrink-0" />
            </button>

            {/* Divider */}
            <div className="flex items-center space-x-2 py-1">
              <div className="flex-1 h-px bg-white/15" />
              <span className="text-[10px] uppercase font-bold text-slate-400 tracking-wider">Registration Options</span>
              <div className="flex-1 h-px bg-white/15" />
            </div>

            {/* Option 3: Register as Family Member */}
            <button
              onClick={() => setScreen("member_register")}
              className="w-full group flex items-center space-x-3 p-3.5 rounded-xl bg-white/5 hover:bg-white/10 border border-white/15 hover:border-white/30 transition-all text-left"
            >
              <div className="w-8 h-8 rounded-lg bg-purple-500/20 border border-purple-400/30 flex items-center justify-center shrink-0">
                <UserPlus className="w-4 h-4 text-purple-300" />
              </div>
              <div className="flex-1 min-w-0">
                <div className="font-bold text-white text-xs">✍️ Register as Family Member</div>
                <div className="text-[10px] text-slate-400">
                  Register your Aadhaar under your family's Family ID
                </div>
              </div>
              <ArrowRight className="w-3.5 h-3.5 text-slate-400 group-hover:translate-x-1 transition-transform" />
            </button>

            {/* Option 4: Register a New Family */}
            <button
              onClick={() => setScreen("new_family")}
              className="w-full group flex items-center space-x-3 p-3.5 rounded-xl bg-white/5 hover:bg-white/10 border border-white/15 hover:border-white/30 transition-all text-left"
            >
              <div className="w-8 h-8 rounded-lg bg-teal-500/20 border border-teal-400/30 flex items-center justify-center shrink-0">
                <Building className="w-4 h-4 text-teal-300" />
              </div>
              <div className="flex-1 min-w-0">
                <div className="font-bold text-white text-xs">🏢 Create a New Family Vault</div>
                <div className="text-[10px] text-slate-400">
                  For new family owners to set up a new encrypted vault
                </div>
              </div>
              <ArrowRight className="w-3.5 h-3.5 text-slate-400 group-hover:translate-x-1 transition-transform" />
            </button>

            {/* Security Guarantee Notice */}
            <div className="flex items-start space-x-2 pt-2 border-t border-white/10">
              <ShieldCheck className="w-4 h-4 text-emerald-400 mt-0.5 shrink-0" />
              <p className="text-[11px] text-slate-400 leading-relaxed">
                AES-256-GCM encrypted database. All sensitive data is masked in the UI by default.
              </p>
            </div>
          </div>
        )}

        {/* === OWNER LOGIN SCREEN === */}
        {screen === "owner_login" && (
          <div className="bg-white/10 backdrop-blur-md rounded-3xl border border-white/20 shadow-2xl p-6 sm:p-8 space-y-5">
            <div className="flex items-center space-x-3">
              <div className="w-10 h-10 rounded-xl bg-emerald-500/20 flex items-center justify-center">
                {isSetup ? <KeyRound className="w-5 h-5 text-emerald-300" /> : <Lock className="w-5 h-5 text-emerald-300" />}
              </div>
              <div>
                <h2 className="text-base font-bold text-white">
                  {isSetup ? "Create Owner Master Password" : "Owner Master Login"}
                </h2>
                <p className="text-xs text-slate-400">
                  {isSetup ? "Set a password to encrypt this family's vault" : `Enter password for ${activeFamily?.familyName || "Sharma Family"}`}
                </p>
              </div>
            </div>

            {success ? (
              <div className="flex flex-col items-center space-y-4 py-4">
                <CheckCircle2 className="w-12 h-12 text-emerald-400" />
                <p className="text-white font-bold text-base text-center">
                  {isSetup ? "Vault Encrypted & Initialized! Opening…" : "Master Password Verified! Unlocking vault…"}
                </p>
              </div>
            ) : (
              <form onSubmit={handleOwnerSubmit} className="space-y-4">
                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-slate-300 uppercase tracking-wider">
                    {isSetup ? "New Password" : "Master Password"}
                  </label>
                  <div className="relative">
                    <input
                      type={showPassword ? "text" : "password"}
                      value={password}
                      onChange={(e) => { setPassword(e.target.value); setError(""); }}
                      placeholder="Enter master password…"
                      className="w-full px-4 py-2.5 pr-11 rounded-xl bg-white/10 border border-white/20 text-white placeholder-slate-500 focus:outline-none focus:border-emerald-400 text-sm transition-all"
                      autoFocus
                    />
                    <button
                      type="button"
                      onClick={() => setShowPassword((v) => !v)}
                      className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-200"
                    >
                      {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                    </button>
                  </div>

                  {isSetup && strength && (
                    <div className="flex items-center space-x-2 pt-1">
                      <div className="flex space-x-1">
                        {["weak", "medium", "strong"].map((s, i) => (
                          <div key={s} className={`h-1.5 w-10 rounded-full transition-all ${
                            (strength === "weak" && i === 0) || (strength === "medium" && i <= 1) || strength === "strong"
                              ? strength === "weak" ? "bg-rose-500" : strength === "medium" ? "bg-amber-400" : "bg-emerald-400"
                              : "bg-white/20"
                          }`} />
                        ))}
                      </div>
                      <span className={`text-xs font-semibold capitalize ${
                        strength === "weak" ? "text-rose-400" : strength === "medium" ? "text-amber-400" : "text-emerald-400"
                      }`}>{strength}</span>
                    </div>
                  )}
                </div>

                {isSetup && (
                  <div className="space-y-1.5">
                    <label className="text-xs font-semibold text-slate-300 uppercase tracking-wider">
                      Confirm Master Password
                    </label>
                    <div className="relative">
                      <input
                        type={showConfirm ? "text" : "password"}
                        value={confirmPassword}
                        onChange={(e) => { setConfirmPassword(e.target.value); setError(""); }}
                        placeholder="Re-enter password…"
                        className="w-full px-4 py-2.5 pr-11 rounded-xl bg-white/10 border border-white/20 text-white placeholder-slate-500 focus:outline-none focus:border-emerald-400 text-sm transition-all"
                      />
                      <button type="button" onClick={() => setShowConfirm((v) => !v)} className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400">
                        {showConfirm ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                      </button>
                    </div>
                  </div>
                )}

                {error && (
                  <div className="flex items-center space-x-2 px-3 py-2 rounded-xl bg-rose-500/20 border border-rose-500/40 text-rose-300 text-xs">
                    <AlertCircle className="w-4 h-4 shrink-0" />
                    <span>{error}</span>
                  </div>
                )}

                <button
                  type="submit"
                  disabled={loading}
                  className="w-full py-3 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white font-bold text-sm transition-all shadow-lg disabled:opacity-60"
                >
                  {loading ? "Decrypting Vault…" : isSetup ? "Encrypt Vault & Sign In" : "Unlock & Sign In as Owner"}
                </button>
              </form>
            )}

            <div className="text-center pt-2">
              <button
                onClick={() => { setScreen("choice"); setError(""); setPassword(""); }}
                className="text-slate-400 hover:text-slate-200 text-xs transition-colors"
              >
                ← Back to access portals
              </button>
            </div>
          </div>
        )}

        {/* Disclaimer Banner */}
        <div className="w-full rounded-2xl overflow-hidden shadow-lg border border-white/10">
          <DisclaimerBanner variant="compact" />
        </div>
      </div>
    </div>
  );
};
