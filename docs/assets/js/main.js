/**
 * Kapture — Official Website Interactive Engine
 * Handles navigation, showcase tabs, offline ledger simulation & FAQ accordions.
 */

document.addEventListener("DOMContentLoaded", () => {
  initMobileNavigation();
  initShowcaseTabs();
  initLedgerCalculator();
  initFaqAccordion();
});

/* 1. Mobile Menu Toggle */
function initMobileNavigation() {
  const toggleBtn = document.querySelector(".mobile-menu-btn");
  const navMenu = document.querySelector(".nav-menu");

  if (toggleBtn && navMenu) {
    toggleBtn.addEventListener("click", () => {
      navMenu.classList.toggle("open");
      const isOpen = navMenu.classList.contains("open");
      toggleBtn.setAttribute("aria-expanded", isOpen);
      toggleBtn.innerHTML = isOpen ? "&#x2715;" : "&#9776;";
    });

    // Close menu when clicking outside or on a link
    document.addEventListener("click", (e) => {
      if (!toggleBtn.contains(e.target) && !navMenu.contains(e.target)) {
        navMenu.classList.remove("open");
        toggleBtn.setAttribute("aria-expanded", "false");
        toggleBtn.innerHTML = "&#9776;";
      }
    });

    navMenu.querySelectorAll(".nav-link").forEach((link) => {
      link.addEventListener("click", () => {
        navMenu.classList.remove("open");
        toggleBtn.setAttribute("aria-expanded", "false");
        toggleBtn.innerHTML = "&#9776;";
      });
    });
  }
}

/* 2. Interactive Product Showcase Tabs */
function initShowcaseTabs() {
  const tabs = document.querySelectorAll(".showcase-tabs .tab-btn");
  const showcaseImg = document.getElementById("showcase-img");
  const showcaseTitle = document.getElementById("showcase-title");
  const showcaseDesc = document.getElementById("showcase-desc");
  const pointsList = document.getElementById("showcase-points");

  if (!tabs.length || !showcaseImg) return;

  const showcaseData = {
    dashboard: {
      title: "Real-Time Dashboard & Spend Optimizer",
      desc: "Instant financial overview showing aggregate outstanding debt, available credit limit across all portfolios, and active cards ranked by optimal interest-free grace periods.",
      img: "assets/images/screenshot_dashboard.png",
      alt: "Kapture Android Home Dashboard with Credit Utilization and Optimal Spend Order",
      points: [
        "Aggregate credit limit and dynamic utilization gauge (<30% healthy threshold alert).",
        "Overdue statement warnings and upcoming bill countdown banners with 'Pay Now' triggers.",
        "Smart Purchase Advisor ranks cards with maximum days remaining before billing cutoff."
      ]
    },
    cards: {
      title: "Credit Card & Statement Management",
      desc: "High-fidelity digital card visualizer with chip, network recognition, billing cycle countdowns, and historical statement audit records.",
      img: "assets/images/screenshot_cards.png",
      alt: "Kapture Android Card Details and Statements List with Paid settlement badges",
      points: [
        "ISO 7810 ID-1 credit card visualizer with RuPay, Visa, Mastercard, Amex detection.",
        "Billing cycle dates tracking (statement closing date, cutoff, payment due date).",
        "Full settlement reconciliation ensuring payments match statement debits."
      ]
    },
    accounts: {
      title: "Multi-Asset Accounts & SMS Discovery",
      desc: "Complete segregation between bank accounts, credit cards, digital wallets, and fixed deposits. Auto-detected from authorized banking SMS without cloud transmission.",
      img: "assets/images/screenshot_accounts.png",
      alt: "Kapture Android Bank Accounts and Automated Account Discovery Screen",
      points: [
        "Debit cards and bank transactions are strictly isolated from credit card liabilities.",
        "Auto-detection from RBI-recognized banking SMS notifications.",
        "Review Center stages low-confidence entries for explicit manual user approval."
      ]
    },
    security: {
      title: "On-Device Biometric & Pattern Lock",
      desc: "Hardware-backed BiometricPrompt and salted SHA-256 pattern lock ensuring your confidential financial ledger is shielded from shoulder-surfers and unauthorized access.",
      img: "assets/images/screenshot_security.png",
      alt: "Kapture Android On-Device Biometric Fingerprint Lock Screen",
      points: [
        "AndroidX BiometricPrompt supporting fingerprint, face unlock, and device credential fallback.",
        "Custom 3x3 touch canvas pattern lock hashed with cryptographic salted SHA-256.",
        "Optional lockscreen notification masking protecting balance confidentiality."
      ]
    }
  };

  tabs.forEach((tab) => {
    tab.addEventListener("click", () => {
      tabs.forEach((t) => t.classList.remove("active"));
      tab.classList.add("active");

      const key = tab.getAttribute("data-showcase");
      const data = showcaseData[key];
      if (!data) return;

      // Animate transition
      showcaseImg.style.opacity = "0";
      setTimeout(() => {
        showcaseImg.src = data.img;
        showcaseImg.alt = data.alt;
        if (showcaseTitle) showcaseTitle.textContent = data.title;
        if (showcaseDesc) showcaseDesc.textContent = data.desc;
        if (pointsList) {
          pointsList.innerHTML = data.points
            .map(
              (p) =>
                `<li class="showcase-point"><span class="showcase-point-icon">&#10003;</span><span>${p}</span></li>`
            )
            .join("");
        }
        showcaseImg.style.opacity = "1";
      }, 150);
    });
  });
}

