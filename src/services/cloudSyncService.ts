/**
 * cloudSyncService.ts — Zero-knowledge encrypted cloud backup service (P0-1).
 * Encrypts FamilyGuideData client-side via AES-256-GCM before uploading.
 * Supports Supabase REST endpoint and client-side simulated cloud storage fallback.
 */

import { encryptData, decryptData, EncryptedPackage } from "./cryptoService";
import { FamilyGuideData } from "../types";
import { addAuditLog } from "./auditLog";

export interface CloudSyncConfig {
  supabaseUrl?: string;
  supabaseAnonKey?: string;
  useSimulatedCloud?: boolean;
}

export interface CloudVaultRecord {
  family_id: string;
  encrypted_blob: string; // JSON stringified EncryptedPackage
  version: number;
  updated_at: string;
}

const CONFIG_STORAGE_KEY = "upgrdify_cloud_config";
const SIMULATED_CLOUD_PREFIX = "upgrdify_simulated_cloud_";

export function getCloudConfig(): CloudSyncConfig {
  try {
    const raw = localStorage.getItem(CONFIG_STORAGE_KEY);
    if (!raw) {
      return { useSimulatedCloud: true };
    }
    return JSON.parse(raw);
  } catch {
    return { useSimulatedCloud: true };
  }
}

export function saveCloudConfig(config: CloudSyncConfig): void {
  try {
    localStorage.setItem(CONFIG_STORAGE_KEY, JSON.stringify(config));
  } catch (e) {
    console.error("Failed to save cloud config", e);
  }
}

/**
 * Uploads client-side encrypted vault blob to Cloud (Supabase or Simulated Cloud).
 */
export async function backupToCloud(
  familyId: string,
  data: FamilyGuideData,
  backupPassword: string,
  customConfig?: CloudSyncConfig
): Promise<{ success: boolean; updatedAt: string; message: string }> {
  const config = customConfig || getCloudConfig();

  if (!familyId) {
    throw new Error("Family ID is required for cloud backup.");
  }
  if (!backupPassword || backupPassword.length < 6) {
    throw new Error("Backup password must be at least 6 characters.");
  }

  // 1. Client-side AES-256-GCM encryption with backup password
  const encryptedPackage: EncryptedPackage = await encryptData(data, backupPassword);
  const encryptedBlob = JSON.stringify(encryptedPackage);
  const updatedAt = new Date().toISOString();

  const record: CloudVaultRecord = {
    family_id: familyId,
    encrypted_blob: encryptedBlob,
    version: 1,
    updated_at: updatedAt,
  };

  // 2. Transmit ciphertext only
  if (config.supabaseUrl && config.supabaseAnonKey && !config.useSimulatedCloud) {
    // Live Supabase project upload
    const endpoint = `${config.supabaseUrl.replace(/\/$/, "")}/rest/v1/family_vaults`;
    const response = await fetch(endpoint, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        apikey: config.supabaseAnonKey,
        Authorization: `Bearer ${config.supabaseAnonKey}`,
        Prefer: "resolution=merge-duplicates",
      },
      body: JSON.stringify(record),
    });

    if (!response.ok) {
      const errText = await response.text();
      throw new Error(`Supabase upload failed: ${errText || response.statusText}`);
    }
  } else {
    // Simulated cloud storage (sandboxed independent cloud storage)
    localStorage.setItem(`${SIMULATED_CLOUD_PREFIX}${familyId}`, JSON.stringify(record));
  }

  addAuditLog({
    event: "cloud_sync",
    actor: data.meta.informationOwner || "Owner",
    details: `Encrypted vault successfully backed up to cloud. (${(encryptedBlob.length / 1024).toFixed(1)} KB ciphertext)`,
    severity: "info",
    familyId,
  });

  return {
    success: true,
    updatedAt,
    message: "Encrypted vault backed up successfully.",
  };
}

/**
 * Downloads ciphertext from Cloud and decrypts locally using backup password.
 */
export async function restoreFromCloud(
  familyId: string,
  backupPassword: string,
  customConfig?: CloudSyncConfig
): Promise<{ data: FamilyGuideData; updatedAt: string }> {
  const config = customConfig || getCloudConfig();

  if (!familyId) {
    throw new Error("Family ID is required to restore cloud backup.");
  }

  let record: CloudVaultRecord | null = null;

  if (config.supabaseUrl && config.supabaseAnonKey && !config.useSimulatedCloud) {
    const endpoint = `${config.supabaseUrl.replace(/\/$/, "")}/rest/v1/family_vaults?family_id=eq.${encodeURIComponent(familyId)}&select=*`;
    const response = await fetch(endpoint, {
      method: "GET",
      headers: {
        apikey: config.supabaseAnonKey,
        Authorization: `Bearer ${config.supabaseAnonKey}`,
      },
    });

    if (!response.ok) {
      throw new Error(`Supabase fetch failed: ${response.statusText}`);
    }

    const records: CloudVaultRecord[] = await response.json();
    if (!records || records.length === 0) {
      throw new Error("No cloud backup found for this Family ID.");
    }
    record = records[0];
  } else {
    const raw = localStorage.getItem(`${SIMULATED_CLOUD_PREFIX}${familyId}`);
    if (!raw) {
      throw new Error("No cloud backup found for this Family ID.");
    }
    record = JSON.parse(raw);
  }

  if (!record || !record.encrypted_blob) {
    throw new Error("Cloud backup record is corrupted or empty.");
  }

  const encryptedPackage: EncryptedPackage = JSON.parse(record.encrypted_blob);
  const decrypted = await decryptData<FamilyGuideData>(encryptedPackage, backupPassword);

  addAuditLog({
    event: "cloud_sync",
    actor: "User",
    details: `Vault restored and decrypted from cloud backup.`,
    severity: "info",
    familyId,
  });

  return {
    data: decrypted,
    updatedAt: record.updated_at,
  };
}

/**
 * Checks cloud backup status (e.g. timestamp) without decrypting.
 */
export async function getCloudBackupMeta(
  familyId: string,
  customConfig?: CloudSyncConfig
): Promise<{ exists: boolean; updatedAt?: string; sizeBytes?: number }> {
  const config = customConfig || getCloudConfig();

  if (config.supabaseUrl && config.supabaseAnonKey && !config.useSimulatedCloud) {
    try {
      const endpoint = `${config.supabaseUrl.replace(/\/$/, "")}/rest/v1/family_vaults?family_id=eq.${encodeURIComponent(familyId)}&select=updated_at,version`;
      const response = await fetch(endpoint, {
        method: "GET",
        headers: {
          apikey: config.supabaseAnonKey,
          Authorization: `Bearer ${config.supabaseAnonKey}`,
        },
      });
      if (!response.ok) return { exists: false };
      const records = await response.json();
      if (!records || records.length === 0) return { exists: false };
      return { exists: true, updatedAt: records[0].updated_at };
    } catch {
      return { exists: false };
    }
  } else {
    const raw = localStorage.getItem(`${SIMULATED_CLOUD_PREFIX}${familyId}`);
    if (!raw) return { exists: false };
    try {
      const record: CloudVaultRecord = JSON.parse(raw);
      return {
        exists: true,
        updatedAt: record.updated_at,
        sizeBytes: record.encrypted_blob.length,
      };
    } catch {
      return { exists: false };
    }
  }
}
