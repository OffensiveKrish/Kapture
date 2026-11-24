package com.creditcardmanager.app.ui.components



import android.graphics.BitmapFactory

import androidx.compose.foundation.BorderStroke

import androidx.compose.foundation.Image

import androidx.compose.foundation.background

import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip

import androidx.compose.foundation.layout.Box

import androidx.compose.foundation.layout.defaultMinSize

import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.layout.size

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.Surface

import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.runtime.remember

import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.graphics.asImageBitmap

import androidx.compose.ui.graphics.painter.BitmapPainter

import androidx.compose.ui.layout.ContentScale

import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.text.font.FontFamily

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.text.style.TextAlign

import androidx.compose.ui.unit.Dp

import androidx.compose.ui.unit.dp

import androidx.compose.ui.unit.sp

import java.util.concurrent.ConcurrentHashMap



/**

 * Authoritative, centralized registry and renderer of verified corporate brand identities

 * for all recognized Indian Banks, Card Issuers, and Fintechs.

 *

 * Provides:

 * 1. Normalized alias and fuzzy name matching (handling all variations, suffixes, and co-branded names)

 * 2. High-performance O(1) in-memory resolution caching

 * 3. Local PNG assets from assets/banks/<slug>.png — zero network dependency

 * 4. Graceful monogram fallback for unrecognized issuers

 */

object BankBrandAssets {



    data class BankBranding(

        val displayName: String,

        val officialCode: String,

        val brandColor: Color,

        val accentColor: Color,

        val secondaryAccent: Color,

        val pillBg: Color,

        val logoType: BankLogoType

    )



    data class IndianBankItem(

        val bankName: String,

        val shortName: String,

        val officialCode: String,

        val logoType: BankLogoType = BankLogoType.GENERIC,

        val category: String = "Commercial Bank",

        val website: String = ""

    )



    // Maps BankLogoType → asset filename slug (under assets/banks/<slug>.png)

    // If null → no local asset, fall back to monogram

    private val logoTypeToSlug: Map<BankLogoType, String?> = mapOf(

        BankLogoType.HDFC             to "hdfc",

        BankLogoType.SBI              to "sbin",

        BankLogoType.ICICI            to "icic",

        BankLogoType.AXIS             to "utib",

        BankLogoType.KOTAK            to "kkbk",

        BankLogoType.BOB              to "barb",

        BankLogoType.INDUSIND         to "indb",

        BankLogoType.RBL              to "ratn",

        BankLogoType.IDFC             to "idfb",

        BankLogoType.YES_BANK         to "yesb",

        BankLogoType.STANDARD_CHARTERED to "scbl",

        BankLogoType.FEDERAL          to "fdrl",

        BankLogoType.BANDHAN          to "bdbl",

        BankLogoType.AU_BANK          to "aubl",

        BankLogoType.PNB              to "punb",

        BankLogoType.CANARA           to "cnrb",

        BankLogoType.UNION_BANK       to "ubin",

        BankLogoType.BOI              to "bkid",

        BankLogoType.IDBI             to "ibkl",

        BankLogoType.CENTRAL_BANK     to "cbin",

        BankLogoType.INDIAN_BANK      to "idib",

        BankLogoType.IOB              to "ioba",

        BankLogoType.UCO              to "ucba",

        BankLogoType.BOM              to "mahb",

        BankLogoType.PUNJAB_AND_SIND  to "psib",

        BankLogoType.SOUTH_INDIAN     to "sibl",

        BankLogoType.KARUR_VYSYA      to "kvbl",

        BankLogoType.CITY_UNION       to "ciub",

        BankLogoType.KARNATAKA_BANK   to "karb",

        BankLogoType.PAYTM            to "pytm",

        BankLogoType.AIRTEL           to "airp",

        // Small Finance Banks & Commercial Banks

        BankLogoType.SLICE            to "upi/slice",

        BankLogoType.NORTH_EAST_SFB   to "nesf",

        BankLogoType.CAPITAL_SFB      to "clbl",

        BankLogoType.SHIVALIK         to "smcb",

        BankLogoType.NSDL_PAYMENTS    to "upi/nsdl-payments-bank",

        BankLogoType.HSBC             to "hsbc",

        BankLogoType.DBS              to "dbss",

        BankLogoType.CITI             to "citi",

        BankLogoType.BARCLAYS         to "barc",

        BankLogoType.CSB              to "csbk",

        BankLogoType.DCB              to "dcbl",

        BankLogoType.DHANLAXMI        to "dlxb",

        BankLogoType.NAINITAL         to "ntbl",

        BankLogoType.TAMILNAD_MERCANTILE to "tmbl",

        BankLogoType.FINO             to "fino",

        BankLogoType.JIO_PAYMENTS     to "jiop",

        BankLogoType.INDIA_POST       to "ipos",

        BankLogoType.JAMMU_KASHMIR    to "jaka",

        BankLogoType.UJJIVAN          to "ujvn",

        BankLogoType.ESAF             to "esmf",

        BankLogoType.EQUITAS          to "esfb",

        BankLogoType.JANA             to "jsfb",

        BankLogoType.SURYODAY         to "sury",

        BankLogoType.UTKARSH          to "utks",

        BankLogoType.DEUTSCHE_BANK    to "deut",

        BankLogoType.BANK_OF_AMERICA  to "bofa",

        BankLogoType.JP_MORGAN        to "chas",

        BankLogoType.ANZ              to "anzb",

        BankLogoType.SMBC             to "smbc",

        BankLogoType.AB_BANK          to "abbl",

        BankLogoType.BBK              to "bbkm",

        BankLogoType.BOC              to "bcey",

        BankLogoType.SCOTIABANK       to "nosc",

        BankLogoType.BNP_PARIBAS      to "bnpa",

        BankLogoType.RABOBANK         to "rabo",

        BankLogoType.CTBC             to "ctcb",

        BankLogoType.FAB              to "nbad",

        BankLogoType.FIRSTRAND        to "firn",

        BankLogoType.KEB_HANA         to "koex",

        BankLogoType.KOOKMIN          to "kbkb",

        BankLogoType.MASHREQ          to "mshq",

        BankLogoType.MIZUHO           to "mhcb",

        BankLogoType.QNB              to "qnba",

        BankLogoType.SBM              to "stcb",

        BankLogoType.SHINHAN          to "shbk",

        BankLogoType.SOCIETE_GENERALE to "soge",

        BankLogoType.SONALI           to "sbld",

        BankLogoType.UOB              to "uovb",

        BankLogoType.WOORI            to "hvbk",

        BankLogoType.AMEX             to "amex",

        BankLogoType.ONECARD          to null,

        BankLogoType.SCAPIA           to "fdrl",

        BankLogoType.JUPITER          to "upi/jupiter",

        BankLogoType.FI_MONEY         to "fdrl",

        BankLogoType.MUFG             to "botm",

        BankLogoType.SBERBANK         to "sabr",

        BankLogoType.EMIRATES_NBD     to "ebil",

        BankLogoType.ICBC             to "icbk",

        BankLogoType.CREDIT_AGRICOLE  to "crly",

        BankLogoType.MAYBANK          to "ibbk",

        BankLogoType.IBK              to "ibko",

        BankLogoType.NATWEST_MARKETS  to "abna",

        BankLogoType.BANK_OF_CHINA    to "bkch",

        BankLogoType.DOHA_BANK        to "dohb",

        BankLogoType.VTB_BANK         to "vtbr",

        BankLogoType.NONGHYUP_BANK    to "nhbk",

        BankLogoType.UBS              to "ubsw",

        BankLogoType.RRB_APGB         to "apgb",

        BankLogoType.RRB_AGVB         to "agvb",

        BankLogoType.RRB_APRB         to "aprb",

        BankLogoType.RRB_BGB          to "bgb",

        BankLogoType.RRB_CGB          to "cgb",

        BankLogoType.RRB_GGB          to "ggb",

        BankLogoType.RRB_HGB          to "shgb",

        BankLogoType.RRB_HPGB         to "hpgb",

        BankLogoType.RRB_JRGB         to "jrgb",

        BankLogoType.RRB_JKGB         to "jkgb",

        BankLogoType.RRB_KGB          to "kgb",

        BankLogoType.RRB_KLGB         to "klgb",

        BankLogoType.RRB_MAHG         to "mahg",

        BankLogoType.RRB_MPGB         to "mpgb",

        BankLogoType.RRB_MRB          to "mrb",

        BankLogoType.RRB_MGRB         to "mgrb",

        BankLogoType.RRB_MZRB         to "mzrb",

        BankLogoType.RRB_NRB          to "nrb",

        BankLogoType.RRB_OGB          to "ogb",

        BankLogoType.RRB_PGB          to "pgb",

        BankLogoType.RRB_PYGB         to "pygb",

        BankLogoType.RRB_RGB          to "rgb",

        BankLogoType.RRB_TNGB         to "tngb",

        BankLogoType.RRB_TGB          to "tgb",

        BankLogoType.RRB_TGBR         to "tgbr",

        BankLogoType.RRB_UPGB         to "upgb",

        BankLogoType.RRB_UKGB         to "ukgb",

        BankLogoType.RRB_WBGB         to "wbgb",

        BankLogoType.GENERIC          to null,

    )



    val POPULAR_BANKS: List<IndianBankItem> = listOf(

        IndianBankItem("HDFC Bank", "HDFC", "HDFC", BankLogoType.HDFC, "Private Sector Bank", "https://www.hdfcbank.com"),

        IndianBankItem("State Bank of India", "SBI", "SBI", BankLogoType.SBI, "Public Sector Bank", "https://sbi.co.in"),

        IndianBankItem("ICICI Bank", "ICICI", "ICICI", BankLogoType.ICICI, "Private Sector Bank", "https://www.icicibank.com"),

        IndianBankItem("Axis Bank", "Axis", "AXIS", BankLogoType.AXIS, "Private Sector Bank", "https://www.axisbank.com"),

        IndianBankItem("Kotak Mahindra Bank", "Kotak", "KOTAK", BankLogoType.KOTAK, "Private Sector Bank", "https://www.kotak.com"),

        IndianBankItem("Bank of Baroda", "BOB", "BOB", BankLogoType.BOB, "Public Sector Bank", "https://www.bankofbaroda.in"),

        IndianBankItem("IDFC FIRST Bank", "IDFC FIRST", "IDFC", BankLogoType.IDFC, "Private Sector Bank", "https://www.idfcfirstbank.com"),

        IndianBankItem("IndusInd Bank", "IndusInd", "INDUSIND", BankLogoType.INDUSIND, "Private Sector Bank", "https://www.indusind.com"),

        IndianBankItem("Punjab National Bank", "PNB", "PNB", BankLogoType.PNB, "Public Sector Bank", "https://www.pnbindia.in"),

        IndianBankItem("Canara Bank", "Canara", "CANARA", BankLogoType.CANARA, "Public Sector Bank", "https://canarabank.com"),

        IndianBankItem("Union Bank of India", "Union", "UNION", BankLogoType.UNION_BANK, "Public Sector Bank", "https://www.unionbankofindia.co.in"),

        IndianBankItem("AU Small Finance Bank Ltd.", "AU SFB", "AUBANK", BankLogoType.AU_BANK, "Small Finance Bank", "https://www.aubank.in"),

        IndianBankItem("RBL Bank", "RBL", "RBL", BankLogoType.RBL, "Private Sector Bank", "https://www.rblbank.com"),

        IndianBankItem("Yes Bank", "Yes Bank", "YES", BankLogoType.YES_BANK, "Private Sector Bank", "https://www.yesbank.in"),

        IndianBankItem("Standard Chartered", "StanChart", "SCB", BankLogoType.STANDARD_CHARTERED, "Foreign Bank", "https://www.sc.com/in"),

        IndianBankItem("Federal Bank", "Federal", "FEDERAL", BankLogoType.FEDERAL, "Private Sector Bank", "https://www.federalbank.co.in"),

        IndianBankItem("American Express", "Amex", "AMEX", BankLogoType.AMEX, "Foreign Bank", "https://www.americanexpress.com/in"),

        IndianBankItem("OneCard", "OneCard", "ONECARD", BankLogoType.ONECARD, "Credit Card Issuer", "https://www.getonecard.app"),

        IndianBankItem("slice Small Finance Bank", "slice SFB", "SLICE", BankLogoType.SLICE, "Small Finance Bank", "https://slice.bank.in"),

        IndianBankItem("Jupiter", "Jupiter", "JUPITER", BankLogoType.JUPITER, "Fintech & Banking", "https://jupiter.money"),

        IndianBankItem("Bandhan Bank", "Bandhan", "BANDHAN", BankLogoType.BANDHAN, "Private Sector Bank", "https://bandhanbank.com")

    )



