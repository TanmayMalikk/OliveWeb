// All app roles: draws shared web buttons, fields, and dialogs.
import { useEffect, useId, useRef, useState, type FormEvent, type ReactNode } from "react";
import { Check, Eye, EyeOff, Leaf, X } from "lucide-react";
import {
  clearFieldInvalid,
  shakeFormElement,
  shouldTriggerControlledFieldShake,
} from "./FormShake";

// Draws the shared web button style used across every site.
export function Button({
  children,
  onClick,
  type = "button",
  variant = "",
  disabled = false,
  ...props
}: {
  children: ReactNode;
  onClick?: () => void;
  type?: "button" | "submit";
  variant?: string;
  disabled?: boolean;
  [key: string]: unknown;
}) {
  return (
    <button
      {...props}
      type={type}
      className={`button ${variant}`}
      onClick={onClick}
      disabled={disabled}
    >
      {children}
    </button>
  );
}
// Draws a labelled text field with its hint and error message.
export function Field({
  label,
  type = "text",
  hint,
  error,
  shakeTrigger = 0,
  ...props
}: {
  label: string;
  type?: string;
  hint?: string;
  error?: string;
  shakeTrigger?: number;
  [key: string]: unknown;
}) {
  const id = useId();
  const [visible, setVisible] = useState(false);
  const wrapperRef = useRef<HTMLDivElement>(null);
  const lastError = useRef<string | undefined>(error);
  const lastTrigger = useRef<number>(shakeTrigger);
  useEffect(() => {
    if (shouldTriggerControlledFieldShake(lastError.current, error, lastTrigger.current, shakeTrigger)) {
      shakeFormElement(wrapperRef.current);
    }
    lastError.current = error;
    lastTrigger.current = shakeTrigger;
  }, [error, shakeTrigger]);
  const secret = type === "password";
  return (
    <div ref={wrapperRef} className={error ? "field field-invalid" : "field"}>
      <label htmlFor={id}>{label}</label>
      <span className="input-wrap">
        <input
          {...props}
          id={id}
          type={secret && visible ? "text" : type}
          aria-invalid={Boolean(error)}
          aria-describedby={hint || error ? `${id}-hint` : undefined}
        />
        {secret && (
          <button
            type="button"
            className="icon-button"
            aria-label={`${visible ? "Hide" : "Show"} ${label.toLowerCase()}`}
            onClick={() => setVisible(!visible)}
          >
            {visible ? <EyeOff size={18} /> : <Eye size={18} />}
          </button>
        )}
      </span>
      {(hint || error) && (
        <small id={`${id}-hint`} className={error ? "error" : ""}>
          {error || hint}
        </small>
      )}
    </div>
  );
}
// Opens an accessible dialog above the current web page (or a non-modal layer during live walkthroughs).
export function Modal({
  title,
  children,
  onClose,
  wide = false,
  nonModal = false,
}: {
  title: string;
  children: ReactNode;
  onClose?: () => void;
  wide?: boolean;
  nonModal?: boolean;
}) {
  const ref = useRef<HTMLDialogElement>(null);
  const titleId = useId();
  // Give each dialog title a stable ID for its accessibility description.
  useEffect(() => {
    if (nonModal) return;
    const dialog = ref.current;
    const previous = document.activeElement as HTMLElement | null;
    dialog?.showModal?.();
    return () => {
      dialog?.close?.();
      previous?.focus();
    };
  }, [nonModal]);
  if (nonModal) {
    return (
      <div
        style={{
          position: "fixed",
          inset: 0,
          zIndex: 1100,
          display: "flex",
          alignItems: "flex-end",
          justifyContent: "center",
          padding: "1rem 1rem 5.25rem",
          background: "rgba(0, 0, 0, 0.28)",
        }}
        onClick={(event) => {
          if (event.target === event.currentTarget) onClose?.();
        }}
      >
        <div
          role="dialog"
          aria-modal="false"
          aria-labelledby={titleId}
          data-walkthrough-id="active-modal"
          className={`modal ${wide ? "wide" : ""}`}
          style={{
            position: "relative",
            margin: 0,
            maxHeight: "min(54vh, 400px)",
            background: "var(--white)",
            color: "var(--ink)",
            boxShadow: "0 18px 48px rgba(0, 0, 0, 0.24)",
          }}
        >
          <div className="modal-top">
            <h2 id={titleId}>{title}</h2>
            {onClose && <button
              type="button"
              className="icon-button"
              onClick={onClose}
              aria-label="Close dialog"
            >
              <X />
            </button>}
          </div>
          {children}
        </div>
      </div>
    );
  }
  return (
    <dialog
      ref={ref}
      className={`modal ${wide ? "wide" : ""}`}
      aria-labelledby={titleId}
      onCancel={(e) => {
        e.preventDefault();
        onClose?.();
      }}
    >
      <div className="modal-top">
        <h2 id={titleId}>{title}</h2>
        {onClose && <button
          type="button"
          className="icon-button"
          onClick={onClose}
          aria-label="Close dialog"
        >
          <X />
        </button>}
      </div>
      {children}
    </dialog>
  );
}
// Shows a calm empty-state message when a list has no records.
export function Empty({
  title,
  children,
  action,
}: {
  title: string;
  children?: ReactNode;
  action?: ReactNode;
}) {
  return (
    <div className="empty">
      <span className="empty-icon">
        <Leaf size={28} strokeWidth={1.2} />
      </span>
      <h3>{title}</h3>
      <p>{children}</p>
      {action}
    </div>
  );
}
// Groups related fields into one clearly titled form card.
export function Form({
  onSubmit,
  children,
  className = "",
}: {
  onSubmit: (data: FormData, form: HTMLFormElement) => Promise<void> | void;
  children: ReactNode;
  className?: string;
}) {
  return (
    <form
      className={className}
      onInvalidCapture={(e: FormEvent<HTMLFormElement>) => {
        shakeFormElement(e.target as Element);
      }}
      onInputCapture={(e: FormEvent<HTMLFormElement>) => {
        clearFieldInvalid(e.target as Element);
      }}
      onChangeCapture={(e: FormEvent<HTMLFormElement>) => {
        clearFieldInvalid(e.target as Element);
      }}
      onSubmit={(e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        void onSubmit(new FormData(e.currentTarget), e.currentTarget);
      }}
    >
      {children}
    </form>
  );
}
// Shows the current onboarding step and total steps.
export function StepProgress({
  step,
  steps,
}: {
  step: number;
  steps: string[];
}) {
  return (
    <ol
      className="step-progress"
      aria-label={`Step ${step + 1} of ${steps.length}: ${steps[step]}`}
    >
      {steps.map((label, i) => (
        <li
          key={label}
          className={i <= step ? "active" : ""}
          aria-current={i === step ? "step" : undefined}
        >
          <span>{i < step ? <Check size={14} /> : i + 1}</span>
          <small>{label}</small>
        </li>
      ))}
    </ol>
  );
}
