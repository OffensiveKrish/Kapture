import React, { useState } from "react";
import {
  Home,
  ShieldCheck,
  AlertCircle,
  CheckCircle2,
  Lock,
  Phone,
  Mail,
  CreditCard,
  Fingerprint,
  Users,
  ArrowRight,
  XCircle,
  Eye,
  EyeOff,
  HelpCircle,
  Sparkles,
  CheckSquare,
  KeyRound,
} from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { hashAadhaar } from "../../services/cryptoService";
import { useAuth } from "../../context/AuthContext";
import { FamilyMember } from "../../types";
import { checkLockout, recordFailedAttempt, recordSuccessfulAttempt } from "../../services/accessGuard";
import { addAuditLog } from "../../services/auditLog";

interface FamilyVerifyScreenProps {
  onBack: () => void;
}

// Helper to normalize strings for comparison
function clean(str: string | undefined | null): string {
  if (!str) return "";
  return str.replace(/[\s\-\+\(\)]/g, "").toLowerCase().trim();
}

function normalizePhone(phone: string | undefined | null): string {
  const c = clean(phone);
  return c.startsWith("91") && c.length === 12 ? c.slice(2) : c;
}

export const FamilyVerifyScreen: React.FC<FamilyVerifyScreenProps> = ({ onBack }) => {
  const { data } = useFamilyData();
  const { grantFamilyVerification } = useAuth();

  const ownerName = data.meta.informationOwner || "Rajesh Sharma";
  const ownerPhone = data.meta.ownerPhone || "9876543210";
  const ownerPan = data.meta.ownerPan || "ABCDE1234F";
  const ownerAadhaarHash = data.meta.ownerAadhaarHash;

  // Filter family members who are eligible for access
  const eligibleMembers = data.familyMembers.filter(
    (m) => m.isEligibleForAccess !== false
  );

  // Form State
  // Step 1: Owner Details
  const [enteredOwnerIdentifier, setEnteredOwnerIdentifier] = useState("");
  const [enteredOwnerPanOrAadhaar, setEnteredOwnerPanOrAadhaar] = useState("");

  // Step 2: Family Member Details
  const [selectedMemberId, setSelectedMemberId] = useState<string>(
    eligibleMembers[1]?.id || eligibleMembers[0]?.id || ""
  );
  const [enteredMemberPhoneOrEmail, setEnteredMemberPhoneOrEmail] = useState("");
  const [enteredMemberAadhaar, setEnteredMemberAadhaar] = useState("");

  // Step 3: Security Puzzle & Checklist
  const [puzzleAnswer, setPuzzleAnswer] = useState("");
  const [confirmedRelationship, setConfirmedRelationship] = useState("");
  const [privacyCheck, setPrivacyCheck] = useState(false);

  // UI state
  const [showDemoCredentials, setShowDemoCredentials] = useState(false);
  const [showOwnerSecret, setShowOwnerSecret] = useState(false);
  const [showMemberSecret, setShowMemberSecret] = useState(false);
  const [loading, setLoading] = useState(false);
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [successMember, setSuccessMember] = useState<FamilyMember | null>(null);

  const familyId = data.meta.familyId || "default-family";
  const guardKey = `family_verify_${familyId}`;
  const [lockStatus, setLockStatus] = useState(() => checkLockout(guardKey));

  const selectedMember = eligibleMembers.find((m) => m.id === selectedMemberId);

  const handleVerify = async (e: React.FormEvent) => {
    e.preventDefault();
    const currentLock = checkLockout(guardKey);
    if (currentLock.isLocked) {
      setLockStatus(currentLock);
      return;
    }
    const newErrors: Record<string, string> = {};

    // 1. Verify Owner Details
    const cleanEnteredOwnerId = clean(enteredOwnerIdentifier);
    const cleanEnteredOwnerPhone = normalizePhone(enteredOwnerIdentifier);
    const cleanOwnerName = clean(ownerName);
    const cleanOwnerPhone = normalizePhone(ownerPhone);

    const isOwnerNameMatch =
      cleanEnteredOwnerId && cleanOwnerName.includes(cleanEnteredOwnerId);
    const isOwnerPhoneMatch =
      cleanEnteredOwnerPhone && cleanOwnerPhone === cleanEnteredOwnerPhone;

    if (!isOwnerNameMatch && !isOwnerPhoneMatch) {
      newErrors.ownerId = "Owner Name or Mobile Number does not match family records.";
    }

    const cleanEnteredOwnerSecret = clean(enteredOwnerPanOrAadhaar);
    const cleanOwnerPan = clean(ownerPan);
    const cleanOwnerAadhaar = clean(ownerAadhaarHash);

    const isOwnerPanMatch =
      cleanEnteredOwnerSecret && cleanEnteredOwnerSecret === cleanOwnerPan;
    const isOwnerAadhaarMatch =
      cleanEnteredOwnerSecret &&
      (cleanEnteredOwnerSecret === cleanOwnerAadhaar ||
        cleanEnteredOwnerSecret.endsWith(cleanOwnerAadhaar));

    if (!isOwnerPanMatch && !isOwnerAadhaarMatch) {
      newErrors.ownerSecret = "Owner PAN or Aadhaar (Last 4) does not match recorded details.";
    }

    // 2. Verify Family Member Details
    if (!selectedMember) {
      newErrors.member = "Please select your registered family member profile.";
    } else {
      // Check phone or email
      const cleanEnteredMemberContact = clean(enteredMemberPhoneOrEmail);
      const cleanEnteredMemberPhone = normalizePhone(enteredMemberPhoneOrEmail);
      const cleanMemberPhone = normalizePhone(selectedMember.phone);
      const cleanMemberEmail = clean(selectedMember.email);

      const isMemberPhoneMatch =
        cleanEnteredMemberPhone && cleanEnteredMemberPhone === cleanMemberPhone;
      const isMemberEmailMatch =
        cleanEnteredMemberContact && cleanEnteredMemberContact === cleanMemberEmail;

      if (!isMemberPhoneMatch && !isMemberEmailMatch) {
        newErrors.memberContact = `Mobile or Email does not match records for ${selectedMember.name}.`;
      }

      // Check Aadhaar
      const cleanEnteredAadhaar = clean(enteredMemberAadhaar);
      let isAadhaarMatch = false;
      if (selectedMember.aadhaarHash && cleanEnteredAadhaar) {
        const computedHash = await hashAadhaar(cleanEnteredAadhaar.slice(-4), data.meta.familyId || '');
        isAadhaarMatch = computedHash === selectedMember.aadhaarHash;
      }

      if (!isAadhaarMatch) {
        newErrors.memberAadhaar = `Aadhaar Number does not match ${selectedMember.name}'s verified Aadhaar.`;
      }
    }

    // 3. Verify Puzzle & Confirmation
    if (puzzleAnswer.trim() !== "12") {
      newErrors.puzzle = "Security calculation answer is incorrect (7 + 5 = 12).";
    }

    if (!confirmedRelationship) {
      newErrors.relationship = "Please confirm your relationship to the account holder.";
    }

    if (!privacyCheck) {
      newErrors.privacy = "You must acknowledge the family confidentiality checklist.";
    }

    setErrors(newErrors);

    if (Object.keys(newErrors).length > 0) {
      const updated = recordFailedAttempt(guardKey);
      setLockStatus(updated);
      addAuditLog({
        event: "failed_attempt",
        actor: selectedMember ? selectedMember.name : "Anonymous Family Member",
        details: `Failed identity verification attempt. (${updated.attemptsRemaining} attempts left)`,
        severity: "warning",
        familyId,
      });
      return;
    }

    // All verifications passed!
    recordSuccessfulAttempt(guardKey);
    addAuditLog({
      event: "family_verify",
      actor: selectedMember ? selectedMember.name : "Family Member",
      details: "Successfully passed multi-factor identity verification.",
      severity: "info",
      familyId,
    });
    setLoading(true);
    setTimeout(() => {
      setLoading(false);
      setSuccessMember(selectedMember || null);

      setTimeout(() => {
        grantFamilyVerification(selectedMember ? selectedMember.name : "Family Member");
      }, 1500);
    }, 600);
  };

  // Success celebration screen
  if (successMember) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-slate-900 via-slate-800 to-emerald-950 flex flex-col items-center justify-center px-4 py-12">
        <div className="relative w-full max-w-md">
          <div className="bg-white/10 backdrop-blur-md rounded-3xl border border-emerald-400/40 shadow-2xl p-8 sm:p-10 text-center space-y-6 animate-scaleIn">
            <div className="w-20 h-20 rounded-full bg-emerald-500/20 border-2 border-emerald-400 flex items-center justify-center mx-auto text-emerald-400 shadow-lg shadow-emerald-900/50">
              <CheckCircle2 className="w-10 h-10" />
            </div>

            <div className="space-y-2">
              <span className="text-xs uppercase font-bold tracking-widest px-3 py-1 rounded-full bg-emerald-500/20 text-emerald-300 border border-emerald-400/30">
                Verification Successful
              </span>
              <h2 className="text-2xl font-black text-white">Identity Verified ✓</h2>
              <p className="text-slate-200 text-sm">
                Welcome, <strong className="text-emerald-300 font-bold">{successMember.name}</strong> ({successMember.relation})
              </p>
            </div>

            <div className="p-4 rounded-2xl bg-emerald-900/40 border border-emerald-500/30 text-emerald-200 text-xs leading-relaxed space-y-1 text-left">
              <div className="flex items-center space-x-2 font-bold text-white">
                <ShieldCheck className="w-4 h-4 text-emerald-400" />
                <span>Access Granted</span>
              </div>
              <p>
                Owner verification and your Aadhaar credentials matched successfully. Opening your Upgrdify vault now…
              </p>
            </div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-slate-800 to-emerald-950 flex flex-col items-center justify-center px-4 py-10">
      {/* Background blurs */}
      <div className="absolute top-0 left-0 w-96 h-96 bg-emerald-500/10 rounded-full blur-3xl pointer-events-none" />
      <div className="absolute bottom-0 right-0 w-96 h-96 bg-blue-500/10 rounded-full blur-3xl pointer-events-none" />

      <div className="relative w-full max-w-xl space-y-6">
        {/* Brand header */}
        <div className="text-center space-y-2">
          <img src="/upgrdify-logo.png" alt="Upgrdify" className="h-12 w-auto object-contain mx-auto" />
          <p className="text-slate-400 text-xs sm:text-sm">
            upgrdify.com — Secure Family Financial Vault
          </p>
        </div>

        {/* Demo Credentials Quick-Assist Accordion */}
        <div className="bg-white/5 backdrop-blur-sm rounded-2xl border border-white/10 overflow-hidden text-xs">
          <button
            type="button"
            onClick={() => setShowDemoCredentials((v) => !v)}
            className="w-full px-4 py-3 flex items-center justify-between text-slate-300 hover:text-white transition-colors"
          >
            <div className="flex items-center space-x-2">
              <HelpCircle className="w-4 h-4 text-amber-400" />
              <span className="font-semibold text-amber-300">
                {showDemoCredentials ? "Hide Demo / Registered Credentials" : "Show Registered Credentials (For Easy Testing)"}
              </span>
            </div>
            <span className="text-[11px] bg-white/10 px-2 py-0.5 rounded text-slate-300 font-mono">
              {showDemoCredentials ? "▲ Hide" : "▼ Click to view test values"}
            </span>
          </button>

          {showDemoCredentials && (
            <div className="px-4 pb-4 pt-1 border-t border-white/10 space-y-3 bg-slate-900/60 text-slate-300">
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div className="p-2.5 rounded-xl bg-white/5 border border-white/10 space-y-1">
                  <span className="font-bold text-emerald-400 block uppercase text-[10px]">
                    1. Registered Owner Details
                  </span>
                  <div className="font-mono text-[11px] space-y-0.5">
                    <div>Name: <span className="text-white font-bold">{ownerName}</span></div>
                    <div>Mobile: <span className="text-white font-bold">{ownerPhone}</span></div>
                    <div>PAN: <span className="text-white font-bold">{ownerPan}</span></div>
                    <div>Aadhaar (Last 4): <span className="text-white font-bold">****</span></div>
                  </div>
                </div>

                <div className="p-2.5 rounded-xl bg-white/5 border border-white/10 space-y-1">
                  <span className="font-bold text-blue-400 block uppercase text-[10px]">
                    2. Sample Family Member (Priya)
                  </span>
                  <div className="font-mono text-[11px] space-y-0.5">
                    <div>Name: <span className="text-white font-bold">Priya Sharma (Spouse)</span></div>
                    <div>Mobile: <span className="text-white font-bold">9876543211</span></div>
                    <div>Aadhaar (Last 4): <span className="text-white font-bold">4321</span></div>
                    <div>PAN: <span className="text-white font-bold">XYZPS5678Q</span></div>
                  </div>
                </div>
              </div>
              <p className="text-[11px] text-slate-400 italic">
                Tip: You can enter these values directly below to test verification and access the entire guide.
              </p>
            </div>
          )}
        </div>

        {/* Verification Form Card */}
        <div className="bg-white/10 backdrop-blur-md rounded-3xl border border-white/20 shadow-2xl overflow-hidden">
          {/* Card Header */}
          <div className="px-6 sm:px-8 py-5 border-b border-white/10 flex items-center justify-between">
            <div className="flex items-center space-x-3">
              <div className="w-9 h-9 rounded-xl bg-blue-500/20 border border-blue-400/30 flex items-center justify-center text-blue-300">
                <Lock className="w-5 h-5" />
              </div>
              <div>
                <h2 className="text-base font-bold text-white">Family Security Verification</h2>
                <p className="text-xs text-slate-400">
                  Enter Owner details + your verified Family Member credentials
                </p>
              </div>
            </div>
            <span className="text-xs font-bold px-2.5 py-1 rounded-full bg-blue-500/20 text-blue-300 border border-blue-500/30 hidden sm:inline-block">
              Required
            </span>
          </div>

          <form onSubmit={handleVerify} className="p-6 sm:p-8 space-y-6">
            {lockStatus.isLocked && (
              <div className="p-4 rounded-2xl bg-rose-500/20 border border-rose-500/50 text-rose-200 text-xs flex items-start gap-3">
                <AlertCircle className="w-5 h-5 text-rose-400 shrink-0 mt-0.5" />
                <div>
                  <p className="font-bold text-sm text-rose-100">Verification Temporarily Locked</p>
                  <p className="mt-0.5">
                    Too many failed verification attempts. For family security, access is paused. Try again in approximately <strong>{lockStatus.lockoutRemainingMinutes} minute{lockStatus.lockoutRemainingMinutes === 1 ? "" : "s"}</strong>.
                  </p>
                </div>
              </div>
            )}
            {!lockStatus.isLocked && lockStatus.attemptsUsed > 0 && (
              <div className="p-3 rounded-xl bg-amber-500/10 border border-amber-500/30 text-amber-200 text-xs flex items-center justify-between">
                <span>Security Notice: {lockStatus.attemptsRemaining} attempt{lockStatus.attemptsRemaining === 1 ? "" : "s"} remaining before temporary lockout.</span>
              </div>
            )}
            {/* ==================================================== */}
            {/* PART 1: OWNER VERIFICATION */}
            {/* ==================================================== */}
            <div className="space-y-4">
              <div className="flex items-center space-x-2 pb-1 border-b border-white/10">
                <span className="w-6 h-6 rounded-full bg-emerald-600 text-white flex items-center justify-center text-xs font-bold shrink-0">
                  1
                </span>
                <h3 className="text-sm font-bold text-emerald-300 uppercase tracking-wider">
                  Account Holder (Owner) Verification
                </h3>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                {/* Owner Name or Phone */}
                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-slate-300">
                    Owner Name or Registered Mobile <span className="text-rose-400">*</span>
                  </label>
                  <div className="relative">
                    <input
                      type="text"
                      value={enteredOwnerIdentifier}
                      onChange={(e) => setEnteredOwnerIdentifier(e.target.value)}
                      placeholder="e.g. Rajesh Sharma or 9876543210"
                      className={`w-full px-3.5 py-2.5 rounded-xl bg-white/10 border text-white text-sm placeholder-slate-500 focus:outline-none transition-all ${
                        errors.ownerId
                          ? "border-rose-400 focus:border-rose-400"
                          : "border-white/20 focus:border-emerald-400"
                      }`}
                    />
                  </div>
                  {errors.ownerId && (
                    <p className="text-xs text-rose-400 flex items-center space-x-1">
                      <XCircle className="w-3.5 h-3.5 shrink-0" />
                      <span>{errors.ownerId}</span>
                    </p>
                  )}
                </div>

                {/* Owner PAN or Aadhaar Last 4 */}
                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-slate-300">
                    Owner's PAN or Aadhaar (Last 4) <span className="text-rose-400">*</span>
                  </label>
                  <div className="relative">
                    <input
                      type={showOwnerSecret ? "text" : "password"}
                      value={enteredOwnerPanOrAadhaar}
                      onChange={(e) => setEnteredOwnerPanOrAadhaar(e.target.value)}
                      placeholder="e.g. ABCDE1234F or 8912"
                      className={`w-full px-3.5 py-2.5 pr-10 rounded-xl bg-white/10 border text-white text-sm placeholder-slate-500 focus:outline-none transition-all ${
                        errors.ownerSecret
                          ? "border-rose-400 focus:border-rose-400"
                          : "border-white/20 focus:border-emerald-400"
                      }`}
                    />
                    <button
                      type="button"
                      onClick={() => setShowOwnerSecret((v) => !v)}
                      className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-200"
                    >
                      {showOwnerSecret ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                    </button>
                  </div>
                  {errors.ownerSecret && (
                    <p className="text-xs text-rose-400 flex items-center space-x-1">
                      <XCircle className="w-3.5 h-3.5 shrink-0" />
                      <span>{errors.ownerSecret}</span>
                    </p>
                  )}
                </div>
              </div>
            </div>

            {/* ==================================================== */}
            {/* PART 2: ELIGIBLE FAMILY MEMBER VERIFICATION */}
            {/* ==================================================== */}
            <div className="space-y-4 pt-2">
              <div className="flex items-center space-x-2 pb-1 border-b border-white/10">
                <span className="w-6 h-6 rounded-full bg-blue-600 text-white flex items-center justify-center text-xs font-bold shrink-0">
                  2
                </span>
                <h3 className="text-sm font-bold text-blue-300 uppercase tracking-wider">
                  Eligible Family Member Credentials
                </h3>
              </div>

              {/* Select Member */}
              <div className="space-y-1.5">
                <label className="text-xs font-semibold text-slate-300">
                  Select Family Member Accessing <span className="text-rose-400">*</span>
                </label>
                <select
                  value={selectedMemberId}
                  onChange={(e) => setSelectedMemberId(e.target.value)}
                  className="w-full px-3.5 py-2.5 rounded-xl bg-slate-800 border border-white/20 text-white text-sm focus:outline-none focus:border-blue-400"
                >
                  {eligibleMembers.map((m) => (
                    <option key={m.id} value={m.id} className="bg-slate-800 text-white">
                      {m.name} ({m.relation}) {m.isPrimaryContact ? "★ Primary Nominee" : ""}
                    </option>
                  ))}
                </select>
                {selectedMember && (
                  <p className="text-[11px] text-slate-400">
                    Role: <span className="text-blue-300">{selectedMember.relation}</span> • Primary Nominee:{" "}
                    <span className="text-emerald-300">{selectedMember.isPrimaryContact ? "Yes" : "Secondary"}</span>
                  </p>
                )}
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                {/* Family Member Phone or Email */}
                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-slate-300 flex items-center space-x-1.5">
                    <Phone className="w-3.5 h-3.5 text-blue-400" />
                    <span>Member's Mobile or Email <span className="text-rose-400">*</span></span>
                  </label>
                  <input
                    type="text"
                    value={enteredMemberPhoneOrEmail}
                    onChange={(e) => setEnteredMemberPhoneOrEmail(e.target.value)}
                    placeholder="e.g. 9876543211 or priya@..."
                    className={`w-full px-3.5 py-2.5 rounded-xl bg-white/10 border text-white text-sm placeholder-slate-500 focus:outline-none transition-all ${
                      errors.memberContact
                        ? "border-rose-400 focus:border-rose-400"
                        : "border-white/20 focus:border-blue-400"
                    }`}
                  />
                  {errors.memberContact && (
                    <p className="text-xs text-rose-400 flex items-center space-x-1">
                      <XCircle className="w-3.5 h-3.5 shrink-0" />
                      <span>{errors.memberContact}</span>
                    </p>
                  )}
                </div>

                {/* Family Member Aadhaar */}
                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-slate-300 flex items-center space-x-1.5">
                    <Fingerprint className="w-3.5 h-3.5 text-blue-400" />
                    <span>Member's Aadhaar (Last 4 Digits) <span className="text-rose-400">*</span></span>
                  </label>
                  <div className="relative">
                    <input
                      type={showMemberSecret ? "text" : "password"}
                      value={enteredMemberAadhaar}
                      onChange={(e) => setEnteredMemberAadhaar(e.target.value)}
                      placeholder="e.g. 4321"
                      maxLength={12}
                      className={`w-full px-3.5 py-2.5 pr-10 rounded-xl bg-white/10 border text-white text-sm placeholder-slate-500 focus:outline-none transition-all ${
                        errors.memberAadhaar
                          ? "border-rose-400 focus:border-rose-400"
                          : "border-white/20 focus:border-blue-400"
                      }`}
                    />
                    <button
                      type="button"
                      onClick={() => setShowMemberSecret((v) => !v)}
                      className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-200"
                    >
                      {showMemberSecret ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                    </button>
                  </div>
                  {errors.memberAadhaar && (
                    <p className="text-xs text-rose-400 flex items-center space-x-1">
                      <XCircle className="w-3.5 h-3.5 shrink-0" />
                      <span>{errors.memberAadhaar}</span>
                    </p>
                  )}
                </div>
              </div>
            </div>

            {/* ==================================================== */}
            {/* PART 3: SECURITY PUZZLE & CHECKLIST */}
            {/* ==================================================== */}
            <div className="space-y-4 pt-2">
              <div className="flex items-center space-x-2 pb-1 border-b border-white/10">
                <span className="w-6 h-6 rounded-full bg-purple-600 text-white flex items-center justify-center text-xs font-bold shrink-0">
                  3
                </span>
                <h3 className="text-sm font-bold text-purple-300 uppercase tracking-wider">
                  Security Puzzle & Confirmation
                </h3>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                {/* Security Math Puzzle */}
                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-slate-300 flex items-center space-x-1.5">
                    <Sparkles className="w-3.5 h-3.5 text-purple-400" />
                    <span>Security Question: What is 7 + 5? <span className="text-rose-400">*</span></span>
                  </label>
                  <input
                    type="text"
                    value={puzzleAnswer}
                    onChange={(e) => setPuzzleAnswer(e.target.value)}
                    placeholder="Enter sum (e.g. 12)"
                    className={`w-full px-3.5 py-2.5 rounded-xl bg-white/10 border text-white text-sm placeholder-slate-500 focus:outline-none transition-all ${
                      errors.puzzle
                        ? "border-rose-400 focus:border-rose-400"
                        : "border-white/20 focus:border-purple-400"
                    }`}
                  />
                  {errors.puzzle && (
                    <p className="text-xs text-rose-400 flex items-center space-x-1">
                      <XCircle className="w-3.5 h-3.5 shrink-0" />
                      <span>{errors.puzzle}</span>
                    </p>
                  )}
                </div>

                {/* Relationship Confirmation */}
                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-slate-300">
                    Confirm Relationship to Account Holder <span className="text-rose-400">*</span>
                  </label>
                  <select
                    value={confirmedRelationship}
                    onChange={(e) => setConfirmedRelationship(e.target.value)}
                    className={`w-full px-3.5 py-2.5 rounded-xl bg-slate-800 border text-white text-sm focus:outline-none ${
                      errors.relationship
                        ? "border-rose-400 focus:border-rose-400"
                        : "border-white/20 focus:border-purple-400"
                    }`}
                  >
                    <option value="" className="bg-slate-800 text-slate-400">
                      -- Choose relationship --
                    </option>
                    <option value="Spouse" className="bg-slate-800 text-white">Spouse / Partner</option>
                    <option value="Son" className="bg-slate-800 text-white">Son</option>
                    <option value="Daughter" className="bg-slate-800 text-white">Daughter</option>
                    <option value="Father" className="bg-slate-800 text-white">Father / Mother</option>
                    <option value="Sibling" className="bg-slate-800 text-white">Sibling / Relative</option>
                  </select>
                  {errors.relationship && (
                    <p className="text-xs text-rose-400 flex items-center space-x-1">
                      <XCircle className="w-3.5 h-3.5 shrink-0" />
                      <span>{errors.relationship}</span>
                    </p>
                  )}
                </div>
              </div>

              {/* Confidentiality & Checklist Agreement */}
              <div className="space-y-1 pt-1">
                <label className="flex items-start space-x-3 cursor-pointer p-3 rounded-xl bg-white/5 border border-white/10 hover:bg-white/10 transition-colors">
                  <input
                    type="checkbox"
                    checked={privacyCheck}
                    onChange={(e) => setPrivacyCheck(e.target.checked)}
                    className="w-4 h-4 mt-0.5 rounded border-slate-400 text-emerald-500 focus:ring-emerald-400 cursor-pointer"
                  />
                  <span className="text-xs text-slate-300 leading-relaxed">
                    I confirm that I am an authorized family member and will keep all bank accounts, insurance policies, and legal instructions strictly private.
                  </span>
                </label>
                {errors.privacy && (
                  <p className="text-xs text-rose-400 flex items-center space-x-1 pl-1">
                    <XCircle className="w-3.5 h-3.5 shrink-0" />
                    <span>{errors.privacy}</span>
                  </p>
                )}
              </div>
            </div>

            {/* Verification Button */}
            <button
              type="submit"
              disabled={loading || lockStatus.isLocked}
              className="w-full py-3.5 rounded-xl bg-gradient-to-r from-emerald-600 to-teal-600 hover:from-emerald-500 hover:to-teal-500 text-white font-bold text-sm transition-all shadow-lg shadow-emerald-900/40 disabled:opacity-60 disabled:cursor-not-allowed flex items-center justify-center space-x-2"
            >
              {loading ? (
                <span>Verifying Owner & Family Credentials…</span>
              ) : lockStatus.isLocked ? (
                <span>Verification Temporarily Locked ({lockStatus.lockoutRemainingMinutes}m)</span>
              ) : (
                <>
                  <ShieldCheck className="w-5 h-5" />
                  <span>Verify Identity & Access Upgrdify Vault</span>
                  <ArrowRight className="w-4 h-4" />
                </>
              )}
            </button>
          </form>
        </div>

        {/* Back button */}
        <div className="text-center">
          <button
            onClick={onBack}
            className="text-slate-400 hover:text-slate-200 text-xs sm:text-sm font-medium transition-colors"
          >
            ← Back to access choice screen
          </button>
        </div>
      </div>
    </div>
  );
};



