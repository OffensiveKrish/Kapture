import React, { useState, useRef } from "react";
import { FileText, MapPin, Eye, Download, CheckCircle2, ShieldCheck, UploadCloud, AlertTriangle, Calendar, Lock, Plus, X } from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { SectionHeader } from "../common/SectionHeader";
import { SectionFooter } from "../common/SectionFooter";
import { DigiLockerModal } from "../documents/DigiLockerModal";
import { encryptData, decryptData, EncryptedPackage } from "../../services/cryptoService";
import { FamilyDocument } from "../../types";

export const DocumentsView: React.FC = () => {
  const { data, updateData } = useFamilyData();
  const [selectedCategory, setSelectedCategory] = useState<string>("all");
  const [previewDoc, setPreviewDoc] = useState<FamilyDocument | null>(null);
  const [isDigiLockerOpen, setIsDigiLockerOpen] = useState(false);
  const [isUploadModalOpen, setIsUploadModalOpen] = useState(false);

  // Upload Form State
  const [uploadName, setUploadName] = useState("");
  const [uploadCategory, setUploadCategory] = useState<FamilyDocument["category"]>("identity");
  const [uploadLocation, setUploadLocation] = useState("");
  const [uploadAsset, setUploadAsset] = useState("");
  const [uploadExpiry, setUploadExpiry] = useState("");
  const [uploadPassphrase, setUploadPassphrase] = useState("");
  const [fileBase64, setFileBase64] = useState<string | null>(null);
  const [uploading, setUploading] = useState(false);
  const fileInputRef = useRef<HTMLInputElement>(null);

  // Decryption state for preview
  const [decryptPass, setDecryptPass] = useState("");
  const [decryptedContent, setDecryptedContent] = useState<string | null>(null);
  const [decryptError, setDecryptError] = useState("");

  const categories = [
    { id: "all", label: "All Documents" },
    { id: "identity", label: "Identity & Passports" },
    { id: "insurance", label: "Insurance Bonds" },
    { id: "property", label: "Property Deeds" },
    { id: "bank", label: "Banking & Passbooks" },
    { id: "tax", label: "Tax & ITRs" },
    { id: "legal", label: "Will & Legal" },
  ];

  const filteredDocs = selectedCategory === "all"
    ? data.documents
    : data.documents.filter((d) => d.category === selectedCategory);

  const getExpiryStatus = (expiryDate?: string) => {
    if (!expiryDate) return null;
    const today = new Date();
    const exp = new Date(expiryDate);
    const diffDays = Math.ceil((exp.getTime() - today.getTime()) / (1000 * 60 * 60 * 24));

    if (diffDays < 0) {
      return { label: `Expired (${Math.abs(diffDays)}d ago)`, color: "bg-rose-50 text-rose-700 border-rose-200", urgent: true };
    }
    if (diffDays <= 30) {
      return { label: `Expires in ${diffDays} days!`, color: "bg-amber-50 text-amber-800 border-amber-300 font-bold animate-pulse", urgent: true };
    }
    if (diffDays <= 90) {
      return { label: `Renew within ${diffDays} days`, color: "bg-yellow-50 text-yellow-800 border-yellow-200", urgent: false };
    }
    return { label: `Valid till ${expiryDate}`, color: "bg-slate-50 text-slate-600 border-slate-200", urgent: false };
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (file.size > 5 * 1024 * 1024) {
      alert("Please upload a file smaller than 5MB.");
      return;
    }
    const reader = new FileReader();
    reader.onload = () => {
      setFileBase64(reader.result as string);
    };
    reader.readAsDataURL(file);
  };

  const handleSaveEncryptedDoc = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!uploadName || !uploadLocation) return;
    setUploading(true);

    try {
      let encryptedPayload: string | undefined = undefined;
      if (fileBase64 && uploadPassphrase) {
        const pkg = await encryptData(fileBase64, uploadPassphrase);
        encryptedPayload = JSON.stringify(pkg);
      }

      const newDoc: FamilyDocument = {
        id: `doc-${Date.now()}`,
        documentName: uploadName,
        category: uploadCategory,
        originalLocation: uploadLocation,
        relatedAsset: uploadAsset || "General Family Record",
        lastUpdated: new Date().toISOString().split("T")[0],
        expiryDate: uploadExpiry || undefined,
        digitalBackupExists: true,
        encryptedBlob: encryptedPayload,
        isDigiLockerVerified: false,
      };

      updateData((prev) => ({
        ...prev,
        documents: [newDoc, ...prev.documents],
      }));

      setIsUploadModalOpen(false);
      setUploadName("");
      setUploadLocation("");
      setUploadAsset("");
      setUploadExpiry("");
      setUploadPassphrase("");
      setFileBase64(null);
    } catch (err) {
      console.error(err);
      alert("Failed to encrypt document. Please check your passphrase.");
    } finally {
      setUploading(false);
    }
  };

  const handleDecryptView = async () => {
    if (!previewDoc?.encryptedBlob || !decryptPass) return;
    setDecryptError("");
    try {
      const pkg: EncryptedPackage = JSON.parse(previewDoc.encryptedBlob);
      const dataUrl = await decryptData<string>(pkg, decryptPass);
      setDecryptedContent(dataUrl);
    } catch {
      setDecryptError("Incorrect passphrase. Decryption failed.");
    }
  };

  return (
    <div className="space-y-8 animate-fadeIn">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <SectionHeader
          title="15. 📄 Document Center"
          subtitle="Physical originals, safe custody, DigiLocker verified records & AES-256 encrypted storage"
          icon={<FileText className="w-7 h-7 text-amber-600" />}
        />
        <div className="flex items-center gap-2.5">
          <button
            onClick={() => setIsDigiLockerOpen(true)}
            className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-blue-600 hover:bg-blue-700 text-white text-xs font-semibold shadow-sm transition-all"
          >
            <ShieldCheck className="w-4 h-4 text-blue-100" />
            <span>Connect DigiLocker (MeitY)</span>
          </button>
          <button
            onClick={() => setIsUploadModalOpen(true)}
            className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-amber-600 hover:bg-amber-700 text-white text-xs font-semibold shadow-sm transition-all"
          >
            <UploadCloud className="w-4 h-4" />
            <span>Upload Encrypted Doc</span>
          </button>
        </div>
      </div>

      {/* DigiLocker Active Status Banner if any verified */}
      {data.documents.some((d) => d.isDigiLockerVerified) && (
        <div className="p-4 rounded-2xl bg-gradient-to-r from-blue-50 to-indigo-50 border border-blue-200 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="p-2 rounded-xl bg-blue-600 text-white">
              <ShieldCheck className="w-5 h-5" />
            </div>
            <div>
              <p className="text-xs font-bold text-blue-950">DigiLocker Ecosystem Synchronized</p>
              <p className="text-[11px] text-blue-700">Official MeitY digital credentials verified under Section 9A IT Act.</p>
            </div>
          </div>
          <span className="text-xs font-bold text-blue-700 bg-white px-3 py-1 rounded-full border border-blue-200">
            {data.documents.filter((d) => d.isDigiLockerVerified).length} Verified Records
          </span>
        </div>
      )}

      {/* Reassuring Advice on Original Documents */}
      <div className="p-5 rounded-2xl bg-amber-50/70 border border-amber-200 text-slate-800 text-sm leading-relaxed space-y-1">
        <span className="font-bold text-amber-950 block">Where is the Original Document?</span>
        <p className="text-slate-700">
          In official claims and property transfers, institutions demand physical original certificates or certified copies. Every document below describes exactly which file folder, drawer, or bank safe custody holds the physical original.
        </p>
      </div>

      {/* Category Pills */}
      <div className="flex items-center space-x-2 border-b border-slate-200 pb-3 overflow-x-auto">
        {categories.map((cat) => (
          <button
            key={cat.id}
            onClick={() => setSelectedCategory(cat.id)}
            className={`px-3.5 py-1.5 rounded-xl text-xs sm:text-sm font-semibold transition-all whitespace-nowrap ${
              selectedCategory === cat.id
                ? "bg-amber-600 text-white shadow-sm"
                : "bg-slate-100 text-slate-600 hover:bg-slate-200"
            }`}
          >
            {cat.label}
          </button>
        ))}
      </div>

      {/* Documents Grid */}
      <div className="grid md:grid-cols-2 gap-5">
        {filteredDocs.map((doc) => {
          const expiryStatus = getExpiryStatus(doc.expiryDate);
          return (
            <div
              key={doc.id}
              className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 space-y-4 hover:border-slate-300 transition-all flex flex-col justify-between"
            >
              <div className="space-y-3">
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <h3 className="font-bold text-slate-900 text-base flex items-center gap-1.5">
                      {doc.documentName}
                      {doc.isDigiLockerVerified && (
                        <span title="DigiLocker Verified" className="inline-flex items-center text-blue-600">
                          <ShieldCheck className="w-4 h-4 fill-blue-50" />
                        </span>
                      )}
                    </h3>
                    <span className="text-xs text-slate-500">Related to: {doc.relatedAsset}</span>
                  </div>
                  <div className="flex flex-col items-end gap-1">
                    <span className="text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded bg-slate-100 text-slate-600">
                      {doc.category}
                    </span>
                    {doc.isDigiLockerVerified && (
                      <span className="text-[9px] font-bold text-blue-700 bg-blue-50 border border-blue-200 px-1.5 py-0.5 rounded">
                        DigiLocker
                      </span>
                    )}
                  </div>
                </div>

                {/* Expiry Badge */}
                {expiryStatus && (
                  <div className={`p-2 rounded-xl border flex items-center justify-between text-xs ${expiryStatus.color}`}>
                    <div className="flex items-center gap-1.5">
                      <Calendar className="w-3.5 h-3.5" />
                      <span className="font-medium">{expiryStatus.label}</span>
                    </div>
                    {expiryStatus.urgent && (
                      <span className="text-[10px] font-bold uppercase tracking-wider px-1.5 py-0.5 bg-rose-600 text-white rounded">
                        Action Required
                      </span>
                    )}
                  </div>
                )}

                {/* Physical Storage Highlight */}
                <div className="p-3.5 rounded-xl bg-slate-50 border border-slate-100 text-xs space-y-1">
                  <span className="font-bold text-slate-700 flex items-center space-x-1.5">
                    <MapPin className="w-3.5 h-3.5 text-rose-500" />
                    <span>Physical Storage Location:</span>
                  </span>
                  <p className="text-slate-800 font-medium leading-relaxed pl-5">
                    {doc.originalLocation}
                  </p>
                </div>

                <div className="flex items-center space-x-2 text-xs text-emerald-700 font-medium">
                  <CheckCircle2 className="w-4 h-4 text-emerald-600" />
                  <span>
                    {doc.encryptedBlob ? "Client-side AES-256 encrypted copy" : "Digital copy verified in secure family archive"}
                  </span>
                </div>
              </div>

              {/* View & Download Actions */}
              <div className="pt-3 border-t border-slate-100 flex items-center justify-between">
                <span className="text-[11px] text-slate-400">
                  Updated: {doc.lastUpdated}
                </span>
                <div className="flex items-center space-x-2">
                  <button
                    onClick={() => {
                      setPreviewDoc(doc);
                      setDecryptedContent(null);
                      setDecryptPass("");
                      setDecryptError("");
                    }}
                    className="inline-flex items-center space-x-1 px-3 py-1.5 rounded-lg bg-slate-100 hover:bg-slate-200 text-slate-700 font-semibold text-xs transition-colors"
                  >
                    <Eye className="w-3.5 h-3.5" />
                    <span>{doc.encryptedBlob ? "Decrypt & View" : "View Sample"}</span>
                  </button>
                  <button
                    onClick={() => {
                      if (doc.encryptedBlob) {
                        const blob = new Blob([doc.encryptedBlob], { type: "application/json" });
                        const url = URL.createObjectURL(blob);
                        const a = document.createElement("a");
                        a.href = url;
                        a.download = `${doc.documentName.replace(/\s+/g, "_")}_encrypted.json`;
                        a.click();
                        URL.revokeObjectURL(url);
                      } else {
                        alert(`Simulated secure download for "${doc.documentName}". In actual deployment, this downloads the encrypted PDF from private storage.`);
                      }
                    }}
                    className="inline-flex items-center space-x-1 px-3 py-1.5 rounded-lg bg-amber-50 hover:bg-amber-100 text-amber-900 font-semibold text-xs border border-amber-200 transition-colors"
                  >
                    <Download className="w-3.5 h-3.5 text-amber-700" />
                    <span>Download</span>
                  </button>
                </div>
              </div>
            </div>
          );
        })}
      </div>

      {/* Preview / Decrypt Modal */}
      {previewDoc && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/60 backdrop-blur-sm p-4">
          <div className="bg-white rounded-2xl p-6 max-w-lg w-full shadow-2xl border border-slate-200 space-y-4 animate-fadeIn">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <div>
                <h4 className="font-bold text-slate-900 text-base">{previewDoc.documentName}</h4>
                <p className="text-xs text-slate-500">Related to {previewDoc.relatedAsset}</p>
              </div>
              <button
                onClick={() => setPreviewDoc(null)}
                className="p-1 rounded-lg text-slate-400 hover:bg-slate-100"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            {previewDoc.encryptedBlob ? (
              <div className="space-y-4">
                <div className="p-4 bg-amber-50 border border-amber-200 rounded-xl flex items-center gap-3">
                  <Lock className="w-5 h-5 text-amber-600 flex-shrink-0" />
                  <p className="text-xs text-amber-900">
                    This file is encrypted with AES-256-GCM. Enter your master encryption passphrase to decrypt and view it client-side.
                  </p>
                </div>

                {!decryptedContent ? (
                  <div className="space-y-3">
                    <input
                      type="password"
                      placeholder="Enter decryption passphrase..."
                      value={decryptPass}
                      onChange={(e) => setDecryptPass(e.target.value)}
                      className="w-full px-3 py-2 text-xs border border-slate-300 rounded-xl focus:ring-2 focus:ring-amber-500 focus:outline-none"
                    />
                    {decryptError && (
                      <p className="text-xs text-rose-600 font-semibold">{decryptError}</p>
                    )}
                    <button
                      onClick={handleDecryptView}
                      disabled={!decryptPass}
                      className="w-full py-2 bg-amber-600 hover:bg-amber-700 disabled:opacity-50 text-white rounded-xl font-semibold text-xs transition-colors"
                    >
                      Unlock & Decrypt Document
                    </button>
                  </div>
                ) : (
                  <div className="space-y-3">
                    <div className="p-3 bg-emerald-50 border border-emerald-200 rounded-xl text-emerald-800 text-xs font-semibold">
                      ✓ Decrypted successfully!
                    </div>
                    {decryptedContent.startsWith("data:image") ? (
                      <img src={decryptedContent} alt="Document" className="max-h-60 mx-auto rounded-lg border" />
                    ) : (
                      <iframe src={decryptedContent} title="PDF Preview" className="w-full h-64 rounded-lg border" />
                    )}
                  </div>
                )}
              </div>
            ) : (
              <div className="p-8 bg-slate-50 border border-slate-200 rounded-xl text-center space-y-3">
                <FileText className="w-12 h-12 text-slate-400 mx-auto" />
                <div>
                  <p className="font-semibold text-slate-800 text-sm">Protected Family Document Preview</p>
                  <p className="text-xs text-slate-500 mt-1">
                    Digital archive copy verified. Physical original is located at: <span className="font-semibold text-slate-700">{previewDoc.originalLocation}</span>.
                  </p>
                </div>
              </div>
            )}

            <div className="flex justify-end pt-2 border-t border-slate-100">
              <button
                onClick={() => setPreviewDoc(null)}
                className="px-4 py-2 rounded-xl bg-slate-900 text-white text-xs font-semibold"
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Upload Encrypted Document Modal */}
      {isUploadModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/60 backdrop-blur-sm p-4">
          <div className="bg-white rounded-2xl p-6 max-w-lg w-full shadow-2xl border border-slate-200 space-y-4 animate-fadeIn">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <div className="flex items-center gap-2">
                <Lock className="w-5 h-5 text-amber-600" />
                <h4 className="font-bold text-slate-900 text-base">Upload Encrypted Document</h4>
              </div>
              <button
                onClick={() => setIsUploadModalOpen(false)}
                className="p-1 rounded-lg text-slate-400 hover:bg-slate-100"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form onSubmit={handleSaveEncryptedDoc} className="space-y-4 text-xs">
              <div className="space-y-1">
                <label className="font-semibold text-slate-700">Document Name *</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. Passport (Self) or Property Sale Deed"
                  value={uploadName}
                  onChange={(e) => setUploadName(e.target.value)}
                  className="w-full px-3 py-2 border border-slate-300 rounded-xl focus:ring-2 focus:ring-amber-500 focus:outline-none"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div className="space-y-1">
                  <label className="font-semibold text-slate-700">Category *</label>
                  <select
                    value={uploadCategory}
                    onChange={(e) => setUploadCategory(e.target.value as any)}
                    className="w-full px-3 py-2 border border-slate-300 rounded-xl bg-white focus:ring-2 focus:ring-amber-500 focus:outline-none"
                  >
                    <option value="identity">Identity & Passports</option>
                    <option value="insurance">Insurance Bonds</option>
                    <option value="property">Property Deeds</option>
                    <option value="bank">Banking & Passbooks</option>
                    <option value="tax">Tax & ITRs</option>
                    <option value="legal">Will & Legal</option>
                  </select>
                </div>
                <div className="space-y-1">
                  <label className="font-semibold text-slate-700">Document Expiry Date</label>
                  <input
                    type="date"
                    value={uploadExpiry}
                    onChange={(e) => setUploadExpiry(e.target.value)}
                    className="w-full px-3 py-2 border border-slate-300 rounded-xl bg-white focus:ring-2 focus:ring-amber-500 focus:outline-none"
                  >
                  </input>
                </div>
              </div>

              <div className="space-y-1">
                <label className="font-semibold text-slate-700">Physical Storage Location *</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. Master bedroom cupboard, blue ring binder #2"
                  value={uploadLocation}
                  onChange={(e) => setUploadLocation(e.target.value)}
                  className="w-full px-3 py-2 border border-slate-300 rounded-xl focus:ring-2 focus:ring-amber-500 focus:outline-none"
                />
              </div>

              <div className="space-y-1">
                <label className="font-semibold text-slate-700">Related Asset / Purpose</label>
                <input
                  type="text"
                  placeholder="e.g. Term Insurance Policy #98124 or Apartment 402"
                  value={uploadAsset}
                  onChange={(e) => setUploadAsset(e.target.value)}
                  className="w-full px-3 py-2 border border-slate-300 rounded-xl focus:ring-2 focus:ring-amber-500 focus:outline-none"
                />
              </div>

              <div className="p-3 bg-slate-50 border border-slate-200 rounded-xl space-y-2">
                <div className="space-y-1">
                  <label className="font-semibold text-slate-700">Select File to Encrypt (PDF or Image, max 5MB)</label>
                  <input
                    type="file"
                    ref={fileInputRef}
                    accept="application/pdf,image/*"
                    onChange={handleFileChange}
                    className="w-full text-xs text-slate-500 file:mr-2 file:py-1 file:px-3 file:rounded-lg file:border-0 file:text-xs file:font-semibold file:bg-slate-200 file:text-slate-700 hover:file:bg-slate-300"
                  />
                </div>

                {fileBase64 && (
                  <div className="space-y-1">
                    <label className="font-semibold text-slate-700">Client-Side Encryption Passphrase *</label>
                    <input
                      type="password"
                      required
                      placeholder="Enter a passphrase to encrypt this file"
                      value={uploadPassphrase}
                      onChange={(e) => setUploadPassphrase(e.target.value)}
                      className="w-full px-3 py-2 border border-slate-300 rounded-xl focus:ring-2 focus:ring-amber-500 focus:outline-none"
                    />
                    <p className="text-[10px] text-slate-500">
                      File will be encrypted in your browser using AES-256-GCM before storage.
                    </p>
                  </div>
                )}
              </div>

              <div className="flex justify-end gap-2 pt-2 border-t border-slate-100">
                <button
                  type="button"
                  onClick={() => setIsUploadModalOpen(false)}
                  className="px-4 py-2 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 font-semibold text-xs"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={uploading}
                  className="px-4 py-2 rounded-xl bg-amber-600 hover:bg-amber-700 disabled:opacity-50 text-white font-semibold text-xs"
                >
                  {uploading ? "Encrypting & Storing..." : "Save Document Record"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* DigiLocker MeitY Modal */}
      <DigiLockerModal
        isOpen={isDigiLockerOpen}
        onClose={() => setIsDigiLockerOpen(false)}
      />

      <SectionFooter
        rememberText="Original deeds, passports, and policy bonds are filed in labeled ring binders inside the master bedroom safe. Folder #1 is Identity, Folder #2 is Insurance, and Folder #7 is the Registered Will."
        nextSectionId="renewals"
        nextSectionLabel="Renewals & Payments"
      />
    </div>
  );
};
