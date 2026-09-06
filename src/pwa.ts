/**
 * pwa.ts — Service Worker Registration & Mobile Install Trigger
 */

export function registerServiceWorker(): void {
  if (typeof window !== "undefined" && "serviceWorker" in navigator && (import.meta as any).env?.PROD) {
    window.addEventListener("load", () => {
      navigator.serviceWorker
        .register("/sw.js")
        .then((reg) => {
          console.log("Upgrdify PWA Service Worker registered:", reg.scope);
        })
        .catch((err) => {
          console.warn("PWA Service Worker registration failed:", err);
        });
    });
  }
}
