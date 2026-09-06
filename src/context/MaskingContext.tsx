import React, { createContext, useContext, useState, useEffect } from "react";
import {
  maskAadhaar,
  maskPan,
  maskPhone,
  maskEmail,
  maskAccountNumber,
  maskCurrency,
  maskCreditCard,
  maskPolicyNumber,
} from "../utils/masking";

interface MaskingContextType {
  isMasked: boolean;
  toggleMasking: () => void;
  setMasked: (val: boolean) => void;
  maskAadhaar: (val: string | undefined | null) => string;
  maskPan: (val: string | undefined | null) => string;
  maskPhone: (val: string | undefined | null) => string;
  maskEmail: (val: string | undefined | null) => string;
  maskAccountNumber: (val: string | undefined | null) => string;
  maskCurrency: (val: string | undefined | null) => string;
  maskCreditCard: (val: string | undefined | null) => string;
  maskPolicyNumber: (val: string | undefined | null) => string;
}

const STORAGE_KEY = "family_guide_ui_masking_enabled";

const MaskingContext = createContext<MaskingContextType | undefined>(undefined);

export const MaskingProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  // Default to MASKED (true) for privacy protection
  const [isMasked, setIsMasked] = useState<boolean>(() => {
    const saved = localStorage.getItem(STORAGE_KEY);
    return saved !== null ? saved === "true" : true;
  });

  useEffect(() => {
    localStorage.setItem(STORAGE_KEY, String(isMasked));
  }, [isMasked]);

  const toggleMasking = () => setIsMasked((prev) => !prev);
  const setMasked = (val: boolean) => setIsMasked(val);

  return (
    <MaskingContext.Provider
      value={{
        isMasked,
        toggleMasking,
        setMasked,
        maskAadhaar: (v) => (isMasked ? maskAadhaar(v) : v || "—"),
        maskPan: (v) => (isMasked ? maskPan(v) : v || "—"),
        maskPhone: (v) => (isMasked ? maskPhone(v) : v || "—"),
        maskEmail: (v) => (isMasked ? maskEmail(v) : v || "—"),
        maskAccountNumber: (v) => (isMasked ? maskAccountNumber(v) : v || "—"),
        maskCurrency: (v) => (isMasked ? maskCurrency(v) : v || "—"),
        maskCreditCard: (v) => (isMasked ? maskCreditCard(v) : v || "—"),
        maskPolicyNumber: (v) => (isMasked ? maskPolicyNumber(v) : v || "—"),
      }}
    >
      {children}
    </MaskingContext.Provider>
  );
};

export const useMasking = () => {
  const ctx = useContext(MaskingContext);
  if (!ctx) {
    throw new Error("useMasking must be used within MaskingProvider");
  }
  return ctx;
};
