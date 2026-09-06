import React, { createContext, useContext, useState, useEffect } from "react";

export type Language = "en" | "hi";

interface LanguageContextType {
  language: Language;
  setLanguage: (lang: Language) => void;
  t: (key: string, fallback?: string) => string;
}

const STORAGE_KEY = "upgrdify_lang_v1";

const translations: Record<Language, Record<string, string>> = {
  en: {
    // Brand & General
    app_name: "Upgrdify",
    app_tagline: "Secure Family Financial Vault & Emergency Guide",
    tagline_sub: "AES-256 Encrypted • Zero-Knowledge • DPDP Act 2023 Compliant",
    encrypted_vault: "AES-256 Encrypted Vault",
    sections_count: "24 Financial Sections",

    // Navigation Sections
    nav_welcome: "Welcome Home",
    nav_emergency: "Emergency Guide",
    nav_family_info: "Family Information",
    nav_bank_accounts: "Bank Accounts",
    nav_credit_cards: "Credit Cards",
    nav_fixed_deposits: "Fixed Deposits",
    nav_insurance: "Insurance Policies",
    nav_investments: "Investments & Demat",
    nav_retirement: "Retirement & Pension",
    nav_property: "Property & Real Estate",
    nav_vehicles: "Vehicles",
    nav_valuables: "Gold & Valuables",
    nav_loans: "Loans & Liabilities",
    nav_nominees: "Nominees & Beneficiaries",
    nav_documents: "Document Center",
    nav_renewals: "Renewals & Payments",
    nav_contacts: "Important Contacts",
    nav_tax_gov: "Tax & Govt Accounts",
    nav_digital_legacy: "Digital Legacy",
    nav_checklist: "Family Checklist",
    nav_instructions: "Family Instructions",
    nav_settings: "Settings & Backup",
    nav_post_office: "Post Office & Govt Schemes",
    nav_succession: "Will & Succession Guide",

    // Navigation Groups
    group_quick_start: "Quick Start",
    group_banking_money: "Banking & Money",
    group_protection_growth: "Protection & Growth",
    group_assets_liabilities: "Assets & Liabilities",
    group_records_contacts: "Records & Contacts",
    group_guidance_legacy: "Guidance & Legacy",
    group_govt_succession: "Govt Schemes & Succession",

    // Common Actions
    btn_search: "Quick Search (Ctrl+K)",
    btn_print: "Print Binder",
    btn_export_pdf: "Export PDF",
    btn_logout: "Lock Vault",
    btn_stay_logged_in: "Stay Logged In",
    btn_view_details: "View Details",
    btn_share_whatsapp: "Share via WhatsApp",
    btn_add_record: "Add Record",

    // Emergency & Banners
    emergency_title: "Emergency Action Hub",
    emergency_question: "Why are you accessing this guide today?",
    legal_disclaimer_short: "Informational record-keeping tool. Not a registered financial or legal advisor.",
    nominee_alert: "Nominee Alert",
  },
  hi: {
    // Brand & General
    app_name: "अपग्रडिफाई",
    app_tagline: "सुरक्षित पारिवारिक वित्तीय वॉल्ट और आपातकालीन गाइड",
    tagline_sub: "AES-256 एन्क्रिप्टेड • ज़ीरो-नॉलेज • DPDP अधिनियम 2023 अनुपालन",
    encrypted_vault: "AES-256 सुरक्षित वॉल्ट",
    sections_count: "24 वित्तीय अनुभाग",

    // Navigation Sections
    nav_welcome: "मुख्य पृष्ठ (होम)",
    nav_emergency: "आपातकालीन गाइड",
    nav_family_info: "पारिवारिक जानकारी",
    nav_bank_accounts: "बैंक खाते",
    nav_credit_cards: "क्रेडिट कार्ड",
    nav_fixed_deposits: "सावधि जमा (FD)",
    nav_insurance: "बीमा पॉलिसियां",
    nav_investments: "निवेश और डीमैट",
    nav_retirement: "सेवानिवृत्ति और पेंशन",
    nav_property: "संपत्ति और जमीन",
    nav_vehicles: "वाहन (गाड़ियां)",
    nav_valuables: "सोना और कीमती सामान",
    nav_loans: "ऋण और देनदारियां",
    nav_nominees: "नॉमिनी और उत्तराधिकारी",
    nav_documents: "दस्तावेज़ केंद्र",
    nav_renewals: "नवीनीकरण और भुगतान",
    nav_contacts: "महत्वपूर्ण संपर्क",
    nav_tax_gov: "टैक्स और सरकारी खाते",
    nav_digital_legacy: "डिजिटल विरासत",
    nav_checklist: "पारिवारिक चेकलिस्ट",
    nav_instructions: "पारिवारिक निर्देश",
    nav_settings: "सेटिंग्स और बैकअप",
    nav_post_office: "डाकघर और सरकारी योजनाएं",
    nav_succession: "वसीयत और उत्तराधिकार गाइड",

    // Navigation Groups
    group_quick_start: "त्वरित शुरुआत",
    group_banking_money: "बैंकिंग और मुद्रा",
    group_protection_growth: "सुरक्षा और विकास",
    group_assets_liabilities: "परिसंपत्तियां और ऋण",
    group_records_contacts: "रिकॉर्ड और संपर्क",
    group_guidance_legacy: "मार्गदर्शन और विरासत",
    group_govt_succession: "सरकारी योजनाएं और वसीयत",

    // Common Actions
    btn_search: "त्वरित खोज (Ctrl+K)",
    btn_print: "बाइंडर प्रिंट करें",
    btn_export_pdf: "PDF निर्यात करें",
    btn_logout: "वॉल्ट लॉक करें",
    btn_stay_logged_in: "लॉग इन रहें",
    btn_view_details: "विवरण देखें",
    btn_share_whatsapp: "व्हाट्सएप पर साझा करें",
    btn_add_record: "नया जोड़ें",

    // Emergency & Banners
    emergency_title: "आपातकालीन सहायता केंद्र",
    emergency_question: "आप आज यह गाइड क्यों खोल रहे हैं?",
    legal_disclaimer_short: "सूचनात्मक रिकॉर्ड-कीपिंग टूल। पंजीकृत वित्तीय या कानूनी सलाहकार नहीं।",
    nominee_alert: "नॉमिनी अलर्ट",
  },
};

const LanguageContext = createContext<LanguageContextType | undefined>(undefined);

export const LanguageProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [language, setLanguageState] = useState<Language>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved === "en" || saved === "hi") return saved;
      // Auto-detect browser language
      if (typeof navigator !== "undefined" && navigator.language?.startsWith("hi")) {
        return "hi";
      }
      return "en";
    } catch {
      return "en";
    }
  });

  const setLanguage = (lang: Language) => {
    setLanguageState(lang);
    try {
      localStorage.setItem(STORAGE_KEY, lang);
    } catch (e) {
      console.error("Failed to save language preference", e);
    }
  };

  const t = (key: string, fallback?: string): string => {
    const langDict = translations[language];
    if (langDict && langDict[key]) {
      return langDict[key];
    }
    return fallback || translations["en"][key] || key;
  };

  return (
    <LanguageContext.Provider value={{ language, setLanguage, t }}>
      {children}
    </LanguageContext.Provider>
  );
};

export function useLanguage(): LanguageContextType {
  const context = useContext(LanguageContext);
  if (!context) {
    throw new Error("useLanguage must be used within a LanguageProvider");
  }
  return context;
}
