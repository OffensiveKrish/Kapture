import React, { createContext, useContext, useState, useCallback } from "react";

const OWNER_PASSWORD_KEY = "family_guide_owner_hash";
const AUTH_SESSION_KEY = "family_guide_auth_session";
const FAMILY_SESSION_KEY = "family_guide_family_session";
const FAMILY_MEMBER_NAME_KEY = "family_guide_family_name";

interface AuthContextType {
  isOwnerAuthenticated: boolean;
  isFamilyVerified: boolean;
  verifiedFamilyMemberName: string | null;
  hasOwnerPassword: boolean;
  ownerLogin: (password: string) => Promise<boolean>;
  ownerLogout: () => void;
  setOwnerPassword: (password: string) => Promise<void>;
  changeOwnerPassword: (currentPassword: string, newPassword: string) => Promise<boolean>;
  grantFamilyVerification: (memberName: string) => void;
  familyLogout: () => void;
  hashAnswer: (answer: string) => Promise<string>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

async function hashString(input: string): Promise<string> {
  const encoder = new TextEncoder();
  const data = encoder.encode(input.toLowerCase().trim() + "family_guide_answer_salt_v1");
  const hashBuffer = await crypto.subtle.digest("SHA-256", data);
  const hashArray = Array.from(new Uint8Array(hashBuffer));
  return hashArray.map((b) => b.toString(16).padStart(2, "0")).join("");
}

async function hashPassword(password: string): Promise<string> {
  const encoder = new TextEncoder();
  const data = encoder.encode(password + "family_guide_salt_v1");
  const hashBuffer = await crypto.subtle.digest("SHA-256", data);
  const hashArray = Array.from(new Uint8Array(hashBuffer));
  return hashArray.map((b) => b.toString(16).padStart(2, "0")).join("");
}

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [isOwnerAuthenticated, setIsOwnerAuthenticated] = useState<boolean>(() => {
    return sessionStorage.getItem(AUTH_SESSION_KEY) === "true";
  });

  const [isFamilyVerified, setIsFamilyVerified] = useState<boolean>(() => {
    return sessionStorage.getItem(FAMILY_SESSION_KEY) === "true";
  });

  const [verifiedFamilyMemberName, setVerifiedFamilyMemberName] = useState<string | null>(() => {
    return sessionStorage.getItem(FAMILY_MEMBER_NAME_KEY);
  });

  const hasOwnerPassword = Boolean(localStorage.getItem(OWNER_PASSWORD_KEY));

  const ownerLogin = useCallback(async (password: string): Promise<boolean> => {
    const storedHash = localStorage.getItem(OWNER_PASSWORD_KEY);
    if (!storedHash) return false;
    const inputHash = await hashPassword(password);
    if (inputHash === storedHash) {
      setIsOwnerAuthenticated(true);
      sessionStorage.setItem(AUTH_SESSION_KEY, "true");
      return true;
    }
    return false;
  }, []);

  const ownerLogout = useCallback(() => {
    setIsOwnerAuthenticated(false);
    sessionStorage.removeItem(AUTH_SESSION_KEY);
  }, []);

  const setOwnerPassword = useCallback(async (password: string): Promise<void> => {
    const hash = await hashPassword(password);
    localStorage.setItem(OWNER_PASSWORD_KEY, hash);
    setIsOwnerAuthenticated(true);
    sessionStorage.setItem(AUTH_SESSION_KEY, "true");
  }, []);

  const changeOwnerPassword = useCallback(
    async (currentPassword: string, newPassword: string): Promise<boolean> => {
      const storedHash = localStorage.getItem(OWNER_PASSWORD_KEY);
      if (!storedHash) return false;
      const currentHash = await hashPassword(currentPassword);
      if (currentHash !== storedHash) return false;
      const newHash = await hashPassword(newPassword);
      localStorage.setItem(OWNER_PASSWORD_KEY, newHash);
      return true;
    },
    []
  );

  const grantFamilyVerification = useCallback((memberName: string) => {
    setIsFamilyVerified(true);
    setVerifiedFamilyMemberName(memberName);
    sessionStorage.setItem(FAMILY_SESSION_KEY, "true");
    sessionStorage.setItem(FAMILY_MEMBER_NAME_KEY, memberName);
  }, []);

  const familyLogout = useCallback(() => {
    setIsFamilyVerified(false);
    setVerifiedFamilyMemberName(null);
    sessionStorage.removeItem(FAMILY_SESSION_KEY);
    sessionStorage.removeItem(FAMILY_MEMBER_NAME_KEY);
  }, []);

  const hashAnswer = useCallback(async (answer: string): Promise<string> => {
    return hashString(answer);
  }, []);

  return (
    <AuthContext.Provider
      value={{
        isOwnerAuthenticated,
        isFamilyVerified,
        verifiedFamilyMemberName,
        hasOwnerPassword,
        ownerLogin,
        ownerLogout,
        setOwnerPassword,
        changeOwnerPassword,
        grantFamilyVerification,
        familyLogout,
        hashAnswer,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used within AuthProvider");
  return ctx;
};
