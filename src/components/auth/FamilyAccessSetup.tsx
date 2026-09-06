import React, { useState } from "react";
import {
  ShieldCheck,
  PlusCircle,
  Pencil,
  Trash2,
  Phone,
  Mail,
  CreditCard,
  Fingerprint,
  Calendar,
  MapPin,
  HelpCircle,
  AlertCircle,
  Info,
  Eye,
  EyeOff,
  CheckCircle2,
} from "lucide-react";
import { useFamilyData } from "../../context/FamilyDataContext";
import { useAuth } from "../../context/AuthContext";
import { EditModal } from "../common/EditModal";
import { FormField, FormInput, FormSelect, FormTextarea } from "../common/FormFields";
import { FamilyAccessQuestion } from "../../types";

const CATEGORY_OPTIONS = [
  { value: "mobile", label: "📱 Mobile Number" },
  { value: "email", label: "📧 Email Address" },
  { value: "pan", label: "💳 PAN Card Number" },
  { value: "aadhaar", label: "🔒 Aadhaar (Last 4 Digits)" },
  { value: "dob", label: "📅 Date of Birth" },
  { value: "pincode", label: "📍 Pincode / Area Code" },
  { value: "custom", label: "❓ Custom Question" },
];

const CATEGORY_LABELS: Record<string, string> = {
  mobile: "Mobile Number",
  email: "Email Address",
  pan: "PAN Card Number",
  aadhaar: "Aadhaar Last 4 Digits",
  dob: "Date of Birth",
  pincode: "Pincode",
  custom: "Custom",
};

const CATEGORY_ICONS: Record<string, React.ReactNode> = {
  mobile: <Phone className="w-4 h-4" />,
  email: <Mail className="w-4 h-4" />,
  pan: <CreditCard className="w-4 h-4" />,
  aadhaar: <Fingerprint className="w-4 h-4" />,
  dob: <Calendar className="w-4 h-4" />,
  pincode: <MapPin className="w-4 h-4" />,
  custom: <HelpCircle className="w-4 h-4" />,
};

const CATEGORY_PLACEHOLDERS: Record<string, string> = {
  mobile: "e.g. 9876543210",
  email: "e.g. priya@gmail.com",
  pan: "e.g. ABCDE1234F",
  aadhaar: "e.g. 3456 (last 4 digits only)",
  dob: "e.g. 15/08/1985 or 15-08-1985",
  pincode: "e.g. 560034",
  custom: "Enter the exact expected answer",
};

const SUGGESTED_QUESTIONS: Record<string, string[]> = {
  mobile: [
    "What is Priya's registered mobile number?",
    "What is the family WhatsApp group contact number?",
    "What is the nominee's mobile number?",
  ],
  email: [
    "What is Priya's primary email address?",
    "What email is registered with the family bank account?",
  ],
  pan: [
    "What is the account holder's PAN card number?",
    "What is Priya Sharma's PAN number?",
  ],
  aadhaar: [
    "What are the last 4 digits of the account holder's Aadhaar?",
    "What are the last 4 digits of Priya's Aadhaar card?",
  ],
  dob: [
    "What is the account holder's date of birth?",
    "What is Priya Sharma's date of birth?",
  ],
  pincode: [
    "What is the pincode of our home address?",
    "What is the pincode of the home branch?",
  ],
  custom: [
    "What is the name of our family doctor?",
    "What is the name of our CA / tax advisor?",
    "What was the registration number of our first car?",
  ],
};

