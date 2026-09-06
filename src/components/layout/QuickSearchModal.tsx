import React, { useState, useEffect, useMemo } from "react";
import { Search, X, ArrowRight, Shield, AlertTriangle, FileText, Phone, Landmark, CreditCard, Sparkles } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";

interface QuickSearchModalProps {
  isOpen: boolean;
  onClose: () => void;
}

interface SearchResultItem {
  id: string;
  title: string;
  subtitle: string;
  category: string;
  sectionId: string;
  icon: React.ReactNode;
}

export const QuickSearchModal: React.FC<QuickSearchModalProps> = ({ isOpen, onClose }) => {
  const { data, setActiveSection } = useFamilyData();
  const [query, setQuery] = useState("");

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === "Escape") {
        onClose();
      }
    };
    if (isOpen) {
      window.addEventListener("keydown", handleKeyDown);
    }
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [isOpen, onClose]);

  const searchIndex = useMemo<SearchResultItem[]>(() => {
    const items: SearchResultItem[] = [];

    // Emergency Scenarios
    data.emergencyScenarios.forEach((sc) => {
      items.push({
        id: sc.id,
        title: sc.title,
        subtitle: sc.subtitle,
        category: "Emergency Guide",
        sectionId: "emergency",
        icon: <AlertTriangle className="w-4 h-4 text-rose-500" />,
      });
    });

    // Bank Accounts
    data.bankAccounts.forEach((ba) => {
      items.push({
        id: ba.id,
        title: `${ba.bankName} (...${ba.last4})`,
        subtitle: `${ba.accountType} Account • Nominee: ${ba.nominee}`,
        category: "Bank Account",
        sectionId: "bank_accounts",
        icon: <Landmark className="w-4 h-4 text-emerald-600" />,
      });
    });

    // Credit Cards
    data.creditCards.forEach((cc) => {
      items.push({
        id: cc.id,
        title: `${cc.cardName} (...${cc.last4})`,
        subtitle: `Due: ${cc.paymentDueDate} • ${cc.autoPayStatus === "Active" ? "Auto-debit on" : "Manual"}`,
        category: "Credit Card",
        sectionId: "credit_cards",
        icon: <CreditCard className="w-4 h-4 text-blue-600" />,
      });
    });

    // Insurance
    data.insurancePolicies.forEach((ins) => {
      items.push({
        id: ins.id,
        title: `${ins.provider}: ${ins.policyName}`,
        subtitle: `Sum Assured: ${ins.sumAssured} • Nominee: ${ins.nominee}`,
        category: "Insurance",
        sectionId: "insurance",
        icon: <Shield className="w-4 h-4 text-teal-600" />,
      });
    });

    // Documents
    data.documents.forEach((doc) => {
      items.push({
        id: doc.id,
        title: doc.documentName,
        subtitle: `Location: ${doc.originalLocation}`,
        category: "Document",
        sectionId: "documents",
        icon: <FileText className="w-4 h-4 text-amber-600" />,
      });
    });

    // Contacts
    data.contacts.forEach((con) => {
      items.push({
        id: con.id,
        title: con.organization,
        subtitle: `${con.phone} • ${con.purpose}`,
        category: "Contact",
        sectionId: "contacts",
        icon: <Phone className="w-4 h-4 text-indigo-600" />,
      });
    });

    // Digital Legacy
    data.digitalLegacy.forEach((dig) => {
      items.push({
        id: dig.id,
        title: dig.accountName,
        subtitle: dig.instruction,
        category: "Digital Legacy",
        sectionId: "digital_legacy",
        icon: <Sparkles className="w-4 h-4 text-purple-600" />,
      });
    });

    return items;
  }, [data]);

  const filteredResults = useMemo(() => {
    if (!query.trim()) return searchIndex.slice(0, 8);
    const q = query.toLowerCase();
    return searchIndex.filter(
      (item) =>
        item.title.toLowerCase().includes(q) ||
        item.subtitle.toLowerCase().includes(q) ||
        item.category.toLowerCase().includes(q)
    );
  }, [query, searchIndex]);

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-start justify-center pt-16 sm:pt-24 bg-slate-900/70 backdrop-blur-sm p-4 animate-fadeIn">
      <div className="relative w-full max-w-2xl bg-white rounded-2xl shadow-2xl border border-slate-200 overflow-hidden flex flex-col max-h-[80vh]">
        {/* Search Input Bar */}
        <div className="flex items-center px-4 py-3.5 border-b border-slate-200 bg-slate-50">
          <Search className="w-5 h-5 text-slate-400 mr-3 shrink-0" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search bank accounts, policies, documents, contacts, guides..."
            className="w-full bg-transparent text-slate-900 placeholder-slate-400 text-base focus:outline-none"
            autoFocus
          />
          {query && (
            <button
              onClick={() => setQuery("")}
              className="p-1 text-slate-400 hover:text-slate-600 rounded-full mr-2"
            >
              <X className="w-4 h-4" />
            </button>
          )}
          <kbd className="hidden sm:inline-block px-2 py-0.5 text-xs text-slate-400 bg-white border border-slate-200 rounded">
            ESC
          </kbd>
        </div>

        {/* Search Results List */}
        <div className="p-2 overflow-y-auto flex-1 divide-y divide-slate-100">
          {filteredResults.length === 0 ? (
            <div className="py-12 text-center text-slate-500">
              <Search className="w-8 h-8 text-slate-300 mx-auto mb-2" />
              <p className="text-sm font-medium">No financial records matching "{query}"</p>
              <p className="text-xs text-slate-400 mt-1">
                Try searching for "HDFC", "Health", "Passbook", "Locker", or "Will".
              </p>
            </div>
          ) : (
            filteredResults.map((item) => (
              <button
                key={item.id}
                onClick={() => {
                  setActiveSection(item.sectionId);
                  onClose();
                  window.scrollTo({ top: 0, behavior: "smooth" });
                }}
                className="w-full text-left flex items-center justify-between p-3 rounded-xl hover:bg-slate-50 transition-colors group"
              >
                <div className="flex items-start space-x-3">
                  <div className="p-2 rounded-lg bg-slate-100 group-hover:bg-white group-hover:shadow-sm border border-slate-200/60 shrink-0 mt-0.5">
                    {item.icon}
                  </div>
                  <div>
                    <div className="flex items-center space-x-2">
                      <span className="font-semibold text-slate-900 text-sm">
                        {item.title}
                      </span>
                      <span className="text-[10px] uppercase font-bold tracking-wider px-2 py-0.5 rounded bg-slate-100 text-slate-600">
                        {item.category}
                      </span>
                    </div>
                    <p className="text-xs text-slate-500 line-clamp-1 mt-0.5">
                      {item.subtitle}
                    </p>
                  </div>
                </div>
                <ArrowRight className="w-4 h-4 text-slate-300 group-hover:text-emerald-600 transition-colors shrink-0 ml-2" />
              </button>
            ))
          )}
        </div>

        {/* Search Footer */}
        <div className="px-4 py-2.5 bg-slate-50 border-t border-slate-100 text-xs text-slate-500 flex items-center justify-between">
          <span>Quick shortcut: press <kbd className="px-1.5 py-0.5 bg-white border border-slate-200 rounded">Ctrl+K</kbd> anywhere</span>
          <span>{filteredResults.length} records found</span>
        </div>
      </div>
    </div>
  );
};
