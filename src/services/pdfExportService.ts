/**
 * pdfExportService.ts — Formatted vault export & print-to-PDF service (P0-6).
 * Generates an encrypted/clean portable document of all vault sections.
 * Honors user masking preferences and records export in audit log.
 */

import { FamilyGuideData } from "../types";
import { addAuditLog } from "./auditLog";

export interface PdfExportOptions {
  maskPii: boolean;
  includeAuditLog?: boolean;
}

export function exportVaultToPrintablePdf(
  data: FamilyGuideData,
  options: PdfExportOptions = { maskPii: true }
): void {
  const mask = (val: string | undefined | null): string => {
    if (!val) return "-";
    if (!options.maskPii) return val;
    if (val.length <= 4) return "••••";
    return `•••• •••• ${val.slice(-4)}`;
  };

  const printWindow = window.open("", "_blank");
  if (!printWindow) {
    alert("Please allow popups to generate the printable PDF vault export.");
    return;
  }

  const html = `<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Upgrdify Family Vault - ${data.meta.familyName || "Family Guide"}</title>
  <style>
    @page { size: A4; margin: 15mm; }
    body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif; color: #1e293b; line-height: 1.4; font-size: 11pt; }
    h1 { font-size: 20pt; color: #0f172a; margin-bottom: 4px; }
    h2 { font-size: 14pt; color: #1e3a8a; border-bottom: 2px solid #e2e8f0; padding-bottom: 4px; margin-top: 24px; }
    h3 { font-size: 12pt; color: #334155; margin-top: 14px; }
    .badge { display: inline-block; padding: 2px 8px; border-radius: 4px; font-size: 9pt; font-weight: bold; background: #e0f2fe; color: #0369a1; }
    table { width: 100%; border-collapse: collapse; margin-top: 8px; margin-bottom: 16px; font-size: 10pt; }
    th, td { border: 1px solid #cbd5e1; padding: 6px 10px; text-align: left; }
    th { background: #f8fafc; font-weight: 600; color: #334155; }
    .cover-card { border: 2px solid #0284c7; border-radius: 8px; padding: 18px; margin-bottom: 20px; background: #f0f9ff; }
    .notice { font-size: 9pt; color: #64748b; margin-top: 30px; border-top: 1px solid #e2e8f0; padding-top: 10px; }
    .page-break { page-break-after: always; }
  </style>
</head>
<body>
  <div class="cover-card">
    <h1>🛡️ Upgrdify Family Financial Vault</h1>
    <p><strong>Family:</strong> ${data.meta.familyName || "Family"} | <strong>Information Owner:</strong> ${data.meta.informationOwner || "Owner"}</p>
    <p><strong>Export Date:</strong> ${new Date().toLocaleDateString("en-IN", { dateStyle: "long" })} | <strong>PII Masking:</strong> ${options.maskPii ? "Protected (Masked)" : "Full Plaintext"}</p>
    <p style="font-size: 9pt; color: #0369a1; margin-top: 8px;">
      ⚠️ CONFIDENTIAL & SENSITIVE: Store this document in a physically secure location or fireproof home safe.
    </p>
  </div>

  <h2>1. Emergency Immediate Steps</h2>
  <table>
    <thead>
      <tr><th>Priority</th><th>Action Item</th><th>Guidance</th></tr>
    </thead>
    <tbody>
      ${data.emergencyScenarios.slice(0, 4).map(sc => `
        <tr>
          <td><span class="badge">${sc.badge}</span></td>
          <td><strong>${sc.title}</strong></td>
          <td>${sc.urgentGuidance}</td>
        </tr>
      `).join("")}
    </tbody>
  </table>

  <h2>2. Family Members & Key Access</h2>
  <table>
    <thead>
      <tr><th>Name</th><th>Relationship</th><th>Phone</th><th>Email</th><th>Emergency Contact</th></tr>
    </thead>
    <tbody>
      ${data.familyMembers.map(m => `
        <tr>
          <td><strong>${m.name}</strong></td>
          <td>${m.relation}</td>
          <td>${m.phone}</td>
          <td>${m.email || "-"}</td>
          <td>${m.isEmergencyContact ? "Yes" : "No"}</td>
        </tr>
      `).join("")}
    </tbody>
  </table>

  <h2>3. Bank Accounts</h2>
  <table>
    <thead>
      <tr><th>Bank Name</th><th>Type</th><th>Account Number</th><th>Branch / IFSC</th><th>Nominee</th></tr>
    </thead>
    <tbody>
      ${data.bankAccounts.map(b => `
        <tr>
          <td><strong>${b.bankName}</strong></td>
          <td>${b.accountType}</td>
          <td>${mask(b.last4)}</td>
          <td>${b.branch} ${b.ifsc ? `(${b.ifsc})` : ""}</td>
          <td>${b.nominee} (${b.nomineeStatus})</td>
        </tr>
      `).join("")}
    </tbody>
  </table>

  <h2>4. Insurance Policies (Health, Life & Motor)</h2>
  <table>
    <thead>
      <tr><th>Provider</th><th>Policy Name / Category</th><th>Policy Number</th><th>Sum Assured</th><th>Emergency Helpline</th></tr>
    </thead>
    <tbody>
      ${data.insurancePolicies.map(ins => `
        <tr>
          <td><strong>${ins.provider}</strong></td>
          <td>${ins.policyName} (${ins.categoryLabel})</td>
          <td>${mask(ins.policyNumber)}</td>
          <td>${ins.sumAssured || "-"}</td>
          <td>${ins.contact?.phone || "-"}</td>
        </tr>
      `).join("")}
    </tbody>
  </table>

  <h2>5. Fixed Deposits & Investments</h2>
  <table>
    <thead>
      <tr><th>Institution / Fund</th><th>Category</th><th>Details / Folio</th><th>Maturity / Balance</th><th>Nominee</th></tr>
    </thead>
    <tbody>
      ${data.fixedDeposits.map(fd => `
        <tr>
          <td><strong>${fd.bank}</strong></td>
          <td>Fixed Deposit</td>
          <td>${mask(fd.fdNumberLast4)}</td>
          <td>${fd.principalAmount} (Matures: ${fd.maturityDate})</td>
          <td>${fd.nominee}</td>
        </tr>
      `).join("")}
      ${data.investments.map(inv => `
        <tr>
          <td><strong>${inv.platformOrBroker}</strong></td>
          <td>${inv.categoryLabel}</td>
          <td>${mask(inv.accountOrFolioNumber)}</td>
          <td>${inv.approxValue || "-"}</td>
          <td>${inv.nominee || "-"}</td>
        </tr>
      `).join("")}
    </tbody>
  </table>

  <h2>6. Nominees & Legal Summary</h2>
  <table>
    <thead>
      <tr><th>Account / Asset</th><th>Nominee Name</th><th>Relationship</th><th>Share %</th><th>Status</th></tr>
    </thead>
    <tbody>
      ${data.nominees.map(n => `
        <tr>
          <td><strong>${n.assetName}</strong> (${n.assetCategory})</td>
          <td>${n.nomineeName}</td>
          <td>${n.relationship}</td>
          <td>${n.sharePercentage ? n.sharePercentage + '%' : '-'}</td>
          <td>${n.status}</td>
        </tr>
      `).join("")}
    </tbody>
  </table>

  <div class="notice">
    <strong>Regulatory & Legal Disclaimer:</strong> Upgrdify is an informational record-keeping tool. It is not a registered financial advisor, investment advisor, or legal advisor. All decisions should be made in consultation with certified professionals. Generated securely by Upgrdify Technologies.
  </div>

  <script>
    window.onload = function() {
      setTimeout(function() {
        window.print();
      }, 500);
    };
  </script>
</body>
</html>`;

  printWindow.document.open();
  printWindow.document.write(html);
  printWindow.document.close();

  addAuditLog({
    event: "data_export",
    actor: data.meta.informationOwner || "Owner",
    details: `Exported printable vault PDF summary (${options.maskPii ? "PII Masked" : "Unmasked"}).`,
    severity: "info",
    familyId: data.meta.familyId,
  });
}
