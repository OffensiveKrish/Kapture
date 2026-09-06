import React, { createContext, useContext, useState, useEffect } from "react";
import { UserRole, FontSizeMode } from "../types";

interface AccessibilityContextType {
  role: UserRole;
  setRole: (role: UserRole) => void;
  fontSize: FontSizeMode;
  setFontSize: (size: FontSizeMode) => void;
  highContrast: boolean;
  setHighContrast: (val: boolean | ((prev: boolean) => boolean)) => void;
}

const AccessibilityContext = createContext<AccessibilityContextType | undefined>(undefined);

export const AccessibilityProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [role, setRoleState] = useState<UserRole>(() => {
    const saved = localStorage.getItem("family_guide_role");
    return (saved as UserRole) || "family";
  });

  const [fontSize, setFontSizeState] = useState<FontSizeMode>(() => {
    const saved = localStorage.getItem("family_guide_font_size");
    return (saved as FontSizeMode) || "normal";
  });

  const [highContrast, setHighContrastState] = useState<boolean>(() => {
    const saved = localStorage.getItem("family_guide_high_contrast");
    return saved === "true";
  });

  const setRole = (newRole: UserRole) => {
    setRoleState(newRole);
    localStorage.setItem("family_guide_role", newRole);
  };

  const setFontSize = (size: FontSizeMode) => {
    setFontSizeState(size);
    localStorage.setItem("family_guide_font_size", size);
  };

  const setHighContrast = (val: boolean | ((prev: boolean) => boolean)) => {
    setHighContrastState((prev) => {
      const next = typeof val === "function" ? val(prev) : val;
      localStorage.setItem("family_guide_high_contrast", String(next));
      return next;
    });
  };

  useEffect(() => {
    const root = document.documentElement;
    root.classList.remove("font-scale-large", "font-scale-xlarge");
    if (fontSize === "large") {
      root.classList.add("font-scale-large");
    } else if (fontSize === "xlarge") {
      root.classList.add("font-scale-xlarge");
    }

    if (highContrast) {
      root.classList.add("high-contrast");
    } else {
      root.classList.remove("high-contrast");
    }
  }, [fontSize, highContrast]);

  return (
    <AccessibilityContext.Provider
      value={{
        role,
        setRole,
        fontSize,
        setFontSize,
        highContrast,
        setHighContrast,
      }}
    >
      {children}
    </AccessibilityContext.Provider>
  );
};

export const useAccessibility = () => {
  const ctx = useContext(AccessibilityContext);
  if (!ctx) {
    throw new Error("useAccessibility must be used within AccessibilityProvider");
  }
  return ctx;
};
