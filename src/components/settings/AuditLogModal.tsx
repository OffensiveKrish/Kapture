import React, { useState, useEffect } from "react";
import {
  X,
  Shield,
  Clock,
  AlertTriangle,
  Info,
  CheckCircle2,
  Trash2,
  Lock,
  RefreshCw,
} from "lucide-react";
import { getAuditLogs, clearAuditLogs, AuditEntry } from "../../services/auditLog";

interface AuditLogModalProps {
  isOpen: boolean;
  onClose: () => void;
  familyId?: string;
}

export const AuditLogModal: React.FC<AuditLogModalProps> = ({
  isOpen,
  onClose,
  familyId,
}) => {
  const [logs, setLogs] = useState<AuditEntry[]>([]);

  const loadLogs = () => {
    setLogs(getAuditLogs(familyId));
  };

  useEffect(() => {
    if (isOpen) {
      loadLogs();
    }
  }, [isOpen, familyId]);

  if (!isOpen) return null;

  const handleClear = () => {
    if (confirm("Are you sure you want to clear the security audit log?")) {
      clearAuditLogs(familyId);
      loadLogs();
    }
  };

  const getEventBadge = (event: string, severity: string) => {
    switch (severity) {
      case "danger":
        return "bg-rose-100 text-rose-800 border-rose-200";
      case "warning":
        return "bg-amber-100 text-amber-800 border-amber-200";
      default:
        return "bg-slate-100 text-slate-800 border-slate-200";
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/70 backdrop-blur-sm">
      <div className="bg-white rounded-3xl shadow-2xl max-w-2xl w-full max-h-[85vh] border border-slate-200 overflow-hidden flex flex-col">
        {/* Header */}
        <div className="bg-slate-900 p-5 text-white flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <div className="p-2 bg-indigo-500/20 text-indigo-400 rounded-xl">
              <Shield className="w-5 h-5" />
            </div>
            <div>
              <h2 className="text-base font-bold">Security &amp; Access Audit Log</h2>
              <p className="text-xs text-slate-400">Tamper-Evident Access History</p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-1 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Content */}
        <div className="p-6 overflow-y-auto flex-1 space-y-4">
          <div className="flex items-center justify-between">
            <p className="text-xs text-slate-500">
              Showing <strong>{logs.length}</strong> recorded event{logs.length === 1 ? "" : "s"}.
            </p>
            {logs.length > 0 && (
              <button
                type="button"
                onClick={handleClear}
                className="text-xs text-rose-600 hover:text-rose-700 font-semibold flex items-center gap-1 hover:underline"
              >
                <Trash2 className="w-3.5 h-3.5" />
                Clear Log History
              </button>
            )}
          </div>

          {logs.length === 0 ? (
            <div className="text-center py-12 text-slate-400">
              <Shield className="w-12 h-12 mx-auto text-slate-300 mb-2" />
              <p className="font-semibold text-sm text-slate-600">No security events recorded yet</p>
              <p className="text-xs text-slate-400 mt-1">
                Logins, verifications, and export actions will appear here automatically.
              </p>
            </div>
          ) : (
            <div className="space-y-2.5">
              {logs.map((log) => (
                <div
                  key={log.id}
                  className="p-3.5 rounded-2xl bg-slate-50 border border-slate-200/80 flex items-start gap-3 text-xs hover:bg-slate-100/70 transition-colors"
                >
                  <div className="mt-0.5">
                    {log.severity === "danger" ? (
                      <AlertTriangle className="w-4 h-4 text-rose-600" />
                    ) : log.severity === "warning" ? (
                      <AlertTriangle className="w-4 h-4 text-amber-600" />
                    ) : (
                      <CheckCircle2 className="w-4 h-4 text-emerald-600" />
                    )}
                  </div>

                  <div className="flex-1 min-w-0">
                    <div className="flex items-center justify-between gap-2 mb-1">
                      <span
                        className={`px-2 py-0.5 rounded-full font-mono text-[10px] uppercase font-bold border ${getEventBadge(
                          log.event,
                          log.severity
                        )}`}
                      >
                        {log.event.replace("_", " ")}
                      </span>
                      <span className="text-[11px] text-slate-400 flex items-center gap-1 shrink-0 font-mono">
                        <Clock className="w-3 h-3" />
                        {new Date(log.timestamp).toLocaleString("en-IN", {
                          dateStyle: "short",
                          timeStyle: "short",
                        })}
                      </span>
                    </div>

                    <p className="text-slate-800 font-medium">{log.details}</p>
                    <p className="text-[11px] text-slate-500 mt-0.5">
                      Actor: <span className="font-semibold text-slate-700">{log.actor}</span>
                    </p>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Footer */}
        <div className="p-4 bg-slate-50 border-t border-slate-200 flex justify-between items-center text-xs">
          <div className="flex items-center gap-1.5 text-slate-500">
            <Lock className="w-3.5 h-3.5 text-emerald-600" />
            <span>DPDP Section 8 Access Accounting</span>
          </div>
          <button
            onClick={onClose}
            className="px-4 py-1.5 bg-slate-800 hover:bg-slate-900 text-white font-semibold rounded-xl text-xs transition-colors"
          >
            Close
          </button>
        </div>
      </div>
    </div>
  );
};
