import { useState, useEffect, useCallback, useRef } from "react";
import { addAuditLog } from "../services/auditLog";

interface UseSessionTimeoutProps {
  isAuthenticated: boolean;
  onTimeout: () => void;
  timeoutMs?: number; // default: 15 minutes
  warningMs?: number; // default: 2 minutes before timeout
  familyId?: string;
  actor?: string;
}

export function useSessionTimeout({
  isAuthenticated,
  onTimeout,
  timeoutMs = 15 * 60 * 1000, // 15 mins
  warningMs = 2 * 60 * 1000,  // 2 mins warning
  familyId,
  actor = "User",
}: UseSessionTimeoutProps) {
  const [showWarning, setShowWarning] = useState(false);
  const [secondsRemaining, setSecondsRemaining] = useState<number>(Math.round(warningMs / 1000));
  
  const lastActivityRef = useRef<number>(Date.now());
  const timerRef = useRef<number | null>(null);
  const warningTimerRef = useRef<number | null>(null);
  const countdownIntervalRef = useRef<number | null>(null);

  const resetTimer = useCallback(() => {
    lastActivityRef.current = Date.now();
    setShowWarning(false);
    setSecondsRemaining(Math.round(warningMs / 1000));

    if (countdownIntervalRef.current) {
      clearInterval(countdownIntervalRef.current);
      countdownIntervalRef.current = null;
    }
  }, [warningMs]);

  const handleTimeout = useCallback(() => {
    setShowWarning(false);
    if (countdownIntervalRef.current) {
      clearInterval(countdownIntervalRef.current);
      countdownIntervalRef.current = null;
    }
    addAuditLog({
      event: "session_timeout",
      actor,
      details: "Session automatically timed out after 15 minutes of inactivity.",
      severity: "warning",
      familyId,
    });
    onTimeout();
  }, [actor, familyId, onTimeout]);

  useEffect(() => {
    if (!isAuthenticated) {
      setShowWarning(false);
      return;
    }

    lastActivityRef.current = Date.now();

    const checkInactivity = () => {
      const now = Date.now();
      const elapsed = now - lastActivityRef.current;
      const warningThreshold = timeoutMs - warningMs;

      if (elapsed >= timeoutMs) {
        handleTimeout();
      } else if (elapsed >= warningThreshold && !showWarning) {
        setShowWarning(true);
        const remainingSec = Math.max(1, Math.round((timeoutMs - elapsed) / 1000));
        setSecondsRemaining(remainingSec);

        // Start countdown
        if (!countdownIntervalRef.current) {
          countdownIntervalRef.current = window.setInterval(() => {
            setSecondsRemaining((prev) => {
              if (prev <= 1) {
                if (countdownIntervalRef.current) {
                  clearInterval(countdownIntervalRef.current);
                  countdownIntervalRef.current = null;
                }
                handleTimeout();
                return 0;
              }
              return prev - 1;
            });
          }, 1000);
        }
      }
    };

    // User interaction listeners to keep session alive when active
    const handleUserInteraction = () => {
      // Only reset if we're not currently displaying the explicit warning modal
      // This ensures if user walked away and returns while warning is on screen, they must click Stay Logged In
      if (!showWarning) {
        lastActivityRef.current = Date.now();
      }
    };

    const intervalId = window.setInterval(checkInactivity, 5000);

    window.addEventListener("mousemove", handleUserInteraction);
    window.addEventListener("keydown", handleUserInteraction);
    window.addEventListener("click", handleUserInteraction);
    window.addEventListener("scroll", handleUserInteraction);
    window.addEventListener("touchstart", handleUserInteraction);

    return () => {
      window.clearInterval(intervalId);
      if (countdownIntervalRef.current) {
        window.clearInterval(countdownIntervalRef.current);
      }
      window.removeEventListener("mousemove", handleUserInteraction);
      window.removeEventListener("keydown", handleUserInteraction);
      window.removeEventListener("click", handleUserInteraction);
      window.removeEventListener("scroll", handleUserInteraction);
      window.removeEventListener("touchstart", handleUserInteraction);
    };
  }, [isAuthenticated, timeoutMs, warningMs, showWarning, handleTimeout]);

  return {
    showWarning,
    secondsRemaining,
    extendSession: resetTimer,
  };
}
