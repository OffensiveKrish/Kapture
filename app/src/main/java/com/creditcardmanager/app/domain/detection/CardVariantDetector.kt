package com.creditcardmanager.app.domain.detection

import com.creditcardmanager.app.domain.model.CardNetwork
import com.creditcardmanager.app.domain.model.CardVariant

object CardVariantDetector {

    val POPULAR_VARIANTS: List<CardVariant> = listOf(
        // ICICI Bank
        CardVariant(
            id = "icici_amazon_pay",
            bankName = "ICICI Bank",
            variantName = "Amazon Pay ICICI",
            badgeLabel = "amazon pay",
            primaryColorHex = "#131921",
            gradientHexList = listOf("#0F141C", "#192231", "#232F3E"),
            accentColorHex = "#FF9900",
            badgeBgColorHex = "#232F3E",
            badgeTextColorHex = "#FF9900",
            isCashback = true,
            keywords = listOf("amazon pay", "amazon pay icici", "amazon pay credit card", "amazon pay card", "icici amazon pay"),
            networkOverride = CardNetwork.VISA
        ),
        CardVariant(
            id = "icici_coral_rupay",
            bankName = "ICICI Bank",
            variantName = "Coral RuPay",
            badgeLabel = "CORAL RuPay",
            primaryColorHex = "#9F1239",
            gradientHexList = listOf("#881337", "#9F1239", "#BE123C"),
            accentColorHex = "#FDA4AF",
            badgeBgColorHex = "#4C0519",
            badgeTextColorHex = "#FFF1F2",
            keywords = listOf("coral rupay", "icici rupay"),
            networkOverride = CardNetwork.RUPAY
        ),
        CardVariant(
            id = "icici_coral",
            bankName = "ICICI Bank",
            variantName = "Coral",
            badgeLabel = "CORAL",
            primaryColorHex = "#9F1239",
            gradientHexList = listOf("#881337", "#9F1239", "#BE123C"),
            accentColorHex = "#FDA4AF",
            badgeBgColorHex = "#4C0519",
            badgeTextColorHex = "#FFF1F2",
            keywords = listOf("coral")
        ),
        CardVariant(
            id = "icici_rubyx",
            bankName = "ICICI Bank",
            variantName = "Rubyx",
            badgeLabel = "RUBYX",
            primaryColorHex = "#701A75",
            gradientHexList = listOf("#4A044E", "#701A75", "#86198F"),
            accentColorHex = "#F472B6",
            badgeBgColorHex = "#500724",
            badgeTextColorHex = "#FDF2F8",
            keywords = listOf("rubyx")
        ),
        CardVariant(
            id = "icici_sapphiro",
            bankName = "ICICI Bank",
            variantName = "Sapphiro",
            badgeLabel = "SAPPHIRO",
            primaryColorHex = "#0F172A",
            gradientHexList = listOf("#020617", "#0F172A", "#1E293B"),
            accentColorHex = "#60A5FA",
            badgeBgColorHex = "#0B192C",
            badgeTextColorHex = "#93C5FD",
            isMetal = true,
            keywords = listOf("sapphiro")
        ),
        CardVariant(
            id = "icici_emeralde",
            bankName = "ICICI Bank",
            variantName = "Emeralde Metal",
            badgeLabel = "EMERALDE",
            primaryColorHex = "#064E3B",
            gradientHexList = listOf("#022C22", "#064E3B", "#065F46"),
            accentColorHex = "#34D399",
            badgeBgColorHex = "#022C22",
            badgeTextColorHex = "#6EE7B7",
            isMetal = true,
            keywords = listOf("emeralde", "emerald")
        ),

        // HDFC Bank
        CardVariant(
            id = "hdfc_infinia",
            bankName = "HDFC Bank",
            variantName = "Infinia Metal",
            badgeLabel = "INFINIA METAL",
            primaryColorHex = "#09090B",
            gradientHexList = listOf("#09090B", "#18181B", "#27272A"),
            accentColorHex = "#D4AF37",
            badgeBgColorHex = "#18181B",
            badgeTextColorHex = "#FDE047",
            isMetal = true,
            keywords = listOf("infinia", "infinia metal"),
            networkOverride = CardNetwork.VISA
        ),
        CardVariant(
            id = "hdfc_regalia_gold",
            bankName = "HDFC Bank",
            variantName = "Regalia Gold",
            badgeLabel = "REGALIA GOLD",
            primaryColorHex = "#0B1528",
            gradientHexList = listOf("#0B1528", "#132247", "#1E293B"),
            accentColorHex = "#C5A059",
            badgeBgColorHex = "#0F1E36",
            badgeTextColorHex = "#FDE68A",
            keywords = listOf("regalia", "regalia gold", "regalia first"),
            networkOverride = CardNetwork.VISA
        ),
        CardVariant(
            id = "hdfc_millennia",
            bankName = "HDFC Bank",
            variantName = "Millennia",
            badgeLabel = "MILLENNIA",
            primaryColorHex = "#1E1B4B",
            gradientHexList = listOf("#1E1B4B", "#2E1065", "#312E81"),
            accentColorHex = "#06B6D4",
            badgeBgColorHex = "#0F172A",
            badgeTextColorHex = "#22D3EE",
            isCashback = true,
            keywords = listOf("millennia", "milenia"),
            networkOverride = CardNetwork.MASTERCARD
        ),
        CardVariant(
            id = "hdfc_tata_neu_infinity",
            bankName = "HDFC Bank",
            variantName = "Tata Neu Infinity",
            badgeLabel = "TATA NEU ∞",
            primaryColorHex = "#2E0854",
            gradientHexList = listOf("#1A0033", "#2E0854", "#4A0E4E"),
            accentColorHex = "#C084FC",
            badgeBgColorHex = "#1D0029",
            badgeTextColorHex = "#E9D5FF",
            keywords = listOf("tata neu infinity", "neu infinity", "tata neu rupay"),
            networkOverride = CardNetwork.RUPAY
        ),
        CardVariant(
            id = "hdfc_tata_neu_plus",
            bankName = "HDFC Bank",
            variantName = "Tata Neu Plus",
            badgeLabel = "TATA NEU +",
            primaryColorHex = "#3B0764",
            gradientHexList = listOf("#240046", "#3B0764", "#581C87"),
            accentColorHex = "#D8B4FE",
            badgeBgColorHex = "#240046",
            badgeTextColorHex = "#F3E8FF",
            keywords = listOf("tata neu plus", "neu plus", "tata neu"),
            networkOverride = CardNetwork.RUPAY
        ),
        CardVariant(
            id = "hdfc_diners_black",
            bankName = "HDFC Bank",
            variantName = "Diners Club Black",
            badgeLabel = "DINERS CLUB BLACK",
            primaryColorHex = "#18181B",
            gradientHexList = listOf("#0C0A09", "#1C1917", "#292524"),
            accentColorHex = "#94A3B8",
            badgeBgColorHex = "#1C1917",
            badgeTextColorHex = "#F1F5F9",
            isMetal = true,
            keywords = listOf("diners", "diners black", "diners club", "dcb"),
            networkOverride = CardNetwork.DINERS
        ),

        // SBI Card
        CardVariant(
            id = "sbi_cashback",
            bankName = "SBI Card",
            variantName = "SBI Cashback",
            badgeLabel = "CASHBACK",
            primaryColorHex = "#0C4A6E",
            gradientHexList = listOf("#082F49", "#0C4A6E", "#0284C7"),
            accentColorHex = "#FACC15",
            badgeBgColorHex = "#0369A1",
            badgeTextColorHex = "#FEF08A",
            isCashback = true,
            keywords = listOf("sbi cashback", "cashback card", "cb sbi")
        ),
        CardVariant(
            id = "sbi_simplyclick",
            bankName = "SBI Card",
            variantName = "SimplyCLICK",
            badgeLabel = "simplyCLICK",
            primaryColorHex = "#0F172A",
            gradientHexList = listOf("#0B132B", "#0F172A", "#1E293B"),
            accentColorHex = "#38BDF8",
            badgeBgColorHex = "#1E293B",
            badgeTextColorHex = "#38BDF8",
            keywords = listOf("simplyclick", "simply click")
        ),
        CardVariant(
            id = "sbi_simplysave_rupay",
            bankName = "SBI Card",
            variantName = "SimplySAVE RuPay",
            badgeLabel = "simplySAVE RuPay",
            primaryColorHex = "#064E3B",
            gradientHexList = listOf("#022C22", "#064E3B", "#047857"),
            accentColorHex = "#F97316",
            badgeBgColorHex = "#022C22",
            badgeTextColorHex = "#FDBA74",
            keywords = listOf("simplysave rupay", "simply save rupay", "sbi rupay"),
            networkOverride = CardNetwork.RUPAY
        ),
        CardVariant(
            id = "sbi_simplysave",
            bankName = "SBI Card",
            variantName = "SimplySAVE",
            badgeLabel = "simplySAVE",
            primaryColorHex = "#064E3B",
            gradientHexList = listOf("#022C22", "#064E3B", "#047857"),
            accentColorHex = "#34D399",
            badgeBgColorHex = "#022C22",
            badgeTextColorHex = "#6EE7B7",
            keywords = listOf("simplysave", "simply save")
        ),
        CardVariant(
            id = "sbi_elite",
            bankName = "SBI Card",
            variantName = "SBI Card ELITE",
            badgeLabel = "ELITE",
            primaryColorHex = "#18181B",
            gradientHexList = listOf("#09090B", "#18181B", "#27272A"),
            accentColorHex = "#E2E8F0",
            badgeBgColorHex = "#27272A",
            badgeTextColorHex = "#FFFFFF",
            isMetal = true,
            keywords = listOf("sbi elite", "elite")
        ),
        CardVariant(
            id = "sbi_prime",
            bankName = "SBI Card",
            variantName = "SBI Card PRIME",
            badgeLabel = "PRIME",
            primaryColorHex = "#1E3A8A",
            gradientHexList = listOf("#172554", "#1E3A8A", "#1D4ED8"),
            accentColorHex = "#FBBF24",
            badgeBgColorHex = "#1E40AF",
            badgeTextColorHex = "#FDE68A",
            keywords = listOf("sbi prime", "prime")
        ),

        // Axis Bank
        CardVariant(
            id = "axis_magnus",
            bankName = "Axis Bank",
            variantName = "Axis Magnus",
            badgeLabel = "MAGNUS",
            primaryColorHex = "#4C0519",
            gradientHexList = listOf("#4C0519", "#701A75", "#831843"),
            accentColorHex = "#FB7185",
            badgeBgColorHex = "#370211",
            badgeTextColorHex = "#FECDD3",
            isMetal = true,
            keywords = listOf("magnus", "magnus burgundy"),
            networkOverride = CardNetwork.VISA
        ),
        CardVariant(
            id = "axis_flipkart",
            bankName = "Axis Bank",
            variantName = "Flipkart Axis",
            badgeLabel = "FLIPKART",
            primaryColorHex = "#1E3A8A",
            gradientHexList = listOf("#172554", "#1E3A8A", "#1D4ED8"),
            accentColorHex = "#FFE500",
            badgeBgColorHex = "#1E40AF",
            badgeTextColorHex = "#FFE500",
            isCashback = true,
            keywords = listOf("flipkart axis", "flipkart-axis", "flipkart axis bank", "flipkart credit card"),
            networkOverride = CardNetwork.VISA
        ),
        CardVariant(
            id = "axis_atlas",
            bankName = "Axis Bank",
            variantName = "Axis Atlas",
            badgeLabel = "ATLAS",
            primaryColorHex = "#042F2E",
            gradientHexList = listOf("#042F2E", "#115E59", "#0F766E"),
            accentColorHex = "#2DD4BF",
            badgeBgColorHex = "#042F2E",
            badgeTextColorHex = "#5EEAD4",
            keywords = listOf("atlas", "miles"),
            networkOverride = CardNetwork.MASTERCARD
        ),
        CardVariant(
            id = "axis_ace",
            bankName = "Axis Bank",
            variantName = "Axis Ace",
            badgeLabel = "ACE",
            primaryColorHex = "#064E3B",
            gradientHexList = listOf("#022C22", "#064E3B", "#047857"),
            accentColorHex = "#4ADE80",
            badgeBgColorHex = "#022C22",
            badgeTextColorHex = "#86EFAC",
            isCashback = true,
            keywords = listOf("axis ace", "ace"),
            networkOverride = CardNetwork.VISA
        ),

        // American Express
        CardVariant(
            id = "amex_platinum",
            bankName = "American Express",
            variantName = "Platinum Card",
            badgeLabel = "PLATINUM",
            primaryColorHex = "#334155",
            gradientHexList = listOf("#1E293B", "#334155", "#475569"),
            accentColorHex = "#F1F5F9",
            badgeBgColorHex = "#1E293B",
            badgeTextColorHex = "#FFFFFF",
            isMetal = true,
            keywords = listOf("amex platinum", "platinum charge", "american express platinum"),
            networkOverride = CardNetwork.AMEX
        ),
        CardVariant(
            id = "amex_mrcc",
            bankName = "American Express",
            variantName = "Membership Rewards",
            badgeLabel = "MRCC",
            primaryColorHex = "#075985",
            gradientHexList = listOf("#082F49", "#075985", "#0284C7"),
            accentColorHex = "#BAE6FD",
            badgeBgColorHex = "#0C4A6E",
            badgeTextColorHex = "#E0F2FE",
            keywords = listOf("mrcc", "membership rewards"),
            networkOverride = CardNetwork.AMEX
        ),
        CardVariant(
            id = "amex_gold",
            bankName = "American Express",
            variantName = "Gold Charge",
            badgeLabel = "GOLD CARD",
            primaryColorHex = "#78350F",
            gradientHexList = listOf("#451A03", "#78350F", "#92400E"),
            accentColorHex = "#FDE68A",
            badgeBgColorHex = "#451A03",
            badgeTextColorHex = "#FEF08A",
            isMetal = true,
            keywords = listOf("amex gold", "gold charge"),
            networkOverride = CardNetwork.AMEX
        ),

        // Kotak Mahindra Bank
        CardVariant(
            id = "kotak_league",
            bankName = "Kotak Mahindra Bank",
            variantName = "Kotak League",
            badgeLabel = "LEAGUE",
            primaryColorHex = "#7F1D1D",
            gradientHexList = listOf("#450A0A", "#7F1D1D", "#991B1B"),
            accentColorHex = "#FCA5A5",
            badgeBgColorHex = "#450A0A",
            badgeTextColorHex = "#FEE2E2",
            keywords = listOf("league", "league platinum")
        ),
        CardVariant(
            id = "kotak_white",
            bankName = "Kotak Mahindra Bank",
            variantName = "Kotak White",
            badgeLabel = "WHITE",
            primaryColorHex = "#475569",
            gradientHexList = listOf("#334155", "#475569", "#64748B"),
            accentColorHex = "#FFFFFF",
            badgeBgColorHex = "#1E293B",
            badgeTextColorHex = "#FFFFFF",
            keywords = listOf("kotak white", "white")
        ),
        CardVariant(
            id = "kotak_zen",
            bankName = "Kotak Mahindra Bank",
            variantName = "Kotak Zen",
            badgeLabel = "ZEN",
            primaryColorHex = "#18181B",
            gradientHexList = listOf("#09090B", "#18181B", "#27272A"),
            accentColorHex = "#A1A1AA",
            badgeBgColorHex = "#09090B",
            badgeTextColorHex = "#E4E4E7",
            keywords = listOf("zen", "zen signature")
        ),

        // OneCard
        CardVariant(
            id = "onecard_metal",
            bankName = "OneCard",
            variantName = "OneCard Metal",
            badgeLabel = "ONECARD",
            primaryColorHex = "#09090B",
            gradientHexList = listOf("#09090B", "#18181B", "#121212"),
            accentColorHex = "#38BDF8",
            badgeBgColorHex = "#1E293B",
            badgeTextColorHex = "#38BDF8",
            isMetal = true,
            keywords = listOf("onecard", "one card", "fpl", "metal", "onecard metal")
        ),

        // IndusInd Bank
        CardVariant(
            id = "indusind_legend",
            bankName = "IndusInd Bank",
            variantName = "IndusInd Legend",
            badgeLabel = "LEGEND",
            primaryColorHex = "#78350F",
            gradientHexList = listOf("#451A03", "#78350F", "#92400E"),
            accentColorHex = "#FDE68A",
            badgeBgColorHex = "#291000",
            badgeTextColorHex = "#FEF3C7",
            keywords = listOf("legend", "indusind legend")
        ),
        CardVariant(
            id = "indusind_tiger",
            bankName = "IndusInd Bank",
            variantName = "IndusInd Tiger",
            badgeLabel = "TIGER",
            primaryColorHex = "#9A3412",
            gradientHexList = listOf("#431407", "#7C2D12", "#9A3412"),
            accentColorHex = "#FED7AA",
            badgeBgColorHex = "#431407",
            badgeTextColorHex = "#FFEDD5",
            keywords = listOf("tiger", "indusind tiger")
        ),

        // Slice (RuPay & Credit Card)
        CardVariant(
            id = "slice_card_rupay",
            bankName = "Slice",
            variantName = "Slice Card RuPay",
            badgeLabel = "SLICE RuPay",
            primaryColorHex = "#2E0854",
            gradientHexList = listOf("#1A0033", "#2E0854", "#4C1D95"),
            accentColorHex = "#FACC15",
            badgeBgColorHex = "#1D0029",
            badgeTextColorHex = "#FEF08A",
            keywords = listOf("slice", "slice rupay", "slice card"),
            networkOverride = CardNetwork.RUPAY
        ),

        // Bandhan Bank
        CardVariant(
            id = "bandhan_spark",
            bankName = "Bandhan Bank",
            variantName = "Bandhan Spark",
            badgeLabel = "SPARK",
            primaryColorHex = "#0B2545",
            gradientHexList = listOf("#05162D", "#0B2545", "#133E68"),
            accentColorHex = "#EF4444",
            badgeBgColorHex = "#05162D",
            badgeTextColorHex = "#FCA5A5",
            keywords = listOf("spark", "bandhan spark", "bandhan")
        ),

        // IDFC FIRST Bank
        CardVariant(
            id = "idfc_first_wealth",
            bankName = "IDFC FIRST Bank",
            variantName = "FIRST Wealth",
            badgeLabel = "FIRST WEALTH",
            primaryColorHex = "#1C1917",
            gradientHexList = listOf("#0C0A09", "#1C1917", "#292524"),
            accentColorHex = "#F59E0B",
            badgeBgColorHex = "#1C1917",
            badgeTextColorHex = "#FDE68A",
            isMetal = true,
            keywords = listOf("first wealth", "idfc wealth", "wealth")
        ),
        CardVariant(
            id = "idfc_first_millennia",
            bankName = "IDFC FIRST Bank",
            variantName = "FIRST Millennia",
            badgeLabel = "FIRST MILLENNIA",
            primaryColorHex = "#831843",
            gradientHexList = listOf("#500724", "#831843", "#9D174D"),
            accentColorHex = "#F472B6",
            badgeBgColorHex = "#500724",
            badgeTextColorHex = "#FCE7F3",
            keywords = listOf("first millennia", "idfc millennia", "millennia")
        ),

        // Bank of Baroda (BOBCARD)
        CardVariant(
            id = "bob_eterna",
            bankName = "Bank of Baroda",
            variantName = "BOBCARD Eterna",
            badgeLabel = "ETERNA",
            primaryColorHex = "#7C2D12",
            gradientHexList = listOf("#431407", "#7C2D12", "#9A3412"),
            accentColorHex = "#FDBA74",
            badgeBgColorHex = "#431407",
            badgeTextColorHex = "#FED7AA",
            keywords = listOf("eterna", "bobcard eterna", "bob eterna")
        ),

        // RBL Bank
        CardVariant(
            id = "rbl_world_safari",
            bankName = "RBL Bank",
            variantName = "World Safari",
            badgeLabel = "WORLD SAFARI",
            primaryColorHex = "#042F2E",
            gradientHexList = listOf("#021D1D", "#042F2E", "#115E59"),
            accentColorHex = "#5EEAD4",
            badgeBgColorHex = "#021D1D",
            badgeTextColorHex = "#CCFBF1",
            keywords = listOf("safari", "world safari", "rbl safari")
        ),
        CardVariant(
            id = "rbl_shoprite",
            bankName = "RBL Bank",
            variantName = "RBL Shoprite",
            badgeLabel = "SHOPRITE",
            primaryColorHex = "#1E3A8A",
            gradientHexList = listOf("#0F172A", "#1E3A8A", "#2563EB"),
            accentColorHex = "#93C5FD",
            badgeBgColorHex = "#0F172A",
            badgeTextColorHex = "#BFDBFE",
            isCashback = true,
            keywords = listOf("shoprite", "rbl shoprite"),
            networkOverride = CardNetwork.MASTERCARD
        ),

        // HDFC Swiggy
        CardVariant(
            id = "hdfc_swiggy",
            bankName = "HDFC Bank",
            variantName = "Swiggy HDFC Bank",
            badgeLabel = "SWIGGY HDFC",
            primaryColorHex = "#FC8019",
            gradientHexList = listOf("#7C2D12", "#C2410C", "#EA580C"),
            accentColorHex = "#FED7AA",
            badgeBgColorHex = "#431407",
            badgeTextColorHex = "#FFEDD5",
            isCashback = true,
            keywords = listOf("swiggy", "swiggy hdfc"),
            networkOverride = CardNetwork.MASTERCARD
        ),

        // Axis Airtel & Atlas
        CardVariant(
            id = "axis_airtel",
            bankName = "Axis Bank",
            variantName = "Airtel Axis Bank",
            badgeLabel = "AIRTEL AXIS",
            primaryColorHex = "#991B1B",
            gradientHexList = listOf("#450A0A", "#7F1D1D", "#991B1B"),
            accentColorHex = "#FCA5A5",
            badgeBgColorHex = "#450A0A",
            badgeTextColorHex = "#FEE2E2",
            isCashback = true,
            keywords = listOf("airtel axis", "airtel axis bank", "airtel credit card"),
            networkOverride = CardNetwork.MASTERCARD
        ),
        CardVariant(
            id = "axis_atlas",
            bankName = "Axis Bank",
            variantName = "Axis Bank Atlas",
            badgeLabel = "ATLAS",
            primaryColorHex = "#1E293B",
            gradientHexList = listOf("#0F172A", "#1E293B", "#334155"),
            accentColorHex = "#D4AF37",
            badgeBgColorHex = "#0F172A",
            badgeTextColorHex = "#FDE68A",
            keywords = listOf("atlas", "axis atlas"),
            networkOverride = CardNetwork.VISA
        ),

        // Bank of Baroda Premier & Easy RuPay
        CardVariant(
            id = "bob_premier",
            bankName = "Bank of Baroda",
            variantName = "BOBCARD Premier",
            badgeLabel = "PREMIER",
            primaryColorHex = "#1E3A8A",
            gradientHexList = listOf("#172554", "#1E3A8A", "#1D4ED8"),
            accentColorHex = "#93C5FD",
            badgeBgColorHex = "#172554",
            badgeTextColorHex = "#DBEAFE",
            keywords = listOf("premier", "bobcard premier"),
            networkOverride = CardNetwork.VISA
        ),
        CardVariant(
            id = "bob_easy_rupay",
            bankName = "Bank of Baroda",
            variantName = "BOBCARD Easy RuPay",
            badgeLabel = "EASY RuPay",
            primaryColorHex = "#EA580C",
            gradientHexList = listOf("#7C2D12", "#C2410C", "#EA580C"),
            accentColorHex = "#FED7AA",
            badgeBgColorHex = "#431407",
            badgeTextColorHex = "#FFEDD5",
            keywords = listOf("easy rupay", "bob rupay"),
            networkOverride = CardNetwork.RUPAY
        ),

        // Kotak 811
        CardVariant(
            id = "kotak_811",
            bankName = "Kotak Mahindra Bank",
            variantName = "Kotak 811 #DreamDifferent",
            badgeLabel = "811 DREAM",
            primaryColorHex = "#DC2626",
            gradientHexList = listOf("#7F1D1D", "#991B1B", "#DC2626"),
            accentColorHex = "#FECACA",
            badgeBgColorHex = "#7F1D1D",
            badgeTextColorHex = "#FEF2F2",
            keywords = listOf("811", "dream different"),
            networkOverride = CardNetwork.VISA
        ),

        // IndusInd Platinum RuPay
        CardVariant(
            id = "indusind_platinum_rupay",
            bankName = "IndusInd Bank",
            variantName = "IndusInd Platinum RuPay",
            badgeLabel = "PLATINUM RuPay",
            primaryColorHex = "#0F172A",
            gradientHexList = listOf("#020617", "#0F172A", "#1E293B"),
            accentColorHex = "#60A5FA",
            badgeBgColorHex = "#0B192C",
            badgeTextColorHex = "#93C5FD",
            keywords = listOf("platinum rupay", "indusind rupay"),
            networkOverride = CardNetwork.RUPAY
        ),

        // Standard Chartered
        CardVariant(
            id = "scb_ultimate",
            bankName = "Standard Chartered",
            variantName = "StanChart Ultimate",
            badgeLabel = "ULTIMATE",
            primaryColorHex = "#005A9C",
            gradientHexList = listOf("#002B49", "#005A9C", "#0284C7"),
            accentColorHex = "#38BDF8",
            badgeBgColorHex = "#002B49",
            badgeTextColorHex = "#E0F2FE",
            isMetal = true,
            keywords = listOf("ultimate", "scb ultimate"),
            networkOverride = CardNetwork.VISA
        ),
        CardVariant(
            id = "scb_smart",
            bankName = "Standard Chartered",
            variantName = "StanChart Smart",
            badgeLabel = "SMART",
            primaryColorHex = "#00A54F",
            gradientHexList = listOf("#064E3B", "#00A54F", "#10B981"),
            accentColorHex = "#A7F3D0",
            badgeBgColorHex = "#064E3B",
            badgeTextColorHex = "#ECFDF5",
            isCashback = true,
            keywords = listOf("smart", "scb smart"),
            networkOverride = CardNetwork.VISA
        ),

        // Federal Bank
        CardVariant(
            id = "federal_signet_rupay",
            bankName = "Federal Bank",
            variantName = "Federal Bank Signet",
            badgeLabel = "SIGNET RuPay",
            primaryColorHex = "#002F6C",
            gradientHexList = listOf("#001B44", "#002F6C", "#1D4ED8"),
            accentColorHex = "#FBBF24",
            badgeBgColorHex = "#001B44",
            badgeTextColorHex = "#FDE68A",
            keywords = listOf("signet", "signet rupay", "federal rupay"),
            networkOverride = CardNetwork.RUPAY
        ),
        CardVariant(
            id = "federal_celesta",
            bankName = "Federal Bank",
            variantName = "Federal Bank Celesta",
            badgeLabel = "CELESTA",
            primaryColorHex = "#1E293B",
            gradientHexList = listOf("#0F172A", "#1E293B", "#334155"),
            accentColorHex = "#F59E0B",
            badgeBgColorHex = "#0F172A",
            badgeTextColorHex = "#FDE68A",
            isMetal = true,
            keywords = listOf("celesta"),
            networkOverride = CardNetwork.VISA
        ),
        CardVariant(
            id = "federal_imperio",
            bankName = "Federal Bank",
            variantName = "Federal Bank Imperio",
            badgeLabel = "IMPERIO",
            primaryColorHex = "#002F6C",
            gradientHexList = listOf("#001533", "#002F6C", "#0A4F9E"),
            accentColorHex = "#FBBF24",
            badgeBgColorHex = "#001533",
            badgeTextColorHex = "#FDE68A",
            keywords = listOf("imperio", "federal imperio"),
            networkOverride = CardNetwork.VISA
        ),
        CardVariant(
            id = "federal_wave",
            bankName = "Federal Bank",
            variantName = "Federal Bank Wave",
            badgeLabel = "WAVE",
            primaryColorHex = "#002F6C",
            gradientHexList = listOf("#001E4D", "#002F6C", "#1E40AF"),
            accentColorHex = "#38BDF8",
            badgeBgColorHex = "#001E4D",
            badgeTextColorHex = "#E0F2FE",
            keywords = listOf("wave", "federal wave"),
            networkOverride = CardNetwork.RUPAY
        ),

        // Yes Bank
        CardVariant(
            id = "yes_marquee",
            bankName = "Yes Bank",
            variantName = "Yes Bank Marquee",
            badgeLabel = "MARQUEE",
            primaryColorHex = "#0B2545",
            gradientHexList = listOf("#05162D", "#0B2545", "#133E68"),
            accentColorHex = "#D4AF37",
            badgeBgColorHex = "#05162D",
            badgeTextColorHex = "#FEF08A",
            isMetal = true,
            keywords = listOf("marquee", "yes marquee"),
            networkOverride = CardNetwork.MASTERCARD
        ),
        CardVariant(
            id = "yes_byoc",
            bankName = "Yes Bank",
            variantName = "Yes Bank BYOC",
            badgeLabel = "BYOC",
            primaryColorHex = "#1E3A8A",
            gradientHexList = listOf("#172554", "#1E3A8A", "#2563EB"),
            accentColorHex = "#60A5FA",
            badgeBgColorHex = "#172554",
            badgeTextColorHex = "#DBEAFE",
            keywords = listOf("byoc", "build your own"),
            networkOverride = CardNetwork.VISA
        )
    )

