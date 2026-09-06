import React, { useState, useEffect } from "react";
import { AccessibilityProvider, useAccessibility } from "./context/AccessibilityContext";
import { FamilyDataProvider, useFamilyData } from "./context/FamilyDataContext";
import { AuthProvider, useAuth } from "./context/AuthContext";
import { MaskingProvider } from "./context/MaskingContext";
import { Header } from "./components/layout/Header";
import { Sidebar } from "./components/layout/Sidebar";
import { QuickSearchModal } from "./components/layout/QuickSearchModal";
import { PresentationModal } from "./components/presentation/PresentationModal";
import { PrintBinder } from "./components/layout/PrintBinder";
import { LoginScreen } from "./components/auth/LoginScreen";
import { useSessionTimeout } from "./hooks/useSessionTimeout";
import { SessionTimeoutModal } from "./components/common/SessionTimeoutModal";
import { ConsentGate } from "./components/legal/ConsentGate";
import { DisclaimerBanner } from "./components/legal/DisclaimerBanner";
import { LanguageProvider } from "./context/LanguageContext";

// Views
import { WelcomeView } from "./components/views/WelcomeView";
import { EmergencyView } from "./components/views/EmergencyView";
import { FamilyInfoView } from "./components/views/FamilyInfoView";
import { BankAccountsView } from "./components/views/BankAccountsView";
import { CreditCardsView } from "./components/views/CreditCardsView";
import { FixedDepositsView } from "./components/views/FixedDepositsView";
import { InsuranceView } from "./components/views/InsuranceView";
import { InvestmentsView } from "./components/views/InvestmentsView";
import { RetirementView } from "./components/views/RetirementView";
import { PropertyView } from "./components/views/PropertyView";
import { VehiclesView } from "./components/views/VehiclesView";
import { ValuablesView } from "./components/views/ValuablesView";
import { LoansView } from "./components/views/LoansView";
import { NomineeCenterView } from "./components/views/NomineeCenterView";
import { DocumentsView } from "./components/views/DocumentsView";
import { RenewalsView } from "./components/views/RenewalsView";
import { ContactsView } from "./components/views/ContactsView";
import { TaxGovView } from "./components/views/TaxGovView";
import { DigitalLegacyView } from "./components/views/DigitalLegacyView";
import { FamilyChecklistView } from "./components/views/FamilyChecklistView";
import { InstructionsView } from "./components/views/InstructionsView";
import { SettingsView } from "./components/views/SettingsView";
import { PostOfficeView } from "./components/views/PostOfficeView";
import { SuccessionView } from "./components/views/SuccessionView";

