export type UserRole = "owner" | "family" | "emergency";

export type FontSizeMode = "normal" | "large" | "xlarge";

export type SectionId =
  | "welcome"
  | "emergency"
  | "family_info"
  | "bank_accounts"
  | "credit_cards"
  | "fixed_deposits"
  | "insurance"
  | "investments"
  | "retirement"
  | "property"
  | "vehicles"
  | "valuables"
  | "loans"
  | "nominees"
  | "documents"
  | "renewals"
  | "contacts"
  | "tax_gov"
  | "digital_legacy"
  | "checklist"
  | "instructions"
  | "settings"
  | "post_office"
  | "succession";

export interface SlideData {
  title: string;
  subtitle?: string;
  // Slide 1: What is this?
  conceptTitle: string;
  conceptDesc: string;
  conceptPoints?: string[];
  // Slide 2: Why need to know?
  whyMatters: string;
  whyMattersPoints?: string[];
  // Slide 3: What info is available?
  infoHighlights: { label: string; value: string; hint?: string }[];
  // Slide 4: What should family do?
  actionSteps: { stepNumber: number; title: string; description: string }[];
  // Slide 5: Important documents
  documents: { name: string; location: string; available: boolean; type?: string }[];
  // Slide 6: Important contacts
  contacts: { institution: string; purpose: string; phone: string; email?: string; website?: string }[];
  // Slide 7: Family checklist
  checklist: { id: string; text: string; completed: boolean }[];
}

export interface BankAccount {
  id: string;
  bankName: string;
  accountType: "Savings" | "Current" | "Salary" | "HUF";
  last4: string;
  holderName: string;
  branch: string;
  ifsc?: string;
  nominee: string;
  nomineeStatus: "recorded" | "needs_verification" | "missing";
  approxBalance: string;
  lastUpdated: string;
  linkedDebitCardLast4?: string;
  documents: string[];
  contact: {
    phone: string;
    email: string;
    website: string;
    branchManager?: string;
  };
  familyInstructions: string[];
  whatShouldFamilyDo: string[];
}

export interface CreditCard {
  id: string;
  bank: string;
  cardName: string;
  cardType: "Visa" | "Mastercard" | "RuPay" | "Amex";
  last4: string;
  billingDate: string;
  paymentDueDate: string;
  outstandingAmount: string;
  autoPayStatus: "Active" | "Not Enabled";
  linkedBankAccount: string;
  rewardPoints: string;
  familyInstruction: string;
  emergencySteps: string[];
}

export interface FixedDeposit {
  id: string;
  bank: string;
  fdNumberLast4: string;
  principalAmount: string;
  maturityAmount: string;
  interestRate: string;
  maturityDate: string;
  payoutFrequency: "At Maturity (Cumulative)" | "Quarterly" | "Monthly";
  nominee: string;
  linkedSavingsAccount: string;
  familyInstruction: string;
}

export interface InsurancePolicy {
  id: string;
  category: "life" | "health" | "motor" | "other";
  categoryLabel: string;
  provider: string;
  policyName: string;
  policyNumber: string;
  insuredPerson: string;
  sumAssured: string;
  premiumAmount: string;
  premiumFrequency: "Annual" | "Half-Yearly" | "Monthly";
  renewalDate: string;
  nominee: string;
  tpaCashlessHospitalGuide?: string[];
  claimInstructions: string[];
  contact: {
    phone: string;
    email: string;
    website: string;
    tpaHelpDesk?: string;
  };
  documents: string[];
  physicalLocation: string;
}

export interface Investment {
  id: string;
  category: "mutual_fund" | "stocks_demat" | "bonds" | "other";
  categoryLabel: string;
  platformOrBroker: string;
  accountOrFolioNumber: string;
  holdingSummary: string;
  approxValue: string;
  nominee: string;
  nomineeStatus: "recorded" | "needs_verification" | "missing";
  documents: string[];
  howToClaim: string[];
  contact: {
    phone: string;
    website: string;
  };
}