    /**
     * Intelligently detects the card variant based on bank name, card nickname,
     * and optional raw message or statement snippet.
     */
    fun detectVariant(
        bankName: String,
        nickname: String,
        rawText: String? = null
    ): CardVariant? {
        val cleanBank = bankName.trim()
        val textSnippet = rawText ?: ""
        val textLower = textSnippet.lowercase()
        val nicknameLower = nickname.trim().lowercase()

        // Helper to check if bank matches
        fun matchesBankName(vBank: String): Boolean {
            if (cleanBank.isBlank()) return true
            val n1 = AccountDetectionEngine.normalizeBankName(cleanBank).lowercase()
            val n2 = AccountDetectionEngine.normalizeBankName(vBank).lowercase()
            return n1 == n2 ||
                    cleanBank.contains(vBank, ignoreCase = true) ||
                    vBank.contains(cleanBank, ignoreCase = true)
        }

        // 1. Priority: Direct nickname or bank+nickname match
        val cardNameCorpus = "$cleanBank $nickname".lowercase().trim()
        if (cardNameCorpus.isNotBlank()) {
            for (variant in POPULAR_VARIANTS) {
                if (!matchesBankName(variant.bankName)) continue
                if (variant.variantName.equals(nickname.trim(), ignoreCase = true)) {
                    return variant
                }
                for (keyword in variant.keywords) {
                    if (cardNameCorpus.contains(keyword.lowercase())) {
                        return variant
                    }
                }
            }
        }

        // 2. Match from message/snippet (with strict bank isolation & merchant spend protection)
        for (variant in POPULAR_VARIANTS) {
            // STRICT: Must belong to the same bank! Cross-bank matching is strictly forbidden!
            if (!matchesBankName(variant.bankName)) continue

            // Check variantName directly (e.g. "Amazon Pay ICICI", "Coral RuPay", "Flipkart Axis")
            if (textLower.contains(variant.variantName.lowercase())) {
                return variant
            }

            for (keyword in variant.keywords) {
                val kwLower = keyword.lowercase()
                if (textLower.contains(kwLower)) {
                    // Check if keyword is merely a transaction merchant (e.g. "spent at flipkart", "at amazon pay", "on FLIPKARTPAYMENT", "pay now on airtel app")
                    val isMerchantSpend = isMerchantOccurrence(textLower, kwLower)
                    if (!isMerchantSpend) {
                        return variant
                    }
                }
            }
        }

        return null
    }