/** The main dashboard — only rendered after successful authentication */
const Dashboard: React.FC = () => {
  const { activeSection, presentationOpenFor, closePresentation, data } = useFamilyData();
  const { isOwnerAuthenticated, isFamilyVerified, ownerLogout, familyLogout } = useAuth();
  const { setRole } = useAccessibility();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [searchOpen, setSearchOpen] = useState(false);

  const handleLogout = () => {
    if (isOwnerAuthenticated) ownerLogout();
    if (isFamilyVerified) familyLogout();
  };

  const { showWarning, secondsRemaining, extendSession } = useSessionTimeout({
    isAuthenticated: isOwnerAuthenticated || isFamilyVerified,
    onTimeout: handleLogout,
    familyId: data.meta.familyId,
    actor: isOwnerAuthenticated ? "Owner" : "Family Member",
  });

  // Sync role with auth state
  useEffect(() => {
    if (isOwnerAuthenticated) {
      setRole("owner");
    } else if (isFamilyVerified) {
      setRole("family");
    }
  }, [isOwnerAuthenticated, isFamilyVerified, setRole]);

  // Global Ctrl+K / Cmd+K listener
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "k") {
        e.preventDefault();
        setSearchOpen((prev) => !prev);
      }
    };
    window.addEventListener("keydown", handleKeyDown);
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, []);

  const renderActiveView = () => {
    switch (activeSection) {
      case "welcome":       return <WelcomeView onOpenSearch={() => setSearchOpen(true)} />;
      case "emergency":     return <EmergencyView />;
      case "family_info":   return <FamilyInfoView />;
      case "bank_accounts": return <BankAccountsView />;
      case "credit_cards":  return <CreditCardsView />;
      case "fixed_deposits":return <FixedDepositsView />;
      case "insurance":     return <InsuranceView />;
      case "investments":   return <InvestmentsView />;
      case "retirement":    return <RetirementView />;
      case "property":      return <PropertyView />;
      case "vehicles":      return <VehiclesView />;
      case "valuables":     return <ValuablesView />;
      case "loans":         return <LoansView />;
      case "nominees":      return <NomineeCenterView />;
      case "documents":     return <DocumentsView />;
      case "renewals":      return <RenewalsView />;
      case "contacts":      return <ContactsView />;
      case "tax_gov":       return <TaxGovView />;
      case "digital_legacy":return <DigitalLegacyView />;
      case "checklist":     return <FamilyChecklistView />;
      case "instructions":  return <InstructionsView />;
      case "settings":      return <SettingsView />;
      case "post_office":   return <PostOfficeView />;
      case "succession":    return <SuccessionView />;
      default:              return <WelcomeView onOpenSearch={() => setSearchOpen(true)} />;
    }
  };

  return (
    <div className="min-h-screen flex flex-col bg-slate-50 text-slate-900">
      <Header
        onOpenSearch={() => setSearchOpen(true)}
        mobileMenuOpen={mobileMenuOpen}
        setMobileMenuOpen={setMobileMenuOpen}
      />

      <div className="flex-1 max-w-7xl w-full mx-auto flex">
        <Sidebar mobileOpen={mobileMenuOpen} setMobileOpen={setMobileMenuOpen} />
        <main className="flex-1 min-w-0 p-4 sm:p-6 lg:p-8 no-print">
          {renderActiveView()}
        </main>
      </div>

      <PrintBinder data={data} />

      {presentationOpenFor && (
        <PresentationModal sectionKey={presentationOpenFor} onClose={closePresentation} />
      )}

      <QuickSearchModal isOpen={searchOpen} onClose={() => setSearchOpen(false)} />

      <DisclaimerBanner variant="footer" />

      <SessionTimeoutModal
        isOpen={showWarning}
        secondsRemaining={secondsRemaining}
        onExtend={extendSession}
        onLogout={handleLogout}
      />
    </div>
  );
};

import { LandingPage } from "./components/marketing/LandingPage";
import { InvestorDashboard } from "./components/admin/InvestorDashboard";

/** Root — decides whether to show LoginScreen or the Dashboard */
const AppRoot: React.FC = () => {
  const { isOwnerAuthenticated, isFamilyVerified } = useAuth();

  // Either the owner OR a verified family member can access the dashboard
  const isAuthenticated = isOwnerAuthenticated || isFamilyVerified;

  return (
    <ConsentGate>
      {!isAuthenticated ? <LoginScreen /> : <Dashboard />}
    </ConsentGate>
  );
};

export function App() {
  const [route, setRoute] = useState<"marketing" | "investor" | "app">("marketing");

  if (route === "marketing") {
    return <LandingPage onEnterApp={() => setRoute("app")} onOpenInvestor={() => setRoute("investor")} />;
  }

  if (route === "investor") {
    return <InvestorDashboard onBack={() => setRoute("marketing")} />;
  }

  return (
    <LanguageProvider>
      <AuthProvider>
        <MaskingProvider>
          <AccessibilityProvider>
            <FamilyDataProvider>
              <div className="relative">
                <AppRoot />
              </div>
            </FamilyDataProvider>
          </AccessibilityProvider>
        </MaskingProvider>
      </AuthProvider>
    </LanguageProvider>
  );
}

export default App;
