import { FamilyGuideData } from "../types";

export const initialFamilyData: FamilyGuideData = {
  meta: {
    familyId: "FAM-SHARMA-8821",
    familyName: "Sharma Family",
    lastUpdated: "06 Sep 2026",
    nextReview: "06 Mar 2027",
    informationOwner: "Rajesh Sharma (Family Head)",
    version: "2.4.0",
    ownerPhone: "9876543210",
    ownerPan: "ABCDE1234F",
    ownerAadhaarHash: "dummyhash1",
    ownerEmail: "rajesh.sharma@example.com"
  },
  familyMembers: [
    {
      id: "fm-1",
      name: "Rajesh Sharma",
      relation: "Self / Account Holder",
      phone: "+91 98765 43210",
      email: "rajesh.sharma@example.com",
      isPrimaryContact: true,
      isEmergencyContact: false,
      notes: "Primary earner and author of this family guide.",
      isEligibleForAccess: true,
      aadhaarHash: "dummyhash2",
      panNumber: "ABCDE1234F"
    },
    {
      id: "fm-2",
      name: "Priya Sharma",
      relation: "Spouse / Primary Nominee",
      phone: "+91 98765 43211",
      email: "priya.sharma@example.com",
      isPrimaryContact: true,
      isEmergencyContact: true,
      notes: "Primary nominee on all bank accounts, demat, and life insurance. Joint holder on SBI account and locker.",
      isEligibleForAccess: true,
      aadhaarHash: "dummyhash2",
      panNumber: "XYZPS5678Q"
    },
    {
      id: "fm-3",
      name: "Rohan Sharma",
      relation: "Son (Adult - Working)",
      phone: "+91 98765 43212",
      email: "rohan.sharma@example.com",
      isPrimaryContact: false,
      isEmergencyContact: true,
      notes: "Secondary nominee on SBI savings account. Has backup digital instructions.",
      isEligibleForAccess: true,
      aadhaarHash: "dummyhash2",
      panNumber: "KLMNO9012R"
    },
    {
      id: "fm-4",
      name: "Ananya Sharma",
      relation: "Daughter (College Student)",
      phone: "+91 98765 43213",
      email: "ananya.sharma@example.com",
      isPrimaryContact: false,
      isEmergencyContact: false,
      notes: "Beneficiary in education fund and ancestral property inheritance.",
      isEligibleForAccess: true,
      aadhaarHash: "dummyhash2",
      panNumber: "PQRST3456S"
    },
    {
      id: "fm-5",
      name: "Dr. K. V. Sharma",
      relation: "Father / Senior Citizen",
      phone: "+91 98765 43214",
      email: "kv.sharma@example.com",
      isPrimaryContact: false,
      isEmergencyContact: false,
      notes: "Resides in ancestral house Mysore. Covered under senior citizen health add-on.",
      isEligibleForAccess: true,
      aadhaarHash: "dummyhash2",
      panNumber: "UVWXY7890T"
    }
  ],
  bankAccounts: [
    {
      id: "ba-1",
      bankName: "HDFC Bank",
      accountType: "Salary",
      last4: "4821",
      holderName: "Rajesh Sharma",
      branch: "Indiranagar 100ft Road Branch, Bengaluru",
      ifsc: "HDFC0000128",
      nominee: "Priya Sharma (Spouse - 100%)",
      nomineeStatus: "recorded",
      approxBalance: "₹ 4,85,000",
      lastUpdated: "01 Sep 2026",
      linkedDebitCardLast4: "9012",
      documents: ["Passbook Front Page", "Cancelled Cheque", "6-Month Bank Statement PDF"],
      contact: {
        phone: "1800 202 6161 (24x7 Toll-Free)",
        email: "support@hdfcbank.com",
        website: "https://www.hdfcbank.com",
        branchManager: "Mr. Arvind Rao (Branch RM) - +91 98450 11223"
      },
      familyInstructions: [
        "This is the main salary account where monthly salary is credited on the last working day.",
        "Home loan EMI (₹ 48,200) and electricity/water bills are auto-debited on the 5th.",
        "In an emergency, Priya can contact the branch RM Mr. Arvind Rao who knows the family."
      ],
      whatShouldFamilyDo: [
        "Check account statements to verify monthly automated debits.",
        "Notify the branch RM if salary needs to be held or redirected.",
        "Cheque books are in the Master Bedroom study desk (Top locked drawer).",
        "If the account holder is unavailable, present the nominee proof or death certificate along with Form DA-2 for quick claim settlement."
      ]
    },
    {
      id: "ba-2",
      bankName: "State Bank of India (SBI)",
      accountType: "Savings",
      last4: "7390",
      holderName: "Rajesh Sharma & Priya Sharma (Joint - Either or Survivor)",
      branch: "MG Road Main Branch, Bengaluru",
      ifsc: "SBIN0000813",
      nominee: "Rohan Sharma (Son - 100%)",
      nomineeStatus: "recorded",
      approxBalance: "₹ 2,20,000",
      lastUpdated: "28 Aug 2026",
      linkedDebitCardLast4: "3411",
      documents: ["SBI Joint Passbook", "Joint Mandate Copy"],
      contact: {
        phone: "1800 1234 / 1800 2100 (24x7 Toll-Free)",
        email: "customercare@sbi.co.in",
        website: "https://www.onlinesbi.sbi",
        branchManager: "Customer Service Desk - 080-25584000"
      },
      familyInstructions: [
        "This is a joint account operated on 'Either or Survivor' basis.",
        "Priya can directly operate this account, withdraw funds, and sign cheques without waiting for succession certificates.",
        "Govt subsidies and PPF deposits are linked directly to this account."
      ],
      whatShouldFamilyDo: [
        "Priya can use her own SBI debit card (...3411) or signature to withdraw funds immediately.",
        "No closure or transmission is needed during emergency because survivor rights apply automatically.",
        "Maintain the minimum monthly average balance of ₹ 3,000."
      ]
    },
    {
      id: "ba-3",
      bankName: "ICICI Bank",
      accountType: "Savings",
      last4: "1105",
      holderName: "Rajesh Sharma",
      branch: "Koramangala 4th Block, Bengaluru",
      ifsc: "ICIC0000002",
      nominee: "Priya Sharma (Spouse)",
      nomineeStatus: "recorded",
      approxBalance: "₹ 95,000",
      lastUpdated: "15 Aug 2026",
      linkedDebitCardLast4: "6740",
      documents: ["Welcome Letter", "Recent e-Statement"],
      contact: {
        phone: "1800 1080 (Toll Free)",
        email: "customer.care@icicibank.com",
        website: "https://www.icicibank.com"
      },
      familyInstructions: [
        "Used for miscellaneous online shopping and college fee prep for Ananya.",
        "Can be accessed for immediate petty hospital expenses if needed."
      ],
      whatShouldFamilyDo: [
        "Check pending card dues or scheduled transfers.",
        "In case of claim, submit ICICI Deceased Claim / Nominee Form along with KYC documents at Koramangala branch."
      ]
    }
  ],
  creditCards: [
    {
      id: "cc-1",
      bank: "HDFC Bank",
      cardName: "HDFC Regalia Gold Credit Card",
      cardType: "Visa",
      last4: "3092",
      billingDate: "18th of every month",
      paymentDueDate: "7th of next month",
      outstandingAmount: "₹ 18,450",
      autoPayStatus: "Active",
      linkedBankAccount: "HDFC Salary Account (...4821)",
      rewardPoints: "42,500 Reward Points (approx ₹ 21,000 value)",
      familyInstruction: "Auto-debit is enabled for the total amount due from HDFC account 4821. No manual payment is required unless the account balance is low.",
      emergencySteps: [
        "Call HDFC credit card 24x7 cancellation helpline 1800 266 4332 to block the card in case of loss.",
        "If the cardholder is hospitalized or unavailable, ensure sufficient balance remains in HDFC (...4821) before the 7th to avoid steep finance charges.",
        "To redeem accumulated rewards, login to SmartBuy portal or contact the customer care number on the back of the card.",
        "NEVER share card CVV, OTP or internet banking passwords with anyone asking on phone calls."
      ]
    },
    {
      id: "cc-2",
      bank: "ICICI Bank",
      cardName: "Amazon Pay ICICI Credit Card",
      cardType: "Visa",
      last4: "8814",
      billingDate: "12th of every month",
      paymentDueDate: "1st of next month",
      outstandingAmount: "₹ 6,200",
      autoPayStatus: "Active",
      linkedBankAccount: "ICICI Account (...1105)",
      rewardPoints: "Direct Amazon Pay cashback credited monthly",
      familyInstruction: "Used for Amazon groceries and household subscriptions. Total due is automatically deducted from ICICI account on the 1st.",
      emergencySteps: [
        "Subscriptions linked: Netflix, Amazon Prime, Milk basket.",
        "In an emergency, if cards need to be frozen, open iMobile app or call 1800 1080 and request temporary freeze."
      ]
    },
    {
      id: "cc-3",
      bank: "State Bank of India",
      cardName: "SBI SimplyCLICK Card",
      cardType: "Visa",
      last4: "4520",
      billingDate: "25th of every month",
      paymentDueDate: "15th of next month",
      outstandingAmount: "₹ 0 (Zero balance)",
      autoPayStatus: "Not Enabled",
      linkedBankAccount: "Manual payment via UPI / Netbanking",
      rewardPoints: "3,100 Points",
      familyInstruction: "Kept as emergency backup card. Currently zero balance and rarely used. Can be closed if no longer needed.",
      emergencySteps: [
        "Call 1860 180 1290 or SMS 'BLOCK 4520' to 5676791 if card is misplaced."
      ]
    }
  ],
  fixedDeposits: [
    {
      id: "fd-1",
      bank: "State Bank of India",
      fdNumberLast4: "9921",
      principalAmount: "₹ 5,00,000",
      maturityAmount: "₹ 6,42,000",
      interestRate: "7.10% p.a.",
      maturityDate: "14 Nov 2027",
      payoutFrequency: "At Maturity (Cumulative)",
      nominee: "Priya Sharma (Spouse)",
      linkedSavingsAccount: "SBI Savings (...7390)",
      familyInstruction: "Tax Saver 5-year lock-in deposit. Cannot be liquidated prematurely unless in legal settlement. Nominee can claim directly upon submitting maturity advice."
    },
    {
      id: "fd-2",
      bank: "HDFC Bank",
      fdNumberLast4: "3310",
      principalAmount: "₹ 3,50,000",
      maturityAmount: "₹ 3,74,500",
      interestRate: "7.00% p.a.",
      maturityDate: "10 Jan 2027",
      payoutFrequency: "At Maturity (Cumulative)",
      nominee: "Rohan Sharma (Son)",
      linkedSavingsAccount: "HDFC Salary (...4821)",
      familyInstruction: "Short-term emergency reserve deposit. Can be prematurely closed online via HDFC netbanking or at branch with single signature if urgent cash is required."
    }
  ],
  insurancePolicies: [
    {
      id: "ins-1",
      category: "life",
      categoryLabel: "Pure Term Life Insurance",
      provider: "HDFC Life Insurance",
      policyName: "HDFC Life Click 2 Protect Super (Term Plan)",
      policyNumber: "PP-08492019",
      insuredPerson: "Rajesh Sharma",
      sumAssured: "₹ 1,50,00,000 (1.5 Crore)",
      premiumAmount: "₹ 22,400",
      premiumFrequency: "Annual",
      renewalDate: "18 Oct 2026",
      nominee: "Priya Sharma (Spouse - 100%)",
      claimInstructions: [
        "1. In the event of unfortunate death, immediately call HDFC Life Claims toll-free 1800 227 227.",
        "2. Obtain 5-10 official copies of Death Certificate issued by the Municipal Corporation.",
        "3. Locate Original Policy Bond in physical Folder #2 (Insurance) in the bedroom safe.",
        "4. Download and fill Claim Form (Form 101) available at hdfclife.com or visit Indiranagar HDFC Life branch.",
        "5. Attach nominee's bank passbook copy, cancelled cheque, Aadhaar, and PAN for direct NEFT settlement.",
        "6. As per IRDAI Section 45, clean death claims older than 3 years must be settled within 30 days without contestability."
      ],
      contact: {
        phone: "1800 266 9777 / 1800 227 227",
        email: "claims@hdfclife.com",
        website: "https://www.hdfclife.com/claims"
      },
      documents: ["Original Policy Bond", "First Premium Receipt", "Nominee Endorsement Certificate"],
      physicalLocation: "Master bedroom safe, blue ring binder labeled 'Insurance', Sleeves #3-5"
    },
    {
      id: "ins-2",
      category: "life",
      categoryLabel: "Endowment Life Plan",
      provider: "Life Insurance Corporation of India (LIC)",
      policyName: "LIC New Jeevan Anand (Table 815)",
      policyNumber: "369284102",
      insuredPerson: "Rajesh Sharma",
      sumAssured: "₹ 15,00,000 + Accrued Bonuses",
      premiumAmount: "₹ 41,200",
      premiumFrequency: "Annual",
      renewalDate: "24 Mar 2027",
      nominee: "Priya Sharma (Spouse)",
      claimInstructions: [
        "1. Contact servicing branch: LIC Branch 718, MG Road, Bengaluru.",
        "2. Agent of record: Mr. Suresh Nair (+91 94480 33445) who handles all policy servicing.",
        "3. Submit Original Policy Document, discharge voucher Form 3806, and death/maturity proof.",
        "4. Note: This policy provides financial protection during life plus lump-sum payout on maturity."
      ],
      contact: {
        phone: "022 6827 6827 / 1800 22 7717",
        email: "bo_718@licindia.com",
        website: "https://www.licindia.in"
      },
      documents: ["Original LIC Policy Bond", "Premium Paid Certificates for Tax"],
      physicalLocation: "Folder #2 (Insurance) in bedroom safe"
    },
    {
      id: "ins-3",
      category: "health",
      categoryLabel: "Family Health Insurance (Mediclaim)",
      provider: "Star Health and Allied Insurance",
      policyName: "Star Comprehensive Family Floater Policy",
      policyNumber: "P/141128/01/2026/004921",
      insuredPerson: "Rajesh Sharma, Priya Sharma, Rohan Sharma, Ananya Sharma",
      sumAssured: "₹ 25,00,000 + Unlimited Automatic Recharge",
      premiumAmount: "₹ 34,800",
      premiumFrequency: "Annual",
      renewalDate: "18 Sep 2026 (DUE IN 12 DAYS)",
      nominee: "Priya Sharma (Appointed Primary Claim Signatory)",
      tpaCashlessHospitalGuide: [
        "CRITICAL FOR MEDICAL EMERGENCY:",
        "1. Go to any Network Hospital (Manipal, Aster, Fortis, Apollo are all network hospitals in Bengaluru).",
        "2. Present the Star Health Digital Card or physical plastic card (found in Priya's wallet & Document folder).",
        "3. The hospital's Insurance / TPA Desk will initiate the pre-authorization form.",
        "4. For planned admission: Send request 48 hours prior. For emergency: Inform hospital TPA within 24 hours of admission.",
        "5. Call Star Health 24x7 Cashless Helpdesk: 1800 425 2255 / 1800 102 4477 with Policy No P/141128/01/2026/004921.",
        "6. Initial approval typically arrives within 2 hours; final discharge authorization takes 2-3 hours upon bill submission."
      ],
      claimInstructions: [
        "For Reimbursement (if non-network hospital):",
        "Collect all original bills, doctor discharge summary, lab reports, pharmacy invoices with doctor prescriptions.",
        "Submit claim online via Star Power App or post to Star Health Claims Hub within 15 days of discharge."
      ],
      contact: {
        phone: "1800 425 2255 / 1800 102 4477 (24x7 Toll Free)",
        email: "support@starhealth.in",
        website: "https://www.starhealth.in",
        tpaHelpDesk: "Star Health In-house TPA (No third party required)"
      },
      documents: ["Health E-Cards for all 4 members", "Current Policy Schedule", "Hospitalization Claim Handbook"],
      physicalLocation: "Folder #2 (Insurance) in bedroom safe & stored on Priya's mobile (Star Power app)"
    },
    {
      id: "ins-4",
      category: "motor",
      categoryLabel: "Motor Vehicle Comprehensive Insurance",
      provider: "ICICI Lombard General Insurance",
      policyName: "Comprehensive Private Car Policy (Zero Depreciation)",
      policyNumber: "3001/20491823/00/000",
      insuredPerson: "Rajesh Sharma (Vehicle: Honda City KA 03 MX 4920)",
      sumAssured: "IDV: ₹ 11,20,000",
      premiumAmount: "₹ 16,500",
      premiumFrequency: "Annual",
      renewalDate: "02 Dec 2026",
      nominee: "Priya Sharma",
      claimInstructions: [
        "1. In case of road accident, immediately call 24x7 RSA (Roadside Assistance): 1800 2666.",
        "2. Do not move vehicle if major damage occurs; take photos and video of the spot.",
        "3. Tow truck will take vehicle to nearest authorized Honda service center (Dakshin Honda).",
        "4. Survey and cashless repair will be coordinated directly by ICICI Lombard surveyor."
      ],
      contact: {
        phone: "1800 2666 (Toll Free)",
        email: "customersupport@icicilombard.com",
        website: "https://www.icicilombard.com"
      },
      documents: ["Policy Certificate", "Pollution Under Control (PUC)", "RC Book Copy"],
      physicalLocation: "Glove compartment of Honda City & duplicate in Folder #4 (Vehicles)"
    }
  ],
  investments: [
    {
      id: "inv-1",
      category: "mutual_fund",
      categoryLabel: "Mutual Funds (SIPs & Equity)",
      platformOrBroker: "CAMS / KFintech Consolidated Portfolio (Tracked via Zerodha Coin & Kuvera)",
      accountOrFolioNumber: "Multiple Folios (Linked to PAN: ABCDE1234F)",
      holdingSummary: "Nifty 50 Index Fund, Parag Parikh Flexi Cap, SBI Small Cap, HDFC Mid-Cap Opportunities",
      approxValue: "₹ 38,50,000",
      nominee: "Priya Sharma (100% on all folios)",
      nomineeStatus: "recorded",
      documents: ["Consolidated Account Statement (CAS from CAMS/KFintech)", "SIP Mandate Acknowledgements"],
      howToClaim: [
        "1. Download the latest monthly Consolidated Account Statement (CAS) using PAN ABCDE1234F from camsonline.com.",
        "2. All fund units are held in mutual fund folios with Priya recorded as registered nominee.",
        "3. In case of transmission, submit CAMS 'Transmission Form T3' along with attested death certificate and nominee KYC.",
        "4. Units will be transferred directly to Priya's name without selling or breaking compounding growth."
      ],
      contact: {
        phone: "CAMS Helpline: 1800 419 2267 / KFintech: 1800 309 4001",
        website: "https://www.camsonline.com"
      }
    },
    {
      id: "inv-2",
      category: "stocks_demat",
      categoryLabel: "Direct Stocks & Demat Account",
      platformOrBroker: "Zerodha Broking Limited (CDSL Depository)",
      accountOrFolioNumber: "Client ID: 12081600... / BO ID: 1208160094821034",
      holdingSummary: "Bluechip equities (TCS, Infosys, Reliance, L&T, HDFC Bank, Titan)",
      approxValue: "₹ 26,00,000",
      nominee: "Priya Sharma (100% nominee in CDSL records)",
      nomineeStatus: "recorded",
      documents: ["Zerodha Client Master Report (CMR)", "Holding Statement PDF"],
      howToClaim: [
        "1. The stocks are held in dematerialized electronic form with CDSL (Central Depository Services Ltd).",
        "2. Zerodha support portal has a dedicated 'Transmission of Shares' process.",
        "3. Priya will need to open a demat account and submit Form 7 (Transmission request form).",
        "4. Shares will be credited directly to Priya's demat account."
      ],
      contact: {
        phone: "080 4718 1888 / 080 7158 8000",
        website: "https://support.zerodha.com"
      }
    },
    {
      id: "inv-3",
      category: "bonds",
      categoryLabel: "Sovereign Gold Bonds (SGB)",
      platformOrBroker: "Reserve Bank of India (Held in Demat via Zerodha)",
      accountOrFolioNumber: "SGB 2023-24 Series I & Series III (50 Grams Gold)",
      holdingSummary: "Backed by Govt of India, earns 2.5% semi-annual interest credited to HDFC bank account.",
      approxValue: "₹ 4,10,000",
      nominee: "Priya Sharma",
      nomineeStatus: "recorded",
      documents: ["RBI SGB Holding Certificate", "Allotment Advice"],
      howToClaim: [
        "Held within the Zerodha Demat account. Follow standard Demat transmission to transfer the gold bond units."
      ],
      contact: {
        phone: "RBI SGB Cell / CDSL Support",
        website: "https://www.rbi.org.in"
      }
    }
  ],
  retirementAccounts: [
    {
      id: "ret-1",
      type: "NPS",
      name: "National Pension System (Tier 1)",
      referenceNumber: "PRAN: 110049281045",
      institutionOrPOP: "NSDL CRA / Protean (eNPS)",
      accountStatus: "Active",
      nominee: "Priya Sharma (100% Nominee)",
      approxValue: "₹ 19,80,000",
      documents: ["PRAN Card Copy", "Latest e-PRAN Transaction Statement"],
      claimInstructions: [
        "1. In the event of death of subscriber before 60 years, 100% of accumulated pension wealth can be withdrawn as lump sum by nominee, or annuity can be purchased.",
        "2. Nominee submits Withdrawal Form (Form 303) along with death certificate, PRAN card, and nominee bank KYC to Point of Presence (POP) or directly to Protean CRA.",
        "3. Claims are processed directly via CRA portal cra-nsdl.com."
      ],
      contact: {
        phone: "022 2499 3499 / 1800 222 080",
        email: "cra@proteantech.in",
        website: "https://npscra.nsdl.co.in"
      },
      familyInstructions: [
        "Annual contribution of ₹ 50,000 is made every February for 80CCD(1B) tax saving."
      ]
    },
    {
      id: "ret-2",
      type: "EPF",
      name: "Employees' Provident Fund & Pension Scheme (EPFO)",
      referenceNumber: "Universal Account Number (UAN): 100948201948",
      institutionOrPOP: "EPFO Regional Office Bengaluru (KR Puram)",
      accountStatus: "Active",
      nominee: "Priya Sharma (e-Nomination registered on Unified Member Portal)",
      approxValue: "₹ 32,40,000",
      documents: ["UAN Card", "EPF Passbook PDF", "e-Nomination Acknowledgement Slip"],
      claimInstructions: [
        "1. E-Nomination is active and verified on EPFO portal with Priya as 100% nominee.",
        "2. Nominee can claim settlement using EPFO Form 20 (EPF settlement) and Form 10D (Monthly Widow Pension Scheme EPS 95).",
        "3. Claim can be submitted online via EPFO Member Portal or through the HR / Payroll department of employer."
      ],
      contact: {
        phone: "1800 118 005 (EPFO Toll-free)",
        email: "employeefeedback@epfindia.gov.in",
        website: "https://unifiedportal-mem.epfindia.gov.in"
      },
      familyInstructions: [
        "Contains both Provident Fund lump-sum and lifetime monthly family pension for Priya."
      ]
    },
    {
      id: "ret-3",
      type: "PPF",
      name: "Public Provident Fund (15-Year Scheme)",
      referenceNumber: "PPF Account: 30194820194",
      institutionOrPOP: "State Bank of India (MG Road Branch)",
      accountStatus: "Active",
      nominee: "Priya Sharma (Form E Nomination filed)",
      approxValue: "₹ 14,50,000",
      documents: ["PPF Passbook", "Nomination Form E Receipt"],
      claimInstructions: [
        "1. Nominee submits Form G (Claim form for PPF upon demise of subscriber) to the SBI branch.",
        "2. Even if 15 years are not completed, the account can be closed and total tax-free balance disbursed to nominee."
      ],
      contact: {
        phone: "1800 1234 (SBI Helpline)",
        email: "customercare@sbi.co.in",
        website: "https://www.onlinesbi.sbi"
      },
      familyInstructions: [
        "₹ 1,50,000 is deposited annually in April to maximize compounding interest."
      ]
    }
  ],
  properties: [
    {
      id: "prop-1",
      type: "Apartment",
      name: "Flat 402, Prestige Palms (Family Primary Residence)",
      address: "ECC Road, Whitefield, Bengaluru - 560066",
      ownership: "Jointly Owned: Rajesh Sharma (50%) & Priya Sharma (50%)",
      loanStatus: "Active Home Loan",
      documentsLocation: "Original Sale Deed & Parent Deeds are held in safe custody with HDFC Bank against Home Loan. Scanned certified true copies in Folder #5 (Property) in safe.",
      nomineeOrLegalNotes: "Joint ownership with survivorship clause registered in Sale Deed. Property tax (BBMP e-Khata) is up to date under PID 084-W0219-44.",
      contact: "Prestige Palms Residents Welfare Association Office: 080 4123 9081"
    },
    {
      id: "prop-2",
      type: "Independent House",
      name: "Ancestral Villa & Garden",
      address: "24, Gokulam 3rd Stage, Mysuru - 570002",
      ownership: "Sole Ownership: Rajesh Sharma (Inherited through registered family settlement deed)",
      loanStatus: "No Loan / Fully Paid",
      documentsLocation: "Original Partition Deed, Katha Certificate & Encumbrance Certificate (EC) in Bank Locker #142 at SBI MG Road Branch.",
      nomineeOrLegalNotes: "Mentioned in Registered Will (2024) to be bequeathed to Priya for lifetime and subsequently to Rohan and Ananya.",
      contact: "Local Caretaker: Mr. Manjunath (+91 94801 22334)"
    }
  ],
  vehicles: [
    {
      id: "veh-1",
      vehicleModel: "Honda City 1.5L ZX (Sedan)",
      type: "Car",
      registrationNumber: "KA 03 MX 4920",
      insuranceProvider: "ICICI Lombard (Comprehensive)",
      insurancePolicyNumber: "3001/20491823/00/000",
      insuranceExpiry: "02 Dec 2026",
      loanStatus: "Active Loan",
      rcBookLocation: "Original Smart Card RC in Car Glove Box (Pouch #1); duplicate copy in Folder #4 (Vehicles).",
      emergencyRSA: "1800 2666 (ICICI Lombard Roadside Assistance 24x7) / Dakshin Honda: 080 2550 1122",
      instructions: [
        "Spare keys are in the master bedroom key box on top shelf.",
        "Serviced every 10,000 km at Dakshin Honda, Hosur Road."
      ]
    },
    {
      id: "veh-2",
      vehicleModel: "Ather 450X Electric Scooter",
      type: "Two-Wheeler",
      registrationNumber: "KA 03 JZ 1190",
      insuranceProvider: "GoDigit General Insurance",
      insurancePolicyNumber: "D091840291",
      insuranceExpiry: "15 Jan 2027",
      loanStatus: "Paid Off",
      rcBookLocation: "Under-seat storage pouch and digital copy on DigiLocker.",
      emergencyRSA: "Ather Roadside Assistance: 080 6646 3333",
      instructions: [
        "Home charging pod installed in basement parking slot B-42."
      ]
    }
  ],
  valuables: [
    {
      id: "val-1",
      item: "Family Gold Jewelry & Traditional Ornaments (approx 350 grams)",
      description: "Bridal sets, ancestral bangles, necklace, gold coins kept for children's weddings.",
      approxValue: "₹ 26,50,000 (Valued at current gold rates)",
      storageLocationDesc: "Stored in Bank Locker #142, State Bank of India, MG Road Branch. Locker is in joint names of Rajesh Sharma & Priya Sharma.",
      ownership: "Joint / Family asset",
      supportingDocs: "Locker agreement copy and certified jewelry valuation report in safe Folder #6."
    },
    {
      id: "val-2",
      item: "Silver Artifacts & Puja Vessels (approx 4 kg)",
      description: "Traditional silver lamps, puja plates, and heirloom silver gifts.",
      approxValue: "₹ 3,40,000",
      storageLocationDesc: "Master bedroom wardrobe, lower locked compartment (Key with Priya).",
      ownership: "Family Heirloom",
      supportingDocs: "Invoices in Folder #6 (Valuables)."
    }
  ],
  loans: [
    {
      id: "loan-1",
      loanType: "Home Loan (Prestige Palms Flat 402)",
      institution: "HDFC Bank Home Loans (formerly HDFC Ltd)",
      accountNumberLast4: "4891",
      outstandingAmount: "₹ 34,20,000",
      emi: "₹ 48,200 per month",
      dueDate: "5th of every month",
      tenureRemaining: "8 years 4 months (Interest rate: 8.55% floating)",
      priority: "immediate",
      insuranceCovered: true,
      documents: "Loan Sanction Letter, Home Loan Protect Life Insurance Policy in Folder #5",
      contact: {
        phone: "1800 210 0018 / Indiranagar Home Loan Branch",
        email: "homeloansupport@hdfcbank.com"
      },
      familyAction: "IMPORTANT: This loan is protected with 'HDFC Life Home Loan Protection Plan'. In the event of borrower's death, the insurance policy pays off the entire remaining loan balance directly to the bank. The family DOES NOT need to panic about mortgage payments. Contact the loan officer immediately with the insurance certificate to clear the title deeds."
    },
    {
      id: "loan-2",
      loanType: "Car Loan (Honda City)",
      institution: "Kotak Mahindra Prime Ltd",
      accountNumberLast4: "2290",
      outstandingAmount: "₹ 2,40,000",
      emi: "₹ 14,800 per month",
      dueDate: "10th of every month",
      tenureRemaining: "17 months",
      priority: "important",
      insuranceCovered: false,
      documents: "Loan repayment schedule and agreement in Folder #4",
      contact: {
        phone: "1800 209 9191",
        email: "service.carfinance@kotak.com"
      },
      familyAction: "Auto-debited from HDFC Bank (...4821). If needed, this can be foreclosed using emergency savings with zero foreclosure penalty."
    }
  ],
  nominees: [
    {
      id: "nom-1",
      assetCategory: "Life Insurance",
      assetName: "HDFC Life Click 2 Protect (1.5 Cr)",
      nomineeName: "Priya Sharma",
      relationship: "Spouse",
      status: "recorded",
      sharePercentage: "100%",
      verifiedDate: "Aug 2026",
      actionRequired: "None - Verified"
    },
    {
      id: "nom-2",
      assetCategory: "Life Insurance",
      assetName: "LIC New Jeevan Anand (15 Lakh)",
      nomineeName: "Priya Sharma",
      relationship: "Spouse",
      status: "recorded",
      sharePercentage: "100%",
      verifiedDate: "Aug 2026",
      actionRequired: "None - Verified"
    },
    {
      id: "nom-3",
      assetCategory: "Bank Accounts",
      assetName: "HDFC Salary Account (...4821)",
      nomineeName: "Priya Sharma",
      relationship: "Spouse",
      status: "recorded",
      sharePercentage: "100%",
      verifiedDate: "Jul 2026",
      actionRequired: "None - Form DA-1 confirmed"
    },
    {
      id: "nom-4",
      assetCategory: "Bank Accounts",
      assetName: "SBI Joint Savings (...7390)",
      nomineeName: "Rohan Sharma",
      relationship: "Son",
      status: "recorded",
      sharePercentage: "100%",
      verifiedDate: "Jul 2026",
      actionRequired: "None - Joint Survivor applies first"
    },
    {
      id: "nom-5",
      assetCategory: "Investments",
      assetName: "Zerodha Demat Account (...9482)",
      nomineeName: "Priya Sharma",
      relationship: "Spouse",
      status: "recorded",
      sharePercentage: "100%",
      verifiedDate: "Jun 2026",
      actionRequired: "None - CDSL e-sign verified"
    },
    {
      id: "nom-6",
      assetCategory: "Investments",
      assetName: "Mutual Fund Folios (CAMS & KFintech)",
      nomineeName: "Priya Sharma",
      relationship: "Spouse",
      status: "recorded",
      sharePercentage: "100%",
      verifiedDate: "Jun 2026",
      actionRequired: "None - All 6 folios checked"
    },
    {
      id: "nom-7",
      assetCategory: "Retirement",
      assetName: "Employees' Provident Fund (EPF UAN)",
      nomineeName: "Priya Sharma",
      relationship: "Spouse",
      status: "recorded",
      sharePercentage: "100%",
      verifiedDate: "May 2026",
      actionRequired: "None - e-Nomination active"
    },
    {
      id: "nom-8",
      assetCategory: "Retirement",
      assetName: "National Pension System (NPS PRAN)",
      nomineeName: "Priya Sharma",
      relationship: "Spouse",
      status: "recorded",
      sharePercentage: "100%",
      verifiedDate: "May 2026",
      actionRequired: "None - PRAN record verified"
    },
    {
      id: "nom-9",
      assetCategory: "Bank Accounts",
      assetName: "ICICI Secondary Account (...1105)",
      nomineeName: "Priya Sharma",
      relationship: "Spouse",
      status: "needs_verification",
      sharePercentage: "100%",
      verifiedDate: "Dec 2024",
      actionRequired: "Check next e-statement to confirm nominee name appears on header"
    },
    {
      id: "nom-10",
      assetCategory: "Fixed Deposits",
      assetName: "Bajaj Finance Corporate FD",
      nomineeName: "Pending Update",
      relationship: "Unspecified",
      status: "missing",
      sharePercentage: "0%",
      actionRequired: "URGENT: Submit Form DA-1 online or to RM to register Priya Sharma as nominee"
    }
  ],
  documents: [
    {
      id: "doc-1",
      category: "identity",
      documentName: "Aadhaar Cards (All 5 Family Members)",
      relatedAsset: "Universal Identity",
      originalLocation: "Master bedroom safe, Folder #1 (Identity), Clear sleeves A1-A5",
      digitalBackupExists: true,
      lastUpdated: "Jan 2026"
    },
    {
      id: "doc-2",
      category: "identity",
      documentName: "PAN Cards & Passports",
      relatedAsset: "Identity & International Travel",
      originalLocation: "Master bedroom safe, Passport pouch in fireproof safe bag",
      digitalBackupExists: true,
      lastUpdated: "Jan 2026"
    },
    {
      id: "doc-3",
      category: "legal",
      documentName: "Registered Will & Testament (Executed 2024)",
      relatedAsset: "Estate & Succession",
      originalLocation: "Safe Folder #7 (Legal) & certified copy deposited with Lawyer Adv. N. Raman",
      digitalBackupExists: true,
      lastUpdated: "Oct 2024"
    },
    {
      id: "doc-4",
      category: "property",
      documentName: "Flat 402 Prestige Palms Sale Deed (Certified True Copy)",
      relatedAsset: "Whitefield Residence",
      originalLocation: "Folder #5 (Property). Original is with HDFC Home Loans until loan closure.",
      digitalBackupExists: true,
      lastUpdated: "Mar 2025"
    },
    {
      id: "doc-5",
      category: "insurance",
      documentName: "HDFC Life Term Insurance Policy Bond",
      relatedAsset: "HDFC Term Plan (1.5 Cr)",
      originalLocation: "Folder #2 (Insurance) in bedroom safe",
      digitalBackupExists: true,
      lastUpdated: "Oct 2025"
    },
    {
      id: "doc-6",
      category: "insurance",
      documentName: "Star Health Insurance Cards & Policy Schedule",
      relatedAsset: "Health Mediclaim (25 Lakh)",
      originalLocation: "Folder #2 (Insurance) & Priya's handbag travel pouch",
      digitalBackupExists: true,
      lastUpdated: "Sep 2025"
    },
    {
      id: "doc-7",
      category: "bank",
      documentName: "Bank Passbooks & Cheque Books (HDFC, SBI, ICICI)",
      relatedAsset: "Bank Accounts",
      originalLocation: "Master bedroom study desk, Top lockable drawer (Key #2)",
      digitalBackupExists: true,
      lastUpdated: "Aug 2026"
    },
    {
      id: "doc-8",
      category: "tax",
      documentName: "Income Tax Return (ITR-V) Acknowledgements (Last 3 Years)",
      relatedAsset: "IT Department Portal",
      originalLocation: "Folder #3 (Tax & Finance) & CA Dropbox repository",
      digitalBackupExists: true,
      lastUpdated: "Jul 2026"
    }
  ],
  renewals: [
    {
      id: "ren-1",
      title: "Star Health Family Mediclaim Renewal",
      category: "Health Insurance",
      dueDate: "18 Sep 2026",
      amount: "₹ 34,800",
      paymentMethod: "Online via Star Health portal or Netbanking",
      status: "due_soon",
      consequenceIfMissed: "CRITICAL: If missed past the 30-day grace period, pre-existing disease continuity and accrued cumulative bonus will be permanently lost.",
      payInstructions: "Go to starhealth.in/quick-renew with Policy No P/141128/01/2026/004921."
    },
    {
      id: "ren-2",
      title: "HDFC Term Life Insurance Premium",
      category: "Life Insurance",
      dueDate: "18 Oct 2026",
      amount: "₹ 22,400",
      paymentMethod: "Auto-debit setup on HDFC Account (...4821)",
      status: "upcoming",
      consequenceIfMissed: "30 days grace period. If lapsed, policy medical underwriting may be required.",
      payInstructions: "Verify HDFC account 4821 has sufficient balance on 18 Oct."
    },
    {
      id: "ren-3",
      title: "BBMP Property Tax (Prestige Palms Flat 402)",
      category: "Municipal Tax",
      dueDate: "30 Oct 2026",
      amount: "₹ 8,450",
      paymentMethod: "BBMP e-Sas portal online",
      status: "upcoming",
      consequenceIfMissed: "2% monthly interest penalty on overdue municipal tax.",
      payInstructions: "Visit bbmptax.karnataka.gov.in using PID: 084-W0219-44."
    },
    {
      id: "ren-4",
      title: "Honda City Car Comprehensive Insurance",
      category: "Motor Insurance",
      dueDate: "02 Dec 2026",
      amount: "₹ 16,500",
      paymentMethod: "ICICI Lombard portal online",
      status: "upcoming",
      consequenceIfMissed: "Driving without third-party insurance is illegal; vehicle inspection required if lapsed.",
      payInstructions: "Visit icicilombard.com with vehicle registration KA 03 MX 4920."
    },
    {
      id: "ren-5",
      title: "Home Loan Monthly EMI",
      category: "Mortgage Loan",
      dueDate: "05th of every month",
      amount: "₹ 48,200",
      paymentMethod: "Auto-debit (HDFC Bank 4821)",
      status: "completed",
      consequenceIfMissed: "Late payment fee + negative impact on credit score.",
      payInstructions: "Automated via NACH mandate."
    }
  ],
  contacts: [
    {
      id: "con-1",
      category: "bank",
      organization: "HDFC Bank (Primary Salary & Loan Bank)",
      purpose: "Salary account, Home loan, Credit card servicing",
      phone: "1800 202 6161 (24x7) / RM Mr. Arvind Rao: +91 98450 11223",
      email: "support@hdfcbank.com",
      website: "https://www.hdfcbank.com",
      notes: "Branch is at 100 Ft Road, Indiranagar."
    },
    {
      id: "con-2",
      category: "bank",
      organization: "State Bank of India (SBI)",
      purpose: "Joint savings, Bank locker #142, PPF account",
      phone: "1800 1234 / 1800 2100 (Toll free)",
      email: "customercare@sbi.co.in",
      website: "https://www.onlinesbi.sbi",
      notes: "Branch: MG Road Main Branch, Bengaluru."
    },
    {
      id: "con-3",
      category: "insurance",
      organization: "Star Health Insurance (Mediclaim)",
      purpose: "Emergency cashless hospital authorization & TPA assistance",
      phone: "1800 425 2255 / 1800 102 4477 (24x7 Emergency)",
      email: "support@starhealth.in",
      website: "https://www.starhealth.in",
      notes: "State Policy No P/141128/01/2026/004921 at any hospital desk."
    },
    {
      id: "con-4",
      category: "insurance",
      organization: "HDFC Life Insurance",
      purpose: "Term life claim intimation and settlement",
      phone: "1800 227 227 / 1800 266 9777",
      email: "claims@hdfclife.com",
      website: "https://www.hdfclife.com",
      notes: "Dedicated priority bereavement desk."
    },
    {
      id: "con-5",
      category: "advisor",
      organization: "Chartered Accountant: CA Rajesh & Associates",
      purpose: "Income tax returns, capital gains calculation, estate tax advice",
      phone: "+91 98440 55667 (CA Ramesh Iyer)",
      email: "ramesh.ca@example.com",
      notes: "Has all tax records and filed ITRs for the past 10 years."
    },
    {
      id: "con-6",
      category: "legal",
      organization: "Family Advocate: Adv. N. Raman & Partners",
      purpose: "Custodian of registered will, property title verification, legal succession",
      phone: "+91 98451 99887 (Adv. N. Raman)",
      email: "adv.raman@example.com",
      notes: "Office at High Court chambers, Bengaluru."
    },
    {
      id: "con-7",
      category: "emergency",
      organization: "Family Physician: Dr. Sunita Kulkarni",
      purpose: "Primary medical advice, chronic prescriptions, emergency triage",
      phone: "+91 98800 12345",
      notes: "Clinic: Indiranagar 12th Main."
    },
    {
      id: "con-8",
      category: "emergency",
      organization: "Emergency Ambulance & Police Services",
      purpose: "Immediate emergency rescue",
      phone: "112 (National Unified Emergency) / 108 (Ambulance)",
      notes: "Nearest hospital with 24x7 ER: Manipal Hospital, Old Airport Road (080 2502 4444)."
    }
  ],
  taxGovAccounts: [
    {
      id: "tax-1",
      name: "Income Tax Department e-Filing Portal",
      portal: "incometax.gov.in",
      identifierMasked: "PAN: ABCDE1234F",
      purpose: "Annual tax filing, Form 26AS tax credit statement, AIS/TIS financial transactions record.",
      whereIsDocument: "CA Ramesh Iyer handles annual filing. Login is linked to primary Aadhaar and mobile number.",
      instructions: [
        "Annual tax returns (ITR) are filed before July 31st each year.",
        "Form 26AS and AIS show all bank interests, dividends, and property purchases.",
        "In case of bereavement, the legal heir can register as 'Legal Heir' on the income tax portal to file returns on behalf of the deceased."
      ]
    },
    {
      id: "tax-2",
      name: "Employees' Provident Fund Organization (EPFO Unified Portal)",
      portal: "unifiedportal-mem.epfindia.gov.in",
      identifierMasked: "UAN: 100948201948",
      purpose: "EPF savings and monthly EPS pension.",
      whereIsDocument: "UAN card copy in Folder #3 (Tax & Govt).",
      instructions: [
        "E-Nomination is active with Priya Sharma as 100% nominee.",
        "Priya can submit Form 20 and Form 10D directly for EPF and family pension disbursement."
      ]
    },
    {
      id: "tax-3",
      name: "DigiLocker (Govt of India Digital Repository)",
      portal: "digilocker.gov.in",
      identifierMasked: "Aadhaar-linked: XXXXXXXX1234",
      purpose: "Legally valid electronic copies of Aadhaar, PAN, Driving License, Vehicle RC, and Class 10/12 certificates.",
      whereIsDocument: "Accessible on mobile phone via DigiLocker app using Aadhaar OTP verification.",
      instructions: [
        "Provides legally valid certified copies acceptable across all government authorities under the IT Act 2000."
      ]
    }
  ],
  digitalLegacy: [
    {
      id: "dig-1",
      accountCategory: "Password Vault & Security Master Keys",
      accountName: "1Password / Bitwarden Family Vault",
      identifierMasked: "Primary Email: rajesh.sharma@example.com",
      legacyFeature: "Emergency Kit Physical Document",
      instruction: "A sealed physical envelope labeled 'EMERGENCY DIGITAL KIT' is placed in the master bedroom safe (Folder #7). It contains the Emergency Secret Key and instructions for Priya and Rohan on how to access the shared family vault if Rajesh is incapacitated. No passwords are typed or saved in this application."
    },
    {
      id: "dig-2",
      accountCategory: "Primary Google Account & Cloud Data",
      accountName: "Google Account (Gmail, Google Drive, Google Photos)",
      identifierMasked: "rajesh.sharma@example.com",
      legacyFeature: "Google Inactive Account Manager (IAM)",
      instruction: "Configured with Google Inactive Account Manager. If the account is inactive for 3 months, Google will automatically send an email to Priya Sharma (priya.sharma@example.com) with a secure download link for Google Drive documents, tax PDFs, and family photos."
    },
    {
      id: "dig-3",
      accountCategory: "Apple ID & Devices",
      accountName: "Apple ID (iPhone, iPad, Mac)",
      identifierMasked: "rajesh.apple@example.com",
      legacyFeature: "Apple Legacy Contact",
      instruction: "Priya Sharma is designated as the official Apple Legacy Contact on Rajesh's iPhone. Priya's phone has the Legacy Access Key. In the event of death, Priya can submit the access key and death certificate at digital-legacy.apple.com to unlock the device without losing photos and contacts."
    }
  ],
  masterChecklist: [
    { id: "chk-1", category: "financial", text: "All active bank accounts and branches identified", completed: true, notes: "HDFC, SBI, ICICI verified" },
    { id: "chk-2", category: "financial", text: "Credit card due dates and auto-debit accounts understood", completed: true, notes: "HDFC and ICICI auto-debits active" },
    { id: "chk-3", category: "financial", text: "Fixed deposits maturity dates noted", completed: false, notes: "Bajaj Finance FD nominee update pending" },
    { id: "chk-4", category: "financial", text: "Mutual fund folios and Demat accounts traced", completed: true, notes: "CAMS CAS and Zerodha CMR downloaded" },
    { id: "chk-5", category: "protection", text: "Term life insurance policy details & nominee verified", completed: true, notes: "HDFC 1.5 Cr pure term" },
    { id: "chk-6", category: "protection", text: "Health insurance TPA cashless claim process understood by spouse", completed: true, notes: "Star Health card in wallet" },
    { id: "chk-7", category: "protection", text: "Emergency contacts and family doctor numbers saved on phones", completed: true },
    { id: "chk-8", category: "assets", text: "Property sale deed and katha locations documented", completed: true, notes: "Home loan bank holding original" },
    { id: "chk-9", category: "assets", text: "Vehicle registration, insurance and spare keys located", completed: true, notes: "Key in bedroom key box" },
    { id: "chk-10", category: "assets", text: "Bank locker number, branch and joint holder confirmed", completed: true, notes: "SBI MG Road Locker #142" },
    { id: "chk-11", category: "legal", text: "Registered Will drafted and deposited with trusted custodian", completed: true, notes: "Adv. N. Raman has certified copy" },
    { id: "chk-12", category: "legal", text: "Distinction between Nominee (Custodian) and Legal Heir understood", completed: true },
    { id: "chk-13", category: "digital", text: "Emergency Kit for Password Vault sealed in safe", completed: true, notes: "Envelope in Folder #7" },
    { id: "chk-14", category: "digital", text: "Google Inactive Account Manager configured for spouse", completed: true },
    { id: "chk-15", category: "digital", text: "Apple Legacy Contact access key shared with spouse", completed: true }
  ],
  emergencyScenarios: [
    {
      id: "em-1",
      title: "The account holder is temporarily unavailable",
      subtitle: "Hospitalized, traveling overseas without connectivity, or temporarily unable to manage finances",
      iconName: "Clock",
      badge: "Temporary Inaccessibility",
      urgentGuidance: "Stay calm. Day-to-day household expenses and loan EMIs are pre-automated. Focus on what requires immediate attention.",
      steps: [
        {
          stepNumber: 1,
          title: "Check ongoing household cash flow",
          detail: "Priya can use her SBI Joint Savings Debit Card (...3411) or her own bank account for immediate groceries and local payments."
        },
        {
          stepNumber: 2,
          title: "Verify automated EMIs and credit card due dates",
          detail: "Check the HDFC Salary Account (...4821) balance. As long as at least ₹ 60,000 balance is maintained, home loan and card payments will deduct automatically."
        },
        {
          stepNumber: 3,
          title: "Handle incoming bills or urgent mail",
          detail: "Check Rajesh's physical mail in the apartment letterbox (Slot 402) for official notices."
        },
        {
          stepNumber: 4,
          title: "Contact Branch RM if urgent wire or payment needed",
          detail: "Call HDFC Bank RM Mr. Arvind Rao (+91 98450 11223) to check if any scheduled mandates require attention."
        }
      ],
      criticalContactsToCall: [
        { name: "Priya Sharma (Spouse)", phone: "+91 98765 43211", role: "Joint Account Holder" },
        { name: "Mr. Arvind Rao", phone: "+91 98450 11223", role: "HDFC Bank RM" }
      ],
      keyDocumentsRequired: ["SBI Joint Debit Card", "Cheque Book in Bedroom Desk Drawer"]
    },
    {
      id: "em-2",
      title: "There is a medical emergency",
      subtitle: "Sudden illness, hospitalization, surgery, or accident requiring immediate medical admission",
      iconName: "HeartPulse",
      badge: "Urgent Medical Attention",
      urgentGuidance: "PRIORITY ONE: Get the patient admitted immediately. Most network hospitals provide emergency treatment upon receiving the health insurance policy number.",
      steps: [
        {
          stepNumber: 1,
          title: "Reach the nearest Network Hospital",
          detail: "Manipal Hospital (Old Airport Road) or Aster CMI. Show the Star Health insurance card from Priya's handbag or phone."
        },
        {
          stepNumber: 2,
          title: "Hand over Policy Number to TPA / Insurance Desk",
          detail: "Policy Number: P/141128/01/2026/004921 (Star Comprehensive Family Floater, ₹ 25 Lakh cover). Tell them to initiate Cashless Pre-Authorization."
        },
        {
          stepNumber: 3,
          title: "Call Star Health 24x7 Helpline",
          detail: "Call 1800 425 2255 / 1800 102 4477 immediately to inform them of hospital admission."
        },
        {
          stepNumber: 4,
          title: "Keep initial deposit receipt and all medical records",
          detail: "Keep all doctor prescription sheets, diagnostic tests, and pharmacy bills safe in a designated folder."
        }
      ],
      criticalContactsToCall: [
        { name: "Star Health 24x7 Cashless Helpdesk", phone: "1800 425 2255", role: "Health Insurance TPA" },
        { name: "Dr. Sunita Kulkarni (Family Doctor)", phone: "+91 98800 12345", role: "Primary Physician" },
        { name: "Manipal Hospital Emergency", phone: "080 2502 4444", role: "Hospital ER" }
      ],
      keyDocumentsRequired: ["Star Health Digital / Physical E-Card", "Patient Aadhaar Card", "Doctor Admission Recommendation"]
    },
    {
      id: "em-3",
      title: "I need to make an insurance claim",
      subtitle: "Filing a claim for Life Insurance, Health Mediclaim, or Motor Accident",
      iconName: "ShieldAlert",
      badge: "Insurance Settlement",
      urgentGuidance: "Insurance companies have statutory claim intimation windows (usually 15-30 days). Inform the company as early as feasible.",
      steps: [
        {
          stepNumber: 1,
          title: "Identify the exact policy type",
          detail: "Check the Insurance section in this guide to find whether it is Life (HDFC Life / LIC), Health (Star Health), or Motor (ICICI Lombard)."
        },
        {
          stepNumber: 2,
          title: "Call the official claims toll-free line",
          detail: "HDFC Life: 1800 227 227 | LIC: 1800 22 7717 | Star Health: 1800 425 2255 | ICICI Lombard: 1800 2666."
        },
        {
          stepNumber: 3,
          title: "Locate the original policy schedule",
          detail: "Open the master bedroom safe, blue ring binder labeled 'Insurance', Folder #2."
        },
        {
          stepNumber: 4,
          title: "Prepare standard claim documents",
          detail: "Death certificate (if life claim), medical reports, original policy bond, nominee's KYC and cancelled cheque for direct bank transfer."
        }
      ],
      criticalContactsToCall: [
        { name: "HDFC Life Priority Claims", phone: "1800 227 227", role: "Life Claims" },
        { name: "Star Health Claims Desk", phone: "1800 425 2255", role: "Mediclaim Claims" },
        { name: "Mr. Suresh Nair (LIC Advisor)", phone: "+91 94480 33445", role: "LIC Servicing Agent" }
      ],
      keyDocumentsRequired: ["Original Policy Document", "Nominee Bank Cancelled Cheque", "Official Claim Form"]
    },
    {
      id: "em-4",
      title: "I need to find a financial account",
      subtitle: "Locating bank accounts, investments, mutual funds, or pension accounts",
      iconName: "Search",
      badge: "Account Discovery",
      urgentGuidance: "All financial holdings in India are linked to PAN card ABCDE1234F and mobile number ending in 3210.",
      steps: [
        {
          stepNumber: 1,
          title: "Review the Master Summary in this Guide",
          detail: "Look at sections: Bank Accounts, Credit Cards, Investments, and Retirement & Pension."
        },
        {
          stepNumber: 2,
          title: "Download the Consolidated Account Statement (CAS)",
          detail: "Visit camsonline.com and request a free CAS statement sent to rajesh.sharma@example.com using PAN ABCDE1234F. This reveals 100% of mutual fund holdings across all AMCs."
        },
        {
          stepNumber: 3,
          title: "Check Demat holding on CDSL",
          detail: "All equity holdings are held with Zerodha Broking under BO ID 1208160094821034."
        },
        {
          stepNumber: 4,
          title: "Trace EPFO / Pension accounts",
          detail: "UAN is 100948201948; PRAN for NPS is 110049281045."
        }
      ],
      criticalContactsToCall: [
        { name: "CA Ramesh Iyer (Tax Advisor)", phone: "+91 98440 55667", role: "Chartered Accountant" },
        { name: "CAMS Investor Service", phone: "1800 419 2267", role: "Mutual Fund Registrar" }
      ],
      keyDocumentsRequired: ["PAN Card Copy", "Aadhaar Card Copy", "Recent Bank Statements"]
    },
    {
      id: "em-5",
      title: "I need an important document",
      subtitle: "Locating physical originals: property sale deed, passports, wills, or vehicle RC",
      iconName: "FileText",
      badge: "Document Retrieval",
      urgentGuidance: "All physical documents are catalogued and organized in labeled color-coded folders in the master bedroom safe.",
      steps: [
        {
          stepNumber: 1,
          title: "Check Document Center (Section 15)",
          detail: "Every document in this guide has an exact physical location description."
        },
        {
          stepNumber: 2,
          title: "Master Bedroom Safe Organization",
          detail: "Folder #1: Identity & Passports | Folder #2: Insurance Policies | Folder #3: Tax & CA files | Folder #4: Vehicles & RC | Folder #5: Property copies | Folder #6: Valuables & Locker papers | Folder #7: Will & Legal."
        },
        {
          stepNumber: 3,
          title: "For Bank Locker #142 (SBI MG Road)",
          detail: "Priya Sharma is a joint locker holder. Take the locker key (labeled 'SBI-142' in safe key pouch) and Priya's Aadhaar to the branch during banking hours."
        }
      ],
      criticalContactsToCall: [
        { name: "Adv. N. Raman (Will Custodian)", phone: "+91 98451 99887", role: "Family Lawyer" },
        { name: "SBI MG Road Branch Desk", phone: "080 25584000", role: "Locker Custodian" }
      ],
      keyDocumentsRequired: ["Safe Key (in Priya's key chain)", "Aadhaar Card of Priya"]
    },
    {
      id: "em-6",
      title: "The account holder has passed away",
      subtitle: "Bereavement protocol: step-by-step guidance for legal succession, accounts, and insurance claims",
      iconName: "UserX",
      badge: "Bereavement Protocol",
      urgentGuidance: "Take deep breaths. You do not have to do everything today or this week. Take care of yourself and family first. Financial institutions allow sufficient time.",
      steps: [
        {
          stepNumber: 1,
          title: "Obtain Official Death Certificates",
          detail: "Apply for 10-15 original copies from the Municipal Corporation (BBMP). These are needed for banks, insurance, property, and employer settlements."
        },
        {
          stepNumber: 2,
          title: "Claim Life Insurance (HDFC Life 1.5 Cr & LIC 15 Lakh)",
          detail: "Initiate claims within 30 days. Nominee is Priya Sharma. Payout is deposited directly into Priya's bank account."
        },
        {
          stepNumber: 3,
          title: "Notify HDFC Home Loan Officer to invoke Loan Protection Insurance",
          detail: "Do NOT panic about the home loan. The loan has mandatory mortgage protection insurance that clears the entire outstanding amount upon borrower demise."
        },
        {
          stepNumber: 4,
          title: "Operate Joint Accounts (SBI Joint Savings)",
          detail: "Priya can continue operating the SBI joint account (...7390) immediately under 'Either or Survivor' rights."
        },
        {
          stepNumber: 5,
          title: "Submit Nominee Claim Forms for Bank & Demat Accounts",
          detail: "Submit Form DA-2 at HDFC Bank and CDSL Form 7 at Zerodha. Funds will be transmitted to nominee."
        },
        {
          stepNumber: 6,
          title: "Consult Family Lawyer Adv. N. Raman for Will execution",
          detail: "Adv. Raman holds the registered will and will guide probate or legal heir certificate processes as required under law."
        }
      ],
      criticalContactsToCall: [
        { name: "Adv. N. Raman (Family Lawyer)", phone: "+91 98451 99887", role: "Will & Succession Counsel" },
        { name: "CA Ramesh Iyer (Tax Advisor)", phone: "+91 98440 55667", role: "Estate & Tax Advisor" },
        { name: "HDFC Life Priority Claims", phone: "1800 227 227", role: "Term Insurance Claims" }
      ],
      keyDocumentsRequired: ["Municipal Death Certificate (Multiple Copies)", "Registered Will Copy", "Nominee KYC & Passbook"]
    },
    {
      id: "em-7",
      title: "I don't know where to start",
      subtitle: "Overwhelmed and need immediate calm clarity on priority 1, 2, and 3",
      iconName: "HelpCircle",
      badge: "Guided Triage",
      urgentGuidance: "Pause. You are not alone. Everything is documented right here. Follow these 3 simple steps today, and leave the rest for tomorrow.",
      steps: [
        {
          stepNumber: 1,
          title: "Step 1: Focus on immediate personal safety and peace",
          detail: "Ensure family members are safe, fed, and supported. No financial institution will penalize you for taking 48 hours to collect your thoughts."
        },
        {
          stepNumber: 2,
          title: "Step 2: Emergency cash is readily available",
          detail: "Priya has immediate access to the SBI Joint Account (...7390) and emergency cash in the bedroom safe (top drawer envelope)."
        },
        {
          stepNumber: 3,
          title: "Step 3: Call your two trusted family advisors",
          detail: "Call CA Ramesh Iyer (+91 98440 55667) and Adv. N. Raman (+91 98451 99887). They have known the family for 15 years and know all these accounts."
        }
      ],
      criticalContactsToCall: [
        { name: "CA Ramesh Iyer", phone: "+91 98440 55667", role: "Trusted Family Financial Advisor" },
        { name: "Adv. N. Raman", phone: "+91 98451 99887", role: "Trusted Family Lawyer" }
      ],
      keyDocumentsRequired: ["Master Guide Printout / Website Access", "Safe Keys"]
    }
  ],
  instructions: {
    personalMessage: "Dear Priya, Rohan, and Ananya: I have put together this guide with love and deep care for your security and peace of mind. If you are reading this while I am away or no longer able to guide you in person, please know that you are fully protected. All debts have insurance coverage, all investments have nominees recorded, and our trusted friends CA Ramesh and Adv. Raman will stand by you. Take decisions calmly, support one another, and remember: family always comes first.",
    trustedAdvisors: [
      { name: "CA Ramesh Iyer", role: "Chartered Accountant & Tax Counsel", phone: "+91 98440 55667" },
      { name: "Adv. N. Raman", role: "Senior Advocate & Estate Counsel", phone: "+91 98451 99887" },
      { name: "Dr. Sunita Kulkarni", role: "Family Doctor", phone: "+91 98800 12345" },
      { name: "Mr. Arvind Rao", role: "HDFC Relationship Manager", phone: "+91 98450 11223" }
    ],
    funeralRitesWishes: "I wish for simple, serene rites in accordance with family traditions, without ostentatious expenditure. If medically viable, my organ donation pledge is registered under the National Organ & Tissue Transplant Organisation (NOTTO).",
    willDetails: {
      exists: true,
      registered: true,
      location: "Folder #7 in Master Bedroom Safe; registered with Sub-Registrar Indiranagar (Document #618/2024).",
      executorName: "Priya Sharma (Spouse) & Adv. N. Raman (Co-Executor)",
      lawyerContact: "Adv. N. Raman - +91 98451 99887"
    }
  },
  familyAccessQuestions: [],
  postOfficeSchemes: [
    {
      id: "po-1",
      schemeName: "Sukanya Samriddhi Yojana (SSY)",
      schemeCode: "SSY",
      accountOrCertNumber: "SSY-IND-994821",
      postOfficeBranch: "Indiranagar Head Post Office, Bengaluru",
      depositAmount: "₹1,50,000 / year (Balance: ₹6,80,000)",
      interestRate: "8.2% p.a. (Govt Guaranteed)",
      maturityDate: "March 2038 (Age 21 of Child)",
      nominee: "Priya Sharma (Mother/Guardian)",
      nomineeStatus: "recorded",
      taxBenefit: "Exempt-Exempt-Exempt (EEE) u/s 80C",
      passbookLocation: "Folder #4 (Post Office) in Master Bedroom Safe",
      beneficiaryName: "Ananya Sharma (Daughter)",
    },
    {
      id: "po-2",
      schemeName: "National Savings Certificate (NSC VIII Issue)",
      schemeCode: "NSC",
      accountOrCertNumber: "NSC-882104-BLR",
      postOfficeBranch: "Indiranagar Head Post Office, Bengaluru",
      depositAmount: "₹5,00,000 (Maturity Value: ₹7,24,500)",
      interestRate: "7.7% compounded annually",
      maturityDate: "November 2028",
      nominee: "Priya Sharma",
      nomineeStatus: "recorded",
      taxBenefit: "Section 80C Tax Deduction Eligible",
      passbookLocation: "Folder #4 in Master Bedroom Safe",
      beneficiaryName: "Rajesh Sharma",
    },
    {
      id: "po-3",
      schemeName: "Senior Citizen Savings Scheme (SCSS)",
      schemeCode: "SCSS",
      accountOrCertNumber: "SCSS-449102",
      postOfficeBranch: "General Post Office (GPO), Bengaluru",
      depositAmount: "₹15,00,000 (Quarterly Interest: ₹30,750)",
      interestRate: "8.2% payable quarterly",
      maturityDate: "August 2027",
      nominee: "Rajesh Sharma (Son)",
      nomineeStatus: "recorded",
      taxBenefit: "Section 80C Tax Deduction (TDS applicable)",
      passbookLocation: "Folder #4 in Master Bedroom Safe",
      beneficiaryName: "Shanti Sharma (Mother, 68 yrs)",
    },
    {
      id: "po-4",
      schemeName: "Post Office Monthly Income Scheme (POMIS)",
      schemeCode: "MIS",
      accountOrCertNumber: "MIS-772183",
      postOfficeBranch: "Indiranagar Head Post Office, Bengaluru",
      depositAmount: "₹9,00,000 (Joint Account)",
      interestRate: "7.4% payable monthly (₹5,550/mo)",
      maturityDate: "October 2027",
      nominee: "Rohan Sharma",
      nomineeStatus: "recorded",
      taxBenefit: "Interest credited monthly to savings account",
      passbookLocation: "Folder #4 in Master Bedroom Safe",
      beneficiaryName: "Rajesh Sharma & Priya Sharma",
    },
    {
      id: "po-5",
      schemeName: "PM Jeevan Jyoti Bima Yojana (PMJJBY)",
      schemeCode: "PMJJBY",
      accountOrCertNumber: "IPPB-JJBY-2024-819",
      postOfficeBranch: "India Post Payments Bank (IPPB)",
      depositAmount: "₹436 / year (₹2,00,000 Life Cover)",
      interestRate: "Govt Subsidized Life Insurance",
      maturityDate: "Renews Annually on 31st May",
      nominee: "Priya Sharma",
      nomineeStatus: "recorded",
      taxBenefit: "Direct debited automatically from IPPB / SBI",
      passbookLocation: "Digital Certificate in Email / Safe Folder #4",
      beneficiaryName: "Rajesh Sharma",
    },
    {
      id: "po-6",
      schemeName: "PM Suraksha Bima Yojana (PMSBY)",
      schemeCode: "PMSBY",
      accountOrCertNumber: "IPPB-SBY-2024-512",
      postOfficeBranch: "India Post Payments Bank (IPPB)",
      depositAmount: "₹20 / year (₹2,00,000 Accident Cover)",
      interestRate: "Govt Accidental Death & Disability Cover",
      maturityDate: "Renews Annually on 31st May",
      nominee: "Priya Sharma",
      nomineeStatus: "recorded",
      taxBenefit: "Auto-debit from SBI joint account",
      passbookLocation: "Digital Certificate in Safe Folder #4",
      beneficiaryName: "Rajesh Sharma",
    }
  ],
  successionDetails: {
    willDetails: {
      hasWill: true,
      isRegistered: true,
      registrationNumber: "Doc No. 618 / Book 3 / 2024",
      subRegistrarOffice: "Sub-Registrar Office, Indiranagar, Bengaluru",
      registrationDate: "14th October 2024",
      advocateName: "Adv. N. Raman (Senior Advocate)",
      advocatePhone: "+91 98451 99887",
      originalLocation: "Folder #7 in Master Bedroom Safe + Sealed Certified Copy with Adv. N. Raman",
      witnesses: [
        "Dr. Sunita Kulkarni (Family Physician)",
        "Mr. Arvind Rao (HDFC RM)"
      ]
    },
    executor: {
      name: "Priya Sharma (Primary) & Adv. N. Raman (Co-Executor)",
      relationship: "Spouse & Trusted Legal Counsel",
      phone: "+91 98451 99887 / +91 98765 43210",
      email: "raman.legal@blrbar.org",
      address: "No. 42, 8th Main, HAL 2nd Stage, Indiranagar, Bengaluru - 560038"
    },
    legalHeirs: [
      {
        id: "lh-1",
        name: "Priya Sharma",
        relation: "Wife / Spouse",
        category: "Class I Legal Heir",
        sharePercentage: "50%",
        notes: "Primary inheritor of residential flat and joint liquid assets"
      },
      {
        id: "lh-2",
        name: "Rohan Sharma",
        relation: "Son",
        category: "Class I Legal Heir",
        sharePercentage: "25%",
        notes: "Inherits Demat folio & tech equipment upon age 21"
      },
      {
        id: "lh-3",
        name: "Ananya Sharma",
        relation: "Daughter",
        category: "Class I Legal Heir",
        sharePercentage: "25%",
        notes: "Sukanya Samriddhi Yojana + dedicated educational trust fund"
      },
      {
        id: "lh-4",
        name: "Shanti Sharma",
        relation: "Mother",
        category: "Class I Legal Heir",
        sharePercentage: "Lifetime Interest",
        notes: "Lifetime pension & medical fund provision in SCSS"
      }
    ],
    letterToFamily: {
      title: "My Personal Letter & Guidance to Priya, Rohan, and Ananya",
      content: "My beloved family:\n\nIf you are reading this document, it means our time together in person has concluded, but my protection, planning, and love remain with you completely.\n\n1. First and foremost, please do not feel rushed. Financial and banking institutions in India grant ample time to regularize accounts. Priya has full authority over the SBI Joint Account and the home safe keys.\n\n2. HDFC Home Loan is covered by mortgage term insurance. Do not make unnecessary lumpsum repayments from emergency cash until the insurer settles the loan directly.\n\n3. Our trusted lawyer Adv. N. Raman has certified copies of the registered will. Let him manage the legal transfer filings.\n\nLive with kindness, uphold our family values, and always support one another.\n\nWith all my heart,\nRajesh",
      lastUpdated: "2026-04-10"
    },
    funeralWishes: {
      organDonation: true,
      preferredRites: "Simple, peaceful rites in accordance with traditional family values. Organ donation pledge registered with NOTTO (National Organ & Tissue Transplant Organisation).",
      specialInstructions: "Avoid extravagant rituals or public display. Donate ₹50,000 to Sri Shankara Cancer Hospital in our family's name."
    }
  }
};