    val ALL_INDIAN_BANKS: List<IndianBankItem> = listOf(

        // 1. PUBLIC SECTOR BANKS

        IndianBankItem("State Bank of India", "SBI", "SBIN", BankLogoType.SBI, "Public Sector Banks", "https://sbi.co.in"),

        IndianBankItem("Punjab National Bank", "PNB", "PUNB", BankLogoType.PNB, "Public Sector Banks", "https://www.pnbindia.in"),

        IndianBankItem("Bank of Baroda", "BOB", "BARB", BankLogoType.BOB, "Public Sector Banks", "https://www.bankofbaroda.in"),

        IndianBankItem("Canara Bank", "Canara Bank", "CNRB", BankLogoType.CANARA, "Public Sector Banks", "https://canarabank.com"),

        IndianBankItem("Union Bank of India", "Union Bank", "UBIN", BankLogoType.UNION_BANK, "Public Sector Banks", "https://www.unionbankofindia.co.in"),

        IndianBankItem("Bank of India", "Bank of India", "BKID", BankLogoType.BOI, "Public Sector Banks", "https://bankofindia.co.in"),

        IndianBankItem("Indian Bank", "Indian Bank", "IDIB", BankLogoType.INDIAN_BANK, "Public Sector Banks", "https://indianbank.in"),

        IndianBankItem("Central Bank of India", "Central Bank", "CBIN", BankLogoType.CENTRAL_BANK, "Public Sector Banks", "https://www.centralbankofindia.co.in"),

        IndianBankItem("Indian Overseas Bank", "IOB", "IOBA", BankLogoType.IOB, "Public Sector Banks", "https://www.iob.in"),

        IndianBankItem("UCO Bank", "UCO Bank", "UCBA", BankLogoType.UCO, "Public Sector Banks", "https://www.ucobank.com"),

        IndianBankItem("Bank of Maharashtra", "Bank of Maharashtra", "MAHB", BankLogoType.BOM, "Public Sector Banks", "https://bankofmaharashtra.in"),

        IndianBankItem("Punjab & Sind Bank", "Punjab & Sind", "PSIB", BankLogoType.PUNJAB_AND_SIND, "Public Sector Banks", "https://punjabandsindbank.co.in"),



        // 2. PRIVATE SECTOR BANKS

        IndianBankItem("HDFC Bank Ltd.", "HDFC Bank", "HDFC", BankLogoType.HDFC, "Private Sector Banks", "https://www.hdfcbank.com"),

        IndianBankItem("ICICI Bank Ltd.", "ICICI Bank", "ICIC", BankLogoType.ICICI, "Private Sector Banks", "https://www.icicibank.com"),

        IndianBankItem("Axis Bank Ltd.", "Axis Bank", "UTIB", BankLogoType.AXIS, "Private Sector Banks", "https://www.axisbank.com"),

        IndianBankItem("Kotak Mahindra Bank Ltd.", "Kotak", "KKBK", BankLogoType.KOTAK, "Private Sector Banks", "https://www.kotak.com"),

        IndianBankItem("IndusInd Bank Ltd.", "IndusInd Bank", "INDB", BankLogoType.INDUSIND, "Private Sector Banks", "https://www.indusind.com"),

        IndianBankItem("IDFC FIRST Bank Limited", "IDFC FIRST Bank", "IDFB", BankLogoType.IDFC, "Private Sector Banks", "https://www.idfcfirstbank.com"),

        IndianBankItem("Yes Bank Ltd.", "YES Bank", "YESB", BankLogoType.YES_BANK, "Private Sector Banks", "https://www.yesbank.in"),

        IndianBankItem("Federal Bank Ltd.", "Federal Bank", "FDRL", BankLogoType.FEDERAL, "Private Sector Banks", "https://www.federalbank.co.in"),

        IndianBankItem("RBL Bank Ltd.", "RBL Bank", "RATN", BankLogoType.RBL, "Private Sector Banks", "https://www.rblbank.com"),

        IndianBankItem("Bandhan Bank Ltd.", "Bandhan Bank", "BDBL", BankLogoType.BANDHAN, "Private Sector Banks", "https://bandhanbank.com"),

        IndianBankItem("IDBI Bank Limited", "IDBI Bank", "IBKL", BankLogoType.IDBI, "Private Sector Banks", "https://www.idbibank.in"),

        IndianBankItem("Jammu & Kashmir Bank Ltd.", "Jammu & Kashmir Bank", "JAKA", BankLogoType.JAMMU_KASHMIR, "Private Sector Banks", "https://www.jkbank.com"),

        IndianBankItem("City Union Bank Ltd.", "CUB", "CIUB", BankLogoType.CITY_UNION, "Private Sector Banks", "https://www.cityunionbank.com"),

        IndianBankItem("Karur Vysya Bank Ltd.", "Karur Vysya Bank", "KVBL", BankLogoType.KARUR_VYSYA, "Private Sector Banks", "https://www.kvb.co.in"),

        IndianBankItem("Karnataka Bank Ltd.", "Karnataka Bank", "KARB", BankLogoType.KARNATAKA_BANK, "Private Sector Banks", "https://karnatakabank.com"),

        IndianBankItem("South Indian Bank Ltd.", "South Indian Bank", "SIBL", BankLogoType.SOUTH_INDIAN, "Private Sector Banks", "https://www.southindianbank.com"),

        IndianBankItem("Tamilnad Mercantile Bank Ltd.", "TMB", "TMBL", BankLogoType.TAMILNAD_MERCANTILE, "Private Sector Banks", "https://www.tmb.in"),

        IndianBankItem("CSB Bank Limited", "CSB Bank", "CSBK", BankLogoType.CSB, "Private Sector Banks", "https://www.csb.co.in"),

        IndianBankItem("DCB Bank Ltd.", "DCB Bank", "DCBL", BankLogoType.DCB, "Private Sector Banks", "https://www.dcbbank.com"),

        IndianBankItem("Dhanlaxmi Bank Ltd.", "Dhanlaxmi Bank", "DLXB", BankLogoType.DHANLAXMI, "Private Sector Banks", "https://www.dhanbank.com"),

        IndianBankItem("Nainital Bank Ltd.", "Nainital Bank", "NTBL", BankLogoType.NAINITAL, "Private Sector Banks", "https://www.nainitalbank.co.in"),



        // 3. SMALL FINANCE BANKS (11)

        IndianBankItem("AU Small Finance Bank Ltd.", "AU SFB", "AUBL", BankLogoType.AU_BANK, "Small Finance Banks", "https://www.aubank.in"),

        IndianBankItem("Capital Small Finance Bank Ltd.", "Capital SFB", "CLBL", BankLogoType.CAPITAL_SFB, "Small Finance Banks", "https://www.capitalbank.co.in"),

        IndianBankItem("Equitas Small Finance Bank Ltd.", "Equitas SFB", "ESFB", BankLogoType.EQUITAS, "Small Finance Banks", "https://www.equitasbank.com"),

        IndianBankItem("ESAF Small Finance Bank Ltd.", "ESAF SFB", "ESMF", BankLogoType.ESAF, "Small Finance Banks", "https://www.esafbank.com"),

        IndianBankItem("Jana Small Finance Bank Ltd.", "Jana SFB", "JSFB", BankLogoType.JANA, "Small Finance Banks", "https://www.janabank.com"),

        IndianBankItem("slice Small Finance Bank Limited", "slice SFB", "SLICE", BankLogoType.SLICE, "Small Finance Banks", "https://slice.bank.in"),

        IndianBankItem("Shivalik Small Finance Bank Ltd.", "Shivalik SFB", "SMCB", BankLogoType.SHIVALIK, "Small Finance Banks", "https://shivalikbank.com"),

        IndianBankItem("Suryoday Small Finance Bank Ltd.", "Suryoday SFB", "SURY", BankLogoType.SURYODAY, "Small Finance Banks", "https://www.suryodaybank.com"),

        IndianBankItem("Ujjivan Small Finance Bank Ltd.", "Ujjivan SFB", "UJVN", BankLogoType.UJJIVAN, "Small Finance Banks", "https://www.ujjivansfb.in"),

        IndianBankItem("Unity Small Finance Bank Ltd.", "Unity SFB", "UNITY", BankLogoType.GENERIC, "Small Finance Banks", "https://theunitybank.com"),

        IndianBankItem("Utkarsh Small Finance Bank Ltd.", "Utkarsh SFB", "UTKS", BankLogoType.UTKARSH, "Small Finance Banks", "https://www.utkarsh.bank"),



        // 4. PAYMENTS BANKS (6)

        IndianBankItem("Airtel Payments Bank Ltd.", "Airtel PB", "AIRP", BankLogoType.AIRTEL, "Payments Banks", "https://www.airtel.in/bank"),

        IndianBankItem("Fino Payments Bank Ltd.", "Fino PB", "FINO", BankLogoType.FINO, "Payments Banks", "https://www.finobank.com"),

        IndianBankItem("India Post Payments Bank Ltd.", "India Post PB", "IPOS", BankLogoType.INDIA_POST, "Payments Banks", "https://www.ippbonline.com"),

        IndianBankItem("Jio Payments Bank Ltd.", "Jio PB", "JIOP", BankLogoType.JIO_PAYMENTS, "Payments Banks", "https://www.jiopaymentsbank.com"),

        IndianBankItem("NSDL Payments Bank Limited", "NSDL PB", "NSPB", BankLogoType.NSDL_PAYMENTS, "Payments Banks", "https://nsdlpayments.bank.in"),

        IndianBankItem("Paytm Payments Bank Ltd.", "Paytm PB", "PYTM", BankLogoType.PAYTM, "Payments Banks", "https://www.paytmbank.com"),



        // 5. FOREIGN BANKS (44)

        IndianBankItem("AB Bank Ltd.", "AB Bank", "ABBL", BankLogoType.AB_BANK, "Foreign Banks", "https://abbl.com"),

        IndianBankItem("American Express Banking Corp.", "Amex", "AMEX", BankLogoType.AMEX, "Foreign Banks", "https://www.americanexpress.com/in"),

        IndianBankItem("Australia and New Zealand Banking Group Ltd. (ANZ)", "ANZ", "ANZB", BankLogoType.ANZ, "Foreign Banks", "https://www.anz.com/india"),

        IndianBankItem("Bank of America N.A.", "Bank of America", "BOFA", BankLogoType.BANK_OF_AMERICA, "Foreign Banks", "https://www.bankofamerica.com"),

        IndianBankItem("Bank of Bahrain and Kuwait B.S.C.", "Bank of Bahrain and Kuwait", "BBKM", BankLogoType.BBK, "Foreign Banks", "https://www.bbkindia.com"),

        IndianBankItem("Bank of Ceylon", "Bank of Ceylon", "BCEY", BankLogoType.BOC, "Foreign Banks", "https://www.boc.lk"),

        IndianBankItem("Bank of China Limited", "Bank of China", "BKCH", BankLogoType.BANK_OF_CHINA, "Foreign Banks", "https://www.bankofchina.com/in"),

        IndianBankItem("Bank of Nova Scotia (Scotiabank)", "Bank of Nova Scotia", "NOSC", BankLogoType.SCOTIABANK, "Foreign Banks", "https://www.scotiabank.com"),

        IndianBankItem("Barclays Bank Plc.", "Barclays Bank", "BARC", BankLogoType.BARCLAYS, "Foreign Banks", "https://www.barclays.in"),

        IndianBankItem("BNP Paribas", "BNP Paribas", "BNPA", BankLogoType.BNP_PARIBAS, "Foreign Banks", "https://www.bnpparibas.co.in"),

        IndianBankItem("Citibank N.A.", "Citibank", "CITI", BankLogoType.CITI, "Foreign Banks", "https://www.citigroup.com"),

        IndianBankItem("Cooperatieve Rabobank U.A.", "Cooperatieve Rabobank U.A.", "RABO", BankLogoType.RABOBANK, "Foreign Banks", "https://www.rabobank.com"),

        IndianBankItem("Credit Agricole Corporate & Investment Bank", "Credit Agricole", "CRLY", BankLogoType.CREDIT_AGRICOLE, "Foreign Banks", "https://www.ca-cib.com"),

        IndianBankItem("CTBC Bank Co., Ltd.", "CTBC Bank Co.,", "CTCB", BankLogoType.CTBC, "Foreign Banks", "https://www.ctbcbank.com"),

        IndianBankItem("DBS Bank India Limited", "DBS Bank India", "DBSS", BankLogoType.DBS, "Foreign Banks", "https://www.dbs.com/in"),

        IndianBankItem("Deutsche Bank A.G.", "Deutsche Bank", "DEUT", BankLogoType.DEUTSCHE_BANK, "Foreign Banks", "https://www.db.com/india"),

        IndianBankItem("Doha Bank Q.P.S.C", "Doha Bank", "DOHB", BankLogoType.DOHA_BANK, "Foreign Banks", "http://dohabank.co.in"),

        IndianBankItem("Emirates NBD Bank (P.J.S.C.)", "Emirates NBD", "EBIL", BankLogoType.EMIRATES_NBD, "Foreign Banks", "https://www.emiratesnbd.com"),

        IndianBankItem("First Abu Dhabi Bank PJSC", "FAB", "NBAD", BankLogoType.FAB, "Foreign Banks", "https://www.bankfab.com/en-in"),

        IndianBankItem("FirstRand Bank Limited", "FirstRand Bank", "FIRN", BankLogoType.FIRSTRAND, "Foreign Banks", "https://www.firstrand.co.in"),

        IndianBankItem("Hong Kong and Shanghai Banking Corporation (HSBC)", "HSBC", "HSBC", BankLogoType.HSBC, "Foreign Banks", "https://www.hsbc.co.in"),

        IndianBankItem("Industrial and Commercial Bank of China Ltd. (ICBC)", "ICBC", "ICBK", BankLogoType.ICBC, "Foreign Banks", "https://www.icbc-ltd.com"),

        IndianBankItem("Industrial Bank of Korea", "IBK", "IBKO", BankLogoType.IBK, "Foreign Banks", "https://global.ibk.co.kr"),

        IndianBankItem("J.P. Morgan Chase Bank N.A.", "J.P. Morgan Chase Bank", "CHAS", BankLogoType.JP_MORGAN, "Foreign Banks", "https://www.jpmorgan.com/IN/en/about-us"),

        IndianBankItem("JSC VTB Bank", "VTB Bank", "VTBR", BankLogoType.VTB_BANK, "Foreign Banks", "https://vtb.bank.in"),

        IndianBankItem("KEB Hana Bank", "KEB Hana Bank", "KOEX", BankLogoType.KEB_HANA, "Foreign Banks", "https://global.1qbank.com"),

        IndianBankItem("Kookmin Bank", "Kookmin Bank", "KBKB", BankLogoType.KOOKMIN, "Foreign Banks", "https://www.kbstar.com"),

        IndianBankItem("Mashreq Bank P.S.C", "Mashreq Bank", "MSHQ", BankLogoType.MASHREQ, "Foreign Banks", "https://www.mashreq.com/in"),

        IndianBankItem("Mizuho Bank Ltd.", "Mizuho Bank", "MHCB", BankLogoType.MIZUHO, "Foreign Banks", "https://www.mizuhogroup.com"),

        IndianBankItem("MUFG Bank Ltd. (Bank of Tokyo-Mitsubishi UFJ)", "MUFG", "BOTM", BankLogoType.MUFG, "Foreign Banks", "https://www.mufg.jp"),

        IndianBankItem("NatWest Markets Plc (ABN AMRO)", "NatWest Markets", "ABNA", BankLogoType.NATWEST_MARKETS, "Foreign Banks", "https://www.natwestmarkets.com"),

        IndianBankItem("NongHyup Bank", "NongHyup Bank", "NHBK", BankLogoType.NONGHYUP_BANK, "Foreign Banks", "https://nonghyup.bank.in"),

        IndianBankItem("PT Bank Maybank Indonesia", "Maybank", "IBBK", BankLogoType.MAYBANK, "Foreign Banks", "https://www.maybank.co.id"),

        IndianBankItem("Qatar National Bank (Q.P.S.C.)", "QNB", "QNBA", BankLogoType.QNB, "Foreign Banks", "https://www.qnb.com"),

        IndianBankItem("SBM Bank (India) Limited", "SBM Bank", "STCB", BankLogoType.SBM, "Foreign Banks", "https://www.sbmbank.co.in"),

        IndianBankItem("Sberbank", "Sberbank", "SABR", BankLogoType.SBERBANK, "Foreign Banks", "https://www.sberbank.ru"),

        IndianBankItem("Shinhan Bank", "Shinhan Bank", "SHBK", BankLogoType.SHINHAN, "Foreign Banks", "https://www.shinhanglobal.com"),

        IndianBankItem("Societe Generale", "Societe Generale", "SOGE", BankLogoType.SOCIETE_GENERALE, "Foreign Banks", "https://www.societegenerale.asia"),

        IndianBankItem("Sonali Bank Ltd.", "Sonali Bank", "SBLD", BankLogoType.SONALI, "Foreign Banks", "http://www.sonalibank.com.bd"),

        IndianBankItem("Standard Chartered Bank", "StanChart", "SCBL", BankLogoType.STANDARD_CHARTERED, "Foreign Banks", "https://www.sc.com/in"),

        IndianBankItem("Sumitomo Mitsui Banking Corporation (SMBC)", "SMBC", "SMBC", BankLogoType.SMBC, "Foreign Banks", "https://www.smbc.co.jp/global"),

        IndianBankItem("UBS AG", "UBS", "UBSW", BankLogoType.UBS, "Foreign Banks", "https://www.ubs.com/in"),

        IndianBankItem("United Overseas Bank Limited (UOB)", "UOB", "UOVB", BankLogoType.UOB, "Foreign Banks", "https://www.uob.com.sg"),

        IndianBankItem("Woori Bank", "Woori Bank", "HVBK", BankLogoType.WOORI, "Foreign Banks", "https://go.wooribank.com/in"),



        // 6. REGIONAL RURAL BANKS (28)

        IndianBankItem("Andhra Pradesh Grameena Bank", "APGB", "APGB", BankLogoType.RRB_APGB, "Regional Rural Banks", "https://www.apgb.bank.in/"),

        IndianBankItem("Assam Gramin Bank", "AGVB", "AGVB", BankLogoType.RRB_AGVB, "Regional Rural Banks", "https://agvb.bank.in/"),

        IndianBankItem("Arunachal Pradesh Rural Bank", "APRB", "APRB", BankLogoType.RRB_APRB, "Regional Rural Banks", "http://www.aprb.bank.in/"),

        IndianBankItem("Bihar Gramin Bank", "BGB", "BGB", BankLogoType.RRB_BGB, "Regional Rural Banks", "http://www.bgb.bank.in/"),

        IndianBankItem("Chhattisgarh Gramin Bank", "CGB", "CGB", BankLogoType.RRB_CGB, "Regional Rural Banks", "http://www.cgb.bank.in/"),

        IndianBankItem("Gujarat Gramin Bank", "GGB", "GGB", BankLogoType.RRB_GGB, "Regional Rural Banks", "http://www.ggb.bank.in/"),

        IndianBankItem("Haryana Gramin Bank", "HGB", "SHGB", BankLogoType.RRB_HGB, "Regional Rural Banks", "http://www.shgb.bank.in/"),

        IndianBankItem("Himachal Pradesh Gramin Bank", "HPGB", "HPGB", BankLogoType.RRB_HPGB, "Regional Rural Banks", "http://www.hpgb.bank.in/"),

        IndianBankItem("Jharkhand Gramin Bank", "JRGB", "JRGB", BankLogoType.RRB_JRGB, "Regional Rural Banks", "http://www.jrgbank.bank.in/"),

        IndianBankItem("Jammu and Kashmir Grameen Bank", "JKGB", "JKGB", BankLogoType.RRB_JKGB, "Regional Rural Banks", "https://www.jkgrameen.bank.in/"),

        IndianBankItem("Karnataka Grameena Bank", "KGB", "KGB", BankLogoType.RRB_KGB, "Regional Rural Banks", "http://www.karnatakagb.bank.in/"),

        IndianBankItem("Kerala Grameena Bank", "KLGB", "KLGB", BankLogoType.RRB_KLGB, "Regional Rural Banks", "http://www.kgb.bank.in/"),

        IndianBankItem("Maharashtra Gramin Bank", "MGB", "MAHG", BankLogoType.RRB_MAHG, "Regional Rural Banks", "https://www.mahagramin.bank.in/"),

        IndianBankItem("Madhya Pradesh Gramin Bank", "MPGB", "MPGB", BankLogoType.RRB_MPGB, "Regional Rural Banks", "http://www.mpgb.bank.in/"),

        IndianBankItem("Manipur Rural Bank", "MRB", "MRB", BankLogoType.RRB_MRB, "Regional Rural Banks", "http://www.manipurrural.bank.in/"),

        IndianBankItem("Meghalaya Rural Bank", "MGRB", "MGRB", BankLogoType.RRB_MGRB, "Regional Rural Banks", "http://www.meghalayaruralbank.bank.in/"),

        IndianBankItem("Mizoram Rural Bank", "MZRB", "MZRB", BankLogoType.RRB_MZRB, "Regional Rural Banks", "http://www.mrb.bank.in/"),

        IndianBankItem("Nagaland Rural Bank", "NRB", "NRB", BankLogoType.RRB_NRB, "Regional Rural Banks", "http://www.nrb.bank.in/"),

        IndianBankItem("Odisha Grameen Bank", "OGB", "OGB", BankLogoType.RRB_OGB, "Regional Rural Banks", "http://www.odishabank.bank.in/"),

        IndianBankItem("Punjab Gramin Bank", "PGB", "PGB", BankLogoType.RRB_PGB, "Regional Rural Banks", "http://www.pgb.bank.in/"),

        IndianBankItem("Puducherry Grama Bank", "PYGB", "PYGB", BankLogoType.RRB_PYGB, "Regional Rural Banks", "http://www.pygb.bank.in/"),

        IndianBankItem("Rajasthan Gramin Bank", "RGB", "RGB", BankLogoType.RRB_RGB, "Regional Rural Banks", "http://www.rgb.bank.in/"),

        IndianBankItem("Tamil Nadu Grama Bank", "TNGB", "TNGB", BankLogoType.RRB_TNGB, "Regional Rural Banks", "http://www.tngb.bank.in/"),

        IndianBankItem("Telangana Grameena Bank", "TGB", "TGB", BankLogoType.RRB_TGB, "Regional Rural Banks", "http://www.tgb.bank.in/"),

        IndianBankItem("Tripura Gramin Bank", "TGBR", "TGBR", BankLogoType.RRB_TGBR, "Regional Rural Banks", "http://www.tripuragramin.bank.in/"),

        IndianBankItem("Uttar Pradesh Gramin Bank", "UPGB", "UPGB", BankLogoType.RRB_UPGB, "Regional Rural Banks", "https://upgb.bank.in/"),

        IndianBankItem("Uttarakhand Gramin Bank", "UKGB", "UKGB", BankLogoType.RRB_UKGB, "Regional Rural Banks", "http://www.ukgb.bank.in/"),

        IndianBankItem("West Bengal Gramin Bank", "WBGB", "WBGB", BankLogoType.RRB_WBGB, "Regional Rural Banks", "https://www.wbgb.bank.in/")

    )



