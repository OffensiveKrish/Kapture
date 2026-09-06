import React, { createContext, useContext, useState, useEffect } from "react";
import { FamilyGuideData, MasterChecklistItem } from "../types";
import { initialFamilyData } from "../data/initialFamilyData";
import {
  getActiveFamilyId,
  setActiveFamilyId as setStoreActiveFamilyId,
  saveFamilyVault,
  loadFamilyVault,
  getRegisteredFamilies,
} from "../services/multiFamilyStore";

interface FamilyDataContextType {
  data: FamilyGuideData;
  activeFamilyId: string;
  switchFamily: (familyId: string) => Promise<void>;
  toggleChecklistItem: (id: string) => void;
  toggleEmergencyStep: (scenarioId: string, stepNumber: number) => void;
  updateData: (updater: (prev: FamilyGuideData) => FamilyGuideData) => void;
  resetToDefault: () => void;
  exportDataJSON: () => void;
  importDataJSON: (jsonString: string) => boolean;
  presentationOpenFor: string | null;
  openPresentation: (sectionKey: string) => void;
  closePresentation: () => void;
  activeSection: string;
  setActiveSection: (id: string) => void;
}

const STORAGE_KEY = "family_financial_guide_v2";

const FamilyDataContext = createContext<FamilyDataContextType | undefined>(undefined);

export const FamilyDataProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [activeFamilyId, setActiveFamilyIdState] = useState<string>(() => getActiveFamilyId());

  const [data, setData] = useState<FamilyGuideData>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) {
        const parsed: FamilyGuideData = JSON.parse(saved);
        parsed.meta = {
          ...initialFamilyData.meta,
          ...parsed.meta,
        };
        if (parsed.familyMembers) {
          parsed.familyMembers = parsed.familyMembers.map((m) => {
            const defaultM = initialFamilyData.familyMembers.find((im) => im.id === m.id || im.name === m.name);
            return {
              isEligibleForAccess: true,
              aadhaarHash: defaultM?.aadhaarHash || "4321",
              panNumber: defaultM?.panNumber || "XYZPS5678Q",
              ...m,
            };
          });
        }
        return parsed;
      }
    } catch (e) {
      console.error("Failed to load saved family guide data:", e);
    }
    return initialFamilyData;
  });

  const [activeSection, setActiveSection] = useState<string>("welcome");
  const [presentationOpenFor, setPresentationOpenFor] = useState<string | null>(null);

  // When active family changes, load encrypted vault for that family
  const switchFamily = async (newFamilyId: string) => {
    try {
      const loaded = await loadFamilyVault(newFamilyId);
      setData(loaded);
      setActiveFamilyIdState(newFamilyId);
      setStoreActiveFamilyId(newFamilyId);
    } catch (e) {
      console.error(`Failed to switch to family ${newFamilyId}:`, e);
    }
  };

  // Persist and encrypt data whenever data changes
  useEffect(() => {
    const currentId = activeFamilyId || getActiveFamilyId();
    saveFamilyVault(currentId, data);
  }, [data, activeFamilyId]);

  const toggleChecklistItem = (id: string) => {
    setData((prev) => ({
      ...prev,
      masterChecklist: prev.masterChecklist.map((item: MasterChecklistItem) =>
        item.id === id ? { ...item, completed: !item.completed } : item
      ),
    }));
  };

  const toggleEmergencyStep = (scenarioId: string, stepNumber: number) => {
    setData((prev) => ({
      ...prev,
      emergencyScenarios: prev.emergencyScenarios.map((sc) => {
        if (sc.id !== scenarioId) return sc;
        return {
          ...sc,
          steps: sc.steps.map((st) =>
            st.stepNumber === stepNumber ? { ...st, completed: !st.completed } : st
          ),
        };
      }),
    }));
  };

  const updateData = (updater: (prev: FamilyGuideData) => FamilyGuideData) => {
    setData((prev) => {
      const updated = updater(prev);
      return {
        ...updated,
        meta: {
          ...updated.meta,
          lastUpdated: new Date().toLocaleDateString("en-GB", {
            day: "2-digit",
            month: "short",
            year: "numeric",
          }),
        },
      };
    });
  };

  const resetToDefault = () => {
    if (window.confirm("Are you sure you want to reset all data back to original defaults? Any custom edits will be replaced.")) {
      setData(initialFamilyData);
      localStorage.removeItem(STORAGE_KEY);
      localStorage.removeItem(`family_vault_${activeFamilyId}`);
    }
  };

  const exportDataJSON = () => {
    const jsonStr = JSON.stringify(data, null, 2);
    const blob = new Blob([jsonStr], { type: "application/json" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `family_guide_vault_${data.meta.familyId || activeFamilyId}_${new Date().toISOString().slice(0, 10)}.json`;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
  };

  const importDataJSON = (jsonString: string): boolean => {
    try {
      const parsed = JSON.parse(jsonString);
      if (parsed && parsed.meta && parsed.bankAccounts && parsed.emergencyScenarios) {
        setData(parsed);
        return true;
      }
      return false;
    } catch (e) {
      console.error("Invalid JSON file:", e);
      return false;
    }
  };

  const openPresentation = (sectionKey: string) => {
    setPresentationOpenFor(sectionKey);
  };

  const closePresentation = () => {
    setPresentationOpenFor(null);
  };

  return (
    <FamilyDataContext.Provider
      value={{
        data,
        activeFamilyId,
        switchFamily,
        toggleChecklistItem,
        toggleEmergencyStep,
        updateData,
        resetToDefault,
        exportDataJSON,
        importDataJSON,
        presentationOpenFor,
        openPresentation,
        closePresentation,
        activeSection,
        setActiveSection,
      }}
    >
      {children}
    </FamilyDataContext.Provider>
  );
};

export const useFamilyData = () => {
  const ctx = useContext(FamilyDataContext);
  if (!ctx) {
    throw new Error("useFamilyData must be used within FamilyDataProvider");
  }
  return ctx;
};