export interface RetirementAccount {
  id: string;
  type: "NPS" | "EPF" | "PPF" | "APY";
  name: string;
  referenceNumber: string;
  institutionOrPOP: string;
  accountStatus: "Active" | "Matured" | "Dormant";
  nominee: string;
  approxValue: string;
  documents: string[];
  claimInstructions: string[];
  contact: {
    phone: string;
    email: string;
    website: string;
  };
  familyInstructions: string[];
}

export interface PropertyAsset {
  id: string;
  type: "Apartment" | "Independent House" | "Plot" | "Agricultural Land";
  name: string;
  address: string;
  ownership: string;
  loanStatus: "No Loan / Fully Paid" | "Active Home Loan";
  documentsLocation: string;
  nomineeOrLegalNotes: string;
  contact: string;
}

export interface Vehicle {
  id: string;
  vehicleModel: string;
  type: "Car" | "Two-Wheeler";
  registrationNumber: string;
  insuranceProvider: string;
  insurancePolicyNumber: string;
  insuranceExpiry: string;
  loanStatus: "Paid Off" | "Active Loan";
  rcBookLocation: string;
  instructions: string[];
  emergencyRSA: string;
}

export interface Valuable {
  id: string;
  item: string;
  description: string;
  approxValue: string;
  storageLocationDesc: string;
  ownership: string;
  supportingDocs: string;
}

export interface LoanLiability {
  id: string;
  loanType: string;
  institution: string;
  accountNumberLast4: string;
  outstandingAmount: string;
  emi: string;
  dueDate: string;
  tenureRemaining: string;
  priority: "immediate" | "important" | "routine";
  insuranceCovered: boolean;
  documents: string;
  contact: {
    phone: string;
    email: string;
  };
  familyAction: string;
}

export interface NomineeRecord {
  id: string;
  assetCategory: string;
  assetName: string;
  nomineeName: string;
  relationship: string;
  status: "recorded" | "needs_verification" | "missing";
  sharePercentage?: string;
  verifiedDate?: string;
  actionRequired?: string;
}

export interface FamilyDocument {
  id: string;
  category:
    | "identity"
    | "bank"
    | "insurance"
    | "investments"
    | "retirement"
    | "property"
    | "vehicle"
    | "tax"
    | "legal"
    | "medical"
    | "other";
  documentName: string;
  relatedAsset: string;
  originalLocation: string;
  digitalBackupExists: boolean;
  lastUpdated: string;
  previewUrl?: string;
  expiryDate?: string;
  isDigiLockerVerified?: boolean;
  encryptedBlob?: string;
}

export interface RenewalPayment {
  id: string;
  title: string;
  category: string;
  dueDate: string;
  amount: string;
  paymentMethod: string;
  status: "due_soon" | "upcoming" | "completed";
  consequenceIfMissed: string;
  payInstructions: string;
}

export interface OfficialContact {
  id: string;
  category:
    | "bank"
    | "insurance"
    | "investments"
    | "government"
    | "tax"
    | "legal"
    | "emergency"
    | "family"
    | "advisor";
  organization: string;
  purpose: string;
  phone: string;
  email?: string;
  website?: string;
  notes?: string;
}

export interface TaxGovAccount {
  id: string;
  name: string;
  portal: string;
  identifierMasked: string;
  purpose: string;
  whereIsDocument: string;
  instructions: string[];
}

export interface DigitalAccountGuide {
  id: string;
  accountCategory: string;
  accountName: string;
  identifierMasked: string;
  legacyFeature: string;
  instruction: string;
}

export interface MasterChecklistItem {
  id: string;
  category: "financial" | "protection" | "assets" | "legal" | "digital";
  text: string;
  completed: boolean;
  notes?: string;
}

export interface EmergencyScenario {
  id: string;
  title: string;
  subtitle: string;
  iconName: string;
  badge: string;
  urgentGuidance: string;
  steps: {
    stepNumber: number;
    title: string;
    detail: string;
    completed?: boolean;
  }[];
  criticalContactsToCall: { name: string; phone: string; role: string }[];
  keyDocumentsRequired: string[];
}

