import React, { useState, useEffect } from "react";
import {
  X,
  Cloud,
  Lock,
  RefreshCw,
  DownloadCloud,
  CheckCircle2,
  AlertCircle,
  ShieldCheck,
  Key,
  Server,
  ChevronDown,
  ChevronUp,
} from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import {
  backupToCloud,
  restoreFromCloud,
  getCloudBackupMeta,
  getCloudConfig,
  saveCloudConfig,
  CloudSyncConfig,
} from "../../services/cloudSyncService";

interface CloudBackupModalProps {
  isOpen: boolean;
  onClose: () => void;
}

export const CloudBackupModal: React.FC<CloudBackupModalProps> = ({
  isOpen,
  onClose,
}) => {
  const { data, updateData } = useFamilyData();
  const familyId = data.meta.familyId || "default-family";

  const [tab, setTab] = useState<"backup" | "restore" | "config">("backup");
  const [backupPassword, setBackupPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [restoreFamilyId, setRestoreFamilyId] = useState(familyId);
  const [restorePassword, setRestorePassword] = useState("");

  const [config, setConfig] = useState<CloudSyncConfig>(getCloudConfig());
  const [showAdvanced, setShowAdvanced] = useState(false);

  const [loading, setLoading] = useState(false);
  const [statusMessage, setStatusMessage] = useState<{
    type: "success" | "error" | "info";
    text: string;
  } | null>(null);

  const [lastBackupInfo, setLastBackupInfo] = useState<{
    exists: boolean;
    updatedAt?: string;
  }>({ exists: false });

  useEffect(() => {
    if (isOpen) {
      getCloudBackupMeta(familyId, config).then(setLastBackupInfo);
    }
  }, [isOpen, familyId, config]);

  if (!isOpen) return null;

  const handleBackup = async (e: React.FormEvent) => {
    e.preventDefault();
    setStatusMessage(null);

    if (backupPassword.length < 6) {
      setStatusMessage({
        type: "error",
        text: "Cloud Backup Password must be at least 6 characters.",
      });
      return;
    }
    if (backupPassword !== confirmPassword) {
      setStatusMessage({
        type: "error",
        text: "Passwords do not match.",
      });
      return;
    }

    setLoading(true);
    try {
      const res = await backupToCloud(familyId, data, backupPassword, config);
      setStatusMessage({
        type: "success",
        text: `Backup successful at ${new Date(res.updatedAt).toLocaleTimeString()}!`,
      });
      setLastBackupInfo({ exists: true, updatedAt: res.updatedAt });
      setBackupPassword("");
      setConfirmPassword("");
    } catch (err: any) {
      setStatusMessage({
        type: "error",
        text: err?.message || "Cloud backup failed.",
      });
    } finally {
      setLoading(false);
    }
  };

  const handleRestore = async (e: React.FormEvent) => {
    e.preventDefault();
    setStatusMessage(null);

    if (!restoreFamilyId.trim() || !restorePassword) {
      setStatusMessage({
        type: "error",
        text: "Please provide both Family ID and Cloud Backup Password.",
      });
      return;
    }

    if (!confirm("Restoring from cloud will replace the current vault data. Continue?")) {
      return;
    }

    setLoading(true);
    try {
      const res = await restoreFromCloud(restoreFamilyId.trim(), restorePassword, config);
      updateData(() => res.data);
      setStatusMessage({
        type: "success",
        text: `Vault successfully restored and decrypted! (Backup from ${new Date(
          res.updatedAt
        ).toLocaleString()})`,
      });
      setRestorePassword("");
    } catch (err: any) {
      setStatusMessage({
        type: "error",
        text: err?.message || "Failed to restore backup.",
      });
    } finally {
      setLoading(false);
    }
  };

  const handleSaveConfig = (e: React.FormEvent) => {
    e.preventDefault();
    saveCloudConfig(config);
    setStatusMessage({
      type: "success",
      text: "Cloud sync preferences updated.",
    });
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/70 backdrop-blur-sm">
      <div className="bg-white rounded-3xl shadow-2xl max-w-lg w-full border border-slate-200 overflow-hidden flex flex-col max-h-[90vh]">
        {/* Header */}
        <div className="bg-gradient-to-r from-sky-600 to-indigo-700 p-5 text-white flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <div className="p-2 bg-white/10 rounded-xl">
              <Cloud className="w-5 h-5 text-sky-200" />
            </div>
            <div>
              <h2 className="text-base font-bold">Encrypted Cloud Backup</h2>
              <p className="text-xs text-sky-100">Zero-Knowledge Client-Side AES-256-GCM</p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-1 rounded-lg text-white/80 hover:text-white hover:bg-white/10 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Tab Navigation */}
        <div className="flex border-b border-slate-200 bg-slate-50 text-xs font-semibold">
          <button
            type="button"
            onClick={() => { setTab("backup"); setStatusMessage(null); }}
            className={`flex-1 py-3 text-center border-b-2 transition-all ${
              tab === "backup"
                ? "border-sky-600 text-sky-700 bg-white"
                : "border-transparent text-slate-500 hover:text-slate-700"
            }`}
          >
            Create Backup
          </button>
          <button
            type="button"
            onClick={() => { setTab("restore"); setStatusMessage(null); }}
            className={`flex-1 py-3 text-center border-b-2 transition-all ${
              tab === "restore"
                ? "border-sky-600 text-sky-700 bg-white"
                : "border-transparent text-slate-500 hover:text-slate-700"
            }`}
          >
            Restore Vault
          </button>
          <button
            type="button"
            onClick={() => { setTab("config"); setStatusMessage(null); }}
            className={`flex-1 py-3 text-center border-b-2 transition-all ${
              tab === "config"
                ? "border-sky-600 text-sky-700 bg-white"
                : "border-transparent text-slate-500 hover:text-slate-700"
            }`}
          >
            Cloud Provider
          </button>
        </div>

        {/* Body */}
        <div className="p-6 overflow-y-auto space-y-4 text-sm flex-1">
          {/* Status Message */}
          {statusMessage && (
            <div
              className={`p-3 rounded-xl flex items-start gap-2.5 text-xs ${
                statusMessage.type === "success"
                  ? "bg-emerald-50 text-emerald-800 border border-emerald-200"
                  : statusMessage.type === "error"
                  ? "bg-rose-50 text-rose-800 border border-rose-200"
                  : "bg-sky-50 text-sky-800 border border-sky-200"
              }`}
            >
              {statusMessage.type === "success" ? (
                <CheckCircle2 className="w-4 h-4 shrink-0 text-emerald-600 mt-0.5" />
              ) : (
                <AlertCircle className="w-4 h-4 shrink-0 text-rose-600 mt-0.5" />
              )}
              <span>{statusMessage.text}</span>
            </div>
          )}

          {/* Backup Tab */}
          {tab === "backup" && (
            <form onSubmit={handleBackup} className="space-y-4">
              <div className="bg-slate-50 p-3.5 rounded-2xl border border-slate-200 space-y-1">
                <div className="flex items-center justify-between text-xs">
                  <span className="text-slate-500">Vault Family ID:</span>
                  <span className="font-mono font-bold text-slate-800">{familyId}</span>
                </div>
                <div className="flex items-center justify-between text-xs">
                  <span className="text-slate-500">Cloud Status:</span>
                  <span className="font-medium text-emerald-700 flex items-center gap-1">
                    {lastBackupInfo.exists ? (
                      <>
                        <CheckCircle2 className="w-3.5 h-3.5" />
                        Backed up {new Date(lastBackupInfo.updatedAt!).toLocaleDateString()}
                      </>
                    ) : (
                      "Not yet backed up"
                    )}
                  </span>
                </div>
              </div>

              <div className="bg-amber-50/70 border border-amber-200 rounded-2xl p-3 text-xs text-amber-900 flex gap-2">
                <ShieldCheck className="w-4 h-4 text-amber-600 shrink-0 mt-0.5" />
                <p>
                  <strong>Zero-Knowledge:</strong> Your vault is encrypted locally with your Cloud Backup Password. The server only receives encrypted ciphertext.
                </p>
              </div>

              <div className="space-y-3">
                <div>
                  <label className="block text-xs font-semibold text-slate-700 mb-1">
                    Cloud Backup Password
                  </label>
                  <input
                    type="password"
                    required
                    value={backupPassword}
                    onChange={(e) => setBackupPassword(e.target.value)}
                    placeholder="Enter strong backup password (min 6 chars)"
                    className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-sky-500"
                  />
                </div>

                <div>
                  <label className="block text-xs font-semibold text-slate-700 mb-1">
                    Confirm Backup Password
                  </label>
                  <input
                    type="password"
                    required
                    value={confirmPassword}
                    onChange={(e) => setConfirmPassword(e.target.value)}
                    placeholder="Re-enter backup password"
                    className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-sky-500"
                  />
                </div>
              </div>

              <button
                type="submit"
                disabled={loading}
                className="w-full py-3 bg-sky-600 hover:bg-sky-700 disabled:opacity-50 text-white font-semibold rounded-xl text-sm shadow flex items-center justify-center gap-2 transition-all cursor-pointer"
              >
                {loading ? (
                  <RefreshCw className="w-4 h-4 animate-spin" />
                ) : (
                  <Cloud className="w-4 h-4" />
                )}
                {loading ? "Encrypting & Uploading..." : "Encrypt & Backup to Cloud"}
              </button>
            </form>
          )}

          {/* Restore Tab */}
          {tab === "restore" && (
            <form onSubmit={handleRestore} className="space-y-4">
              <div className="bg-sky-50 p-3 rounded-2xl border border-sky-100 text-xs text-sky-900 flex gap-2">
                <DownloadCloud className="w-4 h-4 text-sky-600 shrink-0 mt-0.5" />
                <p>
                  Restore your entire family financial vault onto this device by providing your Family ID and Cloud Backup Password.
                </p>
              </div>

              <div className="space-y-3">
                <div>
                  <label className="block text-xs font-semibold text-slate-700 mb-1">
                    Family ID
                  </label>
                  <input
                    type="text"
                    required
                    value={restoreFamilyId}
                    onChange={(e) => setRestoreFamilyId(e.target.value)}
                    placeholder="e.g. sharma-family-2026"
                    className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-sm font-mono focus:outline-none focus:ring-2 focus:ring-sky-500"
                  />
                </div>

                <div>
                  <label className="block text-xs font-semibold text-slate-700 mb-1">
                    Cloud Backup Password
                  </label>
                  <input
                    type="password"
                    required
                    value={restorePassword}
                    onChange={(e) => setRestorePassword(e.target.value)}
                    placeholder="Enter backup password used during upload"
                    className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-sky-500"
                  />
                </div>
              </div>

              <button
                type="submit"
                disabled={loading}
                className="w-full py-3 bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 text-white font-semibold rounded-xl text-sm shadow flex items-center justify-center gap-2 transition-all cursor-pointer"
              >
                {loading ? (
                  <RefreshCw className="w-4 h-4 animate-spin" />
                ) : (
                  <DownloadCloud className="w-4 h-4" />
                )}
                {loading ? "Decrypting & Restoring..." : "Download & Decrypt Vault"}
              </button>
            </form>
          )}

          {/* Config Tab */}
          {tab === "config" && (
            <form onSubmit={handleSaveConfig} className="space-y-4">
              <div className="space-y-3">
                <label className="flex items-center gap-2 text-xs font-semibold text-slate-700 cursor-pointer">
                  <input
                    type="checkbox"
                    checked={config.useSimulatedCloud ?? true}
                    onChange={(e) =>
                      setConfig({ ...config, useSimulatedCloud: e.target.checked })
                    }
                    className="w-4 h-4 text-sky-600 rounded border-slate-300"
                  />
                  <span>Use Sandboxed Simulated Cloud (Offline &amp; Local Demo Mode)</span>
                </label>
                <p className="text-[11px] text-slate-500 pl-6">
                  Simulates encrypted remote cloud storage locally. Works instantly without configuring Supabase API keys.
                </p>

                <div className="pt-2">
                  <button
                    type="button"
                    onClick={() => setShowAdvanced(!showAdvanced)}
                    className="text-xs text-sky-700 font-semibold flex items-center gap-1"
                  >
                    {showAdvanced ? <ChevronUp className="w-3.5 h-3.5" /> : <ChevronDown className="w-3.5 h-3.5" />}
                    Custom Supabase Endpoint Settings
                  </button>
                </div>

                {showAdvanced && (
                  <div className="p-3 bg-slate-50 rounded-2xl border border-slate-200 space-y-3 mt-2">
                    <div>
                      <label className="block text-[11px] font-semibold text-slate-600 mb-1">
                        Supabase Project URL
                      </label>
                      <input
                        type="url"
                        value={config.supabaseUrl || ""}
                        onChange={(e) =>
                          setConfig({ ...config, supabaseUrl: e.target.value })
                        }
                        placeholder="https://xyzcompany.supabase.co"
                        className="w-full px-3 py-2 bg-white border border-slate-200 rounded-lg text-xs font-mono"
                      />
                    </div>
                    <div>
                      <label className="block text-[11px] font-semibold text-slate-600 mb-1">
                        Supabase Anon Key
                      </label>
                      <input
                        type="password"
                        value={config.supabaseAnonKey || ""}
                        onChange={(e) =>
                          setConfig({ ...config, supabaseAnonKey: e.target.value })
                        }
                        placeholder="eyJhbGciOi..."
                        className="w-full px-3 py-2 bg-white border border-slate-200 rounded-lg text-xs font-mono"
                      />
                    </div>
                  </div>
                )}
              </div>

              <button
                type="submit"
                className="w-full py-2.5 bg-slate-800 hover:bg-slate-900 text-white font-semibold rounded-xl text-xs shadow transition-colors cursor-pointer"
              >
                Save Preferences
              </button>
            </form>
          )}
        </div>
      </div>
    </div>
  );
};
