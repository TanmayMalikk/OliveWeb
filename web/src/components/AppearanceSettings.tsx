import { useEffect, useId, useRef, useState, useSyncExternalStore, type PointerEvent as ReactPointerEvent } from "react";
import { Moon, Sun } from "lucide-react";

export type AppearanceMode = "SYSTEM" | "LIGHT" | "DARK";
const storageKey = "olive-appearance";
const eventName = "olive-appearance-change";
let temporaryPreference: AppearanceMode | null = null;

export const PULL_CHAIN_THRESHOLD_PX = 26;
export const PULL_CHAIN_MAX_PX = 52;
export const PULL_CHAIN_MAX_ANGLE_DEG = 78;
const REST_LENGTH_PX = 86;

export interface PullChainVector {
  angleDeg: number;
  stretchPx: number;
  slackCompressionPx: number;
  triggered: boolean;
}

export function dampedPullOffset(rawDy: number): number {
  if (rawDy <= 0) return 0;
  if (rawDy <= PULL_CHAIN_THRESHOLD_PX) return rawDy;
  return Math.min(
    PULL_CHAIN_MAX_PX,
    PULL_CHAIN_THRESHOLD_PX + (rawDy - PULL_CHAIN_THRESHOLD_PX) * 0.42,
  );
}

export function resolvePullChainVector(
  dx: number,
  dy: number,
  restLengthPx = REST_LENGTH_PX,
  thresholdPx = PULL_CHAIN_THRESHOLD_PX,
  maxPullPx = PULL_CHAIN_MAX_PX,
  maxAngleDeg = PULL_CHAIN_MAX_ANGLE_DEG,
): PullChainVector {
  const safeRest = Math.max(1, restLengthPx);
  const vecX = dx;
  const vecY = safeRest + dy;
  const rawDist = Math.hypot(vecX, vecY);
  const rawAngle = Math.abs(vecX) < 0.5 && vecY <= 0
    ? 0
    : (Math.atan2(-vecX, vecY) * 180) / Math.PI;
  const angleDeg = Math.max(-maxAngleDeg, Math.min(maxAngleDeg, rawAngle));
  const rawStretch = rawDist - safeRest;
  let stretchPx = 0;
  if (rawStretch > 0) {
    stretchPx = rawStretch <= thresholdPx
      ? rawStretch
      : Math.min(maxPullPx, thresholdPx + (rawStretch - thresholdPx) * 0.42);
  }
  const slackCompressionPx = rawStretch < 0
    ? Math.max(-safeRest * 0.32, rawStretch * 0.35)
    : 0;
  return {
    angleDeg,
    stretchPx,
    slackCompressionPx,
    triggered: rawStretch >= thresholdPx,
  };
}

export function readAppearance(): AppearanceMode {
  if (temporaryPreference) return temporaryPreference;
  try {
    const value = localStorage.getItem(storageKey);
    return value === "DARK" || value === "LIGHT" ? value : "SYSTEM";
  } catch { return "SYSTEM"; }
}

export function resolvedAppearance(mode: AppearanceMode = readAppearance()): "light" | "dark" {
  const prefersDark = typeof window !== "undefined" &&
    window.matchMedia?.("(prefers-color-scheme: dark)").matches === true;
  return mode === "DARK" || (mode === "SYSTEM" && prefersDark) ? "dark" : "light";
}

export function applyAppearance() {
  const mode = readAppearance();
  const theme = resolvedAppearance(mode);
  document.documentElement.dataset.appearance = mode.toLowerCase();
  document.documentElement.dataset.theme = theme;
  document.documentElement.style.colorScheme = theme;
  document.querySelector('meta[name="theme-color"]')?.setAttribute("content", theme === "dark" ? "#17181a" : "#f5f6ee");
}

export function setAppearance(value: AppearanceMode) {
  temporaryPreference = value;
  try { localStorage.setItem(storageKey, value); temporaryPreference = null; } catch { /* Keep the preference for this tab. */ }
  applyAppearance();
  window.dispatchEvent(new Event(eventName));
}