    enum class BankLogoType {

        HDFC, SBI, ICICI, AXIS, KOTAK, AMEX, BOB, INDUSIND, RBL, IDFC,

        YES_BANK, STANDARD_CHARTERED, FEDERAL, ONECARD, SLICE, BANDHAN,

        AU_BANK, PNB, CANARA, UNION_BANK, BOI, HSBC, DBS, CITI, BARCLAYS,

        IDBI, CENTRAL_BANK, INDIAN_BANK, IOB, UCO, BOM, PUNJAB_AND_SIND,

        SOUTH_INDIAN, KARUR_VYSYA, CITY_UNION, KARNATAKA_BANK, PAYTM, AIRTEL,

        CSB, DCB, DHANLAXMI, NAINITAL, TAMILNAD_MERCANTILE,

        FINO, JIO_PAYMENTS, INDIA_POST, JAMMU_KASHMIR,

        UJJIVAN, ESAF, EQUITAS, JANA, SURYODAY, UTKARSH,

        CAPITAL_SFB, SHIVALIK, NORTH_EAST_SFB, NSDL_PAYMENTS,

        DEUTSCHE_BANK, BANK_OF_AMERICA, JP_MORGAN, ANZ, SMBC,

        AB_BANK, BBK, BOC, SCOTIABANK, BNP_PARIBAS, RABOBANK, CTBC,

