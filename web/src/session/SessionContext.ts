// Signed-in users: defines the React session state shared by signed-in pages.
import { createContext, useContext } from "react";
import type {
  Category,
  Enrollment,
  Entry,
  Event,
  History,
  Page,
  Profile,
  Role,
} from "../domain/DomainModels";

export type SessionPhase =
  | "public"
  | "setup"
  | "link"
  | "pin"
  | "safe"
  | "portal";

export type SessionValue = {
  path: string;
  go: (path: string) => void;
  phase: SessionPhase;
  personalLink: string;
  hasEntryToken: boolean;
  profile: Profile | null;
  history: History;
  enrollment: Enrollment | null;
  page: Page;
  setPage: (page: Page) => void;
  requestedConversation: { id: string; uid: string } | null;
  setRequestedConversation: (conversation: { id: string; uid: string } | null) => void;
  busy: boolean;
  message: string;
  clearMessage: () => void;
  perform: (work: () => Promise<void>) => Promise<void>;
  authenticate: (
    username: string,
    password: string,
    role: Role,
    create: boolean,
  ) => Promise<void>;
  completeSetup: (profile: Profile, pin: string) => Promise<void>;
  beginEntry: () => Promise<void>;
  quickExit: () => void;
  unlock: (pin: string) => Promise<void>;
  recoverEncryptedAccess: (password: string, verifyCurrentPassword?: boolean) => Promise<void>;
  enablePasswordRecovery: (password: string) => Promise<void>;
  refreshPasswordRecoveryStatus: () => Promise<void>;
  hasEncryptedAccess: boolean;
  passwordRecoveryEnrolled: boolean | null;
  passwordRecoveryKeysetExists: boolean;
  saveProfile: (profile: Profile, action?: string) => Promise<void>;
  saveEntry: (entry: Entry) => Promise<void>;
  record: (category: Category, event: Event | Entry) => Promise<void>;
  refresh: () => Promise<void>;
  signOut: () => Promise<void>;
  idleSeconds: number | null;
  idleTimeoutSeconds: number;
  setIdleTimeoutSeconds: (seconds: number) => Promise<void>;
  noteInteraction: () => void;
  cloudMode: boolean;
  onboardingProfile: Profile | null;
};

export const SessionContext = createContext<SessionValue | null>(null);

// Gives each screen the active account session and stops use outside the provider.
export const useSession = () => {
  const value = useContext(SessionContext);
  if (!value) throw new Error("Missing session");
  return value;
};
