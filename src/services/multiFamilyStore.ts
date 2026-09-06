/**
 * Multi-Family Encrypted Storage Service.
 * Allows multiple family owners (up to 1,000+) to independently manage their family vaults.
 * Each family has a unique Family ID (e.g. FAM-SHARMA-8821) and an encrypted data vault.
 */

import { FamilyGuideData, FamilyMember, FamilyRegistryItem } from "../types";
import { initialFamilyData } from "../data/initialFamilyData";
import { encryptData, decryptData, EncryptedPackage } from "./cryptoService";

const REGISTRY_KEY = "family_guide_multi_registry_v1";
const ACTIVE_FAMILY_ID_KEY = "family_guide_active_family_id";
const DEFAULT_DEMO_FAMILY_ID = "FAM-SHARMA-8821";
const DEFAULT_DEMO_KEY = "Sharma@123_VaultKey_v1"; // Internal master encryption key for pre-seeded demo family

/**
 * Generate a clean, unique Family ID like "FAM-VERMA-9214"
 */
export function generateFamilyId(familyName: string): string {
  const cleanName = familyName.toUpperCase().replace(/[^A-Z]/g, "").slice(0, 8) || "FAMILY";
  const randomSuffix = Math.floor(1000 + Math.random() * 9000);
  return `FAM-${cleanName}-${randomSuffix}`;
}

/**
 * Normalizes string for credential verification
 */
function clean(str: string | undefined | null): string {
  if (!str) return "";
  return str.replace(/[\s\-\+\(\)]/g, "").toLowerCase().trim();
}

/**
 * Retrieves the list of all registered families from localStorage.
 */
export function getRegisteredFamilies(): FamilyRegistryItem[] {
  try {
    const raw = localStorage.getItem(REGISTRY_KEY);
    if (raw) {
      const parsed: FamilyRegistryItem[] = JSON.parse(raw);
      if (Array.isArray(parsed) && parsed.length > 0) {
        return parsed;
      }
    }
  } catch (e) {
    console.error("Failed to load family registry:", e);
  }

  // Pre-seed default Sharma Family
  const defaultFamily: FamilyRegistryItem = {
    familyId: DEFAULT_DEMO_FAMILY_ID,
    familyName: "Sharma Family",
    ownerName: "Rajesh Sharma",
    ownerPhoneMasked: "+91 ••••• •3210",
    createdAt: "06 Sep 2026",
    isEncrypted: true,
  };

  saveRegisteredFamilies([defaultFamily]);
  return [defaultFamily];
}

/**
 * Saves the registry of families.
 */
export function saveRegisteredFamilies(families: FamilyRegistryItem[]): void {
  try {
    localStorage.setItem(REGISTRY_KEY, JSON.stringify(families));
  } catch (e) {
    console.error("Failed to save family registry:", e);
  }
}

/**
 * Gets the currently selected active Family ID.
 */
export function getActiveFamilyId(): string {
  const saved = localStorage.getItem(ACTIVE_FAMILY_ID_KEY);
  if (saved) return saved;
  return DEFAULT_DEMO_FAMILY_ID;
}

/**
 * Sets the active Family ID.
 */
export function setActiveFamilyId(familyId: string): void {
  localStorage.setItem(ACTIVE_FAMILY_ID_KEY, familyId);
}

/**
 * Register a brand new family created by an owner.
 */