        FAB, FIRSTRAND, KEB_HANA, KOOKMIN, MASHREQ, MIZUHO, QNB, SBM,

        SHINHAN, SOCIETE_GENERALE, SONALI, UOB, WOORI,

        MUFG, SBERBANK, EMIRATES_NBD, ICBC, CREDIT_AGRICOLE, MAYBANK, IBK, NATWEST_MARKETS,

        BANK_OF_CHINA, DOHA_BANK, VTB_BANK, NONGHYUP_BANK, UBS,

        RRB_APGB, RRB_AGVB, RRB_APRB, RRB_BGB, RRB_CGB, RRB_GGB, RRB_HGB,

        RRB_HPGB, RRB_JRGB, RRB_JKGB, RRB_KGB, RRB_KLGB, RRB_MAHG, RRB_MPGB,

        RRB_MRB, RRB_MGRB, RRB_MZRB, RRB_NRB, RRB_OGB, RRB_PGB, RRB_PYGB,

        RRB_RGB, RRB_TNGB, RRB_TGB, RRB_TGBR, RRB_UPGB, RRB_UKGB, RRB_WBGB,

        SCAPIA, JUPITER, FI_MONEY, GENERIC

    }



    // High-performance thread-safe memory cache for O(1) repeat resolution

    private val brandingCache = ConcurrentHashMap<String, BankBranding>()



    /**

     * Resolves the verified corporate branding and logo type based on issuer name or card name.

     */

    fun resolve(bankName: String, cardName: String = ""): BankBranding {

        val cacheKey = "${bankName.trim().lowercase()}|${cardName.trim().lowercase()}"

        return brandingCache.getOrPut(cacheKey) {

            resolveInternal(bankName, cardName)

        }

    }



    /** Returns the PNG asset path slug for the given logo type, or null if no asset exists. */

    fun getAssetSlug(logoType: BankLogoType): String? = logoTypeToSlug[logoType]