export const FamilyAccessSetup: React.FC = () => {
  const { data, updateData } = useFamilyData();
  const { hashAnswer } = useAuth();

  const questions = data.familyAccessQuestions || [];

  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [category, setCategory] = useState<FamilyAccessQuestion["category"]>("mobile");
  const [questionText, setQuestionText] = useState("");
  const [answerText, setAnswerText] = useState("");
  const [hint, setHint] = useState("");
  const [showAnswer, setShowAnswer] = useState(false);
  const [saving, setSaving] = useState(false);
  const [testMode, setTestMode] = useState<string | null>(null);
  const [testInput, setTestInput] = useState("");
  const [testResult, setTestResult] = useState<"idle" | "pass" | "fail">("idle");

  const openAdd = () => {
    setEditingId(null);
    setCategory("mobile");
    setQuestionText("");
    setAnswerText("");
    setHint("");
    setShowAnswer(false);
    setModalOpen(true);
  };

  const openEdit = (q: FamilyAccessQuestion) => {
    setEditingId(q.id);
    setCategory(q.category);
    setQuestionText(q.questionText);
    setAnswerText(""); // don't pre-fill answer for security — user must re-enter to change
    setHint(q.hint || "");
    setShowAnswer(false);
    setModalOpen(true);
  };

  const handleSave = async () => {
    if (!questionText.trim()) { alert("Question text is required."); return; }
    if (!answerText.trim() && !editingId) { alert("Answer is required."); return; }

    setSaving(true);
    let answerHash: string;

    if (editingId && !answerText.trim()) {
      // Editing but no new answer provided — keep existing hash
      const existing = questions.find((q) => q.id === editingId);
      answerHash = existing?.answerHash || "";
    } else {
      answerHash = await hashAnswer(answerText.trim());
    }

    const newQ: FamilyAccessQuestion = {
      id: editingId || `faq-${Date.now()}`,
      category,
      categoryLabel: CATEGORY_LABELS[category] || "Custom",
      questionText: questionText.trim(),
      answerHash,
      hint: hint.trim() || undefined,
    };

    updateData((prev) => ({
      ...prev,
      familyAccessQuestions: editingId
        ? (prev.familyAccessQuestions || []).map((q) => (q.id === editingId ? newQ : q))
        : [...(prev.familyAccessQuestions || []), newQ],
    }));

    setSaving(false);
    setModalOpen(false);
  };

  const handleDelete = (id: string, questionText: string) => {
    if (!window.confirm(`Remove this question?\n"${questionText}"`)) return;
    updateData((prev) => ({
      ...prev,
      familyAccessQuestions: (prev.familyAccessQuestions || []).filter((q) => q.id !== id),
    }));
  };

  const handleTestAnswer = async (q: FamilyAccessQuestion) => {
    if (!testInput.trim()) return;
    const hash = await hashAnswer(testInput.trim());
    setTestResult(hash === q.answerHash ? "pass" : "fail");
  };

  const suggestedQs = SUGGESTED_QUESTIONS[category] || [];

  return (
    <div className="space-y-6">
      {/* Info Banner */}
      <div className="p-5 rounded-2xl bg-blue-50 border border-blue-200 space-y-2">
        <div className="flex items-center space-x-2 text-blue-900 font-bold text-sm">
          <ShieldCheck className="w-5 h-5 text-blue-600" />
          <span>Family Member Identity Verification Setup</span>
        </div>
        <p className="text-xs text-blue-800 leading-relaxed">
          Configure security questions that family members must answer correctly to access this guide.
          Questions should be based on information only genuine family members would know —
          such as registered mobile numbers, email addresses, PAN card, Aadhaar last 4 digits, or date of birth.
        </p>
        <div className="flex items-start space-x-2 bg-blue-100 rounded-xl p-3 mt-1">
          <Info className="w-4 h-4 text-blue-700 mt-0.5 shrink-0" />
          <p className="text-xs text-blue-700 leading-relaxed">
            <strong>All answers are SHA-256 hashed before saving</strong> — even if someone views localStorage,
            they cannot see the actual PAN/Aadhaar numbers. Answers are case-insensitive and trimmed automatically.
          </p>
        </div>
      </div>

      {/* Question count status */}
      <div className="flex items-center justify-between">
        <div>
          <span className="text-sm font-bold text-slate-900">
            {questions.length === 0
              ? "No questions configured yet"
              : `${questions.length} verification question${questions.length > 1 ? "s" : ""} configured`}
          </span>
          {questions.length > 0 && (
            <p className="text-xs text-slate-500 mt-0.5">
              Family members must answer all {questions.length} correctly to gain access
            </p>
          )}
        </div>
        <button
          onClick={openAdd}
          className="inline-flex items-center space-x-2 px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-bold shadow-sm transition-all"
        >
          <PlusCircle className="w-4 h-4" />
          <span>Add Question</span>
        </button>
      </div>

      {/* Questions list */}
      {questions.length === 0 ? (
        <div className="flex flex-col items-center justify-center py-12 border-2 border-dashed border-slate-200 rounded-2xl text-slate-400 space-y-3">
          <ShieldCheck className="w-10 h-10" />
          <div className="text-center space-y-1">
            <p className="text-sm font-semibold text-slate-600">No verification questions added</p>
            <p className="text-xs text-slate-400">Family members will not be able to access the guide until you add at least one question.</p>
          </div>
          <button onClick={openAdd} className="text-emerald-700 text-sm font-bold hover:underline">
            + Add your first security question
          </button>
        </div>
      ) : (
        <div className="space-y-3">
          {questions.map((q, idx) => (
            <div
              key={q.id}
              className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden hover:border-slate-300 transition-all"
            >
              <div className="p-5 flex items-start justify-between gap-4">
                <div className="flex items-start space-x-4 flex-1 min-w-0">
                  {/* Number */}
                  <div className="w-8 h-8 rounded-full bg-emerald-100 border border-emerald-200 flex items-center justify-center text-emerald-800 font-bold text-sm shrink-0">
                    {idx + 1}
                  </div>

                  <div className="flex-1 min-w-0 space-y-1.5">
                    {/* Category badge */}
                    <div className="inline-flex items-center space-x-1.5 text-xs font-semibold px-2.5 py-0.5 rounded-full bg-slate-100 text-slate-700 border border-slate-200">
                      {CATEGORY_ICONS[q.category]}
                      <span>{q.categoryLabel}</span>
                    </div>

                    {/* Question text */}
                    <p className="text-sm font-semibold text-slate-900">{q.questionText}</p>

                    {/* Hint + hash preview */}
                    <div className="flex items-center flex-wrap gap-2 text-xs text-slate-500">
                      {q.hint && (
                        <span className="bg-amber-50 border border-amber-200 text-amber-700 px-2 py-0.5 rounded-lg">
                          Hint: {q.hint}
                        </span>
                      )}
                      <span className="font-mono bg-slate-50 border border-slate-200 px-2 py-0.5 rounded text-slate-400">
                        {q.answerHash.slice(0, 12)}… (hashed)
                      </span>
                    </div>
                  </div>
                </div>

                {/* Actions */}
                <div className="flex items-center space-x-2 shrink-0">
                  <button
                    onClick={() => {
                      setTestMode(testMode === q.id ? null : q.id);
                      setTestInput("");
                      setTestResult("idle");
                    }}
                    className="p-2 rounded-xl text-slate-400 hover:text-blue-600 hover:bg-blue-50 border border-transparent hover:border-blue-200 transition-all text-xs font-semibold"
                    title="Test this question"
                  >
                    Test
                  </button>
                  <button
                    onClick={() => openEdit(q)}
                    className="p-2 rounded-xl text-slate-400 hover:text-emerald-700 hover:bg-emerald-50 border border-transparent hover:border-emerald-200 transition-all"
                  >
                    <Pencil className="w-4 h-4" />
                  </button>
                  <button
                    onClick={() => handleDelete(q.id, q.questionText)}
                    className="p-2 rounded-xl text-slate-400 hover:text-rose-700 hover:bg-rose-50 border border-transparent hover:border-rose-200 transition-all"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>

              {/* Test panel */}
              {testMode === q.id && (
                <div className="border-t border-slate-100 bg-slate-50/60 px-5 py-4 space-y-3">
                  <p className="text-xs font-semibold text-slate-600">
                    Test Answer Verification — type the answer to confirm it works:
                  </p>
                  <div className="flex items-center space-x-2">
                    <input
                      type="text"
                      value={testInput}
                      onChange={(e) => { setTestInput(e.target.value); setTestResult("idle"); }}
                      placeholder="Type the answer here to test…"
                      className="flex-1 px-3 py-2 rounded-xl border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-emerald-400"
                    />
                    <button
                      onClick={() => handleTestAnswer(q)}
                      className="px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-bold transition-all"
                    >
                      Test
                    </button>
                  </div>
                  {testResult === "pass" && (
                    <div className="flex items-center space-x-2 text-emerald-700 text-sm">
                      <CheckCircle2 className="w-4 h-4" />
                      <span className="font-semibold">✓ Correct! This answer matches.</span>
                    </div>
                  )}
                  {testResult === "fail" && (
                    <div className="flex items-center space-x-2 text-rose-700 text-sm">
                      <AlertCircle className="w-4 h-4" />
                      <span className="font-semibold">✗ Incorrect. This answer does NOT match.</span>
                    </div>
                  )}
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      {/* Best Practices tip */}
      {questions.length > 0 && (
        <div className="p-4 rounded-xl bg-amber-50 border border-amber-200 text-xs text-amber-800 space-y-1.5">
          <strong className="block">💡 Recommended Setup:</strong>
          <ul className="list-disc pl-4 space-y-1 leading-relaxed">
            <li>Use <strong>3–5 questions</strong> for a good balance of security and usability</li>
            <li>Mix different categories — mobile + email + Aadhaar last 4 is a strong combination</li>
            <li>Use the <strong>Test</strong> button to verify each question works before sharing the guide</li>
            <li>Tell family members <em>verbally</em> which information they'll need — don't write it down with the guide</li>
          </ul>
        </div>
      )}

      {/* Add / Edit Modal */}
      <EditModal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        onSave={handleSave}
        title={editingId ? "Edit Security Question" : "Add Security Question"}
        subtitle="Configure a PII-based identity verification question for family members"
        saveLabel={saving ? "Saving…" : editingId ? "Update Question" : "Add Question"}
      >
        {/* Category */}
        <FormField label="Question Category" required>
          <FormSelect
            value={category}
            onChange={(e) => {
              setCategory(e.target.value as FamilyAccessQuestion["category"]);
              setQuestionText("");
            }}
            options={CATEGORY_OPTIONS}
          />
        </FormField>

        {/* Question text with suggestions */}
        <FormField label="Question Text" required hint="The question family members will see on the verification screen">
          <FormTextarea
            value={questionText}
            onChange={(e) => setQuestionText(e.target.value)}
            placeholder="Type your custom question, or select a suggestion below…"
            rows={2}
          />
        </FormField>

        {/* Quick-fill suggestions */}
        {suggestedQs.length > 0 && (
          <div className="space-y-1.5">
            <p className="text-xs font-semibold text-slate-500 uppercase tracking-wider">Quick suggestions:</p>
            <div className="flex flex-wrap gap-2">
              {suggestedQs.map((sq, i) => (
                <button
                  key={i}
                  type="button"
                  onClick={() => setQuestionText(sq)}
                  className="text-xs px-2.5 py-1.5 rounded-lg bg-slate-100 hover:bg-emerald-50 hover:border-emerald-300 border border-slate-200 text-slate-700 hover:text-emerald-800 transition-all text-left"
                >
                  {sq}
                </button>
              ))}
            </div>
          </div>
        )}

        {/* Answer */}
        <FormField
          label={editingId ? "New Answer (leave blank to keep existing)" : "Correct Answer"}
          required={!editingId}
          hint="Case-insensitive — family members can type in any case and it will match"
        >
          <div className="relative">
            <input
              type={showAnswer ? "text" : "password"}
              value={answerText}
              onChange={(e) => setAnswerText(e.target.value)}
              placeholder={editingId ? "Leave blank to keep existing answer…" : (CATEGORY_PLACEHOLDERS[category] || "Enter exact answer…")}
              className="w-full px-3 py-2.5 pr-10 rounded-xl border border-slate-300 bg-white text-slate-900 text-sm focus:outline-none focus:border-emerald-500 focus:ring-1 focus:ring-emerald-400 transition-all"
            />
            <button
              type="button"
              onClick={() => setShowAnswer((v) => !v)}
              className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-700 transition-colors"
            >
              {showAnswer ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
            </button>
          </div>
        </FormField>

        {/* Hint */}
        <FormField
          label="Hint (Optional)"
          hint="A format hint shown to family members, e.g. '10-digit number without spaces' or 'DD/MM/YYYY format'"
        >
          <FormInput
            value={hint}
            onChange={(e) => setHint(e.target.value)}
            placeholder={`e.g. ${
              category === "mobile" ? "10-digit number, no spaces or dashes" :
              category === "pan" ? "10-character alphanumeric, UPPERCASE" :
              category === "aadhaar" ? "Last 4 digits of Aadhaar only" :
              category === "dob" ? "DD/MM/YYYY format" :
              "Format hint for family member"
            }`}
          />
        </FormField>

        {/* Security note */}
        <div className="flex items-start space-x-2 p-3 rounded-xl bg-emerald-50 border border-emerald-200">
          <ShieldCheck className="w-4 h-4 text-emerald-600 mt-0.5 shrink-0" />
          <p className="text-xs text-emerald-800 leading-relaxed">
            The answer will be hashed with SHA-256 before saving. The original answer is never stored.
          </p>
        </div>
      </EditModal>
    </div>
  );
};
