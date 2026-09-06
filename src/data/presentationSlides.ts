import { SlideData } from "../types";

export const presentationDeck: Record<string, SlideData> = {
  bank_accounts: {
    title: "Bank Accounts",
    subtitle: "Daily funds, salary, emergency cash and standing orders",
    conceptTitle: "What is a Bank Account?",
    conceptDesc: "A bank account is a safe institution where money is kept and used for daily family living expenses, savings, receiving income, and automatic bill payments.",
    conceptPoints: [
      "Savings Account: Where surplus household cash earns modest interest.",
      "Salary Account: Where the primary employer credits monthly income.",
      "Joint Account: Can be operated directly by the spouse without court delays."
    ],
    whyMatters: "Your family needs to know which accounts hold emergency funds, where salary arrives, and which accounts are paying automated utility bills, school fees, and home loan EMIs.",
    whyMattersPoints: [
      "Immediate Cash Flow: To pay bills or hospital admission expenses if the holder is away.",
      "Prevent Default: Ensuring EMIs don't bounce and hurt family credit standing.",
      "Nominee Claim: Quick settlement under RBI guidelines using death certificate + KYC."
    ],
    infoHighlights: [
      { label: "Primary Salary Bank", value: "HDFC Bank (...4821)", hint: "₹ 4,85,000 approx" },
      { label: "Joint Emergency Bank", value: "SBI MG Road (...7390)", hint: "Either or Survivor" },
      { label: "Secondary Utilities", value: "ICICI Koramangala (...1105)", hint: "Household expenses" },
      { label: "Nominees Registered", value: "100% Priya Sharma (Spouse)", hint: "Form DA-1 confirmed" }
    ],
    actionSteps: [
      {
        stepNumber: 1,
        title: "Identify Account & Mandate Status",
        description: "Check whether the account is Joint ('Either or Survivor') or Individual. The SBI account can be accessed by Priya immediately."
      },
      {
        stepNumber: 2,
        title: "Check Upcoming Auto-Debits",
        description: "Ensure HDFC account 4821 has sufficient balance before the 5th for the Home Loan EMI (₹ 48,200)."
      },
      {
        stepNumber: 3,
        title: "Locate Physical Cheque Books",
        description: "Cheque books and passbooks are stored in the master bedroom study desk (Top drawer, Key #2)."
      },
      {
        stepNumber: 4,
        title: "Contact Branch Relationship Manager",
        description: "For HDFC, call Mr. Arvind Rao (+91 98450 11223) or visit Indiranagar branch with Form DA-2 and death certificate if claiming."
      }
    ],
    documents: [
      { name: "HDFC Bank Passbook & Cheque Leaf", location: "Master study desk top drawer", available: true, type: "Physical" },
      { name: "SBI Joint Passbook", location: "Folder #1 (Safe)", available: true, type: "Physical" },
      { name: "Bank Statements (Last 6 Months)", location: "Digital Vault / PDF Folder", available: true, type: "PDF" }
    ],
    contacts: [
      { institution: "HDFC Bank RM (Mr. Arvind Rao)", purpose: "Salary & Loans Desk", phone: "+91 98450 11223", email: "support@hdfcbank.com", website: "https://www.hdfcbank.com" },
      { institution: "SBI Main Branch", purpose: "Joint Savings & Locker #142", phone: "1800 1234", email: "customercare@sbi.co.in", website: "https://www.onlinesbi.sbi" },
      { institution: "ICICI Bank Customer Care", purpose: "Secondary Account", phone: "1800 1080", website: "https://www.icicibank.com" }
    ],
    checklist: [
      { id: "ba-chk-1", text: "Information understood (which account is for salary vs daily expenses)", completed: true },
      { id: "ba-chk-2", text: "Passbooks and cheque books located in bedroom study desk", completed: true },
      { id: "ba-chk-3", text: "Nominee verified (Priya Sharma recorded on HDFC and ICICI)", completed: true },
      { id: "ba-chk-4", text: "Branch manager and official toll-free numbers verified", completed: true },
      { id: "ba-chk-5", text: "Joint operation procedure confirmed for SBI account", completed: true }
    ]
  },
  credit_cards: {
    title: "Credit Cards",
    subtitle: "Borrowed spending, monthly statements, and cancellation safety",
    conceptTitle: "What is a Credit Card?",
    conceptDesc: "A credit card is a short-term loan facility provided by a bank. You borrow money for purchases and pay it back in full within 45 to 50 days.",
    conceptPoints: [
      "Billing Cycle: The date every month when the statement is generated.",
      "Due Date: The deadline to pay the bill to avoid 40%+ annual interest fees.",
      "Zero CVV Policy: Never write down or disclose CVV or PIN to anyone."
    ],
    whyMatters: "If payments are missed while the cardholder is away, interest compounds very fast and harms family credit scores. Subscriptions like Netflix and phone bills may stop working.",
    whyMattersPoints: [
      "Stop Recurring Fraud: Cards must be monitored or blocked if physically lost.",
      "Confirm Auto-Pay: Understand which bank account auto-pays the monthly bill.",
      "Reward Redemption: Claim accumulated reward points before card closure."
    ],
    infoHighlights: [
      { label: "HDFC Regalia Gold", value: "Ending in 3092", hint: "Bill Due: 7th (Auto-Debit ON)" },
      { label: "Amazon Pay ICICI", value: "Ending in 8814", hint: "Bill Due: 1st (Auto-Debit ON)" },
      { label: "SBI SimplyCLICK", value: "Ending in 4520", hint: "Zero balance (Backup card)" },
      { label: "Security Guarantee", value: "No CVV / No PIN stored", hint: "Safe Family Reference" }
    ],
    actionSteps: [
      {
        stepNumber: 1,
        title: "Do Not Panic About Payments",
        description: "Both active cards (HDFC and ICICI) have Auto-Debit enabled from their respective savings accounts. As long as funds exist, no manual action is needed."
      },
      {
        stepNumber: 2,
        title: "Emergency Card Block",
        description: "If a card is misplaced, call HDFC 1800 266 4332 or SMS 'BLOCK 3092' immediately."
      },
      {
        stepNumber: 3,
        title: "Settlement on Deceased Cardholder",
        description: "In case of death, credit card debts are unsecured. Inform the bank with the death certificate; credit cards do not pass debt to family unless joint or guaranteed."
      }
    ],
    documents: [
      { name: "Latest Credit Card Statements", location: "Study Room Drawer / Email", available: true, type: "PDF" },
      { name: "Cardholder Helpline Guide", location: "Folder #1 (Safe)", available: true, type: "Physical" }
    ],
    contacts: [
      { institution: "HDFC Credit Cards 24x7", purpose: "Hotlisting / Payments", phone: "1800 266 4332", website: "https://www.hdfcbank.com" },
      { institution: "ICICI Credit Card Desk", purpose: "Amazon Pay Card Support", phone: "1800 1080", website: "https://www.icicibank.com" }
    ],
    checklist: [
      { id: "cc-chk-1", text: "Understood that auto-pay is active for both active credit cards", completed: true },
      { id: "cc-chk-2", text: "Confirmed that no card PIN, CVV or OTP is ever needed or stored", completed: true },
      { id: "cc-chk-3", text: "Saved emergency 24x7 hotlisting numbers in family phones", completed: true }
    ]
  },
  insurance: {
    title: "Insurance Policies",
    subtitle: "Life protection, health mediclaim, and vehicle coverage",
    conceptTitle: "What is Insurance?",
    conceptDesc: "Insurance is a financial safety net where you pay a small annual fee (premium) so that the company pays a large financial payout in emergencies like illness, accident, or death.",
    conceptPoints: [
      "Life / Term Insurance: Pays a lump-sum to your nominee to secure their future.",
      "Health Insurance (Mediclaim): Pays hospital bills directly (Cashless) or reimburses costs.",
      "Motor Insurance: Covers road accidents, damage to vehicle, and third-party liabilities."
    ],
    whyMatters: "In a medical crisis, having the health policy card allows immediate hospital admission without scrambling for cash. In bereavement, term life insurance ensures the family's home and future are secure.",
    whyMattersPoints: [
      "Cashless Hospitalization: Hospital TPA desk handles bills directly with the insurer.",
      "No Delay: Claim intimations must be reported within 24 to 48 hours.",
      "Nominee Payout: Payout goes directly to the designated nominee's bank account."
    ],
    infoHighlights: [
      { label: "Term Life Protection", value: "₹ 1.50 Crore", hint: "HDFC Life (Nominee: Priya)" },
      { label: "Family Health Cover", value: "₹ 25 Lakh + Unlimited Recharge", hint: "Star Health Floater" },
      { label: "LIC Endowment Policy", value: "₹ 15 Lakh + Bonus", hint: "LIC Table 815" },
      { label: "Car Insurance", value: "Zero Dep (KA 03 MX 4920)", hint: "ICICI Lombard (RSA 1800 2666)" }
    ],
    actionSteps: [
      {
        stepNumber: 1,
        title: "Medical Admission: Show Star Health Card",
        description: "Present the digital card or policy number (P/141128/01/2026/004921) at Manipal or Aster hospital TPA desk."
      },
      {
        stepNumber: 2,
        title: "Call Cashless Helpline Immediately",
        description: "Call Star Health 1800 425 2255 within 24 hours of hospital admission."
      },
      {
        stepNumber: 3,
        title: "Life Insurance Claims",
        description: "In unfortunate death, call HDFC Life priority bereavement helpline 1800 227 227. Submit Form 101, death certificate, and policy bond."
      },
      {
        stepNumber: 4,
        title: "Car Accident RSA",
        description: "For roadside assistance, call 1800 2666. Do not abandon vehicle; surveyor coordinates towing."
      }
    ],
    documents: [
      { name: "Original Policy Bond - HDFC Life 1.5 Cr", location: "Master safe, Folder #2 (Insurance), Sleeve #3", available: true, type: "Physical" },
      { name: "Star Health E-Cards (All 4 Members)", location: "Folder #2 & Priya's mobile wallet", available: true, type: "Digital + Physical" },
      { name: "LIC Jeevan Anand Bond", location: "Folder #2 (Insurance)", available: true, type: "Physical" }
    ],
    contacts: [
      { institution: "Star Health 24x7 Cashless Helpdesk", purpose: "Hospital pre-auth & claims", phone: "1800 425 2255", website: "https://www.starhealth.in" },
      { institution: "HDFC Life Priority Claims", purpose: "Term policy claim settlement", phone: "1800 227 227", email: "claims@hdfclife.com", website: "https://www.hdfclife.com" },
      { institution: "LIC Branch 718 (Agent Suresh Nair)", purpose: "LIC policy servicing", phone: "+91 94480 33445", website: "https://www.licindia.in" }
    ],
    checklist: [
      { id: "ins-chk-1", text: "Star Health mediclaim policy number saved in all family phones", completed: true },
      { id: "ins-chk-2", text: "Physical policy bonds located in bedroom safe Folder #2", completed: true },
      { id: "ins-chk-3", text: "Nominee details verified for HDFC Life and LIC (Priya Sharma)", completed: true },
      { id: "ins-chk-4", text: "TPA cashless hospitalization workflow understood", completed: true }
    ]
  },
  investments: {
    title: "Investments (Mutual Funds & Stocks)",
    subtitle: "Long-term wealth creation, demat accounts, and transmission guide",
    conceptTitle: "What are Mutual Funds & Demat?",
    conceptDesc: "Investments are portions of company shares, government securities, and gold funds held to grow family wealth over many years.",
    conceptPoints: [
      "Mutual Funds: Professionally managed pools of money investing in top companies.",
      "Demat Account: An electronic locker holding company shares (like CDSL/NSDL).",
      "Sovereign Gold Bonds: Government-backed paper gold earning 2.5% annual interest."
    ],
    whyMatters: "Investments constitute significant family net worth. If the account holder is unavailable, the nominee can seamlessly transfer these assets into their own name without selling at a loss.",
    whyMattersPoints: [
      "No Need to Sell: Units are transferred (transmitted) to the nominee's name.",
      "Consolidated Statement: A single CAS statement lists every mutual fund in India.",
      "Nomination Rights: CDSL/CAMS has Priya recorded as 100% nominee."
    ],
    infoHighlights: [
      { label: "Mutual Funds Total", value: "₹ 38.5 Lakh", hint: "Via CAMS / KFintech" },
      { label: "Direct Stocks / Demat", value: "₹ 26.0 Lakh", hint: "Held in Zerodha (CDSL)" },
      { label: "Sovereign Gold Bonds", value: "50 Grams (₹ 4.1 Lakh)", hint: "RBI Gold Bond Series" },
      { label: "Nominee Status", value: "100% Priya Sharma", hint: "Verified on CDSL & AMCs" }
    ],
    actionSteps: [
      {
        stepNumber: 1,
        title: "Download Consolidated Account Statement (CAS)",
        description: "Go to camsonline.com or mfcentral.com. Enter PAN ABCDE1234F to receive the complete portfolio statement via email."
      },
      {
        stepNumber: 2,
        title: "Do Not Liquidate in Rush",
        description: "Mutual funds compound over time. Transmitting units into Priya's name preserves capital without triggering capital gains taxes immediately."
      },
      {
        stepNumber: 3,
        title: "Submit Zerodha / CDSL Transmission Form",
        description: "Open Zerodha support ticket under 'Transmission of Shares'. Provide death certificate and nominee KYC."
      }
    ],
    documents: [
      { name: "Consolidated Account Statement (CAS)", location: "Digital Vault & Email", available: true, type: "PDF" },
      { name: "Zerodha Client Master Report (CMR)", location: "Folder #3 (Tax & Finance)", available: true, type: "Physical" }
    ],
    contacts: [
      { institution: "CAMS Investor Services", purpose: "Mutual fund statement & nominee support", phone: "1800 419 2267", website: "https://www.camsonline.com" },
      { institution: "Zerodha Broking Support", purpose: "Demat share transmission", phone: "080 4718 1888", website: "https://support.zerodha.com" }
    ],
    checklist: [
      { id: "inv-chk-1", text: "Understood how to request a CAS statement using PAN", completed: true },
      { id: "inv-chk-2", text: "Confirmed nominee registration on Zerodha Demat and mutual funds", completed: true },
      { id: "inv-chk-3", text: "Identified the transmission form process instead of premature panic selling", completed: true }
    ]
  },
  retirement: {
    title: "Retirement & Pension",
    subtitle: "NPS, Employees' Provident Fund (EPF), and Public Provident Fund (PPF)",
    conceptTitle: "What are Retirement Accounts?",
    conceptDesc: "Government-regulated long-term funds built through career earnings to support the family during old age and provide a lifetime pension.",
    conceptPoints: [
      "EPF (UAN): Mandatory retirement fund saved during corporate employment.",
      "NPS (PRAN): National Pension System offering lump-sum and annuity pension.",
      "PPF: 15-year sovereign-guaranteed tax-free savings with State Bank of India."
    ],
    whyMatters: "Retirement funds hold over ₹ 66 Lakhs of accumulated wealth. In the event of death, the nominee receives immediate lump-sum settlement PLUS a monthly widow/family pension under EPS 95.",
    whyMattersPoints: [
      "EPF Monthly Widow Pension: Priya is entitled to lifelong monthly family pension.",
      "Tax-Free PPF Payout: Balance can be closed immediately by nominee without penalties.",
      "NPS 100% Lump Sum: For demise before 60, nominee can claim 100% as lump sum."
    ],
    infoHighlights: [
      { label: "EPFO (UAN 100948201948)", value: "₹ 32.40 Lakh", hint: "Includes EPS Pension" },
      { label: "NPS (PRAN 110049281045)", value: "₹ 19.80 Lakh", hint: "Protean CRA / eNPS" },
      { label: "PPF (SBI MG Road)", value: "₹ 14.50 Lakh", hint: "Tax-free savings" },
      { label: "Nomination Record", value: "e-Nomination Complete", hint: "Priya Sharma (100%)" }
    ],
    actionSteps: [
      {
        stepNumber: 1,
        title: "EPF & Pension Claim via Employer or Online",
        description: "Submit Form 20 (EPF balance withdrawal) and Form 10D (Monthly Family Pension) via employer HR or directly on EPFO unified portal."
      },
      {
        stepNumber: 2,
        title: "NPS Claim at CRA / POP",
        description: "Submit Form 303 to NSDL CRA / Protean. The full ₹ 19.80 Lakh can be taken as lump sum into Priya's bank account."
      },
      {
        stepNumber: 3,
        title: "PPF Form G Submission at SBI",
        description: "Submit Form G along with death certificate and PPF passbook at SBI MG Road branch to close the account and receive proceeds."
      }
    ],
    documents: [
      { name: "EPFO e-Nomination Acknowledgement", location: "Folder #3 (Tax & Govt) in Safe", available: true, type: "PDF" },
      { name: "PRAN Card Copy (NPS)", location: "Folder #3 in Safe", available: true, type: "Physical" },
      { name: "SBI PPF Passbook & Form E", location: "Study Desk Drawer (Key #2)", available: true, type: "Physical" }
    ],
    contacts: [
      { institution: "EPFO National Helpdesk", purpose: "EPF & EPS Pension Claims", phone: "1800 118 005", website: "https://unifiedportal-mem.epfindia.gov.in" },
      { institution: "Protean CRA (NPS)", purpose: "PRAN Withdrawal & Claims", phone: "1800 222 080", email: "cra@proteantech.in", website: "https://npscra.nsdl.co.in" },
      { institution: "SBI MG Road PPF Desk", purpose: "PPF Form G Claims", phone: "080 25584000", website: "https://www.onlinesbi.sbi" }
    ],
    checklist: [
      { id: "ret-chk-1", text: "Universal Account Number (UAN) and PRAN noted down", completed: true },
      { id: "ret-chk-2", text: "EPFO e-nomination status verified as active for Priya Sharma", completed: true },
      { id: "ret-chk-3", text: "Pension Form 10D entitlement understood", completed: true }
    ]
  },
  loans: {
    title: "Loans & Liabilities",
    subtitle: "Mortgages, vehicle debt, and loan protection insurance",
    conceptTitle: "What are Loans & Liabilities?",
    conceptDesc: "A loan is money borrowed from a bank or financial institution that must be repaid monthly through Equated Monthly Installments (EMIs).",
    conceptPoints: [
      "Home Loan: Borrowed to purchase apartment; protected by mortgage insurance.",
      "Car Loan: Auto loan with fixed tenure and vehicle hypothecation.",
      "Loan Protection Cover: Critical policy that clears debt automatically if borrower passes away."
    ],
    whyMatters: "Families often panic that banks will take away their home if the earner passes away. You must know: OUR HOME LOAN IS FULLY INSURED! The insurance pays off the entire remaining loan.",
    whyMattersPoints: [
      "Zero Mortgage Eviction Risk: Loan insurance settles remaining balance with HDFC.",
      "Priority Management: Understand which payments are automated and which can wait.",
      "Car Loan Foreclosure: Small car loan balance can be cleared from emergency cash."
    ],
    infoHighlights: [
      { label: "HDFC Home Loan", value: "₹ 34.2 Lakh remaining", hint: "PROTECTED BY INSURANCE" },
      { label: "Home Loan EMI", value: "₹ 48,200 / month", hint: "Auto-debit on 5th" },
      { label: "Car Loan (Kotak)", value: "₹ 2.40 Lakh remaining", hint: "17 Months left" },
      { label: "Priority Level", value: "Immediate (Secured)", hint: "Insurance claim priority" }
    ],
    actionSteps: [
      {
        stepNumber: 1,
        title: "Do Not Panic About the Home Loan",
        description: "We hold an 'HDFC Life Home Loan Protection Plan'. In case of death, the insurer pays the remaining ₹ 34.2 Lakh directly to HDFC Home Loans. The family does not pay."
      },
      {
        stepNumber: 2,
        title: "Contact HDFC Loan Officer with Insurance Bond",
        description: "Submit the death certificate and the loan insurance certificate to HDFC Indiranagar branch to trigger loan closure and release property deeds."
      },
      {
        stepNumber: 3,
        title: "Car Loan Decision",
        description: "The car loan has 17 months remaining. Priya can either continue the ₹ 14,800 EMI or foreclose it using emergency savings."
      }
    ],
    documents: [
      { name: "HDFC Home Loan Sanction Letter", location: "Folder #5 (Property & Loans)", available: true, type: "Physical" },
      { name: "HDFC Life Loan Protection Policy", location: "Folder #5 (Property & Loans)", available: true, type: "Physical" },
      { name: "Car Loan Agreement & Schedule", location: "Folder #4 (Vehicles)", available: true, type: "Physical" }
    ],
    contacts: [
      { institution: "HDFC Home Loans Indiranagar", purpose: "Mortgage servicing & title deed release", phone: "1800 210 0018", email: "homeloansupport@hdfcbank.com", website: "https://www.hdfcbank.com" },
      { institution: "Kotak Mahindra Prime", purpose: "Car loan foreclosure / NOC", phone: "1800 209 9191", website: "https://www.kotak.com" }
    ],
    checklist: [
      { id: "loan-chk-1", text: "Understood that Home Loan has full insurance payoff protection", completed: true },
      { id: "loan-chk-2", text: "Loan policy bond location verified in safe Folder #5", completed: true },
      { id: "loan-chk-3", text: "Car loan repayment schedule reviewed", completed: true }
    ]
  },
  post_office: {
    title: "Post Office & Govt Schemes",
    subtitle: "Sovereign-backed small savings, girl-child empowerment, and senior citizen funds",
    conceptTitle: "What are Post Office & Govt Savings Schemes?",
    conceptDesc: "Government of India small savings schemes administered through Department of Posts offering 100% sovereign guarantee, guaranteed interest rates, and special tax exemptions under Section 80C.",
    conceptPoints: [
      "Sukanya Samriddhi Yojana (SSY): High-interest (8.2%) tax-free fund dedicated for daughter Ananya's education and marriage.",
      "National Savings Certificate (NSC): Fixed 5-year sovereign certificates with compound interest and 80C tax deduction.",
      "Senior Citizen Savings Scheme (SCSS): Quarterly income generation for parents with the highest sovereign interest rate (8.2%)."
    ],
    whyMatters: "Post Office schemes are backed by the Sovereign Guarantee of the Union of India, meaning zero risk of commercial bank default. The physical passbooks and certificate numbers are required to claim proceeds.",
    whyMattersPoints: [
      "Sovereign Backing: Cannot default regardless of commercial banking crises.",
      "Triple Tax Exemption (EEE): SSY maturity proceeds are 100% tax-free under Indian Income Tax Act.",
      "Branch-Specific Settlement: Many post office accounts require claims to be submitted at the specific home post office branch."
    ],
    infoHighlights: [
      { label: "Sukanya Samriddhi (SSY)", value: "₹ 5.40 Lakh", hint: "Daughter Ananya • 8.2% p.a." },
      { label: "NSC VIII Issue", value: "₹ 2.50 Lakh", hint: "5-Yr Cert • Maturity 2028" },
      { label: "SCSS (Senior Parents)", value: "₹ 15.0 Lakh", hint: "Quarterly Payout to Father" },
      { label: "POMIS Monthly Income", value: "₹ 4.50 Lakh", hint: "Direct Post Office Bank Credit" }
    ],
    actionSteps: [
      {
        stepNumber: 1,
        title: "Locate Physical Passbooks",
        description: "Physical passbooks and NSC certificates are stored in Master Bedroom Safe, Ring Binder #6."
      },
      {
        stepNumber: 2,
        title: "Visit Indiranagar Head Post Office",
        description: "Submit Form-11 (Application for settlement of deceased depositor account) with death certificate and nominee KYC."
      },
      {
        stepNumber: 3,
        title: "SSY Account Continuity",
        description: "For Sukanya Samriddhi Yojana, surviving parent/guardian can continue annual deposits (min ₹250) until maturity."
      }
    ],
    documents: [
      { name: "SSY Passbook (Ananya)", location: "Master Safe Binder #6", available: true, type: "Physical" },
      { name: "NSC Certificate Folio", location: "Master Safe Binder #6", available: true, type: "Physical" },
      { name: "SCSS Deposit Receipt", location: "Folder #1 (Safe)", available: true, type: "Physical" }
    ],
    contacts: [
      { institution: "Indiranagar Head Post Office", purpose: "Small savings accounts counter", phone: "080 2528 1234", email: "indiranagarho@indiapost.gov.in", website: "https://www.indiapost.gov.in" },
      { institution: "India Post Central Helpline", purpose: "National inquiry and grievance", phone: "1800 266 6868", website: "https://www.indiapost.gov.in" }
    ],
    checklist: [
      { id: "po-chk-1", text: "Physical passbooks and certificates verified in Master Safe Binder #6", completed: true },
      { id: "po-chk-2", text: "Nominee registration confirmed on all post office schemes", completed: true },
      { id: "po-chk-3", text: "Annual SSY minimum deposit schedule (₹250 before March 31) verified", completed: true }
    ]
  },
  succession: {
    title: "Will & Succession Guide",
    subtitle: "Estate planning, registered will custody, legal heir declarations, and personal wishes",
    conceptTitle: "What is a Will & Succession Protocol?",
    conceptDesc: "A legal instrument that expresses a person's final wishes regarding the distribution of their property, care of dependents, and designated executors after demise.",
    conceptPoints: [
      "Nominee ≠ Legal Heir: Supreme Court settled law states a nominee is only a temporary custodian/trustee. Real ownership passes only to legal heirs or as per Will.",
      "Registered Will: Executed before two witnesses and registered at Sub-Registrar Office (SRO) for irrefutable legal standing.",
      "Estate Executor: Trusted individual named in the Will empowered to carry out the deceased's exact wishes without family disputes."
    ],
    whyMatters: "Without a Will, assets are divided according to rigid personal succession laws which can trigger costly civil court delays, succession certificate costs (2-3% court fees), and family distress.",
    whyMattersPoints: [
      "Eliminates Family Disputes: Clear percentage distribution prevents bitterness among relatives.",
      "Smooth Property Transfer: Registered will allows direct municipal mutation without NOC disputes.",
      "Guardian for Minor Children: Specifies who cares for underage children if both parents pass away."
    ],
    infoHighlights: [
      { label: "Will Status", value: "Registered at SRO", hint: "Indiranagar Book IV Vol 182" },
      { label: "Primary Executor", value: "Rajesh Sharma (Brother)", hint: "Alternate: Sandeep Verma" },
      { label: "Legal Heirs Declared", value: "Spouse & 2 Children", hint: "Class I Legal Heirs" },
      { label: "Original Will Location", value: "SBI Safe Custody Locker #142", hint: "Key in Master Bedroom Safe" }
    ],
    actionSteps: [
      {
        stepNumber: 1,
        title: "Locate Original Signed Will",
        description: "Retrieve from SBI Safe Deposit Locker #142. A certified advocate copy is also stored in Safe Binder #7."
      },
      {
        stepNumber: 2,
        title: "Notify Designated Executor",
        description: "Contact Mr. Rajesh Sharma (+91 98450 44332). The executor is legally authorized to administer the estate."
      },
      {
        stepNumber: 3,
        title: "Consult Family Advocate",
        description: "Contact Adv. N. S. Murthy (+91 98450 77889) for obtaining Probate if required (mandatory in Mumbai/Chennai/Kolkata presidencies)."
      },
      {
        stepNumber: 4,
        title: "Respect Personal Wishes",
        description: "Read the personal letter and funeral wishes in Section 24 for final rites and family guidance."
      }
    ],
    documents: [
      { name: "Original Registered Will & Codicils", location: "SBI Locker #142 (Copy in Safe Binder #7)", available: true, type: "Physical" },
      { name: "Class I Legal Heir Certificates", location: "Safe Binder #7", available: true, type: "Physical" },
      { name: "Advocate Legal Opinion & Witness Affidavit", location: "Safe Binder #7", available: true, type: "Physical" }
    ],
    contacts: [
      { institution: "Adv. N. S. Murthy (Legal Counsel)", purpose: "Probate & Succession Advisor", phone: "+91 98450 77889", email: "nsmurthy.adv@gmail.com" },
      { institution: "Mr. Rajesh Sharma (Estate Executor)", purpose: "Designated Will Executor", phone: "+91 98450 44332" },
      { institution: "Indiranagar Sub-Registrar Office", purpose: "Registration records & certified copies", phone: "080 2528 5566", website: "https://kaveri.karnataka.gov.in" }
    ],
    checklist: [
      { id: "succ-chk-1", text: "Physical custody of registered Will verified in SBI locker and home safe copy", completed: true },
      { id: "succ-chk-2", text: "Executor (Rajesh Sharma) briefed on their role and document locations", completed: true },
      { id: "succ-chk-3", text: "Nominee alignment checked: all institutional nominees match the beneficiaries named in the Will", completed: true }
    ]
  }
};