    private fun resolveInternal(bankName: String, cardName: String): BankBranding {

        val trimmedBank = bankName.trim()

        val rawCombined = "$bankName $cardName"

        val normalized = rawCombined.lowercase()

            .replace(Regex("[^a-z0-9]"), " ")

            .trim()

            .replace(Regex("\\s+"), " ")



        // Co-brand / Card override: If the card name explicitly indicates a major issuing bank

        // (e.g. Flipkart Axis, Amazon Pay ICICI, Airtel Axis, Tata Neu HDFC, Swiggy HDFC),

        // the issuer's brand MUST override any 3rd-party aggregator/payments bank name (e.g. Airtel, Paytm, PhonePe)!

        val isAggregatorOrPaymentsBank = trimmedBank.contains("Airtel", ignoreCase = true) ||

                trimmedBank.contains("Paytm", ignoreCase = true) ||

                trimmedBank.contains("PhonePe", ignoreCase = true) ||

                trimmedBank.contains("Mobikwik", ignoreCase = true) ||

                trimmedBank.contains("BBPS", ignoreCase = true) ||

                trimmedBank.contains("Freecharge", ignoreCase = true)



        val hasMajorIssuerCobrand = normalized.contains("axis") || normalized.contains("flipkart") ||

                normalized.contains("icici") || normalized.contains("amazon pay") ||

                normalized.contains("hdfc") || normalized.contains("tata neu") ||

                normalized.contains("sbi") || normalized.contains("simplyclick")



        if (!isAggregatorOrPaymentsBank || !hasMajorIssuerCobrand) {

            val canonicalMatch = if (trimmedBank.isNotBlank()) {

                POPULAR_BANKS.firstOrNull {

                    it.bankName.equals(trimmedBank, ignoreCase = true) ||

                            it.shortName.equals(trimmedBank, ignoreCase = true) ||

                            it.officialCode.equals(trimmedBank, ignoreCase = true)

                } ?: ALL_INDIAN_BANKS.firstOrNull {

                    it.bankName.equals(trimmedBank, ignoreCase = true) ||

                            it.shortName.equals(trimmedBank, ignoreCase = true) ||

                            it.officialCode.equals(trimmedBank, ignoreCase = true)

                }

            } else null



            if (canonicalMatch != null && canonicalMatch.logoType != BankLogoType.GENERIC) {

                val palette = getBankColorPalette(canonicalMatch.logoType)

                return BankBranding(

                    displayName = canonicalMatch.bankName,

                    officialCode = canonicalMatch.officialCode,

                    brandColor = palette.brandColor,

                    accentColor = palette.accentColor,

                    secondaryAccent = palette.secondaryAccent,

                    pillBg = palette.pillBg,

                    logoType = canonicalMatch.logoType

                )

            }

        }



        return when {

            // HDFC Bank & Co-brands (Tata Neu, Millennia, MoneyBack, Regalia, Infinia, Swiggy)

            normalized.contains("hdfc") || normalized.contains("tata neu") || normalized.contains("moneyback") ||

                    normalized.contains("regalia") || normalized.contains("infinia") -> BankBranding(

                displayName = "HDFC Bank",

                officialCode = "HDFC",

                brandColor = Color(0xFF004C8F),

                accentColor = Color(0xFFED232A),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.HDFC

            )



            // State Bank of India & SBI Card (SimplyCLICK, SimplySAVE, Aurum, Prime, Cashback SBI)

            normalized.contains("sbi") || normalized.contains("state bank") || normalized.contains("simplyclick") ||

                    normalized.contains("simplysave") || normalized.contains("aurum") -> BankBranding(

                displayName = "State Bank of India",

                officialCode = "SBI",

                brandColor = Color(0xFF280071),

                accentColor = Color(0xFF00A3E0),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.SBI

            )



            // ICICI Bank & Co-brands (Amazon Pay ICICI, Coral, Rubyx, Sapphiro, Emeralde)

            normalized.contains("icici") || normalized.contains("amazon pay") ||

                    (normalized.contains("coral") && !normalized.contains("axis")) ||

                    (normalized.contains("rubyx") && !normalized.contains("axis")) -> BankBranding(

                displayName = "ICICI Bank",

                officialCode = "ICICI",

                brandColor = Color(0xFFB02A30),

                accentColor = Color(0xFFF37024),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.ICICI

            )



            // Axis Bank & Co-brands (Flipkart Axis, My Zone, Neo, Magnus, Atlas, Ace)

            normalized.contains("axis") || normalized.contains("flipkart") || normalized.contains("my zone") ||

                    normalized.contains("magnus") -> BankBranding(

                displayName = "Axis Bank",

                officialCode = "AXIS",

                brandColor = Color(0xFF861F41),

                accentColor = Color(0xFF97144D),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.AXIS

            )



            // Kotak Mahindra Bank (811, League, White, Zen, Mojo)

            normalized.contains("kotak") || normalized.contains("811") -> BankBranding(

                displayName = "Kotak Mahindra Bank",

                officialCode = "KOTAK",

                brandColor = Color(0xFFED1C24),

                accentColor = Color(0xFF003366),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.KOTAK

            )



            // American Express (Amex, Centurion, Platinum, Gold, MRCC)

            normalized.contains("amex") || normalized.contains("american express") -> BankBranding(

                displayName = "American Express",

                officialCode = "AMEX",

                brandColor = Color(0xFF006FCF),

                accentColor = Color(0xFFFFFFFF),

                secondaryAccent = Color(0xFFD4AF37),

                pillBg = Color(0xFF006FCF),

                logoType = BankLogoType.AMEX

            )



            // Bank of Baroda & BOBCARD (Premier, Eterna, Easy, Select, Varun)

            normalized.contains("bobcard") || normalized.contains("bank of baroda") || normalized.contains("baroda") ||

                    (normalized.contains("bob") && !normalized.contains("boc")) || normalized.contains("eterna") ||

                    (normalized.contains("rupay premier") && !normalized.contains("hdfc")) -> BankBranding(

                displayName = "Bank of Baroda",

                officialCode = "BOB",

                brandColor = Color(0xFFF26522),

                accentColor = Color(0xFF005A9C),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.BOB

            )



            // IndusInd Bank (Legend, Pinnacle, Tiger, Platinum Aura, Nexxt)

            normalized.contains("indusind") || normalized.contains("indus") -> BankBranding(

                displayName = "IndusInd Bank",

                officialCode = "INDUSIND",

                brandColor = Color(0xFF84181B),

                accentColor = Color(0xFFFDB913),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.INDUSIND

            )



            // RBL Bank & Co-brands (SalarySe, Shoprite, Duet, Play, Insignia, Boman)

            normalized.contains("rbl") || normalized.contains("ratnakar") || normalized.contains("salaryse") -> BankBranding(

                displayName = "RBL Bank",

                officialCode = "RBL",

                brandColor = Color(0xFF002B49),

                accentColor = Color(0xFFE31B23),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.RBL

            )



            // IDFC FIRST Bank (FIRST Power, FIRST Classic, FIRST Millennia, FIRST Select, FIRST Wealth)

            normalized.contains("idfc") || normalized.contains("first power") || normalized.contains("first classic") ||

                    normalized.contains("first millennia") -> BankBranding(

                displayName = "IDFC FIRST Bank",

                officialCode = "IDFC",

                brandColor = Color(0xFF9E1B32),

                accentColor = Color(0xFFFFB81C),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.IDFC

            )



            // Yes Bank

            normalized.contains("yes bank") || normalized.contains("yesbank") || normalized.contains("yes ") -> BankBranding(

                displayName = "Yes Bank",

                officialCode = "YES",

                brandColor = Color(0xFF0B2545),

                accentColor = Color(0xFFD92525),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.YES_BANK

            )



            // Standard Chartered Bank

            normalized.contains("standard chartered") || normalized.contains("stanchart") || normalized.contains("scb") -> BankBranding(

                displayName = "Standard Chartered",

                officialCode = "SCB",

                brandColor = Color(0xFF005A9C),

                accentColor = Color(0xFF00A54F),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.STANDARD_CHARTERED

            )



            // Federal Bank & Co-brands (Celesta, Imperio, Signet, Wave)

            normalized.contains("federal") || normalized.contains("celesta") || normalized.contains("signet") ||

                    normalized.contains("imperio") -> BankBranding(

                displayName = "Federal Bank",

                officialCode = "FEDERAL",

                brandColor = Color(0xFF002F6C),

                accentColor = Color(0xFFFFC72C),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.FEDERAL

            )



            // Scapia (Travel card by Federal Bank)

            normalized.contains("scapia") -> BankBranding(

                displayName = "Scapia",

                officialCode = "SCAPIA",

                brandColor = Color(0xFFFF5238),

                accentColor = Color(0xFFFFFFFF),

                secondaryAccent = Color(0xFF1E293B),

                pillBg = Color.White,

                logoType = BankLogoType.SCAPIA

            )



            // Jupiter (CSB / Federal)

            normalized.contains("jupiter") -> BankBranding(

                displayName = "Jupiter",

                officialCode = "JUPITER",

                brandColor = Color(0xFF1E0A3C),

                accentColor = Color(0xFFFF5722),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.JUPITER

            )



            // Fi Money (Federal Bank)

            normalized.contains("fi money") || normalized.contains("epifi") -> BankBranding(

                displayName = "Fi Money",

                officialCode = "FI",

                brandColor = Color(0xFF003B46),

                accentColor = Color(0xFF00E676),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.FI_MONEY

            )



            // OneCard (FPL Technologies)

            normalized.contains("onecard") || normalized.contains("one card") || normalized.contains("fpl") -> BankBranding(

                displayName = "OneCard",

                officialCode = "ONECARD",

                brandColor = Color(0xFF09090B),

                accentColor = Color(0xFF3B82F6),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color(0xFF18181B),

                logoType = BankLogoType.ONECARD

            )



            // slice Small Finance Bank

            normalized.contains("slice") || normalized.contains("garagepreneurs") ||

                    normalized.contains("north east small") || normalized.contains("nesf") -> BankBranding(

                displayName = "slice Small Finance Bank",

                officialCode = "SLICE",

                brandColor = Color(0xFF5D12D2),

                accentColor = Color(0xFFFFE500),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.SLICE

            )



            // Bandhan Bank (Spark, Flash)

            normalized.contains("bandhan") || normalized.contains("spark") || normalized.contains("flash credit card") -> BankBranding(

                displayName = "Bandhan Bank",

                officialCode = "BANDHAN",

                brandColor = Color(0xFF0B2F6D),

                accentColor = Color(0xFFD8232A),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.BANDHAN

            )



            // Punjab National Bank

            normalized.contains("pnb") || normalized.contains("punjab national") -> BankBranding(

                displayName = "Punjab National Bank",

                officialCode = "PNB",

                brandColor = Color(0xFFA21D3C),

                accentColor = Color(0xFFF6A01A),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.PNB

            )



            // Canara Bank

            normalized.contains("canara") -> BankBranding(

                displayName = "Canara Bank",

                officialCode = "CANARA",

                brandColor = Color(0xFF0091DA),

                accentColor = Color(0xFFFFD100),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.CANARA

            )



            // Union Bank of India

            normalized.contains("union bank") || normalized.contains("ubi") -> BankBranding(

                displayName = "Union Bank of India",

                officialCode = "UNION",

                brandColor = Color(0xFF004F9E),

                accentColor = Color(0xFFE31B23),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.UNION_BANK

            )



            // Bank of India

            normalized.contains("bank of india") || normalized.contains("boi") -> BankBranding(

                displayName = "Bank of India",

                officialCode = "BOI",

                brandColor = Color(0xFFE21E26),

                accentColor = Color(0xFFF7941E),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.BOI

            )



            // AU Small Finance Bank (ALTURA, Instapay, LIT, Zenith, Vetta)

            normalized.contains("au small") || normalized.contains("au bank") || normalized.contains("aubank") ||

                    normalized.contains("au sfb") || normalized.contains("altura") || normalized.contains("instapay") ||

                    normalized.contains("zenith") || normalized.contains("lit card") -> BankBranding(

                displayName = "AU Small Finance Bank",

                officialCode = "AUBANK",

                brandColor = Color(0xFF6F2C91),

                accentColor = Color(0xFFF37021),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.AU_BANK

            )



            // HSBC

            normalized.contains("hsbc") || normalized.contains("hongkong and shanghai") -> BankBranding(

                displayName = "HSBC",

                officialCode = "HSBC",

                brandColor = Color(0xFFDB0011),

                accentColor = Color(0xFFFFFFFF),

                secondaryAccent = Color(0xFF333333),

                pillBg = Color.White,

                logoType = BankLogoType.HSBC

            )



            // DBS Bank (Digibank)

            normalized.contains("dbs") || normalized.contains("digibank") -> BankBranding(

                displayName = "DBS Bank",

                officialCode = "DBS",

                brandColor = Color(0xFFED1C24),

                accentColor = Color(0xFF000000),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.DBS

            )



            // Citibank

            normalized.contains("citi") || normalized.contains("citibank") -> BankBranding(

                displayName = "Citibank",

                officialCode = "CITI",

                brandColor = Color(0xFF003B70),

                accentColor = Color(0xFFED1C24),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.CITI

            )



            // Barclays Bank

            normalized.contains("barclays") -> BankBranding(

                displayName = "Barclays Bank",

                officialCode = "BARCLAYS",

                brandColor = Color(0xFF00AEEF),

                accentColor = Color(0xFF00395D),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.BARCLAYS

            )



            // IDBI Bank

            normalized.contains("idbi") -> BankBranding(

                displayName = "IDBI Bank",

                officialCode = "IDBI",

                brandColor = Color(0xFF006837),

                accentColor = Color(0xFFF37021),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.IDBI

            )



            // Central Bank of India

            normalized.contains("central bank") -> BankBranding(

                displayName = "Central Bank of India",

                officialCode = "CBI",

                brandColor = Color(0xFFED6923),

                accentColor = Color(0xFF005696),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.CENTRAL_BANK

            )



            // Indian Overseas Bank

            normalized.contains("indian overseas") || normalized.contains("iob") -> BankBranding(

                displayName = "Indian Overseas Bank",

                officialCode = "IOB",

                brandColor = Color(0xFFFFB300),

                accentColor = Color(0xFFC62828),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.IOB

            )



            // Indian Bank

            normalized.contains("indian bank") -> BankBranding(

                displayName = "Indian Bank",

                officialCode = "INDIAN",

                brandColor = Color(0xFF0D47A1),

                accentColor = Color(0xFFD32F2F),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.INDIAN_BANK

            )



            // UCO Bank

            normalized.contains("uco") -> BankBranding(

                displayName = "UCO Bank",

                officialCode = "UCO",

                brandColor = Color(0xFF0D47A1),

                accentColor = Color(0xFFFFC107),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.UCO

            )



            // Bank of Maharashtra

            normalized.contains("bank of maharashtra") || normalized.contains("maharashtra bank") -> BankBranding(

                displayName = "Bank of Maharashtra",

                officialCode = "BOM",

                brandColor = Color(0xFF005696),

                accentColor = Color(0xFFF37021),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.BOM

            )



            // Punjab & Sind Bank

            normalized.contains("punjab and sind") || normalized.contains("punjab sind") || normalized.contains("psb") -> BankBranding(

                displayName = "Punjab & Sind Bank",

                officialCode = "PSB",

                brandColor = Color(0xFF0F3E78),

                accentColor = Color(0xFFD4AF37),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.PUNJAB_AND_SIND

            )



            // South Indian Bank

            normalized.contains("south indian") || normalized.contains("sib") -> BankBranding(

                displayName = "South Indian Bank",

                officialCode = "SIB",

                brandColor = Color(0xFF8B0000),

                accentColor = Color(0xFFFFD700),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.SOUTH_INDIAN

            )



            // Karur Vysya Bank

            normalized.contains("karur vysya") || normalized.contains("kvb") -> BankBranding(

                displayName = "Karur Vysya Bank",

                officialCode = "KVB",

                brandColor = Color(0xFF781B2B),

                accentColor = Color(0xFFD4AF37),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.KARUR_VYSYA

            )



            // City Union Bank

            normalized.contains("city union") || normalized.contains("cub") -> BankBranding(

                displayName = "City Union Bank",

                officialCode = "CUB",

                brandColor = Color(0xFF003874),

                accentColor = Color(0xFFD32F2F),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.CITY_UNION

            )



            // Karnataka Bank

            normalized.contains("karnataka bank") -> BankBranding(

                displayName = "Karnataka Bank",

                officialCode = "KTK",

                brandColor = Color(0xFF003366),

                accentColor = Color(0xFFFFA500),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.KARNATAKA_BANK

            )



            // Paytm Payments Bank

            normalized.contains("paytm") -> BankBranding(

                displayName = "Paytm Payments Bank",

                officialCode = "PAYTM",

                brandColor = Color(0xFF002970),

                accentColor = Color(0xFF00BAF2),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.PAYTM

            )



            // Airtel Payments Bank

            normalized.contains("airtel") -> BankBranding(

                displayName = "Airtel Payments Bank",

                officialCode = "AIRTEL",

                brandColor = Color(0xFFE40000),

                accentColor = Color(0xFFFFFFFF),

                secondaryAccent = Color(0xFF1E293B),

                pillBg = Color.White,

                logoType = BankLogoType.AIRTEL

            )



            // CSB Bank

            normalized.contains("csb") -> BankBranding(

                displayName = "CSB Bank",

                officialCode = "CSB",

                brandColor = Color(0xFF8B181B),

                accentColor = Color(0xFFFBB03B),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.CSB

            )



            // DCB Bank

            normalized.contains("dcb") -> BankBranding(

                displayName = "DCB Bank",

                officialCode = "DCB",

                brandColor = Color(0xFF003D7A),

                accentColor = Color(0xFFE41E26),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.DCB

            )



            // Dhanlaxmi Bank

            normalized.contains("dhanlaxmi") || normalized.contains("dhanalakshmi") -> BankBranding(

                displayName = "Dhanlaxmi Bank",

                officialCode = "DLB",

                brandColor = Color(0xFF6F1D1B),

                accentColor = Color(0xFFE38822),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.DHANLAXMI

            )



            // Nainital Bank

            normalized.contains("nainital") -> BankBranding(

                displayName = "Nainital Bank",

                officialCode = "NTB",

                brandColor = Color(0xFF0C2074),

                accentColor = Color(0xFFD4AF37),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.NAINITAL

            )



            // Tamilnad Mercantile Bank

            normalized.contains("tamilnad") || normalized.contains("tmb") -> BankBranding(

                displayName = "Tamilnad Mercantile Bank",

                officialCode = "TMB",

                brandColor = Color(0xFF1E3A8A),

                accentColor = Color(0xFFE11D48),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.TAMILNAD_MERCANTILE

            )



            // Fino Payments Bank

            normalized.contains("fino") -> BankBranding(

                displayName = "Fino Payments Bank",

                officialCode = "FINO",

                brandColor = Color(0xFF6C1D5F),

                accentColor = Color(0xFFF99D1C),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.FINO

            )



            // Jio Payments Bank

            normalized.contains("jio") -> BankBranding(

                displayName = "Jio Payments Bank",

                officialCode = "JIO",

                brandColor = Color(0xFF0A2885),

                accentColor = Color(0xFF00D1FF),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.JIO_PAYMENTS

            )



            // India Post Payments Bank

            normalized.contains("india post") || normalized.contains("ippb") -> BankBranding(

                displayName = "India Post Payments Bank",

                officialCode = "IPPB",

                brandColor = Color(0xFFB91C1C),

                accentColor = Color(0xFFFBBF24),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.INDIA_POST

            )



            // Jammu & Kashmir Bank

            normalized.contains("jammu") || normalized.contains("kashmir") || normalized.contains("jkb") -> BankBranding(

                displayName = "Jammu & Kashmir Bank",

                officialCode = "JKB",

                brandColor = Color(0xFF003366),

                accentColor = Color(0xFFE31B23),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.JAMMU_KASHMIR

            )



            // Equitas Small Finance Bank

            normalized.contains("equitas") -> BankBranding(

                displayName = "Equitas Small Finance Bank",

                officialCode = "EQUITAS",

                brandColor = Color(0xFF003874),

                accentColor = Color(0xFFF58220),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.EQUITAS

            )



            // ESAF Small Finance Bank

            normalized.contains("esaf") -> BankBranding(

                displayName = "ESAF Small Finance Bank",

                officialCode = "ESAF",

                brandColor = Color(0xFF005696),

                accentColor = Color(0xFF8DC63F),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.ESAF

            )



            // Ujjivan Small Finance Bank

            normalized.contains("ujjivan") -> BankBranding(

                displayName = "Ujjivan Small Finance Bank",

                officialCode = "UJJIVAN",

                brandColor = Color(0xFF2B3A67),

                accentColor = Color(0xFFFF9F1C),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.UJJIVAN

            )



            // Jana Small Finance Bank

            normalized.contains("jana") -> BankBranding(

                displayName = "Jana Small Finance Bank",

                officialCode = "JANA",

                brandColor = Color(0xFF7A1C7A),

                accentColor = Color(0xFFFFB300),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.JANA

            )



            // Suryoday Small Finance Bank

            normalized.contains("suryoday") -> BankBranding(

                displayName = "Suryoday Small Finance Bank",

                officialCode = "SURYODAY",

                brandColor = Color(0xFFE84E1B),

                accentColor = Color(0xFF005B94),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.SURYODAY

            )



            // Utkarsh Small Finance Bank

            normalized.contains("utkarsh") -> BankBranding(

                displayName = "Utkarsh Small Finance Bank",

                officialCode = "UTKARSH",

                brandColor = Color(0xFF9E1B32),

                accentColor = Color(0xFF2E7D32),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.UTKARSH

            )



            // Deutsche Bank

            normalized.contains("deutsche") -> BankBranding(

                displayName = "Deutsche Bank",

                officialCode = "DB",

                brandColor = Color(0xFF0018A8),

                accentColor = Color(0xFFFFFFFF),

                secondaryAccent = Color(0xFF0018A8),

                pillBg = Color.White,

                logoType = BankLogoType.DEUTSCHE_BANK

            )



            // Bank of America

            normalized.contains("bank of america") || normalized.contains("bofa") -> BankBranding(

                displayName = "Bank of America",

                officialCode = "BofA",

                brandColor = Color(0xFF012169),

                accentColor = Color(0xFFE31837),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.BANK_OF_AMERICA

            )



            // J.P. Morgan Chase

            normalized.contains("jpmorgan") || normalized.contains("jp morgan") || normalized.contains("chase") -> BankBranding(

                displayName = "J.P. Morgan",

                officialCode = "JPM",

                brandColor = Color(0xFF117ACA),

                accentColor = Color(0xFFFFFFFF),

                secondaryAccent = Color(0xFF222222),

                pillBg = Color.White,

                logoType = BankLogoType.JP_MORGAN

            )



            // ANZ Bank

            normalized.contains("anz") -> BankBranding(

                displayName = "ANZ Bank",

                officialCode = "ANZ",

                brandColor = Color(0xFF004165),

                accentColor = Color(0xFF007DBA),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.ANZ

            )



            // SMBC

            normalized.contains("smbc") || normalized.contains("sumitomo") -> BankBranding(

                displayName = "SMBC",

                officialCode = "SMBC",

                brandColor = Color(0xFF004E38),

                accentColor = Color(0xFF86BC25),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.SMBC

            )



            // Capital Small Finance Bank

            normalized.contains("capital small") || normalized.contains("capital sfb") || normalized.contains("clbl") -> BankBranding(

                displayName = "Capital Small Finance Bank",

                officialCode = "CLBL",

                brandColor = Color(0xFF003B70),

                accentColor = Color(0xFF00AEEF),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.CAPITAL_SFB

            )



            // Shivalik Small Finance Bank

            normalized.contains("shivalik") || normalized.contains("smcb") -> BankBranding(

                displayName = "Shivalik Small Finance Bank",

                officialCode = "SMCB",

                brandColor = Color(0xFF0D47A1),

                accentColor = Color(0xFFFF6F00),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.SHIVALIK

            )



            // North East Small Finance Bank (merged into slice)

            normalized.contains("north east") || normalized.contains("nesf") -> BankBranding(

                displayName = "slice Small Finance Bank",

                officialCode = "SLICE",

                brandColor = Color(0xFF5D12D2),

                accentColor = Color(0xFFFFE500),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.SLICE

            )



            // NSDL Payments Bank

            normalized.contains("nsdl") || normalized.contains("nspb") -> BankBranding(

                displayName = "NSDL Payments Bank",

                officialCode = "NSPB",

                brandColor = Color(0xFF1E3A8A),

                accentColor = Color(0xFF00C853),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.NSDL_PAYMENTS

            )



            // BNP Paribas

            normalized.contains("bnp") || normalized.contains("paribas") -> BankBranding(

                displayName = "BNP Paribas",

                officialCode = "BNPA",

                brandColor = Color(0xFF00915A),

                accentColor = Color(0xFF000000),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.BNP_PARIBAS

            )



            // Societe Generale

            normalized.contains("societe") || normalized.contains("generale") || normalized.contains("soge") -> BankBranding(

                displayName = "Societe Generale",

                officialCode = "SOGE",

                brandColor = Color(0xFFE2001A),

                accentColor = Color(0xFF000000),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.SOCIETE_GENERALE

            )



            // SBM Bank India

            normalized.contains("sbm") || normalized.contains("state bank of mauritius") -> BankBranding(

                displayName = "SBM Bank India",

                officialCode = "STCB",

                brandColor = Color(0xFF003B70),

                accentColor = Color(0xFFF37021),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.SBM

            )



            // Shinhan Bank

            normalized.contains("shinhan") -> BankBranding(

                displayName = "Shinhan Bank",

                officialCode = "SHBK",

                brandColor = Color(0xFF004692),

                accentColor = Color(0xFFFDB913),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.SHINHAN

            )



            // Woori Bank

            normalized.contains("woori") -> BankBranding(

                displayName = "Woori Bank",

                officialCode = "HVBK",

                brandColor = Color(0xFF0067AC),

                accentColor = Color(0xFFFFFFFF),

                secondaryAccent = Color(0xFF002244),

                pillBg = Color.White,

                logoType = BankLogoType.WOORI

            )



            // FirstRand Bank

            normalized.contains("firstrand") || normalized.contains("first rand") -> BankBranding(

                displayName = "FirstRand Bank",

                officialCode = "FIRN",

                brandColor = Color(0xFF002B49),

                accentColor = Color(0xFFE38822),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.FIRSTRAND

            )



            // First Abu Dhabi Bank (FAB)

            normalized.contains("abu dhabi") || normalized.contains("fab") || normalized.contains("nbad") -> BankBranding(

                displayName = "First Abu Dhabi Bank",

                officialCode = "NBAD",

                brandColor = Color(0xFF002244),

                accentColor = Color(0xFFB3995D),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.FAB

            )



            // Mashreq Bank

            normalized.contains("mashreq") -> BankBranding(

                displayName = "Mashreq Bank",

                officialCode = "MSHQ",

                brandColor = Color(0xFFFF6F00),

                accentColor = Color(0xFF002F6C),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.MASHREQ

            )



            // Mizuho Bank

            normalized.contains("mizuho") -> BankBranding(

                displayName = "Mizuho Bank",

                officialCode = "MHCB",

                brandColor = Color(0xFF002B66),

                accentColor = Color(0xFF00A3E0),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.MIZUHO

            )



            // Qatar National Bank (QNB)

            normalized.contains("qatar") || normalized.contains("qnb") -> BankBranding(

                displayName = "Qatar National Bank",

                officialCode = "QNB",

                brandColor = Color(0xFF6B1D43),

                accentColor = Color(0xFFD4AF37),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.QNB

            )



            // Rabobank

            normalized.contains("rabobank") || normalized.contains("rabo") -> BankBranding(

                displayName = "Rabobank",

                officialCode = "RABO",

                brandColor = Color(0xFFFF6600),

                accentColor = Color(0xFF000066),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.RABOBANK

            )



            // Scotiabank

            normalized.contains("scotia") || normalized.contains("nova scotia") -> BankBranding(

                displayName = "Scotiabank",

                officialCode = "NOSC",

                brandColor = Color(0xFFED1B2D),

                accentColor = Color(0xFFFFFFFF),

                secondaryAccent = Color(0xFF1E293B),

                pillBg = Color.White,

                logoType = BankLogoType.SCOTIABANK

            )



            // Sonali Bank

            normalized.contains("sonali") -> BankBranding(

                displayName = "Sonali Bank",

                officialCode = "SBLD",

                brandColor = Color(0xFF006A4E),

                accentColor = Color(0xFFF42A41),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.SONALI

            )



            // United Overseas Bank (UOB)

            normalized.contains("united overseas") || normalized.contains("uob") -> BankBranding(

                displayName = "United Overseas Bank",

                officialCode = "UOB",

                brandColor = Color(0xFF002D62),

                accentColor = Color(0xFFC8102E),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.UOB

            )



            // KEB Hana Bank

            normalized.contains("hana") || normalized.contains("keb") -> BankBranding(

                displayName = "KEB Hana Bank",

                officialCode = "KOEX",

                brandColor = Color(0xFF008485),

                accentColor = Color(0xFFE9041E),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.KEB_HANA

            )



            // Kookmin Bank

            normalized.contains("kookmin") || normalized.contains("kb bank") -> BankBranding(

                displayName = "Kookmin Bank",

                officialCode = "KBKB",

                brandColor = Color(0xFF60584C),

                accentColor = Color(0xFFFFBC00),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.KOOKMIN

            )



            // CTBC Bank

            normalized.contains("ctbc") -> BankBranding(

                displayName = "CTBC Bank",

                officialCode = "CTCB",

                brandColor = Color(0xFF008080),

                accentColor = Color(0xFFE60012),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.CTBC

            )



            // Bank of Bahrain and Kuwait (BBK)

            normalized.contains("bahrain") || normalized.contains("bbk") -> BankBranding(

                displayName = "Bank of Bahrain and Kuwait",

                officialCode = "BBKM",

                brandColor = Color(0xFF003366),

                accentColor = Color(0xFFD4AF37),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.BBK

            )



            // Bank of Ceylon (BOC)

            normalized.contains("ceylon") || (normalized.contains("boc") && !normalized.contains("bob")) -> BankBranding(

                displayName = "Bank of Ceylon",

                officialCode = "BCEY",

                brandColor = Color(0xFFFFCC00),

                accentColor = Color(0xFF990000),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.BOC

            )



            // AB Bank

            normalized.contains("ab bank") || normalized.contains("arab bangladesh") -> BankBranding(

                displayName = "AB Bank",

                officialCode = "ABBL",

                brandColor = Color(0xFF006837),

                accentColor = Color(0xFFDA251D),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.AB_BANK

            )



            // MUFG Bank

            normalized.contains("mufg") || normalized.contains("tokyo mitsubishi") || normalized.contains("botm") -> BankBranding(

                displayName = "MUFG Bank",

                officialCode = "BOTM",

                brandColor = Color(0xFFED1C24),

                accentColor = Color(0xFF231F20),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.MUFG

            )



            // Sberbank

            normalized.contains("sber") || normalized.contains("sberbank") -> BankBranding(

                displayName = "Sberbank",

                officialCode = "SABR",

                brandColor = Color(0xFF21A038),

                accentColor = Color(0xFFFFFFFF),

                secondaryAccent = Color(0xFF003B70),

                pillBg = Color.White,

                logoType = BankLogoType.SBERBANK

            )



            // Emirates NBD

            normalized.contains("emirates nbd") || normalized.contains("enbd") -> BankBranding(

                displayName = "Emirates NBD",

                officialCode = "EBIL",

                brandColor = Color(0xFF002D62),

                accentColor = Color(0xFFFFB81C),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.EMIRATES_NBD

            )



            // ICBC

            normalized.contains("icbc") || normalized.contains("commercial bank of china") -> BankBranding(

                displayName = "ICBC",

                officialCode = "ICBK",

                brandColor = Color(0xFFC7152A),

                accentColor = Color(0xFFFFFFFF),

                secondaryAccent = Color(0xFF231F20),

                pillBg = Color.White,

                logoType = BankLogoType.ICBC

            )



            // Credit Agricole

            normalized.contains("agricole") || normalized.contains("credit agricole") -> BankBranding(

                displayName = "Credit Agricole",

                officialCode = "CRLY",

                brandColor = Color(0xFF007565),

                accentColor = Color(0xFFE2001A),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.CREDIT_AGRICOLE

            )



            // Maybank

            normalized.contains("maybank") -> BankBranding(

                displayName = "Maybank",

                officialCode = "IBBK",

                brandColor = Color(0xFFFFD100),

                accentColor = Color(0xFF231F20),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.MAYBANK

            )



            // Industrial Bank of Korea (IBK)

            normalized.contains("industrial bank of korea") || normalized.contains("ibko") || normalized.contains("ibk") -> BankBranding(

                displayName = "Industrial Bank of Korea",

                officialCode = "IBKO",

                brandColor = Color(0xFF004B9B),

                accentColor = Color(0xFFFFB81C),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.IBK

            )



            // NatWest Markets Plc (ABN AMRO)

            normalized.contains("natwest") || normalized.contains("abn amro") || normalized.contains("abna") -> BankBranding(

                displayName = "NatWest Markets Plc",

                officialCode = "ABNA",

                brandColor = Color(0xFF5A1846),

                accentColor = Color(0xFFE60000),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.NATWEST_MARKETS

            )



            // Bank of China

            normalized.contains("bank of china") || normalized.contains("bkch") -> BankBranding(

                displayName = "Bank of China",

                officialCode = "BKCH",

                brandColor = Color(0xFFDA251D),

                accentColor = Color(0xFFFFFFFF),

                secondaryAccent = Color(0xFF231F20),

                pillBg = Color.White,

                logoType = BankLogoType.BANK_OF_CHINA

            )



            // Doha Bank

            normalized.contains("doha") || normalized.contains("dohb") -> BankBranding(

                displayName = "Doha Bank",

                officialCode = "DOHB",

                brandColor = Color(0xFF005F41),

                accentColor = Color(0xFFE31B23),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.DOHA_BANK

            )



            // JSC VTB Bank

            normalized.contains("vtb") || normalized.contains("vtbr") -> BankBranding(

                displayName = "JSC VTB Bank",

                officialCode = "VTBR",

                brandColor = Color(0xFF0A2885),

                accentColor = Color(0xFF00AAFF),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.VTB_BANK

            )



            // NongHyup Bank

            normalized.contains("nonghyup") || normalized.contains("nhbk") || normalized.contains("nh bank") -> BankBranding(

                displayName = "NongHyup Bank",

                officialCode = "NHBK",

                brandColor = Color(0xFF005596),

                accentColor = Color(0xFFFFBA00),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.NONGHYUP_BANK

            )



            // UBS AG

            normalized.contains("ubs") || normalized.contains("ubsw") -> BankBranding(

                displayName = "UBS AG",

                officialCode = "UBSW",

                brandColor = Color(0xFF141414),

                accentColor = Color(0xFFE60000),

                secondaryAccent = Color(0xFFFFFFFF),

                pillBg = Color.White,

                logoType = BankLogoType.UBS

            )



            // Fallback: clean 2–3 letter monogram

            else -> {

                val cleanName = bankName.ifBlank { cardName.ifBlank { "Bank Issuer" } }

                val code = cleanName.split(" ")

                    .filter { it.isNotBlank() }

                    .map { it.first().uppercaseChar() }

                    .take(3)

                    .joinToString("")

                    .ifBlank { cleanName.take(3).uppercase() }



                BankBranding(

                    displayName = cleanName,

                    officialCode = code,

                    brandColor = Color(0xFF1E3A8A),

                    accentColor = Color(0xFF60A5FA),

                    secondaryAccent = Color(0xFFFFFFFF),

                    pillBg = Color.White,

                    logoType = BankLogoType.GENERIC

                )

            }

        }

    }