/* 3. Interactive Offline Ledger Simulator */
function initLedgerCalculator() {
  const limitInput = document.getElementById("calc-limit");
  const spentInput = document.getElementById("calc-spent");
  const cycleDayInput = document.getElementById("calc-cycle-day");
  const graceDaysInput = document.getElementById("calc-grace-days");

  const outAvailable = document.getElementById("calc-out-available");
  const outUtilization = document.getElementById("calc-out-utilization");
  const outStatus = document.getElementById("calc-out-status");
  const outGrace = document.getElementById("calc-out-grace");

  if (!limitInput || !spentInput || !outAvailable) return;

  function calculateLedger() {
    const limit = Math.max(0, parseFloat(limitInput.value) || 0);
    const spent = Math.max(0, parseFloat(spentInput.value) || 0);
    const cycleDay = parseInt(cycleDayInput ? cycleDayInput.value : 15) || 15;
    const graceDays = parseInt(graceDaysInput ? graceDaysInput.value : 20) || 20;

    // Deterministic minor unit math (paise integer logic)
    const limitPaise = Math.round(limit * 100);
    const spentPaise = Math.round(spent * 100);
    const availablePaise = Math.max(0, limitPaise - spentPaise);
    const availableRupees = (availablePaise / 100).toLocaleString("en-IN", {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2
    });

    const utilization = limitPaise > 0 ? (spentPaise / limitPaise) * 100 : 0;

    outAvailable.textContent = `₹${availableRupees}`;
    outUtilization.textContent = `${utilization.toFixed(1)}%`;

    if (utilization <= 30) {
      outStatus.textContent = "Healthy (<30% RBI target)";
      outStatus.style.color = "var(--color-teal-success)";
    } else if (utilization <= 70) {
      outStatus.textContent = "Moderate Attention";
      outStatus.style.color = "var(--color-amber-warning)";
    } else {
      outStatus.textContent = "Critical Overutilization";
      outStatus.style.color = "var(--color-red-error)";
    }

    // Estimate interest-free window
    const now = new Date();
    const currentDay = now.getDate();
    let daysUntilStatement = cycleDay - currentDay;
    if (daysUntilStatement <= 0) {
      daysUntilStatement += 30;
    }
    const totalInterestFree = daysUntilStatement + graceDays;
    if (outGrace) {
      outGrace.textContent = `${totalInterestFree} Days (${daysUntilStatement} to cycle + ${graceDays} grace)`;
    }
  }

  [limitInput, spentInput, cycleDayInput, graceDaysInput].forEach((input) => {
    if (input) {
      input.addEventListener("input", calculateLedger);
    }
  });

  calculateLedger();
}

/* 4. FAQ Accordion */
function initFaqAccordion() {
  const faqItems = document.querySelectorAll(".faq-item");
  faqItems.forEach((item) => {
    const question = item.querySelector(".faq-question");
    const answer = item.querySelector(".faq-answer");

    if (question && answer) {
      question.addEventListener("click", () => {
        const isActive = item.classList.contains("active");

        faqItems.forEach((other) => {
          other.classList.remove("active");
          const ans = other.querySelector(".faq-answer");
          if (ans) ans.style.maxHeight = null;
        });

        if (!isActive) {
          item.classList.add("active");
          answer.style.maxHeight = `${answer.scrollHeight + 30}px`;
        }
      });
    }
  });
}
