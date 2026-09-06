import React, { useRef, useState } from "react";
import {
  Settings,
  Shield,
  Download,
  Upload,
  RefreshCw,
  Printer,
  SunMoon,
  Type,
  Lock,
  KeyRound,
  Eye,
  EyeOff,
  CheckCircle2,
  AlertCircle,
  Fingerprint,
  CreditCard,
  Phone,
  UserCheck,
  Save,
  Cloud,
  FileText,
  FileSpreadsheet,
} from "lucide-react";
import { useAccessibility } from "../../context/AccessibilityContext";
import { useFamilyData } from "../../context/FamilyDataContext";
import { useAuth } from "../../context/AuthContext";
import { hashAadhaar } from "../../services/cryptoService";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { FontSizeMode } from "../../types";
import { CloudBackupModal } from "../settings/CloudBackupModal";
import { AuditLogModal } from "../settings/AuditLogModal";
import { TermsOfServiceModal } from "../legal/TermsOfServiceModal";
import { PrivacyPolicyModal } from "../legal/PrivacyPolicyModal";
import { exportVaultToPrintablePdf } from "../../services/pdfExportService";

export const SettingsView: React.FC = () => {
  const { fontSize, setFontSize, highContrast, setHighContrast } = useAccessibility();
  const { data, updateData, exportDataJSON, importDataJSON, resetToDefault } = useFamilyData();
  const { isOwnerAuthenticated, changeOwnerPassword } = useAuth();
  const fileInputRef = useRef<HTMLInputElement>(null);

  // Phase 1 Modals
  const [cloudModalOpen, setCloudModalOpen] = useState(false);
  const [auditModalOpen, setAuditModalOpen] = useState(false);
  const [termsModalOpen, setTermsModalOpen] = useState(false);
  const [privacyModalOpen, setPrivacyModalOpen] = useState(false);

  // Password change state
  const [currentPwd, setCurrentPwd] = useState("");
  const [newPwd, setNewPwd] = useState("");
  const [confirmPwd, setConfirmPwd] = useState("");
  const [showPwd, setShowPwd] = useState(false);
  const [pwdMsg, setPwdMsg] = useState<{ type: "success" | "error"; text: string } | null>(null);
  const [changingPwd, setChangingPwd] = useState(false);

  // Owner credentials state
  const [ownerNameInput, setOwnerNameInput] = useState(data.meta.informationOwner || "Rajesh Sharma");
  const [ownerPhoneInput, setOwnerPhoneInput] = useState(data.meta.ownerPhone || "9876543210");
  const [ownerPanInput, setOwnerPanInput] = useState(data.meta.ownerPan || "ABCDE1234F");
  const [ownerAadhaarInput, setOwnerAadhaarInput] = useState("");
  const [ownerCredsSaved, setOwnerCredsSaved] = useState(false);

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = (event) => {
      const content = event.target?.result as string;
      if (content) {
        const ok = importDataJSON(content);
        alert(ok ? "✅ Backup successfully restored!" : "❌ Failed to restore backup: Invalid file format.");
      }
    };
    reader.readAsText(file);
  };

  const handleChangePassword = async () => {
    setPwdMsg(null);
    if (!currentPwd) { setPwdMsg({ type: "error", text: "Enter your current password." }); return; }
    if (newPwd.length < 6) { setPwdMsg({ type: "error", text: "New password must be at least 6 characters." }); return; }
    if (newPwd !== confirmPwd) { setPwdMsg({ type: "error", text: "New passwords do not match." }); return; }
    setChangingPwd(true);
    const ok = await changeOwnerPassword(currentPwd, newPwd);
    setChangingPwd(false);
    if (ok) {
      setPwdMsg({ type: "success", text: "Password changed successfully!" });
      setCurrentPwd(""); setNewPwd(""); setConfirmPwd("");
    } else {
      setPwdMsg({ type: "error", text: "Current password is incorrect." });
    }
  };

  const handleSaveOwnerCreds = async () => {
    const hashed = await hashAadhaar(ownerAadhaarInput.trim().slice(-4), data.meta.familyId || '');
    updateData((prev) => ({
      ...prev,
      meta: {
        ...prev.meta,
        informationOwner: ownerNameInput.trim(),
        ownerPhone: ownerPhoneInput.trim(),
        ownerPan: ownerPanInput.trim().toUpperCase(),
        ownerAadhaarHash: hashed,
      },
    }));
    setOwnerCredsSaved(true);
    setTimeout(() => setOwnerCredsSaved(false), 3000);
  };

  return (
    <div className="space-y-8 animate-fadeIn">
      <SectionHeader
        title="22. ⚙️ Settings & Security"
        subtitle="Accessibility, offline data backups, owner credentials, and family verification gate configuration"
        icon={<Settings className="w-7 h-7 text-slate-700" />}
      />

      {/* Owner Security Credentials Section */}
      {isOwnerAuthenticated && (
        <div className="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-6">
          <div className="flex items-start justify-between">
            <div className="space-y-1">
              <h3 className="text-xl font-bold text-slate-900 flex items-center space-x-2">
                <Shield className="w-5 h-5 text-emerald-600" />
                <span>Owner Verification Credentials (Family Login Gate)</span>
              </h3>
              <p className="text-sm text-slate-600 leading-relaxed">
                Family members must enter these credentials along with their own verified Aadhaar to access this guide.
              </p>
            </div>
            {ownerCredsSaved && (
              <span className="text-xs font-bold text-emerald-700 bg-emerald-100 px-3 py-1 rounded-full flex items-center space-x-1 animate-fadeIn">
                <CheckCircle2 className="w-3.5 h-3.5" />
                <span>Saved successfully</span>
              </span>
            )}
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 max-w-2xl">
            <div className="space-y-1">
              <label className="text-xs font-bold text-slate-600 uppercase tracking-wide">
                Account Holder (Owner) Name
              </label>
              <input
                type="text"
                value={ownerNameInput}
                onChange={(e) => setOwnerNameInput(e.target.value)}
                placeholder="e.g. Rajesh Sharma"
                className="w-full px-3.5 py-2.5 rounded-xl border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-emerald-400"
              />
            </div>

            <div className="space-y-1">
              <label className="text-xs font-bold text-slate-600 uppercase tracking-wide flex items-center space-x-1">
                <Phone className="w-3.5 h-3.5 text-slate-400" />
                <span>Owner Registered Mobile</span>
              </label>
              <input
                type="text"
                value={ownerPhoneInput}
                onChange={(e) => setOwnerPhoneInput(e.target.value)}
                placeholder="e.g. 9876543210"
                className="w-full px-3.5 py-2.5 rounded-xl border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-emerald-400"
              />
            </div>

            <div className="space-y-1">
              <label className="text-xs font-bold text-slate-600 uppercase tracking-wide flex items-center space-x-1">
                <CreditCard className="w-3.5 h-3.5 text-slate-400" />
                <span>Owner PAN Card Number</span>
              </label>
              <input
                type="text"
                value={ownerPanInput}
                onChange={(e) => setOwnerPanInput(e.target.value.toUpperCase())}
                placeholder="e.g. ABCDE1234F"
                maxLength={10}
                className="w-full px-3.5 py-2.5 rounded-xl border border-slate-300 text-sm font-mono focus:outline-none focus:ring-2 focus:ring-emerald-400"
              />
            </div>

            <div className="space-y-1">
              <label className="text-xs font-bold text-slate-600 uppercase tracking-wide flex items-center space-x-1">
                <Fingerprint className="w-3.5 h-3.5 text-slate-400" />
                <span>Owner Aadhaar (Last 4 Digits)</span>
              </label>
              <input
                type="text"
                value={ownerAadhaarInput}
                onChange={(e) => setOwnerAadhaarInput(e.target.value)}
                placeholder="e.g. 8912"
                maxLength={4}
                className="w-full px-3.5 py-2.5 rounded-xl border border-slate-300 text-sm font-mono focus:outline-none focus:ring-2 focus:ring-emerald-400"
              />
            </div>
          </div>

          <button
            onClick={handleSaveOwnerCreds}
            className="inline-flex items-center space-x-2 px-5 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-sm shadow-sm transition-all"
          >
            <Save className="w-4 h-4" />
            <span>Save Owner Verification Details</span>
          </button>
        </div>
      )}

      {/* Eligible Family Members Overview */}
      {isOwnerAuthenticated && (
        <div className="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-4">
          <div className="space-y-1">
            <h3 className="text-xl font-bold text-slate-900 flex items-center space-x-2">
              <UserCheck className="w-5 h-5 text-blue-600" />
              <span>Registered Eligible Family Members</span>
            </h3>
            <p className="text-sm text-slate-600">
              Family members who can log in using their registered phone number and Aadhaar credentials.
            </p>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-3 pt-2">
            {data.familyMembers.map((m) => (
              <div
                key={m.id}
                className="p-4 rounded-2xl bg-slate-50 border border-slate-200 space-y-1.5"
              >
                <div className="flex items-center justify-between">
                  <span className="font-bold text-slate-900 text-sm">{m.name}</span>
                  <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-blue-100 text-blue-800">
                    {m.relation}
                  </span>
                </div>
                <div className="text-xs text-slate-600 space-y-0.5 font-mono">
                  <div>Phone: {m.phone || "Not set"}</div>
                  <div>Aadhaar: •••• {"****"}</div>
                </div>
                <div className="pt-1">
                  <span className="text-[11px] font-semibold text-emerald-700 flex items-center space-x-1">
                    <CheckCircle2 className="w-3.5 h-3.5" />
                    <span>Eligible to Verify & Login</span>
                  </span>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Owner Password Management */}
      {isOwnerAuthenticated && (
        <div className="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-5">
          <h3 className="text-xl font-bold text-slate-900 flex items-center space-x-2">
            <KeyRound className="w-5 h-5 text-emerald-600" />
            <span>Owner Master Password</span>
          </h3>
          <p className="text-sm text-slate-600">
            Change your owner master password. Your password is hashed with SHA-256 and only stored locally on this device.
          </p>

          <div className="space-y-3 max-w-md">
            <div className="relative">
              <label className="text-xs font-bold text-slate-600 uppercase tracking-wide block mb-1">Current Password</label>
              <input
                type={showPwd ? "text" : "password"}
                value={currentPwd}
                onChange={(e) => setCurrentPwd(e.target.value)}
                placeholder="Enter current password"
                className="w-full px-3 py-2.5 pr-10 rounded-xl border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-emerald-400"
              />
              <button
                type="button"
                onClick={() => setShowPwd((v) => !v)}
                className="absolute right-3 top-[2.4rem] text-slate-400 hover:text-slate-700"
              >
                {showPwd ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
              </button>
            </div>

            <div>
              <label className="text-xs font-bold text-slate-600 uppercase tracking-wide block mb-1">New Password</label>
              <input
                type={showPwd ? "text" : "password"}
                value={newPwd}
                onChange={(e) => setNewPwd(e.target.value)}
                placeholder="At least 6 characters"
                className="w-full px-3 py-2.5 rounded-xl border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-emerald-400"
              />
            </div>

            <div>
              <label className="text-xs font-bold text-slate-600 uppercase tracking-wide block mb-1">Confirm New Password</label>
              <input
                type={showPwd ? "text" : "password"}
                value={confirmPwd}
                onChange={(e) => setConfirmPwd(e.target.value)}
                placeholder="Re-enter new password"
                className="w-full px-3 py-2.5 rounded-xl border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-emerald-400"
              />
            </div>

            {pwdMsg && (
              <div className={`flex items-center space-x-2 p-3 rounded-xl text-sm ${
                pwdMsg.type === "success"
                  ? "bg-emerald-50 border border-emerald-200 text-emerald-800"
                  : "bg-rose-50 border border-rose-200 text-rose-800"
              }`}>
                {pwdMsg.type === "success"
                  ? <CheckCircle2 className="w-4 h-4 shrink-0" />
                  : <AlertCircle className="w-4 h-4 shrink-0" />}
                <span>{pwdMsg.text}</span>
              </div>
            )}

            <button
              onClick={handleChangePassword}
              disabled={changingPwd}
              className="inline-flex items-center space-x-2 px-5 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-sm shadow-sm transition-all disabled:opacity-60"
            >
              <KeyRound className="w-4 h-4" />
              <span>{changingPwd ? "Changing…" : "Change Password"}</span>
            </button>
          </div>
        </div>
      )}

      {/* Accessibility Preferences */}
      <div className="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-6">
        <h3 className="text-xl font-bold text-slate-900 flex items-center space-x-2">
          <Type className="w-5 h-5 text-indigo-600" />
          <span>Accessibility & Comfort</span>
        </h3>

        <div className="grid md:grid-cols-2 gap-6">
          {/* Font Scaling */}
          <div className="space-y-2">
            <span className="text-sm font-semibold text-slate-800 block">
              Font Sizing (Designed for elderly family members):
            </span>
            <div className="flex items-center space-x-2 flex-wrap gap-2">
              {(
                [
                  { id: "normal", label: "Normal (16px)" },
                  { id: "large", label: "Large (18px)" },
                  { id: "xlarge", label: "Extra Large (20px)" },
                ] as { id: FontSizeMode; label: string }[]
              ).map((sz) => (
                <button
                  key={sz.id}
                  onClick={() => setFontSize(sz.id)}
                  className={`px-4 py-2 rounded-xl text-xs sm:text-sm font-bold border transition-all ${
                    fontSize === sz.id
                      ? "bg-slate-900 text-white border-slate-900 shadow-sm"
                      : "bg-slate-50 text-slate-700 border-slate-200 hover:bg-slate-100"
                  }`}
                >
                  {sz.label}
                </button>
              ))}
            </div>
          </div>

          {/* High Contrast */}
          <div className="space-y-2">
            <span className="text-sm font-semibold text-slate-800 block">Visual Contrast:</span>
            <button
              onClick={() => setHighContrast((c) => !c)}
              className={`flex items-center space-x-2 px-4 py-2 rounded-xl text-xs sm:text-sm font-bold border transition-all ${
                highContrast
                  ? "bg-black text-white border-black"
                  : "bg-slate-50 text-slate-700 border-slate-200 hover:bg-slate-100"
              }`}
            >
              <SunMoon className="w-4 h-4" />
              <span>{highContrast ? "High Contrast Active" : "Standard Palette"}</span>
            </button>
          </div>
        </div>
      </div>

      {/* Backup & Offline Portability */}
      <div className="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-6">
        <h3 className="text-xl font-bold text-slate-900 flex items-center space-x-2">
          <Download className="w-5 h-5 text-emerald-600" />
          <span>Offline Data Backup & Family Binder</span>
        </h3>
        <p className="text-sm text-slate-600 leading-relaxed">
          Your family data is saved directly in your browser's private local storage. Export a JSON backup file to store on a private USB drive, or print a physical Family Emergency Binder to place in your bedroom safe.
        </p>

        <div className="flex flex-wrap gap-4 pt-1">
          <button
            onClick={exportDataJSON}
            className="inline-flex items-center space-x-2 px-5 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-sm shadow-sm transition-all"
          >
            <Download className="w-4 h-4" />
            <span>Export JSON Backup</span>
          </button>

          <button
            onClick={() => fileInputRef.current?.click()}
            className="inline-flex items-center space-x-2 px-5 py-2.5 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-800 font-bold text-sm border border-slate-200 transition-all"
          >
            <Upload className="w-4 h-4" />
            <span>Restore Backup JSON</span>
          </button>
          <input
            ref={fileInputRef}
            type="file"
            accept=".json"
            onChange={handleFileChange}
            className="hidden"
          />

          <button
            onClick={() => exportVaultToPrintablePdf(data, { maskPii: true })}
            className="inline-flex items-center space-x-2 px-5 py-2.5 rounded-xl bg-sky-600 hover:bg-sky-700 text-white font-bold text-sm shadow-sm transition-all"
          >
            <FileText className="w-4 h-4" />
            <span>Export Printable Vault PDF</span>
          </button>

          <button
            onClick={() => window.print()}
            className="inline-flex items-center space-x-2 px-5 py-2.5 rounded-xl bg-slate-900 hover:bg-slate-800 text-white font-bold text-sm shadow-sm transition-all"
          >
            <Printer className="w-4 h-4" />
            <span>Print Family Emergency Binder</span>
          </button>

          <button
            onClick={resetToDefault}
            className="inline-flex items-center space-x-2 px-4 py-2.5 rounded-xl bg-rose-50 hover:bg-rose-100 text-rose-700 font-semibold text-xs border border-rose-200 transition-all ml-auto"
          >
            <RefreshCw className="w-3.5 h-3.5" />
            <span>Reset to Defaults</span>
          </button>
        </div>
      </div>

      {/* Encrypted Cloud Backup & Sync (P0-1) */}
      <div className="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-6">
        <div className="flex items-start justify-between">
          <div className="space-y-1">
            <h3 className="text-xl font-bold text-slate-900 flex items-center space-x-2">
              <Cloud className="w-5 h-5 text-sky-600" />
              <span>Encrypted Cloud Backup (Zero-Knowledge)</span>
            </h3>
            <p className="text-sm text-slate-600 max-w-2xl leading-relaxed">
              Back up your entire vault to encrypted cloud storage. Your data is encrypted locally on your device with AES-256-GCM using your Cloud Backup Password before being uploaded.
            </p>
          </div>
          <button
            type="button"
            onClick={() => setCloudModalOpen(true)}
            className="inline-flex items-center space-x-2 px-5 py-2.5 rounded-xl bg-sky-600 hover:bg-sky-700 text-white font-bold text-sm shadow-sm transition-all shrink-0"
          >
            <Cloud className="w-4 h-4" />
            <span>Manage Cloud Backup</span>
          </button>
        </div>
      </div>

      {/* Security & Access Audit Log (P0-7) */}
      <div className="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-6">
        <div className="flex items-start justify-between">
          <div className="space-y-1">
            <h3 className="text-xl font-bold text-slate-900 flex items-center space-x-2">
              <Shield className="w-5 h-5 text-indigo-600" />
              <span>Security &amp; Access Audit Log</span>
            </h3>
            <p className="text-sm text-slate-600 max-w-2xl leading-relaxed">
              Tamper-evident activity logging for owner logins, family verification attempts, failed security challenges, and exports.
            </p>
          </div>
          <button
            type="button"
            onClick={() => setAuditModalOpen(true)}
            className="inline-flex items-center space-x-2 px-5 py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-700 text-white font-bold text-sm shadow-sm transition-all shrink-0"
          >
            <Shield className="w-4 h-4" />
            <span>View Security Audit Log</span>
          </button>
        </div>
      </div>

      {/* Legal & Regulatory Compliance (P0-4, P0-8) */}
      <div className="bg-white rounded-3xl border border-slate-200 p-6 sm:p-8 shadow-sm space-y-4">
        <h3 className="text-xl font-bold text-slate-900 flex items-center space-x-2">
          <FileText className="w-5 h-5 text-emerald-600" />
          <span>Legal &amp; Regulatory Compliance</span>
        </h3>
        <p className="text-sm text-slate-600 leading-relaxed">
          Upgrdify conforms to India&apos;s Digital Personal Data Protection (DPDP) Act 2023 and UIDAI Aadhaar storage mandates.
        </p>

        <div className="flex flex-wrap gap-3 pt-2">
          <button
            type="button"
            onClick={() => setTermsModalOpen(true)}
            className="px-4 py-2 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-800 font-semibold text-xs border border-slate-200 transition-colors"
          >
            Terms of Service
          </button>
          <button
            type="button"
            onClick={() => setPrivacyModalOpen(true)}
            className="px-4 py-2 rounded-xl bg-emerald-50 hover:bg-emerald-100 text-emerald-800 font-semibold text-xs border border-emerald-200 transition-colors"
          >
            Privacy Policy (DPDP Act 2023)
          </button>
        </div>
      </div>

      {/* Security Architecture Summary */}
      <div className="p-6 rounded-3xl bg-slate-50 border border-slate-200 text-xs text-slate-600 space-y-2">
        <span className="font-bold text-slate-800 uppercase tracking-wide flex items-center space-x-1.5">
          <Lock className="w-4 h-4 text-slate-500" />
          <span>Security &amp; Privacy Guarantee</span>
        </span>
        <p className="leading-relaxed">
          This system never stores passwords, ATM PINs, UPI PINs, CVVs, OTPs, or MFA recovery codes. It records financial institution names, account endings (last 4 digits), physical document locations, and official customer care numbers only. Your owner login password is hashed with SHA-256 and stored only on this device.
        </p>
      </div>

      <SectionFooter
        rememberText="Keep a printed copy of this guide inside the master bedroom safe (Folder #1) so your family can read it even during power outages or digital disruptions."
        nextSectionId="welcome"
        nextSectionLabel="Back to Welcome Page"
      />

      {/* Modals */}
      <CloudBackupModal isOpen={cloudModalOpen} onClose={() => setCloudModalOpen(false)} />
      <AuditLogModal
        isOpen={auditModalOpen}
        onClose={() => setAuditModalOpen(false)}
        familyId={data.meta.familyId}
      />
      <TermsOfServiceModal isOpen={termsModalOpen} onClose={() => setTermsModalOpen(false)} />
      <PrivacyPolicyModal isOpen={privacyModalOpen} onClose={() => setPrivacyModalOpen(false)} />
    </div>
  );
};
