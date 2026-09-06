import React from "react";
import { Clock, ShieldAlert } from "lucide-react";

interface SessionTimeoutModalProps {
  isOpen: boolean;
  secondsRemaining: number;
  onExtend: () => void;
  onLogout: () => void;
}

export const SessionTimeoutModal: React.FC<SessionTimeoutModalProps> = ({
  isOpen,
  secondsRemaining,
  onExtend,
  onLogout,
}) => {
  if (!isOpen) return null;

  const minutes = Math.floor(secondsRemaining / 60);
  const seconds = secondsRemaining % 60;
  const formattedTime = `${minutes}:${seconds < 10 ? "0" : ""}${seconds}`;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/80 backdrop-blur-sm animate-fade-in">
      <div className="bg-white rounded-2xl shadow-2xl border border-amber-200 max-w-md w-full p-6 text-center animate-scale-up">
        <div className="w-16 h-16 bg-amber-100 text-amber-600 rounded-full flex items-center justify-center mx-auto mb-4">
          <ShieldAlert className="w-8 h-8" />
        </div>

        <h3 className="text-xl font-bold text-slate-900 mb-2">
          Security Timeout Warning
        </h3>
        
        <p className="text-sm text-slate-600 mb-4">
          Your vault session has been inactive and will lock automatically to protect your family's sensitive financial data.
        </p>

        <div className="bg-amber-50 border border-amber-200 rounded-xl p-4 mb-6 flex items-center justify-center gap-3">
          <Clock className="w-5 h-5 text-amber-600 animate-pulse" />
          <span className="text-sm font-medium text-amber-900">
            Locking in: <strong className="text-amber-700 text-lg">{formattedTime}</strong>
          </span>
        </div>

        <div className="flex flex-col sm:flex-row gap-3">
          <button
            type="button"
            onClick={onExtend}
            className="flex-1 px-4 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white font-semibold rounded-xl shadow transition-colors"
          >
            Stay Logged In
          </button>
          <button
            type="button"
            onClick={onLogout}
            className="px-4 py-2.5 bg-slate-100 hover:bg-slate-200 text-slate-700 font-semibold rounded-xl transition-colors"
          >
            Lock Vault Now
          </button>
        </div>
      </div>
    </div>
  );
};