export function toggleAppearance() {
  setAppearance(resolvedAppearance() === "dark" ? "LIGHT" : "DARK");
}

export function initializeAppearance() {
  applyAppearance();
  const media = window.matchMedia?.("(prefers-color-scheme: dark)");
  media?.addEventListener("change", applyAppearance);
  window.addEventListener("storage", applyAppearance);
}

function subscribe(listener: () => void) {
  const media = typeof window !== "undefined" ? window.matchMedia?.("(prefers-color-scheme: dark)") : undefined;
  window.addEventListener(eventName, listener);
  window.addEventListener("storage", listener);
  media?.addEventListener("change", listener);
  return () => {
    window.removeEventListener(eventName, listener);
    window.removeEventListener("storage", listener);
    media?.removeEventListener("change", listener);
  };
}

export function ThemeToggle() {
  const theme = useSyncExternalStore(subscribe, () => resolvedAppearance(), () => "light" as const);
  const isDark = theme === "dark";
  return (
    <button
      type="button"
      className="theme-toggle"
      aria-pressed={isDark}
      aria-label={isDark ? "Switch to light mode" : "Switch to dark mode"}
      onClick={toggleAppearance}
    >
      {isDark ? <Sun size={16} aria-hidden="true" /> : <Moon size={16} aria-hidden="true" />}
      <span>{isDark ? "Light" : "Dark"}</span>
    </button>
  );
}

const BEAD_COUNT = 13;

