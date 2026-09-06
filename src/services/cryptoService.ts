/**
 * Cryptographic service using Web Crypto API (SubtleCrypto).
 * Provides AES-256-GCM authenticated encryption and PBKDF2 key derivation.
 * Ensures all stored data is encrypted at rest on the client side.
 */

export interface EncryptedPackage {
  iv: string;         // Base64 encoded 96-bit IV
  salt: string;       // Base64 encoded 128-bit Salt
  ciphertext: string; // Base64 encoded encrypted payload
  version: string;    // "aes-gcm-256-v1"
}

// Convert Buffer to Base64
function bufferToBase64(buffer: ArrayBuffer): string {
  const bytes = new Uint8Array(buffer);
  let binary = "";
  for (let i = 0; i < bytes.byteLength; i++) {
    binary += String.fromCharCode(bytes[i]);
  }
  return btoa(binary);
}

// Convert Base64 to ArrayBuffer
function base64ToBuffer(base64: string): ArrayBuffer {
  const binary = atob(base64);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) {
    bytes[i] = binary.charCodeAt(i);
  }
  return bytes.buffer;
}

/**
 * Derives an AES-GCM 256-bit key from a password string and salt using PBKDF2.
 */
async function deriveKey(password: string, salt: Uint8Array): Promise<CryptoKey> {
  const encoder = new TextEncoder();
  const passwordKey = await crypto.subtle.importKey(
    "raw",
    encoder.encode(password),
    { name: "PBKDF2" },
    false,
    ["deriveKey"]
  );

  return crypto.subtle.deriveKey(
    {
      name: "PBKDF2",
      salt: salt as any,
      iterations: 100000,
      hash: "SHA-256",
    },
    passwordKey,
    { name: "AES-GCM", length: 256 },
    false,
    ["encrypt", "decrypt"]
  );
}

/**
 * Encrypts an arbitrary serializable JavaScript object or string.
 */
export async function encryptData(data: any, secretPassphrase: string): Promise<EncryptedPackage> {
  const salt = crypto.getRandomValues(new Uint8Array(16));
  const iv = crypto.getRandomValues(new Uint8Array(12)); // 96-bit IV for AES-GCM

  const key = await deriveKey(secretPassphrase, salt);

  const jsonString = JSON.stringify(data);
  const encodedData = new TextEncoder().encode(jsonString);

  const encryptedBuffer = await crypto.subtle.encrypt(
    {
      name: "AES-GCM",
      iv: iv as any,
    },
    key,
    encodedData
  );

  return {
    iv: bufferToBase64(iv.buffer),
    salt: bufferToBase64(salt.buffer),
    ciphertext: bufferToBase64(encryptedBuffer),
    version: "aes-gcm-256-v1",
  };
}

/**
 * Decrypts an EncryptedPackage using the passphrase.
 * Throws an error if the passphrase is wrong or the ciphertext was tampered with.
 */
export async function decryptData<T = any>(
  encryptedPackage: EncryptedPackage,
  secretPassphrase: string
): Promise<T> {
  const salt = new Uint8Array(base64ToBuffer(encryptedPackage.salt));
  const iv = new Uint8Array(base64ToBuffer(encryptedPackage.iv));
  const ciphertext = base64ToBuffer(encryptedPackage.ciphertext);

  const key = await deriveKey(secretPassphrase, salt);

  const decryptedBuffer = await crypto.subtle.decrypt(
    {
      name: "AES-GCM",
      iv: iv as any,
    },
    key,
    ciphertext
  );

  const jsonString = new TextDecoder().decode(decryptedBuffer);
  return JSON.parse(jsonString) as T;
}

/**
 * securely hashes an Aadhaar number with a salt and family ID.
 * This ensures we don't store the raw Aadhaar digits (UIDAI compliance).
 */
export async function hashAadhaar(aadhaar: string, familyId: string): Promise<string> {
  const data = aadhaar.replace(/\s+/g, '') + ':' + familyId + ':upgrdify-salt-v1';
  const hashBuffer = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(data));
  return Array.from(new Uint8Array(hashBuffer)).map(b => b.toString(16).padStart(2, '0')).join('');
}



