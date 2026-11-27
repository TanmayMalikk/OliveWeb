export interface PreparedRecoveryChange {
  commit(): Promise<void>;
  abort(): Promise<void>;
}

export const RECOVERY_PENDING_MESSAGE = "Your account password changed, but recovery finalization is pending. Keep the new password. Unlock encrypted access with it to finish synchronization.";
export const PASSWORD_UPDATE_UNCERTAIN_MESSAGE = "The password update could not be confirmed. Keep both passwords until you can sign in again. If the new password works, use it to unlock encrypted access and finish recovery synchronization.";

/** Coordinates two services without discarding a recovery stage after an ambiguous network write. */
export async function changePasswordWithRecovery({ prepare, changeSignInPassword, saveLocalPassword }: {
  prepare(): Promise<PreparedRecoveryChange>;
  changeSignInPassword(): Promise<void>;
  saveLocalPassword(): Promise<void>;
}): Promise<void> {
  const prepared = await prepare();
  try {
    await changeSignInPassword();
  } catch (error) {
    const code = (error as {code?: string})?.code;
    const rejected = code && ["auth/weak-password", "auth/password-does-not-meet-requirements",
      "auth/invalid-password", "auth/wrong-password", "auth/invalid-credential", "auth/requires-recent-login",
      "auth/user-disabled", "auth/user-not-found", "auth/invalid-user-token", "auth/user-token-expired",
      "auth/operation-not-allowed"].includes(code);
    if (rejected) {
      await prepared.abort().catch(() => {});
      throw error;
    }
    throw new Error(PASSWORD_UPDATE_UNCERTAIN_MESSAGE);
  }
  let recoveryPending = false;
  try {
    await prepared.commit();
  } catch {
    // Finalization is idempotent, including a retry after the first response was lost.
    try { await prepared.commit(); } catch { recoveryPending = true; }
  }
  try {
    await saveLocalPassword();
  } catch {
    throw new Error(recoveryPending ? RECOVERY_PENDING_MESSAGE :
      "Your account password changed, but this browser could not refresh its local sign-in data. Sign in again with the new password.");
  }
  if (recoveryPending) throw new Error(RECOVERY_PENDING_MESSAGE);
}
