/**
 * accessGuard.ts — Brute-force lockout and rate-limiting service (P0-5).
 * Protects login and family verification from brute-force dictionary attacks.
 * Conforms to security standards: 5 failed attempts = 30-minute lockout.
 */

export interface LockoutStatus {
  isLocked: boolean;
  attemptsUsed: number;
  attemptsRemaining: number;
  lockoutRemainingMs: number;
  lockoutRemainingMinutes: number;
}

const STORAGE_PREFIX = "upgrdify_guard_";
const MAX_FAILED_ATTEMPTS = 5;
const LOCKOUT_DURATION_MS = 30 * 60 * 1000; // 30 minutes
const ATTEMPT_WINDOW_MS = 15 * 60 * 1000;  // 15 minutes window to reset count

interface StoredAttempts {
  count: number;
  lastFailedAt: number;
  lockedUntil: number | null;
}

function getKey(identifier: string): string {
  const sanitized = identifier.toLowerCase().replace(/[^a-z0-9_-]/g, "_");
  return `${STORAGE_PREFIX}${sanitized}`;
}

function getStored(key: string): StoredAttempts {
  try {
    const raw = localStorage.getItem(key);
    if (!raw) return { count: 0, lastFailedAt: 0, lockedUntil: null };
    return JSON.parse(raw);
  } catch {
    return { count: 0, lastFailedAt: 0, lockedUntil: null };
  }
}

function saveStored(key: string, data: StoredAttempts): void {
  try {
    localStorage.setItem(key, JSON.stringify(data));
  } catch (e) {
    console.error("Failed to persist access guard data", e);
  }
}

/**
 * Checks the current lockout status for an identifier (e.g. familyId, "owner_login", etc.)
 */
export function checkLockout(identifier: string): LockoutStatus {
  const key = getKey(identifier);
  const now = Date.now();
  const record = getStored(key);

  // Check if actively locked
  if (record.lockedUntil && record.lockedUntil > now) {
    const remainingMs = record.lockedUntil - now;
    return {
      isLocked: true,
      attemptsUsed: record.count,
      attemptsRemaining: 0,
      lockoutRemainingMs: remainingMs,
      lockoutRemainingMinutes: Math.ceil(remainingMs / (60 * 1000)),
    };
  }

  // If lockout has expired or window has elapsed, reset count
  if (record.lastFailedAt && now - record.lastFailedAt > ATTEMPT_WINDOW_MS) {
    saveStored(key, { count: 0, lastFailedAt: 0, lockedUntil: null });
    return {
      isLocked: false,
      attemptsUsed: 0,
      attemptsRemaining: MAX_FAILED_ATTEMPTS,
      lockoutRemainingMs: 0,
      lockoutRemainingMinutes: 0,
    };
  }

  const remaining = Math.max(0, MAX_FAILED_ATTEMPTS - record.count);
  return {
    isLocked: false,
    attemptsUsed: record.count,
    attemptsRemaining: remaining,
    lockoutRemainingMs: 0,
    lockoutRemainingMinutes: 0,
  };
}

/**
 * Records a failed verification or login attempt.
 * Returns updated lockout status.
 */
export function recordFailedAttempt(identifier: string): LockoutStatus {
  const key = getKey(identifier);
  const now = Date.now();
  const record = getStored(key);

  const newCount = (record.count || 0) + 1;
  let lockedUntil: number | null = null;

  if (newCount >= MAX_FAILED_ATTEMPTS) {
    lockedUntil = now + LOCKOUT_DURATION_MS;
  }

  saveStored(key, {
    count: newCount,
    lastFailedAt: now,
    lockedUntil,
  });

  return checkLockout(identifier);
}

/**
 * Clears failed attempts upon a successful login or verification.
 */
export function recordSuccessfulAttempt(identifier: string): void {
  const key = getKey(identifier);
  try {
    localStorage.removeItem(key);
  } catch (e) {
    console.error("Failed to reset access guard", e);
  }
}
