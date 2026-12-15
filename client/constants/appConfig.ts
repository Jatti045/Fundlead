/** Shared settings and layout helpers for the mobile app. */

import { Dimensions } from "react-native";

// ── Authentication ───────────────────────────────────────────────────────────
export const PASSWORD_MIN_LENGTH = 6;

// ── Transactions ─────────────────────────────────────────────────────────────
export const MAX_TRANSACTION_AMOUNT = 1_000_000;
export const PAGINATION_LIMIT = 20;

// ── Networking ───────────────────────────────────────────────────────────────
export const API_TIMEOUT_MS = 60_000;

// ── Cache ────────────────────────────────────────────────────────────────────
export const CACHE_TTL_MS = 3_600_000; // 1 hour

// ── UI / Modals ──────────────────────────────────────────────────────────────
/** Password recovery modals use 80% of the window height. */
export const getModalHeight = () => Dimensions.get("window").height * 0.8;

/**
 * Modal border radius for rounded top corners.
 */
export const MODAL_BORDER_RADIUS = 24;

// The dock reserves this space in navigator flow, keeping lists and FABs clear.
export const FLOATING_TAB_BAR = {
  height: 64,
  margin: 16,
  gap: 12,
  padding: 6,
  maxWidth: 560,
} as const;
export const getFloatingTabBarHeight = (fontScale = 1) =>
  Math.ceil(
    FLOATING_TAB_BAR.height + Math.max(0, Math.min(fontScale, 2) - 1) * 28,
  );
