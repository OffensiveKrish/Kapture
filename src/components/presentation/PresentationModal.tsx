import React, { useState, useEffect } from "react";
import {
  X,
  ChevronLeft,
  ChevronRight,
  BookOpen,
  HelpCircle,
  FileCheck,
  ShieldCheck,
  PhoneCall,
  CheckSquare,
  Sparkles,
  ExternalLink,
  MapPin,
  Check
} from "lucide-react";
import { presentationDeck } from "../../data/presentationSlides";
import { useFamilyData } from "../../context/FamilyDataContext";

interface PresentationModalProps {
  sectionKey: string;
  onClose: () => void;
}

export const PresentationModal: React.FC<PresentationModalProps> = ({ sectionKey, onClose }) => {
  const { openPresentation } = useFamilyData();
  const deck = presentationDeck[sectionKey] || presentationDeck["bank_accounts"];
  const [currentSlide, setCurrentSlide] = useState<number>(1);
  const totalSlides = 7;

  // Local checklist state for Slide 7
  const [checkedItems, setCheckedItems] = useState<Record<string, boolean>>(() => {
    const initial: Record<string, boolean> = {};
    if (deck?.checklist) {
      deck.checklist.forEach((item) => {
        initial[item.id] = item.completed;
      });
    }
    return initial;
  });

  const toggleLocalCheck = (id: string) => {
    setCheckedItems((prev) => ({
      ...prev,
      [id]: !prev[id],
    }));
  };

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === "Escape") {
        onClose();
      } else if (e.key === "ArrowRight") {
        setCurrentSlide((curr) => Math.min(curr + 1, totalSlides));
      } else if (e.key === "ArrowLeft") {
        setCurrentSlide((curr) => Math.max(curr - 1, 1));
      }
    };
    window.addEventListener("keydown", handleKeyDown);
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [onClose]);

  const slideTitles = [
    "What is this?",
    "Why does the family need to know?",
    "What information is available?",
    "What should the family do?",
    "Important documents",
    "Important contacts",
    "Family checklist",
  ];

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/80 backdrop-blur-sm p-3 sm:p-6 overflow-y-auto animate-fadeIn">
      <div className="relative w-full max-w-4xl bg-white rounded-2xl shadow-2xl border border-slate-200 overflow-hidden flex flex-col max-h-[92vh]">
        {/* Top Header Bar */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100 bg-slate-50/80">
          <div className="flex items-center space-x-3">
            <span className="flex h-8 w-8 items-center justify-center rounded-lg bg-emerald-600 text-white font-semibold text-sm">
              {currentSlide}
            </span>
            <div>
              <div className="flex items-center space-x-2">
                <span className="text-xs font-semibold tracking-wider text-emerald-800 uppercase bg-emerald-50 px-2 py-0.5 rounded border border-emerald-200">
                  Family Mini-Presentation
                </span>
                <span className="text-xs text-slate-500">• {deck.title}</span>
              </div>
              <h2 className="text-lg font-bold text-slate-900 leading-tight">
                {slideTitles[currentSlide - 1]}
              </h2>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-2 text-slate-400 hover:text-slate-700 hover:bg-slate-200/60 rounded-full transition-colors"
            title="Close presentation (Esc)"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Slide Progress Indicator */}
        <div className="w-full bg-slate-100 h-1.5 flex">
          {Array.from({ length: totalSlides }).map((_, idx) => (
            <div
              key={idx}
              className={`h-full flex-1 transition-all duration-300 ${
                idx + 1 === currentSlide
                  ? "bg-emerald-600"
                  : idx + 1 < currentSlide
                  ? "bg-emerald-400"
                  : "bg-transparent"
              } ${idx > 0 ? "border-l border-white" : ""}`}
            />
          ))}
        </div>

        {/* Slide Content Body */}
        <div className="p-6 sm:p-10 flex-1 overflow-y-auto min-h-[380px] flex flex-col justify-center">
          {/* SLIDE 1: What is this? */}
          {currentSlide === 1 && (
            <div className="space-y-6 animate-fadeIn">
              <div className="inline-flex items-center space-x-2 text-emerald-700 bg-emerald-50 px-3 py-1 rounded-full text-sm font-medium border border-emerald-100">
                <BookOpen className="w-4 h-4" />
                <span>Simple Everyday Concept</span>
              </div>
              <h3 className="text-3xl font-extrabold text-slate-900 tracking-tight">
                {deck.conceptTitle}
              </h3>
              <p className="text-xl text-slate-700 leading-relaxed font-normal bg-emerald-50/50 p-5 rounded-xl border border-emerald-100/60">
                "{deck.conceptDesc}"
              </p>
              {deck.conceptPoints && (
                <div className="grid sm:grid-cols-3 gap-3 pt-2">
                  {deck.conceptPoints.map((pt, i) => (
                    <div key={i} className="p-3.5 bg-slate-50 rounded-xl border border-slate-200 text-sm text-slate-800 flex items-start space-x-2.5">
                      <div className="w-2 h-2 rounded-full bg-emerald-500 mt-2 shrink-0" />
                      <span>{pt}</span>
                    </div>
                  ))}
                </div>
              )}
              <div className="text-xs text-slate-500 italic pt-2">
                💡 Written in plain language without intimidating financial terms so any family member can understand.
              </div>
            </div>
          )}

          {/* SLIDE 2: Why does the family need to know? */}
          {currentSlide === 2 && (
            <div className="space-y-6 animate-fadeIn">
              <div className="inline-flex items-center space-x-2 text-amber-700 bg-amber-50 px-3 py-1 rounded-full text-sm font-medium border border-amber-200">
                <HelpCircle className="w-4 h-4" />
                <span>Why This Matters to You</span>
              </div>
              <h3 className="text-2xl sm:text-3xl font-bold text-slate-900">
                Why does your family need to know this?
              </h3>
              <p className="text-xl text-slate-800 leading-relaxed bg-amber-50/60 p-5 rounded-xl border border-amber-200/80">
                {deck.whyMatters}
              </p>
              {deck.whyMattersPoints && (
                <div className="space-y-3 pt-2">
                  {deck.whyMattersPoints.map((pt, i) => (
                    <div key={i} className="flex items-start space-x-3 p-3.5 bg-white rounded-xl border border-slate-200 shadow-sm">
                      <ShieldCheck className="w-5 h-5 text-emerald-600 shrink-0 mt-0.5" />
                      <span className="text-slate-700 text-sm sm:text-base font-medium">{pt}</span>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* SLIDE 3: What information is available? */}
          {currentSlide === 3 && (
            <div className="space-y-6 animate-fadeIn">
              <div className="inline-flex items-center space-x-2 text-blue-700 bg-blue-50 px-3 py-1 rounded-full text-sm font-medium border border-blue-200">
                <FileCheck className="w-4 h-4" />
                <span>Recorded Family Summary</span>
              </div>
              <h3 className="text-2xl sm:text-3xl font-bold text-slate-900">
                What information is registered for our family?
              </h3>
              <div className="grid sm:grid-cols-2 gap-4">
                {deck.infoHighlights.map((info, i) => (
                  <div key={i} className="p-4 bg-slate-50 rounded-xl border border-slate-200/80 flex flex-col justify-between">
                    <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">
                      {info.label}
                    </span>
                    <span className="text-lg font-bold text-slate-900 mt-1">
                      {info.value}
                    </span>
                    {info.hint && (
                      <span className="text-xs text-emerald-700 font-medium mt-1">
                        {info.hint}
                      </span>
                    )}
                  </div>
                ))}
              </div>
              <div className="p-3 bg-emerald-50 rounded-lg border border-emerald-200 text-xs text-emerald-900 flex items-center space-x-2">
                <ShieldCheck className="w-4 h-4 shrink-0 text-emerald-600" />
                <span>
                  <strong>Strict Privacy:</strong> Only account identification, nominees, and branch contacts are shown. No passwords, PINs, or CVVs are stored.
                </span>
              </div>
            </div>
          )}

          {/* SLIDE 4: What should the family do? */}
          {currentSlide === 4 && (
            <div className="space-y-6 animate-fadeIn">
              <div className="inline-flex items-center space-x-2 text-rose-700 bg-rose-50 px-3 py-1 rounded-full text-sm font-medium border border-rose-200">
                <Sparkles className="w-4 h-4" />
                <span>Action Checklist if Holder is Unavailable</span>
              </div>
              <h3 className="text-2xl sm:text-3xl font-bold text-slate-900">
                What should the family do?
              </h3>
              <div className="space-y-3">
                {deck.actionSteps.map((step) => (
                  <div key={step.stepNumber} className="flex items-start space-x-4 p-4 rounded-xl border border-slate-200 bg-white hover:border-slate-300 shadow-sm transition-all">
                    <span className="flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-emerald-100 text-emerald-800 font-bold text-sm">
                      {step.stepNumber}
                    </span>
                    <div>
                      <h4 className="font-semibold text-slate-900 text-base">
                        {step.title}
                      </h4>
                      <p className="text-slate-600 text-sm mt-0.5">
                        {step.description}
                      </p>
                    </div>
                  </div>
                ))}
              </div>
              <p className="text-xs text-slate-500 italic">
                * Note: Legal transmission and claim settlements follow official statutory banking & insurance guidelines.
              </p>
            </div>
          )}

          {/* SLIDE 5: Important documents */}
          {currentSlide === 5 && (
            <div className="space-y-6 animate-fadeIn">
              <div className="inline-flex items-center space-x-2 text-indigo-700 bg-indigo-50 px-3 py-1 rounded-full text-sm font-medium border border-indigo-200">
                <FileCheck className="w-4 h-4" />
                <span>Physical & Digital Records</span>
              </div>
              <h3 className="text-2xl sm:text-3xl font-bold text-slate-900">
                Where are the important documents?
              </h3>
              <div className="space-y-3">
                {deck.documents.map((doc, idx) => (
                  <div key={idx} className="flex items-center justify-between p-4 bg-slate-50 rounded-xl border border-slate-200">
                    <div className="space-y-1">
                      <div className="flex items-center space-x-2">
                        <span className="font-semibold text-slate-900 text-base">{doc.name}</span>
                        <span className="text-xs bg-emerald-100 text-emerald-800 font-medium px-2 py-0.5 rounded">
                          Available
                        </span>
                      </div>
                      <div className="flex items-center text-xs text-slate-600 space-x-1">
                        <MapPin className="w-3.5 h-3.5 text-slate-400" />
                        <span><strong>Location:</strong> {doc.location}</span>
                      </div>
                    </div>
                    <span className="text-xs text-slate-500 font-medium bg-white px-2.5 py-1 rounded border border-slate-200">
                      {doc.type || "Document"}
                    </span>
                  </div>
                ))}
              </div>
              <div className="p-3.5 bg-blue-50/70 rounded-xl border border-blue-200 text-xs text-blue-900 flex items-center justify-between">
                <span>See the full catalog in <strong>Document Center (Section 15)</strong>.</span>
              </div>
            </div>
          )}

          {/* SLIDE 6: Important contacts */}
          {currentSlide === 6 && (
            <div className="space-y-6 animate-fadeIn">
              <div className="inline-flex items-center space-x-2 text-teal-700 bg-teal-50 px-3 py-1 rounded-full text-sm font-medium border border-teal-200">
                <PhoneCall className="w-4 h-4" />
                <span>Verified Official Helplines</span>
              </div>
              <h3 className="text-2xl sm:text-3xl font-bold text-slate-900">
                Who should the family contact?
              </h3>
              <div className="space-y-3">
                {deck.contacts.map((contact, idx) => (
                  <div key={idx} className="p-4 bg-white rounded-xl border border-slate-200 shadow-sm space-y-2">
                    <div className="flex items-center justify-between">
                      <h4 className="font-bold text-slate-900 text-base">{contact.institution}</h4>
                      <span className="text-xs text-slate-500 font-medium bg-slate-100 px-2.5 py-0.5 rounded">
                        {contact.purpose}
                      </span>
                    </div>
                    <div className="flex flex-wrap items-center gap-x-6 gap-y-1 text-sm text-slate-700">
                      <div className="flex items-center space-x-1.5">
                        <PhoneCall className="w-4 h-4 text-emerald-600" />
                        <span className="font-semibold text-slate-900">{contact.phone}</span>
                      </div>
                      {contact.email && (
                        <div className="text-xs text-slate-600">
                          Email: <a href={`mailto:${contact.email}`} className="text-blue-600 underline">{contact.email}</a>
                        </div>
                      )}
                      {contact.website && (
                        <a
                          href={contact.website}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="text-xs text-blue-600 flex items-center space-x-1 hover:underline"
                        >
                          <span>Official Portal</span>
                          <ExternalLink className="w-3 h-3" />
                        </a>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* SLIDE 7: Family checklist */}
          {currentSlide === 7 && (
            <div className="space-y-6 animate-fadeIn">
              <div className="inline-flex items-center space-x-2 text-emerald-700 bg-emerald-50 px-3 py-1 rounded-full text-sm font-medium border border-emerald-200">
                <CheckSquare className="w-4 h-4" />
                <span>Family Comprehension Check</span>
              </div>
              <h3 className="text-2xl sm:text-3xl font-bold text-slate-900">
                Family Checklist: Mark your understanding
              </h3>
              <p className="text-sm text-slate-600">
                Take a moment together as a family to verify that everyone understands this section.
              </p>
              <div className="space-y-3">
                {deck.checklist.map((item) => {
                  const isChecked = !!checkedItems[item.id];
                  return (
                    <button
                      key={item.id}
                      onClick={() => toggleLocalCheck(item.id)}
                      className={`w-full text-left flex items-center space-x-3 p-4 rounded-xl border transition-all ${
                        isChecked
                          ? "bg-emerald-50/80 border-emerald-300 text-emerald-950 font-medium"
                          : "bg-white border-slate-200 text-slate-800 hover:bg-slate-50"
                      }`}
                    >
                      <div
                        className={`flex h-6 w-6 shrink-0 items-center justify-center rounded border transition-colors ${
                          isChecked
                            ? "bg-emerald-600 border-emerald-600 text-white"
                            : "border-slate-300 bg-white"
                        }`}
                      >
                        {isChecked && <Check className="w-4 h-4" />}
                      </div>
                      <span className="text-sm sm:text-base">{item.text}</span>
                    </button>
                  );
                })}
              </div>
              <div className="p-4 bg-emerald-100/60 rounded-xl text-xs text-emerald-900 font-medium flex items-center justify-between">
                <span>Great job! Reviewing these steps together builds confidence and peace of mind.</span>
              </div>
            </div>
          )}
        </div>

        {/* Bottom Slide Controller Bar */}
        <div className="flex items-center justify-between px-6 py-4 border-t border-slate-200 bg-slate-50">
          <button
            onClick={() => setCurrentSlide((c) => Math.max(c - 1, 1))}
            disabled={currentSlide === 1}
            className={`flex items-center space-x-2 px-4 py-2 rounded-lg text-sm font-semibold transition-all ${
              currentSlide === 1
                ? "text-slate-300 cursor-not-allowed"
                : "text-slate-700 bg-white border border-slate-200 hover:bg-slate-100"
            }`}
          >
            <ChevronLeft className="w-4 h-4" />
            <span>Previous</span>
          </button>

          <div className="text-xs font-semibold text-slate-500">
            Slide {currentSlide} of {totalSlides}
          </div>

          {currentSlide < totalSlides ? (
            <button
              onClick={() => setCurrentSlide((c) => Math.min(c + 1, totalSlides))}
              className="flex items-center space-x-2 px-5 py-2 rounded-lg text-sm font-semibold text-white bg-emerald-600 hover:bg-emerald-700 shadow-sm transition-all"
            >
              <span>Next Slide</span>
              <ChevronRight className="w-4 h-4" />
            </button>
          ) : (
            <button
              onClick={onClose}
              className="flex items-center space-x-2 px-5 py-2 rounded-lg text-sm font-semibold text-white bg-slate-900 hover:bg-slate-800 shadow-sm transition-all"
            >
              <span>Finish Presentation</span>
              <Check className="w-4 h-4" />
            </button>
          )}
        </div>
      </div>
    </div>
  );
};