export function ThemePullChain() {
  const uid = useId().replace(/:/g, "");
  const theme = useSyncExternalStore(subscribe, () => resolvedAppearance(), () => "light" as const);
  const isDark = theme === "dark";

  const [pullPx, setPullPx] = useState(0);
  const [slackPx, setSlackPx] = useState(0);
  const [swayDeg, setSwayDeg] = useState(0);
  const [isDragging, setIsDragging] = useState(false);
  const [isArmed, setIsArmed] = useState(false);
  const [isSimulating, setIsSimulating] = useState(false);
  const [motionMode, setMotionMode] = useState<"" | "tug" | "sway">("");

  const dragStartRef = useRef<{ id: number; x: number; y: number } | null>(null);
  const draggedRef = useRef(false);
  const toggledInDragRef = useRef(false);
  const suppressClickRef = useRef(false);
  const timerRef = useRef<number | null>(null);
  const rafRef = useRef<number | null>(null);
  const angleRef = useRef(0);
  const angVelRef = useRef(0);
  const radialRef = useRef(0);
  const prevTimeRef = useRef(0);

  const stopSimulation = () => {
    if (rafRef.current !== null && typeof cancelAnimationFrame !== "undefined") {
      cancelAnimationFrame(rafRef.current);
      rafRef.current = null;
    }
    setIsSimulating(false);
  };

  useEffect(() => () => {
    if (timerRef.current !== null) window.clearTimeout(timerRef.current);
    if (rafRef.current !== null && typeof cancelAnimationFrame !== "undefined") {
      cancelAnimationFrame(rafRef.current);
    }
  }, []);

  const triggerFiniteAnimation = (kind: "tug" | "sway", durationMs: number) => {
    const reduced = typeof window !== "undefined" &&
      window.matchMedia?.("(prefers-reduced-motion: reduce)").matches === true;
    if (reduced) return;
    if (timerRef.current !== null) window.clearTimeout(timerRef.current);
    setMotionMode(kind);
    timerRef.current = window.setTimeout(() => {
      setMotionMode("");
      timerRef.current = null;
    }, durationMs);
  };

  const startPendulumRelease = (startAngle: number, startAngVel: number, startRadial: number) => {
    const reduced = typeof window !== "undefined" &&
      window.matchMedia?.("(prefers-reduced-motion: reduce)").matches === true;
    if (reduced || typeof requestAnimationFrame === "undefined") {
      angleRef.current = 0;
      angVelRef.current = 0;
      radialRef.current = 0;
      setPullPx(0);
      setSlackPx(0);
      setSwayDeg(0);
      return;
    }
    stopSimulation();
    setIsSimulating(true);
    let angle = startAngle;
    let angVel = startAngVel;
    let radial = startRadial;
    let radialVel = 0;
    let lastTs: number | null = null;
    let elapsed = 0;
    const omegaAngle = 10.5;
    const zetaAngle = 0.25;
    const omegaRadial = 18;
    const zetaRadial = 0.45;

    const step = (ts: number) => {
      const dt = lastTs === null ? 0.016 : Math.min(0.032, Math.max(0.001, (ts - lastTs) / 1000));
      lastTs = ts;
      elapsed += dt;

      const angleAcc = -(omegaAngle * omegaAngle) * angle - 2 * zetaAngle * omegaAngle * angVel;
      angVel += angleAcc * dt;
      angle += angVel * dt;

      const radialAcc = -(omegaRadial * omegaRadial) * radial - 2 * zetaRadial * omegaRadial * radialVel;
      radialVel += radialAcc * dt;
      radial += radialVel * dt;

      angleRef.current = angle;
      radialRef.current = radial;
      setSwayDeg(angle);
      if (radial >= 0) {
        setPullPx(radial);
        setSlackPx(0);
      } else {
        setPullPx(0);
        setSlackPx(radial);
      }

      const settled = Math.abs(angle) < 0.15 &&
        Math.abs(angVel) < 0.15 &&
        Math.abs(radial) < 0.15 &&
        Math.abs(radialVel) < 0.15;
      if (settled || elapsed >= 1.8) {
        rafRef.current = null;
        angleRef.current = 0;
        angVelRef.current = 0;
        radialRef.current = 0;
        setSwayDeg(0);
        setPullPx(0);
        setSlackPx(0);
        setIsSimulating(false);
        return;
      }
      rafRef.current = requestAnimationFrame(step);
    };
    rafRef.current = requestAnimationFrame(step);
  };

  const onPointerDown = (event: ReactPointerEvent<HTMLButtonElement>) => {
    if (!event.isPrimary || (event.pointerType === "mouse" && event.button !== 0)) return;
    stopSimulation();
    dragStartRef.current = { id: event.pointerId, x: event.clientX, y: event.clientY };
    draggedRef.current = false;
    toggledInDragRef.current = false;
    suppressClickRef.current = false;
    angVelRef.current = 0;
    prevTimeRef.current = event.timeStamp || performance.now();
    try {
      event.currentTarget.setPointerCapture?.(event.pointerId);
    } catch {
      /* Pointer capture is unavailable in some test environments. */
    }
  };

  const onPointerMove = (event: ReactPointerEvent<HTMLButtonElement>) => {
    const start = dragStartRef.current;
    if (!start || event.pointerId !== start.id) return;
    const dx = event.clientX - start.x;
    const dy = event.clientY - start.y;
    if (!draggedRef.current && Math.hypot(dx, dy) >= 6) {
      draggedRef.current = true;
      setIsDragging(true);
    }
    if (draggedRef.current) {
      const vec = resolvePullChainVector(dx, dy, REST_LENGTH_PX);
      const now = event.timeStamp || performance.now();
      const dtSec = Math.max(0.001, (now - prevTimeRef.current) / 1000);
      if (now > prevTimeRef.current) {
        const instantVel = Math.max(-900, Math.min(900, (vec.angleDeg - angleRef.current) / dtSec));
        angVelRef.current = angVelRef.current * 0.55 + instantVel * 0.45;
        prevTimeRef.current = now;
      }
      angleRef.current = vec.angleDeg;
      radialRef.current = vec.stretchPx + vec.slackCompressionPx;
      setPullPx(vec.stretchPx);
      setSlackPx(vec.slackCompressionPx);
      setSwayDeg(vec.angleDeg);
      if (!toggledInDragRef.current && vec.triggered) {
        toggledInDragRef.current = true;
        setIsArmed(true);
        toggleAppearance();
      }
    }
  };

  const finishPointerGesture = (event: ReactPointerEvent<HTMLButtonElement>, cancelled: boolean) => {
    const start = dragStartRef.current;
    if (!start || event.pointerId !== start.id) return;
    dragStartRef.current = null;
    try {
      event.currentTarget.releasePointerCapture?.(event.pointerId);
    } catch {
      /* Pointer capture is unavailable in some test environments. */
    }
    const wasDragged = draggedRef.current;
    const didToggle = toggledInDragRef.current;
    draggedRef.current = false;
    toggledInDragRef.current = false;
    setIsDragging(false);
    setIsArmed(false);
    if (wasDragged) {
      suppressClickRef.current = true;
      const startAngle = angleRef.current;
      let startVel = Math.max(-900, Math.min(900, angVelRef.current));
      if (!cancelled && didToggle && Math.abs(startAngle) < 3 && Math.abs(startVel) < 40) {
        startVel = 110;
      }
      startPendulumRelease(startAngle, cancelled ? 0 : startVel, radialRef.current);
    }
  };

  const onClick = () => {
    if (suppressClickRef.current) {
      suppressClickRef.current = false;
      return;
    }
    toggleAppearance();
    triggerFiniteAnimation("tug", 520);
  };

  const glowId = `pull-chain-glow-${uid}`;
  const fobId = `pull-chain-fob-${uid}`;
  const fobY = 92 + pullPx + slackPx;
  const slackBow = slackPx < -0.5;
  const bowX = slackBow ? -slackPx * 0.55 * (swayDeg >= 0 ? 1 : -1) : 0;
  const ctrlX = 24 + bowX;
  const ctrlY = (8 + fobY) / 2;
  const beadStartY = 12;
  const beadEndY = Math.max(beadStartY + 1, fobY - 4);
  const beads = Array.from({ length: BEAD_COUNT }, (_, i) => {
    const t = BEAD_COUNT > 1 ? i / (BEAD_COUNT - 1) : 0;
    const omt = 1 - t;
    return {
      cx: slackBow ? omt * omt * 24 + 2 * omt * t * ctrlX + t * t * 24 : 24,
      cy: slackBow
        ? omt * omt * beadStartY + 2 * omt * t * ((beadStartY + beadEndY) / 2) + t * t * beadEndY
        : beadStartY + (beadEndY - beadStartY) * t,
    };
  });

  const anchorClasses = [
    "theme-pull-chain-anchor",
    motionMode === "tug" ? "is-tugging" : "",
    motionMode === "sway" ? "is-swaying" : "",
  ].filter(Boolean).join(" ");

  return (
    <div
      className={anchorClasses}
      data-theme-state={isDark ? "dark" : "light"}
      data-pulling={isDragging ? "true" : undefined}
      data-animating={isSimulating ? "true" : undefined}
      data-armed={isArmed ? "true" : undefined}
    >
      <svg className="pull-chain-svg" viewBox="0 0 48 148" aria-hidden="true">
        <defs>
          <radialGradient id={glowId} cx="50%" cy="50%" r="50%">
            <stop offset="0%" stopColor={isDark ? "#b4d5a1" : "#f5c85b"} stopOpacity={isDark ? 0.22 : 0.42} />
            <stop offset="100%" stopColor={isDark ? "#b4d5a1" : "#f5c85b"} stopOpacity="0" />
          </radialGradient>
          <linearGradient id={fobId} x1="0%" y1="0%" x2="0%" y2="100%">
            <stop offset="0%" stopColor={isDark ? "#2b352d" : "#ffe58f"} />
            <stop offset="100%" stopColor={isDark ? "#1a221c" : "#c88e2b"} />
          </linearGradient>
        </defs>
        <circle cx="24" cy="7" r="21" fill={`url(#${glowId})`} />
        <rect x="14" y="0" width="20" height="5" rx="2.5" fill={isDark ? "#8c968e" : "#7b6334"} />
        <rect x="18" y="3" width="12" height="3" rx="1.5" fill={isDark ? "#b4d5a1" : "#d8b96a"} fillOpacity="0.72" />
        <g
          className="pull-chain-rig"
          style={isDragging || isSimulating || swayDeg !== 0 ? { transform: `rotate(${swayDeg}deg)` } : undefined}
        >
          {slackBow ? (
            <path
              d={`M 24 8 Q ${ctrlX} ${ctrlY} 24 ${fobY}`}
              fill="none"
              stroke={isDark ? "#8e9b90" : "#b28f46"}
              strokeWidth="1.6"
              strokeLinecap="round"
            />
          ) : (
            <line
              x1="24"
              y1="8"
              x2="24"
              y2={fobY}
              stroke={isDark ? "#8e9b90" : "#b28f46"}
              strokeWidth="1.6"
              strokeLinecap="round"
            />
          )}
          {beads.map(({ cx, cy }, index) => (
            <g key={index}>
              <circle cx={cx} cy={cy} r="2.05" fill={isDark ? "#a2b1a4" : "#d4ac55"} />
              <circle cx={cx - 0.6} cy={cy - 0.55} r="0.85" fill={isDark ? "#d7ebd0" : "#fff3c4"} />
            </g>
          ))}
          <circle
            cx="24"
            cy={fobY}
            r="2.6"
            fill="none"
            stroke={isDark ? "#8e9b90" : "#b28f46"}
            strokeWidth="1.4"
          />
          <g transform={`translate(24 ${fobY + 2}) scale(${isArmed ? 1.07 : 1})`}>
            <path
              d="M 0 0 C 6.1 3.5 8.5 10.1 7.5 16.3 C 6.5 20.9 2.9 22 0 22 C -2.9 22 -6.5 20.9 -7.5 16.3 C -8.5 10.1 -6.1 3.5 0 0 Z"
              transform="translate(0 1.8)"
              fill="rgba(0, 0, 0, 0.2)"
            />
            <path
              d="M 0 0 C 6.1 3.5 8.5 10.1 7.5 16.3 C 6.5 20.9 2.9 22 0 22 C -2.9 22 -6.5 20.9 -7.5 16.3 C -8.5 10.1 -6.1 3.5 0 0 Z"
              fill={`url(#${fobId})`}
              stroke={isDark ? "#b4d5a1" : "#8c631c"}
              strokeWidth="1.35"
            />
            {isDark ? (
              <path
                d="M 1.2 8.7 A 3.8 3.8 0 1 0 3.7 15.1 A 3.1 3.1 0 1 1 1.2 8.7 Z"
                fill="#b4d5a1"
              />
            ) : (
              <circle cx="0" cy="12.5" r="3.2" fill="#fffadc" fillOpacity="0.92" />
            )}
          </g>
        </g>
      </svg>
      <button
        type="button"
        className="theme-pull-chain"
        aria-pressed={isDark}
        aria-label={isDark ? "Switch to light mode" : "Switch to dark mode"}
        title={isDark ? "Pull or click for light mode" : "Pull or click for dark mode"}
        data-testid="appearance-pull-chain"
        data-theme-state={isDark ? "dark" : "light"}
        data-pulling={isDragging ? "true" : undefined}
        data-armed={isArmed ? "true" : undefined}
        onPointerDown={onPointerDown}
        onPointerMove={onPointerMove}
        onPointerUp={(e) => finishPointerGesture(e, false)}
        onPointerCancel={(e) => finishPointerGesture(e, true)}
        onClick={onClick}
      />
    </div>
  );
}

export default ThemeToggle;
