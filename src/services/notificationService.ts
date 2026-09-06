/**
 * notificationService.ts — Browser Renewal Reminders & Web Notifications (P1-12).
 * Monitors upcoming policy renewals, loan due dates, and certificate expiries within 30 days.
 */

import { FamilyGuideData } from "../types";

export interface RenewalAlert {
  id: string;
  title: string;
  category: string;
  dueDate: string;
  daysRemaining: number;
  amount?: string;
  urgency: "urgent" | "soon" | "upcoming";
}

export function checkUpcomingRenewals(data: FamilyGuideData): RenewalAlert[] {
  const alerts: RenewalAlert[] = [];
  const now = new Date();

  // 1. Check renewals table
  (data.renewals || []).forEach((r) => {
    const due = new Date(r.dueDate);
    if (!isNaN(due.getTime())) {
      const diffMs = due.getTime() - now.getTime();
      const days = Math.ceil(diffMs / (1000 * 60 * 60 * 24));
      if (days >= 0 && days <= 45) {
        alerts.push({
          id: r.id,
          title: r.title,
          category: r.category,
          dueDate: r.dueDate,
          daysRemaining: days,
          amount: r.amount,
          urgency: days <= 7 ? "urgent" : days <= 15 ? "soon" : "upcoming",
        });
      }
    }
  });

  // 2. Check insurance renewals
  (data.insurancePolicies || []).forEach((p) => {
    const due = new Date(p.renewalDate);
    if (!isNaN(due.getTime())) {
      const diffMs = due.getTime() - now.getTime();
      const days = Math.ceil(diffMs / (1000 * 60 * 60 * 24));
      if (days >= 0 && days <= 45) {
        // avoid duplicate if already in renewals
        if (!alerts.some((a) => a.title.includes(p.policyName) || a.title.includes(p.provider))) {
          alerts.push({
            id: p.id,
            title: `${p.provider} (${p.policyName})`,
            category: "Insurance Renewal",
            dueDate: p.renewalDate,
            daysRemaining: days,
            amount: p.premiumAmount,
            urgency: days <= 7 ? "urgent" : days <= 15 ? "soon" : "upcoming",
          });
        }
      }
    }
  });

  return alerts.sort((a, b) => a.daysRemaining - b.daysRemaining);
}

export async function requestNotificationPermission(): Promise<boolean> {
  if (typeof window === "undefined" || !("Notification" in window)) {
    return false;
  }
  if (Notification.permission === "granted") return true;
  if (Notification.permission === "denied") return false;

  const res = await Notification.requestPermission();
  return res === "granted";
}

export function sendBrowserNotification(title: string, body: string): void {
  if (typeof window !== "undefined" && "Notification" in window && Notification.permission === "granted") {
    try {
      new Notification(title, {
        body,
        icon: "/upgrdify-logo.png",
      });
    } catch (e) {
      console.warn("Failed to dispatch browser notification", e);
    }
  }
}