    private data class Palette(

        val brandColor: Color,

        val accentColor: Color,

        val secondaryAccent: Color = Color.White,

        val pillBg: Color = Color.White

    )



    private fun getBankColorPalette(logoType: BankLogoType): Palette = when (logoType) {

        BankLogoType.HDFC -> Palette(Color(0xFF004C8F), Color(0xFFED232A))

        BankLogoType.SBI -> Palette(Color(0xFF280071), Color(0xFF00A3E0))

        BankLogoType.ICICI -> Palette(Color(0xFFB02A30), Color(0xFFF37024))

        BankLogoType.AXIS -> Palette(Color(0xFF861F41), Color(0xFF97144D))

        BankLogoType.KOTAK -> Palette(Color(0xFFED1C24), Color(0xFF003366))

        BankLogoType.BOB -> Palette(Color(0xFFF26522), Color(0xFF005A9C))

        BankLogoType.INDUSIND -> Palette(Color(0xFF84181B), Color(0xFFFDB913))

        BankLogoType.RBL -> Palette(Color(0xFF002B49), Color(0xFFE31B23))

        BankLogoType.IDFC -> Palette(Color(0xFF9E1B32), Color(0xFFFFB81C))

        BankLogoType.YES_BANK -> Palette(Color(0xFF0B2545), Color(0xFFD92525))

        BankLogoType.STANDARD_CHARTERED -> Palette(Color(0xFF005A9C), Color(0xFF00A54F))

        BankLogoType.FEDERAL -> Palette(Color(0xFF002F6C), Color(0xFFFFC72C))

        BankLogoType.BANDHAN -> Palette(Color(0xFF0B2F6D), Color(0xFFD8232A))

        BankLogoType.AU_BANK -> Palette(Color(0xFF6F2C91), Color(0xFFF37021))

        BankLogoType.PNB -> Palette(Color(0xFFA21D3C), Color(0xFFF6A01A))

        BankLogoType.CANARA -> Palette(Color(0xFF0091DA), Color(0xFFFFD100))

        BankLogoType.UNION_BANK -> Palette(Color(0xFF004F9E), Color(0xFFE31B23))

        BankLogoType.BOI -> Palette(Color(0xFFE21E26), Color(0xFFF7941E))

        BankLogoType.IDBI -> Palette(Color(0xFF006837), Color(0xFFF37021))

        BankLogoType.CENTRAL_BANK -> Palette(Color(0xFFED6923), Color(0xFF005696))

        BankLogoType.INDIAN_BANK -> Palette(Color(0xFF0D47A1), Color(0xFFD32F2F))

        BankLogoType.IOB -> Palette(Color(0xFFFFB300), Color(0xFFC62828))

        BankLogoType.UCO -> Palette(Color(0xFF0D47A1), Color(0xFFFFC107))

        BankLogoType.BOM -> Palette(Color(0xFF005696), Color(0xFFF37021))

        BankLogoType.PUNJAB_AND_SIND -> Palette(Color(0xFF0F3E78), Color(0xFFD4AF37))

        BankLogoType.SOUTH_INDIAN -> Palette(Color(0xFF8B0000), Color(0xFFFFD700))

        BankLogoType.KARUR_VYSYA -> Palette(Color(0xFF781B2B), Color(0xFFD4AF37))

        BankLogoType.CITY_UNION -> Palette(Color(0xFF003874), Color(0xFFD32F2F))

        BankLogoType.KARNATAKA_BANK -> Palette(Color(0xFF003366), Color(0xFFFFA500))

        BankLogoType.PAYTM -> Palette(Color(0xFF002970), Color(0xFF00BAF2))

        BankLogoType.AIRTEL -> Palette(Color(0xFFE40000), Color(0xFFFFFFFF), Color(0xFF1E293B))

        BankLogoType.SLICE -> Palette(Color(0xFF5D12D2), Color(0xFFFFE500))

        BankLogoType.NORTH_EAST_SFB -> Palette(Color(0xFF004F9E), Color(0xFFF37021))

        BankLogoType.CAPITAL_SFB -> Palette(Color(0xFF003B70), Color(0xFF00AEEF))

        BankLogoType.SHIVALIK -> Palette(Color(0xFF0D47A1), Color(0xFFFF6F00))

        BankLogoType.NSDL_PAYMENTS -> Palette(Color(0xFF1E3A8A), Color(0xFF00C853))

        BankLogoType.HSBC -> Palette(Color(0xFFDB0011), Color(0xFFFFFFFF), Color(0xFF333333))

        BankLogoType.DBS -> Palette(Color(0xFFED1C24), Color(0xFF000000))

        BankLogoType.CITI -> Palette(Color(0xFF003B70), Color(0xFFED1C24))

        BankLogoType.BARCLAYS -> Palette(Color(0xFF00AEEF), Color(0xFF00395D))

        BankLogoType.CSB -> Palette(Color(0xFF8B181B), Color(0xFFFBB03B))

        BankLogoType.DCB -> Palette(Color(0xFF003D7A), Color(0xFFE41E26))

        BankLogoType.DHANLAXMI -> Palette(Color(0xFF6F1D1B), Color(0xFFE38822))

        BankLogoType.NAINITAL -> Palette(Color(0xFF0C2074), Color(0xFFD4AF37))

        BankLogoType.TAMILNAD_MERCANTILE -> Palette(Color(0xFF1E3A8A), Color(0xFFE11D48))

        BankLogoType.FINO -> Palette(Color(0xFF6C1D5F), Color(0xFFF99D1C))

        BankLogoType.JIO_PAYMENTS -> Palette(Color(0xFF0A2885), Color(0xFF00D1FF))

        BankLogoType.INDIA_POST -> Palette(Color(0xFFB91C1C), Color(0xFFFBBF24))

        BankLogoType.JAMMU_KASHMIR -> Palette(Color(0xFF003366), Color(0xFFE31B23))

        BankLogoType.UJJIVAN -> Palette(Color(0xFF2B3A67), Color(0xFFFF9F1C))

        BankLogoType.ESAF -> Palette(Color(0xFF005696), Color(0xFF8DC63F))

        BankLogoType.EQUITAS -> Palette(Color(0xFF003874), Color(0xFFF58220))

        BankLogoType.JANA -> Palette(Color(0xFF7A1C7A), Color(0xFFFFB300))

        BankLogoType.SURYODAY -> Palette(Color(0xFFE84E1B), Color(0xFF005B94))

        BankLogoType.UTKARSH -> Palette(Color(0xFF9E1B32), Color(0xFF2E7D32))

        BankLogoType.DEUTSCHE_BANK -> Palette(Color(0xFF0018A8), Color(0xFFFFFFFF), Color(0xFF0018A8))

        BankLogoType.BANK_OF_AMERICA -> Palette(Color(0xFF012169), Color(0xFFE31837))

        BankLogoType.JP_MORGAN -> Palette(Color(0xFF117ACA), Color(0xFFFFFFFF), Color(0xFF222222))

        BankLogoType.ANZ -> Palette(Color(0xFF004165), Color(0xFF007DBA))

        BankLogoType.SMBC -> Palette(Color(0xFF004E38), Color(0xFF86BC25))

        BankLogoType.BNP_PARIBAS -> Palette(Color(0xFF00915A), Color(0xFF000000))

        BankLogoType.SOCIETE_GENERALE -> Palette(Color(0xFFE2001A), Color(0xFF000000))

        BankLogoType.SBM -> Palette(Color(0xFF003B70), Color(0xFFF37021))

        BankLogoType.SHINHAN -> Palette(Color(0xFF004692), Color(0xFFFDB913))

        BankLogoType.WOORI -> Palette(Color(0xFF0067AC), Color(0xFFFFFFFF), Color(0xFF002244))

        BankLogoType.FIRSTRAND -> Palette(Color(0xFF002B49), Color(0xFFE38822))

        BankLogoType.FAB -> Palette(Color(0xFF002244), Color(0xFFB3995D))

        BankLogoType.MASHREQ -> Palette(Color(0xFFFF6F00), Color(0xFF002F6C))

        BankLogoType.MIZUHO -> Palette(Color(0xFF002B66), Color(0xFF00A3E0))

        BankLogoType.QNB -> Palette(Color(0xFF6B1D43), Color(0xFFD4AF37))

        BankLogoType.RABOBANK -> Palette(Color(0xFFFF6600), Color(0xFF000066))

        BankLogoType.SCOTIABANK -> Palette(Color(0xFFED1B2D), Color(0xFFFFFFFF), Color(0xFF1E293B))

        BankLogoType.SONALI -> Palette(Color(0xFF006A4E), Color(0xFFF42A41))

        BankLogoType.UOB -> Palette(Color(0xFF002D62), Color(0xFFC8102E))

        BankLogoType.KEB_HANA -> Palette(Color(0xFF008485), Color(0xFFE9041E))

        BankLogoType.KOOKMIN -> Palette(Color(0xFF60584C), Color(0xFFFFBC00))

        BankLogoType.CTBC -> Palette(Color(0xFF008080), Color(0xFFE60012))

        BankLogoType.BBK -> Palette(Color(0xFF003366), Color(0xFFD4AF37))

        BankLogoType.BOC -> Palette(Color(0xFFFFCC00), Color(0xFF990000))

        BankLogoType.AB_BANK -> Palette(Color(0xFF006837), Color(0xFFDA251D))

        BankLogoType.MUFG -> Palette(Color(0xFFED1C24), Color(0xFF231F20))

        BankLogoType.SBERBANK -> Palette(Color(0xFF21A038), Color(0xFFFFFFFF), Color(0xFF003B70))

        BankLogoType.EMIRATES_NBD -> Palette(Color(0xFF002D62), Color(0xFFFFB81C))

        BankLogoType.ICBC -> Palette(Color(0xFFC7152A), Color(0xFFFFFFFF), Color(0xFF231F20))

        BankLogoType.CREDIT_AGRICOLE -> Palette(Color(0xFF007565), Color(0xFFE2001A))

        BankLogoType.MAYBANK -> Palette(Color(0xFFFFD100), Color(0xFF231F20))

        BankLogoType.IBK -> Palette(Color(0xFF004B9B), Color(0xFFFFB81C))

        BankLogoType.NATWEST_MARKETS -> Palette(Color(0xFF5A1846), Color(0xFFE60000))

        BankLogoType.BANK_OF_CHINA -> Palette(Color(0xFFDA251D), Color(0xFFFFFFFF))

        BankLogoType.DOHA_BANK -> Palette(Color(0xFF005F41), Color(0xFFE31B23))

        BankLogoType.VTB_BANK -> Palette(Color(0xFF0A2885), Color(0xFF00AAFF))

        BankLogoType.NONGHYUP_BANK -> Palette(Color(0xFF005596), Color(0xFFFFBA00))

        BankLogoType.UBS -> Palette(Color(0xFF141414), Color(0xFFE60000))

        BankLogoType.RRB_APGB -> Palette(Color(0xFF280071), Color(0xFFFFBA00))

        BankLogoType.RRB_AGVB -> Palette(Color(0xFFA21D3C), Color(0xFFFFFFFF))

        BankLogoType.RRB_APRB -> Palette(Color(0xFF004B91), Color(0xFFFFBA00))

        BankLogoType.RRB_BGB -> Palette(Color(0xFF0D47A1), Color(0xFFFFBA00))

        BankLogoType.RRB_CGB -> Palette(Color(0xFF0064AA), Color(0xFFFFBA00))

        BankLogoType.RRB_GGB -> Palette(Color(0xFFF26522), Color(0xFF004B91))

        BankLogoType.RRB_HGB -> Palette(Color(0xFFA21D3C), Color(0xFFFFBA00))

        BankLogoType.RRB_HPGB -> Palette(Color(0xFF0D47A1), Color(0xFFFFBA00))

        BankLogoType.RRB_JRGB -> Palette(Color(0xFFE21E26), Color(0xFFFFBA00))

        BankLogoType.RRB_JKGB -> Palette(Color(0xFF003366), Color(0xFFE31B23))

        BankLogoType.RRB_KGB -> Palette(Color(0xFF0091DA), Color(0xFFFFD100))

        BankLogoType.RRB_KLGB -> Palette(Color(0xFF0078B4), Color(0xFFFFD100))

        BankLogoType.RRB_MAHG -> Palette(Color(0xFF005696), Color(0xFFF37021))

        BankLogoType.RRB_MPGB -> Palette(Color(0xFFE21E26), Color(0xFFFFBA00))

        BankLogoType.RRB_MRB -> Palette(Color(0xFFA21D3C), Color(0xFFFFBA00))

        BankLogoType.RRB_MGRB -> Palette(Color(0xFF004B91), Color(0xFFFFBA00))

        BankLogoType.RRB_MZRB -> Palette(Color(0xFF280071), Color(0xFFFFBA00))

        BankLogoType.RRB_NRB -> Palette(Color(0xFF005596), Color(0xFFFFBA00))

        BankLogoType.RRB_OGB -> Palette(Color(0xFFFFB300), Color(0xFFC62828))

        BankLogoType.RRB_PGB -> Palette(Color(0xFFA21D3C), Color(0xFFFFBA00))

        BankLogoType.RRB_PYGB -> Palette(Color(0xFF0D47A1), Color(0xFFFFBA00))

        BankLogoType.RRB_RGB -> Palette(Color(0xFFF26522), Color(0xFF004B91))

        BankLogoType.RRB_TNGB -> Palette(Color(0xFF0D47A1), Color(0xFFFFBA00))

        BankLogoType.RRB_TGB -> Palette(Color(0xFF004B91), Color(0xFFFFBA00))

        BankLogoType.RRB_TGBR -> Palette(Color(0xFFA21D3C), Color(0xFFFFBA00))

        BankLogoType.RRB_UPGB -> Palette(Color(0xFFBE1E2D), Color(0xFFFFBA00))

        BankLogoType.RRB_UKGB -> Palette(Color(0xFF004B91), Color(0xFFFFBA00))

        BankLogoType.RRB_WBGB -> Palette(Color(0xFF0D47A1), Color(0xFFFFBA00))

        BankLogoType.AMEX -> Palette(Color(0xFF006FCF), Color(0xFFFFFFFF), Color(0xFFD4AF37), Color(0xFF006FCF))

        BankLogoType.ONECARD -> Palette(Color(0xFF09090B), Color(0xFF3B82F6), Color.White, Color(0xFF18181B))

        BankLogoType.SCAPIA -> Palette(Color(0xFFFF5238), Color.White, Color(0xFF1E293B))

        BankLogoType.JUPITER -> Palette(Color(0xFF1E0A3C), Color(0xFFFF5722))

        BankLogoType.FI_MONEY -> Palette(Color(0xFF003B46), Color(0xFF00E676))

        BankLogoType.GENERIC -> Palette(Color(0xFF1E3A8A), Color(0xFF60A5FA))

    }

}



