import React from "react";
import {
  Home, AlertTriangle, Users, Landmark, CreditCard, PiggyBank,
  Shield, TrendingUp, Building2, Building, Car, Coins, Receipt,
  FileCheck2, FileText, CalendarClock, PhoneCall, Scale, KeyRound,
  CheckSquare, BookOpen, Settings, Zap, Lock, Mail, ScrollText
} from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { useLanguage } from "../../context/LanguageContext";

interface SidebarProps {
  mobileOpen: boolean;
  setMobileOpen: (open: boolean) => void;
}

interface NavItem {
  id: string;
  label: string;
  icon: React.ReactNode;
  badge?: string;
  badgeColor?: string;
  isAlert?: boolean;
}

interface NavGroup {
  group: string;
  groupKey: string;
  color: string;
  items: NavItem[];
}

export const Sidebar: React.FC<SidebarProps> = ({ mobileOpen, setMobileOpen }) => {
  const { activeSection, setActiveSection, data } = useFamilyData();
  const { t } = useLanguage();

  const missingNominees = data.nominees.filter((n) => n.status === "missing").length;
  const dueSoon = data.renewals.filter((r) => r.status === "due_soon").length;
  const checklistLeft = data.masterChecklist.filter((c) => !c.completed).length;

  const navGroups: NavGroup[] = [
    {
      group: "Quick Start",
      groupKey: "group_quick_start",
      color: "text-indigo-500",
      items: [
        { id: "welcome",   label: "Welcome Home",       icon: <Home className="w-4 h-4" /> },
        { id: "emergency", label: "Emergency Guide",    icon: <AlertTriangle className="w-4 h-4" />, badge: "Priority", badgeColor: "bg-rose-100 text-rose-700 border-rose-200", isAlert: true },
        { id: "family_info", label: "Family Information", icon: <Users className="w-4 h-4" /> },
      ],
    },
    {
      group: "Banking & Money",
      groupKey: "group_banking_money",
      color: "text-blue-500",
      items: [
        { id: "bank_accounts",  label: "Bank Accounts",   icon: <Landmark className="w-4 h-4" /> },
        { id: "credit_cards",   label: "Credit Cards",    icon: <CreditCard className="w-4 h-4" /> },
        { id: "fixed_deposits", label: "Fixed Deposits",  icon: <PiggyBank className="w-4 h-4" /> },
      ],
    },
    {
      group: "Protection & Growth",
      groupKey: "group_protection_growth",
      color: "text-emerald-500",
      items: [
        { id: "insurance",    label: "Insurance Policies",     icon: <Shield className="w-4 h-4" /> },
        { id: "investments",  label: "Investments & Demat",    icon: <TrendingUp className="w-4 h-4" /> },
        { id: "retirement",   label: "Retirement & Pension",   icon: <Building2 className="w-4 h-4" /> },
      ],
    },
    {
      group: "Assets & Liabilities",
      groupKey: "group_assets_liabilities",
      color: "text-amber-500",
      items: [
        { id: "property",   label: "Property & Real Estate", icon: <Building className="w-4 h-4" /> },
        { id: "vehicles",   label: "Vehicles",               icon: <Car className="w-4 h-4" /> },
        { id: "valuables",  label: "Gold & Valuables",       icon: <Coins className="w-4 h-4" /> },
        { id: "loans",      label: "Loans & Liabilities",    icon: <Receipt className="w-4 h-4" /> },
      ],
    },
    {
      group: "Records & Contacts",
      groupKey: "group_records_contacts",
      color: "text-purple-500",
      items: [
        {
          id: "nominees",
          label: "Nominees & Beneficiaries",
          icon: <FileCheck2 className="w-4 h-4" />,
          badge: missingNominees > 0 ? `${missingNominees} Alert` : undefined,
          badgeColor: "bg-rose-100 text-rose-700 border-rose-200",
          isAlert: missingNominees > 0,
        },
        { id: "documents",  label: "Document Center",       icon: <FileText className="w-4 h-4" /> },
        {
          id: "renewals",
          label: "Renewals & Payments",
          icon: <CalendarClock className="w-4 h-4" />,
          badge: dueSoon > 0 ? `${dueSoon} Due` : undefined,
          badgeColor: "bg-amber-100 text-amber-700 border-amber-200",
          isAlert: dueSoon > 0,
        },
        { id: "contacts",   label: "Important Contacts",    icon: <PhoneCall className="w-4 h-4" /> },
        { id: "tax_gov",    label: "Tax & Govt Accounts",   icon: <Scale className="w-4 h-4" /> },
      ],
    },
    {
      group: "Guidance & Legacy",
      groupKey: "group_guidance_legacy",
      color: "text-rose-400",
      items: [
        { id: "digital_legacy", label: "Digital Legacy",       icon: <KeyRound className="w-4 h-4" /> },
        {
          id: "checklist",
          label: "Family Checklist",
          icon: <CheckSquare className="w-4 h-4" />,
          badge: checklistLeft > 0 ? `${checklistLeft} left` : "✓ Done",
          badgeColor: checklistLeft > 0 ? "bg-slate-100 text-slate-600 border-slate-200" : "bg-emerald-100 text-emerald-700 border-emerald-200",
        },
        { id: "instructions", label: "Family Instructions",   icon: <BookOpen className="w-4 h-4" /> },
        { id: "settings",     label: "Settings & Backup",     icon: <Settings className="w-4 h-4" /> },
      ],
    },
    {
      group: "Govt Schemes & Succession",
      groupKey: "group_govt_succession",
      color: "text-amber-600",
      items: [
        { id: "post_office",  label: "Post Office & Govt Schemes", icon: <Mail className="w-4 h-4" /> },
        { id: "succession",   label: "Will & Succession Guide",    icon: <ScrollText className="w-4 h-4" /> },
      ],
    },
  ];

  const handleSelect = (id: string) => {
    setActiveSection(id);
    setMobileOpen(false);
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  // Section number counter
  let sectionNum = 0;

  const content = (
    <div className="h-full flex flex-col py-4 overflow-y-auto">

      {/* Brand Mini-header in sidebar */}
      <div className="px-4 pb-4 mb-2 border-b border-slate-100">
        <div className="flex items-center gap-2">
          <div className="w-7 h-7 rounded-lg bg-gradient-to-br from-indigo-600 to-purple-600 flex items-center justify-center shadow-sm">
            <Lock className="w-3.5 h-3.5 text-white" />
          </div>
          <div>
            <div className="text-[11px] font-black text-slate-800 tracking-tight">{t("sections_count", "24 Financial Sections")}</div>
            <div className="text-[10px] text-slate-400 font-medium">{t("encrypted_vault", "AES-256 Encrypted Vault")}</div>
          </div>
        </div>
      </div>

      {/* Nav Groups */}
      <div className="flex-1 space-y-5 px-3">
        {navGroups.map((grp, gi) => (
          <div key={gi} className="space-y-0.5">
            <div className={`flex items-center gap-1.5 px-2 mb-1.5`}>
              <Zap className={`w-3 h-3 ${grp.color}`} />
              <h3 className="text-[10px] font-black uppercase tracking-widest text-slate-400">
                {t(grp.groupKey, grp.group)}
              </h3>
            </div>
            {grp.items.map((item) => {
              sectionNum++;
              const isActive = activeSection === item.id;
              const isEmergency = item.id === "emergency";
              return (
                <button
                  key={item.id}
                  onClick={() => handleSelect(item.id)}
                  className={`w-full flex items-center justify-between px-3 py-2 rounded-xl text-xs font-medium transition-all group ${
                    isActive
                      ? isEmergency
                        ? "bg-rose-600 text-white font-bold shadow-md shadow-rose-200"
                        : "bg-gradient-to-r from-indigo-600 to-purple-600 text-white font-bold shadow-md shadow-indigo-200"
                      : isEmergency
                      ? "text-rose-700 hover:bg-rose-50 font-semibold border border-transparent hover:border-rose-200"
                      : "text-slate-700 hover:bg-slate-50 border border-transparent hover:border-slate-200"
                  }`}
                >
                  <div className="flex items-center gap-2.5 truncate min-w-0">
                    <span className={`shrink-0 ${isActive ? "text-white" : isEmergency ? "text-rose-500" : "text-slate-400 group-hover:text-slate-700"} transition-colors`}>
                      {item.icon}
                    </span>
                    <span className="truncate">{sectionNum}. {t("nav_" + item.id, item.label)}</span>
                  </div>
                  {item.badge && (
                    <span className={`text-[9px] px-1.5 py-0.5 rounded-md font-bold border shrink-0 ml-1 ${
                      isActive
                        ? "bg-white/20 text-white border-white/20"
                        : item.badgeColor || "bg-slate-100 text-slate-600 border-slate-200"
                    }`}>
                      {item.badge}
                    </span>
                  )}
                </button>
              );
            })}
          </div>
        ))}
      </div>

      {/* Bottom Quote */}
      <div className="mx-3 mt-4 p-3.5 rounded-xl bg-gradient-to-br from-indigo-50 to-purple-50 border border-indigo-100">
        <p className="text-[10px] font-black text-indigo-800 mb-0.5">upgrdify.com</p>
        <p className="text-[10px] text-indigo-500 leading-relaxed">
          "Secure your wealth. Empower your family."
        </p>
      </div>
    </div>
  );

  return (
    <>
      {/* Desktop */}
      <aside className="hidden lg:block w-64 shrink-0 border-r border-slate-100 bg-white min-h-[calc(100vh-4.5rem)] sticky top-[4.5rem]">
        {content}
      </aside>

      {/* Mobile Drawer */}
      {mobileOpen && (
        <div className="fixed inset-0 z-40 lg:hidden flex">
          <div
            className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm"
            onClick={() => setMobileOpen(false)}
          />
          <div className="relative w-72 max-w-[85vw] bg-white h-full shadow-2xl z-50 overflow-y-auto">
            {content}
          </div>
        </div>
      )}
    </>
  );
};