    private fun isMerchantOccurrence(text: String, keyword: String): Boolean {
        // If keyword is a generic brand name like "amazon", "amazon pay", "flipkart", "airtel", "swiggy", "paytm", "zomato"
        val genericBrands = setOf("amazon", "amazon pay", "flipkart", "airtel", "swiggy", "zomato", "paytm", "tataneu", "tata neu")
        if (!genericBrands.contains(keyword)) {
            return false
        }
        // If the text specifically says "<brand> card" or "<brand> credit card" or "<brand> <bank>", then it's a card product, NOT just merchant spend
        val cardProductPattern = Regex("(?i)\\b${Regex.escape(keyword)}[\\s-]*(?:bank|credit\\s+card|card|e-?statement|bill)\\b")
        if (cardProductPattern.containsMatchIn(text)) {
            // Also check it's not "credit card bill payment ... on Airtel App"
            if (text.contains("on airtel app", ignoreCase = true) && keyword == "airtel") return true
            return false
        }
        // If keyword occurs after transaction prepositions (spent at/on, used at, at, on, to) anywhere -> merchant spend
        val merchantPattern = Regex("(?i)(?:spent(?:\\s+[\\s\\S]{1,60}?)?\\s+(?:at|on)\\s+|at\\s+|used\\s+at\\s+|purchase\\s+at\\s+|to\\s+|pay\\s+now\\s+on\\s+|refund\\s+from\\s+)[\\s\\S]{0,15}?${Regex.escape(keyword)}")
        if (merchantPattern.containsMatchIn(text)) return true

        // If the text contains transaction actions and does NOT qualify keyword as a card product
        val hasTransactionAction = text.contains("spent") || text.contains("debited") || text.contains("declined") || text.contains("refund")
        return hasTransactionAction
    }

