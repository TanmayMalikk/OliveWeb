// All safe-app roles: shows account and privacy settings.
import { useEffect, useState } from "react";
import { AppearanceSettings } from "../../../components/AppearanceSettings";
import { Copy, RefreshCw } from "lucide-react";
import { useSession } from "../../../session/SessionProvider";
import { idleTimeoutOptions } from "../../../session/useSessionSecurity";
import { Button, Field, Form, Modal, shakeNamedFields } from "../../../components/SharedComponents";
import { newEvent, passwordExcludesUsername, validPassword, validPin } from "../../../domain/DomainModels";
import { accounts, triggerHash } from "../../../services/AccountService";
import { issueEntryLink, savedEntryLink } from "../../../services/PrivateEntryLinks";
import { PasswordRecoveryCard } from "../PasswordRecoveryCard";
import { useWalkthroughAction } from "./WalkthroughCoachmark";
export default function Settings() {
  const s = useSession();
  const p = s.profile!;
  const [link, setLink] = useState<string | null>(null);
  const [confirmRotation, setConfirmRotation] = useState(false);
  const [wtOpened, setWtOpened] = useState(false);
  const wt = useWalkthroughAction();
  const [copied, setCopied] = useState(false);
  const [notice, setNotice] = useState("");
  useEffect(() => {
    if (wt.action === "settings_open_replace_link") {
      setConfirmRotation(true);
      setWtOpened(true);
    } else if (wtOpened) {
      setConfirmRotation(false);
      setWtOpened(false);
    }
  }, [wt.stepId, wt.action]);
  // Update the form when another device changes this account profile.
  useEffect(() => {
    let live = true;
    void savedEntryLink(accounts.identity!.uid)
      .then((value) => {
        if (live) setLink(value);
      })
      .catch(() => {});
    return () => {
      live = false;
    };
  }, []);
  useEffect(() => {
    if (!copied) return;
    const timer = window.setTimeout(() => setCopied(false), 2000);
    return () => window.clearTimeout(timer);
  }, [copied]);
  return (
    <div className="settings-sections">
      {notice && (
        <div className="status-banner status-success full" role="status">
          <span>{notice}</span>
          <Button variant="quiet" onClick={() => setNotice("")}>Dismiss</Button>
        </div>
      )}
      <div className="settings-row settings-row-compact">
        <AppearanceSettings />
        {p.role === "USER" && (
          <section className="panel" data-walkthrough-id="settings-privacy">
            <h2>Privacy</h2>
          <label className="field">
            <span>Idle lock delay</span>
            <select
              value={s.idleTimeoutSeconds}
              disabled={s.busy}
              onChange={(event) => {
                const seconds = Number(event.currentTarget.value);
                void s.perform(() => s.setIdleTimeoutSeconds(seconds));
              }}
            >
              {idleTimeoutOptions.map((seconds) => (
                <option key={seconds} value={seconds}>
                  {seconds === 450 ? "7 min 30 sec" : `${seconds / 60} min`}
                  {seconds <= 120 ? " (Recommended)" : ""}
                </option>
              ))}
            </select>
          </label>
        </section>
      )}
        <section className="panel" data-walkthrough-id="settings-account-sync">
          <h2>Account sync</h2>
          <p>
            {s.cloudMode
              ? "Your profile, notes, contacts, and activity sync with Android."
              : "This account’s data is stored in this browser. It is separate from your Android account."}
          </p>
          <Button
            variant="outline"
            disabled={s.busy}
            onClick={() => void s.perform(s.refresh)}
          >
            <RefreshCw size={16} /> Refresh account
          </Button>
          <p className="help-note">
            {s.profile?.role === "USER" ? "Quick Exit does not clear browser history or prevent screen recording." : "Keep access to your account secure."}
          </p>
        </section>
      </div>
      <div className="settings-row settings-row-forms">
        <section className="panel" data-walkthrough-id="settings-password">
        <h2>Account password</h2>
        <Form
          onSubmit={async (data, form) => {
            await s.perform(async () => {
              const next = String(data.get("next"));
              if (!validPassword(next) || next !== data.get("confirmation")) {
                shakeNamedFields(form, ["next", "confirmation"]);
                throw new Error(
                  "Use matching 8–24 character passwords with a letter, number, and special character.",
                );
              }
              if (!passwordExcludesUsername(next, p.username)) {
                shakeNamedFields(form, ["next", "confirmation"]);
                throw new Error("Your new password must not contain your username.");
              }
              try {
                await accounts.changePassword(String(data.get("current")), next);
              } catch (failure) {
                shakeNamedFields(form, ["current"]);
                throw failure;
              }
              await s.record("settings", newEvent("Changed account password"));
              s.clearMessage();
              setNotice("Password updated.");
            });
          }}
        >
          <Field
            label="Current password"
            name="current"
            type="password"
            autoComplete="current-password"
            required
          />
          <Field
            label="New password"
            name="next"
            type="password"
            autoComplete="new-password"
            required
            maxLength={24}
          />
          <Field
            label="Confirm new password"
            name="confirmation"
            type="password"
            autoComplete="new-password"
            required
            maxLength={24}
          />
          <Button type="submit" disabled={s.busy}>
            Change password
          </Button>
        </Form>
      </section>
      {p.role === "USER" && (
          <section className="panel" data-walkthrough-id="settings-browser-pin">
            <h2>Browser PIN</h2>
            <Form
              onSubmit={async (data, form) => {
                await s.perform(async () => {
                  const next = String(data.get("next"));
                  if (!validPin(next) || next !== data.get("confirmation")) {
                    shakeNamedFields(form, ["next", "confirmation"]);
                    throw new Error("Enter matching PINs with 4–6 digits.");
                  }
                  try {
                    await accounts.changePin(
                      String(data.get("current")),
                      next,
                      p,
                    );
                  } catch (failure) {
                    shakeNamedFields(form, ["current"]);
                    throw failure;
                  }
                  await s.record("settings", newEvent("Changed browser PIN"));
                  setNotice("Browser PIN updated.");
                });
              }}
            >
              <Field
                label="Current PIN"
                name="current"
                type="password"
                inputMode="numeric"
                required
                maxLength={6}
              />
              <Field
                label="New PIN"
                name="next"
                type="password"
                inputMode="numeric"
                pattern="[0-9]{4,6}"
                required
                maxLength={6}
              />
              <Field
                label="Confirm new PIN"
                name="confirmation"
                type="password"
                inputMode="numeric"
                pattern="[0-9]{4,6}"
                required
                maxLength={6}
              />
              <Button type="submit" disabled={s.busy}>
                Change PIN
              </Button>
            </Form>
          </section>
      )}
      </div>
      <div className="settings-row settings-row-access">
        <section className="panel" data-walkthrough-id="settings-entry-link">
          <h2>Personal entry link</h2>
          <p>
            Your link opens an entry gate. A password or enrolled-browser PIN is
            still required.
          </p>
          {link && (
            <Field label="Personal entry link" value={link} readOnly />
          )}
          <div className="toolbar-actions">
            {link && (
              <Button
                variant="outline"
                onClick={() =>
                  void navigator.clipboard
                    .writeText(link)
                    .then(() => setCopied(true))
                    .catch(() => {})
                }
              >
                <Copy size={16} />
                {copied ? "Copied" : "Copy link"}
              </Button>
            )}
            <Button variant="quiet" onClick={() => setConfirmRotation(true)}>
              <RefreshCw size={16} /> Create a replacement link
            </Button>
          </div>
        </section>
        <PasswordRecoveryCard onNotice={setNotice} />
        {p.role === "USER" && (
          <section className="panel" data-walkthrough-id="settings-android-trigger">
            <h2>Android cover trigger</h2>
            <p>
              Change the phrase that opens the private entry prompt on Android. The web uses your personal link.
            </p>
            <Form
              onSubmit={async (data, form) => {
                await s.perform(async () => {
                  const value = String(data.get("trigger"));
                  if (value.trim().length < 3 || value.trim().length > 64) {
                    shakeNamedFields(form, ["trigger"]);
                    throw new Error("Choose 3–64 characters.");
                  }
                  try {
                    await s.saveProfile(
                      { ...p, triggerHash: await triggerHash(value) },
                      "Updated private entry trigger",
                    );
                  } catch (failure) {
                    shakeNamedFields(form, ["trigger"]);
                    throw failure;
                  }
                  setNotice("Cover trigger updated.");
                });
              }}
            >
              <Field
                label="New trigger phrase"
                name="trigger"
                type="password"
                minLength={3}
                maxLength={64}
                required
                autoComplete="off"
              />
              <Button type="submit" disabled={s.busy}>
                Save trigger
              </Button>
            </Form>
          </section>
        )}
      </div>
      {confirmRotation && (
        <Modal
          title="Replace your personal link?"
          nonModal={wtOpened}
          onClose={() => { setConfirmRotation(false); setWtOpened(false); }}
        >
          <p>
            Your previous link will stop working. Save the replacement before
            you leave.
          </p>
          <div className="modal-actions">
            <Button
              disabled={s.busy}
              onClick={() =>
                void s.perform(async () => {
                  setLink(await issueEntryLink(accounts.identity!.uid));
                  setConfirmRotation(false);
                  setNotice("Replacement personal link created.");
                })
              }
            >
              Create replacement
            </Button>
            <Button variant="quiet" onClick={() => setConfirmRotation(false)}>
              Keep current link
            </Button>
          </div>
        </Modal>
      )}
    </div>
  );
}