/**

 * Reusable bank logo component.

 * Loads official PNG from assets/banks/<slug>.png with a monogram fallback.

 * Same public API as before — all 18 screens work unchanged.

 */

@Composable

fun OfficialBankLogo(
    bankName: String,
    cardName: String = "",
    modifier: Modifier = Modifier,
    useContainer: Boolean = false,
    containerColor: Color = Color.Transparent,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(8.dp)
) {
    val branding = BankBrandAssets.resolve(bankName, cardName)
    val slug = BankBrandAssets.getAssetSlug(branding.logoType)

    val context = LocalContext.current
    val bitmap = remember(slug) {
        if (slug == null) return@remember null
        runCatching {
            val assetPath = if (slug.contains("/")) "$slug.png" else "banks/$slug.png"
            context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }

    val logoContent: @Composable (Modifier) -> Unit = { markMod ->
        if (bitmap != null) {
            Image(
                painter = BitmapPainter(bitmap),
                contentDescription = branding.displayName,
                modifier = markMod.clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Fit
            )
        } else {
            // Monogram fallback - styled with brand colors
            Box(
                modifier = markMod.background(branding.brandColor, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = branding.officialCode.take(2),
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }

    if (useContainer && containerColor != Color.Transparent) {
        Surface(
            modifier = modifier.defaultMinSize(minWidth = 36.dp, minHeight = 36.dp),
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0).copy(alpha = 0.9f)),
            shadowElevation = 0.5.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp),
                contentAlignment = Alignment.Center
            ) {
                logoContent(Modifier.fillMaxSize())
            }
        }
    } else {
        Box(
            modifier = modifier.defaultMinSize(minWidth = 20.dp, minHeight = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            logoContent(Modifier.fillMaxSize())
        }
    }
}