    /**
     * Returns all variants matching a bank name.
     * If blank or not found, returns popular Indian cards across all networks.
     */
    fun getVariantsForBank(bankName: String): List<CardVariant> {
        val norm = bankName.trim().lowercase()
        if (norm.isBlank()) {
            return POPULAR_VARIANTS.take(12)
        }
        val matched = POPULAR_VARIANTS.filter {
            it.bankName.lowercase().contains(norm) || norm.contains(it.bankName.lowercase()) ||
            (norm.contains("sbi") && it.bankName.lowercase().contains("sbi")) ||
            (norm.contains("hdfc") && it.bankName.lowercase().contains("hdfc")) ||
            (norm.contains("icici") && it.bankName.lowercase().contains("icici")) ||
            (norm.contains("axis") && it.bankName.lowercase().contains("axis")) ||
            (norm.contains("baroda") && it.bankName.lowercase().contains("baroda")) ||
            (norm.contains("kotak") && it.bankName.lowercase().contains("kotak")) ||
            (norm.contains("idfc") && it.bankName.lowercase().contains("idfc")) ||
            (norm.contains("indusind") && it.bankName.lowercase().contains("indusind")) ||
            (norm.contains("rbl") && it.bankName.lowercase().contains("rbl")) ||
            (norm.contains("yes") && it.bankName.lowercase().contains("yes")) ||
            (norm.contains("standard") && it.bankName.lowercase().contains("standard")) ||
            (norm.contains("stanchart") && it.bankName.lowercase().contains("standard")) ||
            (norm.contains("federal") && it.bankName.lowercase().contains("federal")) ||
            (norm.contains("amex") && it.bankName.lowercase().contains("american express")) ||
            (norm.contains("american") && it.bankName.lowercase().contains("american express")) ||
            (norm.contains("onecard") && it.bankName.lowercase().contains("onecard")) ||
            (norm.contains("slice") && it.bankName.lowercase().contains("slice")) ||
            (norm.contains("bandhan") && it.bankName.lowercase().contains("bandhan"))
        }
        return if (matched.isNotEmpty()) matched else POPULAR_VARIANTS.take(8)
    }
}
