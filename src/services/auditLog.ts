/**
 * auditLog.ts — Security & Access Audit Log service (P0-7).
 * Tracks high-priority security and data integrity events locally in an append-only log.
 */

export type AuditEventType =
  | "owner_login"
  | "family_verify"
  | "failed_attempt"
  | "data_export"
  | "data_updated"
  | "session_timeout"
  | "cloud_sync";

export type AuditSeverity = "info" | "warning" | "danger";

export interface AuditEntry {
  id: string;
  timestamp: string; // ISO string
  event: AuditEventType;
  actor: string;     // e.g. "Owner", "Family Member (Priya)", "Anonymous"
  details: string;   // Human-readable summary
  severity: AuditSeverity;
  familyId?: string;
}

const AUDIT_STORAGE_PREFIX = "upgrdify_audit_log_";
const MAX_LOG_ENTRIES = 100;

function getAuditKey(familyId?: string): string {
  return `${AUDIT_STORAGE_PREFIX}${familyId || "global"}`;
}

export function getAuditLogs(familyId?: string): AuditEntry[] {
  try {
    const raw = localStorage.getItem(getAuditKey(familyId));
    if (!raw) return [];
    return JSON.parse(raw);
  } catch (e) {
    console.error("Failed to read audit logs", e);
    return [];
  }
}

export function addAuditLog(entry: {
  event: AuditEventType;
  actor: string;
  details: string;
  severity?: AuditSeverity;
  familyId?: string;
}): AuditEntry {
  const familyId = entry.familyId;
  const key = getAuditKey(familyId);
  const existing = getAuditLogs(familyId);

  const severity: AuditSeverity =
    entry.severity ||
    (entry.event === "failed_attempt"
      ? "warning"
      : entry.event === "session_timeout"
      ? "warning"
      : "info");

  const newEntry: AuditEntry = {
    id: `audit_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`,
    timestamp: new Date().toISOString(),
    event: entry.event,
    actor: entry.actor,
    details: entry.details,
    severity,
    familyId,
  };

  const updated = [newEntry, ...existing].slice(0, MAX_LOG_ENTRIES);

  try {
    localStorage.setItem(key, JSON.stringify(updated));
  } catch (e) {
    console.error("Failed to persist audit log entry", e);
  }

  return newEntry;
}

export function clearAuditLogs(familyId?: string): void {
  try {
    localStorage.removeItem(getAuditKey(familyId));
  } catch (e) {
    console.error("Failed to clear audit logs", e);
  }
}
