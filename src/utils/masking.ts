/**
 * Utility functions for masking PII and financial numbers in the UI.
 * Allows families to view records safely without leaking sensitive numbers to onlookers.
 */

export function maskAadhaar(aadhaar: string | undefined | null): string {
  if (!aadhaar) return "•••• •••• ••••";
  const clean = aadhaar.replace(/\D/g, "");
  if (clean.length >= 4) {
    const last4 = clean.slice(-4);
    return `•••• •••• ${last4}`;
  }
  return "•••• •••• ••••";
}

export function maskPan(pan: string | undefined | null): string {
  if (!pan) return "••••••••••";
  const clean = pan.trim().toUpperCase();
  if (clean.length >= 4) {
    const first2 = clean.slice(0, 2);
    const last2 = clean.slice(-2);
    return `${first2}••••••${last2}`;
  }
  return "••••••••••";
}

export function maskPhone(phone: string | undefined | null): string {
  if (!phone) return "+91 ••••• •••••";
  const digits = phone.replace(/\D/g, "");
  if (digits.length >= 10) {
    const last4 = digits.slice(-4);
    return `+91 ••••• •${last4}`;
  }
  return "+91 ••••• •••••";
}

export function maskEmail(email: string | undefined | null): string {
  if (!email || !email.includes("@")) return "•••••••@••••.com";
  const [user, domain] = email.split("@");
  if (user.length <= 2) {
    return `${user[0] || "•"}•••@${domain}`;
  }
  const first = user[0];
  const last = user[user.length - 1];
  return `${first}••••${last}@${domain}`;
}

export function maskAccountNumber(acc: string | undefined | null): string {
  if (!acc) return "••••••••••••";
  const clean = acc.replace(/\D/g, "");
  if (clean.length >= 4) {
    const last4 = clean.slice(-4);
    return `•••• •••• ${last4}`;
  }
  return "•••• •••• ••••";
}

export function maskCurrency(amount: string | undefined | null): string {
  if (!amount) return "₹ ••,••,•••";
  return "₹ ••,••,•••";
}

export function maskCreditCard(last4: string | undefined | null): string {
  if (!last4) return "•••• •••• •••• ••••";
  return `•••• •••• •••• ${last4.slice(-4)}`;
}

export function maskPolicyNumber(num: string | undefined | null): string {
  if (!num) return "POL-••••••";
  if (num.length > 4) {
    return `••••••${num.slice(-4)}`;
  }
  return "••••••••";
}