export interface FamilyMember {
  id: string;
  name: string;
  relation: string;
  phone: string;
  email: string;
  isPrimaryContact: boolean;
  isEmergencyContact: boolean;
  notes: string;
  // Security & Verification for Family Access
  isEligibleForAccess?: boolean;
  aadhaarHash?: string;
  panNumber?: string;
  dateOfBirth?: string;
}

export interface ImportantInstructions {
  personalMessage: string;
  trustedAdvisors: { name: string; role: string; phone: string }[];
  funeralRitesWishes: string;
  willDetails: {
    exists: boolean;
    registered: boolean;
    location: string;
    executorName: string;
    lawyerContact: string;
  };
}

export interface FamilyAccessQuestion {
  id: string;
  questionText: string;       // e.g. "What is Priya's mobile number?"
  answerHash: string;         // SHA-256 of normalized (lowercase, trimmed) answer
  hint?: string;              // e.g. "10-digit number, no spaces"
  category: "mobile" | "email" | "pan" | "aadhaar" | "dob" | "pincode" | "custom";
  categoryLabel: string;      // e.g. "Mobile Number"
}

export interface FamilyRegistryItem {
  familyId: string;
  familyName: string;
  ownerName: string;
  ownerPhoneMasked: string;
  createdAt: string;
  isEncrypted: boolean;
}

export interface FamilyGuideData {
  meta: {
    familyId?: string;
    familyName?: string;
    lastUpdated: string;
    nextReview: string;
    informationOwner: string;
    version: string;
    // Owner Security Details for Family Access Verification
    ownerPhone?: string;
    ownerPan?: string;
    ownerAadhaarHash?: string;
    ownerEmail?: string;
  };
  familyMembers: FamilyMember[];
  bankAccounts: BankAccount[];
  creditCards: CreditCard[];
  fixedDeposits: FixedDeposit[];
  insurancePolicies: InsurancePolicy[];
  investments: Investment[];
  retirementAccounts: RetirementAccount[];
  properties: PropertyAsset[];
  vehicles: Vehicle[];
  valuables: Valuable[];
  loans: LoanLiability[];
  nominees: NomineeRecord[];
  documents: FamilyDocument[];
  renewals: RenewalPayment[];
  contacts: OfficialContact[];
  taxGovAccounts: TaxGovAccount[];
  digitalLegacy: DigitalAccountGuide[];
  masterChecklist: MasterChecklistItem[];
  emergencyScenarios: EmergencyScenario[];
  instructions: ImportantInstructions;
  familyAccessQuestions: FamilyAccessQuestion[];
  postOfficeSchemes?: PostOfficeScheme[];
  successionDetails?: SuccessionDetails;
}

export interface PostOfficeScheme {
  id: string;
  schemeName: string;
  schemeCode: string;
  accountOrCertNumber: string;
  postOfficeBranch: string;
  depositAmount: string;
  interestRate: string;
  maturityDate: string;
  nominee: string;
  nomineeStatus: "recorded" | "needs_verification" | "missing";
  taxBenefit: string;
  passbookLocation: string;
  beneficiaryName: string;
}

export interface LegalHeir {
  id: string;
  name: string;
  relation: string;
  category: "Class I Legal Heir" | "Class II Legal Heir" | "Agnate / Cognate";
  sharePercentage?: string;
  notes?: string;
}

export interface SuccessionDetails {
  willDetails: {
    hasWill: boolean;
    isRegistered: boolean;
    registrationNumber?: string;
    subRegistrarOffice?: string;
    registrationDate?: string;
    advocateName: string;
    advocatePhone: string;
    originalLocation: string;
    witnesses?: string[];
  };
  executor: {
    name: string;
    relationship: string;
    phone: string;
    email: string;
    address: string;
  };
  legalHeirs: LegalHeir[];
  letterToFamily: {
    title: string;
    content: string;
    lastUpdated: string;
  };
  funeralWishes: {
    organDonation: boolean;
    preferredRites: string;
    specialInstructions: string;
  };
}


