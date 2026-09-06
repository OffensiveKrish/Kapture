import React from "react";
import { FamilyGuideData } from "../../types";

interface PrintBinderProps {
  data: FamilyGuideData;
}

export const PrintBinder: React.FC<PrintBinderProps> = ({ data }) => {
  return (
    <div className="hidden print:block text-black p-8 font-sans leading-normal">
      {/* Cover Header */}
      <div className="text-center border-b-2 border-black pb-6 mb-8">
        <h1 className="text-3xl font-black uppercase tracking-tight">
          Upgrdify — Family Financial Vault
        </h1>
        <p className="text-base italic text-gray-700 mt-2">
          upgrdify.com — Secure your wealth. Empower your family.
        </p>
        <div className="flex justify-center space-x-8 text-xs font-semibold mt-4 text-gray-800">
          <span>Last Updated: {data.meta.lastUpdated}</span>
          <span>Information Owner: {data.meta.informationOwner}</span>
          <span>Next Scheduled Review: {data.meta.nextReview}</span>
        </div>
      </div>

      {/* Emergency First Protocol */}
      <div className="mb-8 border border-black p-4 rounded bg-gray-50">
        <h2 className="text-lg font-black uppercase mb-2">
          🚨 Critical Emergency Action Protocol
        </h2>
        <p className="text-xs mb-3">
          In any medical or bereavement emergency, refer to these immediate steps:
        </p>
        <div className="grid grid-cols-2 gap-4 text-xs">
          <div>
            <strong>1. Medical Hospitalization:</strong>
            <p>Show Star Health Insurance Card (Policy: P/141128/01/2026/004921) at Manipal/Aster hospital TPA desk. Call 24x7 TPA: 1800 425 2255.</p>
          </div>
          <div>
            <strong>2. Immediate Cash &amp; Bills:</strong>
            <p>Priya operates SBI Joint Account (...7390) with Either/Survivor rights. Home Loan EMI deducts automatically on 5th from HDFC.</p>
          </div>
          <div>
            <strong>3. Trusted Family Advisors:</strong>
            <p>CA Ramesh Iyer (Tax/Finances): +91 98440 55667 | Adv. N. Raman (Will/Legal): +91 98451 99887</p>
          </div>
          <div>
            <strong>4. Physical Document Safe:</strong>
            <p>Located in master bedroom safe. Folder #1 (Identity), Folder #2 (Insurance), Folder #7 (Registered Will).</p>
          </div>
        </div>
      </div>

      {/* Bank Accounts */}
      <div className="mb-8">
        <h2 className="text-base font-bold uppercase border-b border-gray-400 pb-1 mb-3">
          1. Bank Accounts Summary
        </h2>
        <table className="w-full text-xs text-left border-collapse border border-gray-300">
          <thead>
            <tr className="bg-gray-100 border-b border-gray-300">
              <th className="p-2 border border-gray-300">Bank &amp; Account</th>
              <th className="p-2 border border-gray-300">Type</th>
              <th className="p-2 border border-gray-300">Holder</th>
              <th className="p-2 border border-gray-300">Nominee</th>
              <th className="p-2 border border-gray-300">Approx Bal</th>
              <th className="p-2 border border-gray-300">Official Branch Contact</th>
            </tr>
          </thead>
          <tbody>
            {data.bankAccounts.map((b) => (
              <tr key={b.id} className="border-b border-gray-200">
                <td className="p-2 border border-gray-300 font-bold">{b.bankName} (•••• {b.last4})</td>
                <td className="p-2 border border-gray-300">{b.accountType}</td>
                <td className="p-2 border border-gray-300">{b.holderName}</td>
                <td className="p-2 border border-gray-300">{b.nominee}</td>
                <td className="p-2 border border-gray-300 font-semibold">{b.approxBalance}</td>
                <td className="p-2 border border-gray-300">{b.contact.branchManager || b.contact.phone}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Insurance Policies */}
      <div className="mb-8">
        <h2 className="text-base font-bold uppercase border-b border-gray-400 pb-1 mb-3">
          2. Insurance Protection Policies
        </h2>
        <table className="w-full text-xs text-left border-collapse border border-gray-300">
          <thead>
            <tr className="bg-gray-100 border-b border-gray-300">
              <th className="p-2 border border-gray-300">Provider &amp; Plan</th>
              <th className="p-2 border border-gray-300">Policy Number</th>
              <th className="p-2 border border-gray-300">Coverage / Sum Assured</th>
              <th className="p-2 border border-gray-300">Nominee</th>
              <th className="p-2 border border-gray-300">Emergency Helpline</th>
              <th className="p-2 border border-gray-300">Original Document</th>
            </tr>
          </thead>
          <tbody>
            {data.insurancePolicies.map((p) => (
              <tr key={p.id} className="border-b border-gray-200">
                <td className="p-2 border border-gray-300 font-bold">{p.provider}: {p.policyName}</td>
                <td className="p-2 border border-gray-300 font-mono">{p.policyNumber}</td>
                <td className="p-2 border border-gray-300 font-semibold">{p.sumAssured}</td>
                <td className="p-2 border border-gray-300">{p.nominee}</td>
                <td className="p-2 border border-gray-300 font-bold">{p.contact.phone}</td>
                <td className="p-2 border border-gray-300">{p.physicalLocation}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Investments & Retirement */}
      <div className="mb-8">
        <h2 className="text-base font-bold uppercase border-b border-gray-400 pb-1 mb-3">
          3. Investments &amp; Retirement Portfolios
        </h2>
        <table className="w-full text-xs text-left border-collapse border border-gray-300">
          <thead>
            <tr className="bg-gray-100 border-b border-gray-300">
              <th className="p-2 border border-gray-300">Asset / Scheme</th>
              <th className="p-2 border border-gray-300">Account / Folio Ref</th>
              <th className="p-2 border border-gray-300">Approx Value</th>
              <th className="p-2 border border-gray-300">Nominee</th>
              <th className="p-2 border border-gray-300">How Family Should Claim</th>
            </tr>
          </thead>
          <tbody>
            {data.investments.map((inv) => (
              <tr key={inv.id} className="border-b border-gray-200">
                <td className="p-2 border border-gray-300 font-bold">{inv.categoryLabel} ({inv.platformOrBroker})</td>
                <td className="p-2 border border-gray-300 font-mono">{inv.accountOrFolioNumber}</td>
                <td className="p-2 border border-gray-300 font-semibold">{inv.approxValue}</td>
                <td className="p-2 border border-gray-300">{inv.nominee}</td>
                <td className="p-2 border border-gray-300">Submit transmission form with death cert. Do NOT panic sell.</td>
              </tr>
            ))}
            {data.retirementAccounts.map((ret) => (
              <tr key={ret.id} className="border-b border-gray-200">
                <td className="p-2 border border-gray-300 font-bold">{ret.name} ({ret.type})</td>
                <td className="p-2 border border-gray-300 font-mono">{ret.referenceNumber}</td>
                <td className="p-2 border border-gray-300 font-semibold">{ret.approxValue}</td>
                <td className="p-2 border border-gray-300">{ret.nominee}</td>
                <td className="p-2 border border-gray-300">{ret.claimInstructions[0] || "Submit Form 20/Form 10D"}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Loans & Debts with Protection Assurance */}
      <div className="mb-8 border border-gray-400 p-4 rounded">
        <h2 className="text-base font-bold uppercase border-b border-gray-300 pb-1 mb-2">
          4. Loans &amp; Liabilities (Mortgage Insurance Assurance)
        </h2>
        {data.loans.map((l) => (
          <div key={l.id} className="text-xs mb-2">
            <strong>{l.loanType} ({l.institution}):</strong> Outstanding {l.outstandingAmount}, EMI {l.emi} due on {l.dueDate}.
            <div className="font-semibold text-gray-800">
              Insurance Protection: {l.insuranceCovered ? "✓ YES (Loan Protection Insurance pays off entire balance directly upon borrower death)" : "Direct monthly auto-debit"}
            </div>
          </div>
        ))}
      </div>

      {/* Registered Will & Testament */}
      <div className="border border-black p-4 rounded mb-6">
        <h2 className="text-base font-black uppercase mb-1">
          5. Registered Last Will &amp; Testament
        </h2>
        <div className="text-xs space-y-1">
          <p><strong>Status:</strong> {data.instructions.willDetails.registered ? "Registered Legal Will" : "Unregistered"}</p>
          <p><strong>Location of Original Will:</strong> {data.instructions.willDetails.location}</p>
          <p><strong>Executor:</strong> {data.instructions.willDetails.executorName}</p>
          <p><strong>Counsel Contact:</strong> {data.instructions.willDetails.lawyerContact}</p>
        </div>
      </div>

      <div className="text-center text-xs text-gray-500 italic mt-8">
        "You don't need to remember everything. This guide is here so your family doesn't have to guess."
      </div>
    </div>
  );
};