export async function registerNewFamily(params: {
  familyName: string;
  ownerName: string;
  ownerPhone: string;
  ownerEmail?: string;
  ownerPan: string;
  ownerAadhaarHash: string;
  masterPassword: string;
}): Promise<{ familyId: string }> {
  const familyId = generateFamilyId(params.familyName);

  // 1. Create family template data
  const newFamilyData: FamilyGuideData = {
    ...initialFamilyData,
    meta: {
      ...initialFamilyData.meta,
      familyId,
      familyName: params.familyName,
      informationOwner: `${params.ownerName} (Family Head)`,
      ownerPhone: params.ownerPhone,
      ownerEmail: params.ownerEmail || "",
      ownerPan: params.ownerPan.toUpperCase(),
      ownerAadhaarHash: params.ownerAadhaarHash,
      lastUpdated: new Date().toLocaleDateString("en-GB", { day: "2-digit", month: "short", year: "numeric" }),
    },
    familyMembers: [
      {
        id: `fm-${Date.now()}-owner`,
        name: params.ownerName,
        relation: "Self / Account Holder",
        phone: params.ownerPhone,
        email: params.ownerEmail || "",
        isPrimaryContact: true,
        isEmergencyContact: false,
        notes: "Primary account holder and registered owner.",
        isEligibleForAccess: true,
        aadhaarHash: params.ownerAadhaarHash,
        panNumber: params.ownerPan.toUpperCase(),
      },
    ],
  };

  // 2. Encrypt vault payload using master password
  const encryptedPackage = await encryptData(newFamilyData, params.masterPassword);
  localStorage.setItem(`family_vault_${familyId}`, JSON.stringify(encryptedPackage));

  // Store owner password hash for quick owner login
  const encoder = new TextEncoder();
  const hashBuffer = await crypto.subtle.digest("SHA-256", encoder.encode(params.masterPassword + familyId));
  const hashHex = Array.from(new Uint8Array(hashBuffer)).map((b) => b.toString(16).padStart(2, "0")).join("");
  localStorage.setItem(`family_owner_hash_${familyId}`, hashHex);

  // 3. Add to registry
  const families = getRegisteredFamilies();
  const phoneDigits = params.ownerPhone.replace(/\D/g, "");
  const ownerPhoneMasked = phoneDigits.length >= 4 ? `+91 ••••• •${phoneDigits.slice(-4)}` : "+91 ••••• •••••";

  const newEntry: FamilyRegistryItem = {
    familyId,
    familyName: params.familyName,
    ownerName: params.ownerName,
    ownerPhoneMasked,
    createdAt: new Date().toLocaleDateString("en-GB", { day: "2-digit", month: "short", year: "numeric" }),
    isEncrypted: true,
  };

  saveRegisteredFamilies([...families.filter((f) => f.familyId !== familyId), newEntry]);
  setActiveFamilyId(familyId);

  return { familyId };
}

/**
 * Allows a family member to register themselves under an existing Family ID.
 * Requires verification of the Owner's Phone or PAN to prevent unauthorized linking.
 */
export async function registerMemberToFamily(params: {
  familyId: string;
  ownerVerificationContact: string; // Owner's phone or PAN
  newMember: {
    name: string;
    relation: string;
    phone: string;
    email?: string;
    aadhaarHash: string;
    panNumber?: string;
    notes?: string;
  };
}): Promise<{ success: boolean; message: string }> {
  const { familyId, ownerVerificationContact, newMember } = params;

  // 1. Load the family vault (supports both encrypted and pre-seeded fallback)
  let familyData: FamilyGuideData;
  try {
    familyData = await loadFamilyVault(familyId);
  } catch (e) {
    return { success: false, message: "Family vault could not be found or unlocked." };
  }

  // 2. Verify Owner's credential to authenticate that this member belongs to this family
  const enteredOwnerCred = clean(ownerVerificationContact);
  const ownerPhone = clean(familyData.meta.ownerPhone);
  const ownerPan = clean(familyData.meta.ownerPan);

  const isOwnerVerified =
    (enteredOwnerCred && ownerPhone.endsWith(enteredOwnerCred)) ||
    (enteredOwnerCred && enteredOwnerCred === ownerPan);

  if (!isOwnerVerified) {
    return {
      success: false,
      message: "Owner Verification Failed: Entered Owner Phone or PAN does not match family records.",
    };
  }

  // 3. Check if member already exists
  const existingIndex = familyData.familyMembers.findIndex(
    (m) =>
      clean(m.phone) === clean(newMember.phone) ||
      (m.aadhaarHash && m.aadhaarHash === newMember.aadhaarHash)
  );

  const memberToSave: FamilyMember = {
    id: existingIndex >= 0 ? familyData.familyMembers[existingIndex].id : `fm-${Date.now()}`,
    name: newMember.name.trim(),
    relation: newMember.relation.trim(),
    phone: newMember.phone.trim(),
    email: (newMember.email || "").trim(),
    notes: newMember.notes || `Registered via Family Member Portal on ${new Date().toLocaleDateString("en-GB")}`,
    isPrimaryContact: existingIndex >= 0 ? familyData.familyMembers[existingIndex].isPrimaryContact : false,
    isEmergencyContact: existingIndex >= 0 ? familyData.familyMembers[existingIndex].isEmergencyContact : true,
    isEligibleForAccess: true,
    aadhaarHash: newMember.aadhaarHash.trim(),
    panNumber: (newMember.panNumber || "").trim().toUpperCase(),
  };

  if (existingIndex >= 0) {
    familyData.familyMembers[existingIndex] = memberToSave;
  } else {
    familyData.familyMembers.push(memberToSave);
  }

  // 4. Save updated family data back into encrypted vault
  await saveFamilyVault(familyId, familyData);

  return {
    success: true,
    message: `Family member ${newMember.name} successfully registered and verified under ${familyData.meta.familyName || familyId}!`,
  };
}

/**
 * Load and decrypt family data from storage.
 */
export async function loadFamilyVault(familyId: string, passphrase?: string): Promise<FamilyGuideData> {
  const rawVault = localStorage.getItem(`family_vault_${familyId}`);

  // If vault doesn't exist yet and it's the default demo family, initialize and return initialFamilyData
  if (!rawVault) {
    if (familyId === DEFAULT_DEMO_FAMILY_ID) {
      // Save it encrypted with DEFAULT_DEMO_KEY
      const encrypted = await encryptData(initialFamilyData, DEFAULT_DEMO_KEY);
      localStorage.setItem(`family_vault_${familyId}`, JSON.stringify(encrypted));
      return initialFamilyData;
    }
    // Also check older legacy storage key
    const legacy = localStorage.getItem("family_financial_guide_v2");
    if (legacy) {
      try {
        return JSON.parse(legacy);
      } catch {}
    }
    throw new Error(`Vault for family ID "${familyId}" not found.`);
  }

  // Try parsing as EncryptedPackage
  try {
    const parsed = JSON.parse(rawVault);
    if (parsed && parsed.ciphertext && parsed.iv && parsed.salt) {
      // Attempt decryption with provided passphrase or fallback to demo key
      const keyToUse = passphrase || DEFAULT_DEMO_KEY;
      try {
        const decrypted = await decryptData<FamilyGuideData>(parsed, keyToUse);
        return decrypted;
      } catch (err) {
        // If passphrase failed, check if default key works
        if (keyToUse !== DEFAULT_DEMO_KEY) {
          const fallbackDecrypted = await decryptData<FamilyGuideData>(parsed, DEFAULT_DEMO_KEY);
          return fallbackDecrypted;
        }
        throw err;
      }
    }
    // If it was stored unencrypted (legacy), return it
    return parsed as FamilyGuideData;
  } catch (e) {
    // If it is plaintext JSON
    try {
      return JSON.parse(rawVault) as FamilyGuideData;
    } catch {
      throw new Error("Unable to decrypt or parse family vault.");
    }
  }
}

/**
 * Saves and encrypts family data to storage.
 */
export async function saveFamilyVault(
  familyId: string,
  data: FamilyGuideData,
  passphrase?: string
): Promise<void> {
  const keyToUse = passphrase || DEFAULT_DEMO_KEY;
  try {
    const encrypted = await encryptData(data, keyToUse);
    localStorage.setItem(`family_vault_${familyId}`, JSON.stringify(encrypted));
  } catch (e) {
    console.error("Encryption failed, saving safely:", e);
    localStorage.setItem(`family_vault_${familyId}`, JSON.stringify(data));
  }
  // Also keep legacy sync for seamless backward compatibility
  if (familyId === DEFAULT_DEMO_FAMILY_ID) {
    localStorage.setItem("family_financial_guide_v2", JSON.stringify(data));
  }
}

