// Safe-app users: provides staff requests, support directories, and browser location.
import { FadedMap } from "../FadedMap";
import { useEffect, useState } from "react";
import {
  HeartHandshake,
  LocateFixed,
  MapPin,
  RefreshCw,
  Upload,
} from "lucide-react";
import { Button, Empty } from "../../../components/SharedComponents";
import {
  accounts,
  cloudMode,
  firebase,
} from "../../../services/AccountService";
import { useSession } from "../../../session/SessionProvider";
import {
  listBrowserDocuments,
  observeBrowserDocuments,
  openBrowserDocument,
  uploadBrowserDocument,
  setBrowserDocumentEvidence,
  type BrowserDocument,
} from "../../../services/MediaService";
import {
  prepareSupportTickets,
  subscribeConversations,
} from "../../../services/MessagingService";
import { SafeMediaViewer } from "./SafeMediaViewer";
import { BlurredDocumentPreview } from "../../../components/BlurredDocumentPreview";

// Sends a signed-in support request to the protected Cloud Function.
async function callable<T>(name: string, data: unknown): Promise<T> {
  if (!cloudMode || !accounts.identity)
    throw new Error("Sign in to your shared account first.");
  const { functions } = await firebase();
  const { httpsCallable } = await import("firebase/functions");
  return (await httpsCallable(functions, name)(data)).data as T;
}

// Lets a user request, monitor, or cancel a staff support ticket.
export function StaffHelpPage() {
  const session = useSession();
  const [ticket, setTicket] = useState<{
    requested: boolean;
    staffName?: string;
    conversationId?: string;
    ticketNumber?: number;
  } | null>(null);

  useEffect(() => {
    const identity = accounts.identity;
    if (!cloudMode || !identity) return;
    let active = true;
    let stop: (() => void) | undefined;
    void prepareSupportTickets()
      .then(() => {
        if (!active) return undefined;
        return subscribeConversations(
          identity.uid,
          (conversations) => {
            if (!active) return;
            const openSupport = conversations.find(
              (c) => c.type === "SUPPORT" && !c.closedAt && c.supportOrigin !== "PLAN_CONSULT",
            );
            if (openSupport) {
              setTicket({
                requested: true,
                conversationId: openSupport.id,
                ticketNumber: openSupport.ticketNumber,
                staffName: openSupport.staffUid
                  ? openSupport.participantUsernames[openSupport.staffUid] || "Olive Staff"
                  : undefined,
              });
            }
          },
          () => undefined,
        );
      })
      .then((cleanup) => {
        if (!cleanup) return;
        if (active) stop = cleanup;
        else cleanup();
      })
      .catch(() => undefined);
    return () => {
      active = false;
      stop?.();
    };
  }, []);

  return (
    <section className="panel safe-feature-page feature-banner staff-help-banner">
      <div className="feature-banner-copy">
        <span className="feature-icon-badge" aria-hidden="true">
          <HeartHandshake size={20} />
        </span>
        <div>
          <h2>{ticket?.requested && ticket.ticketNumber !== undefined
            ? `Support Ticket #${ticket.ticketNumber}` : "Request help from staff"}</h2>
          <p>
            This opens a private support ticket. It does not share your safety plan.
          </p>
        </div>
      </div>
      {ticket?.requested ? (
        <div className="status-banner">
          <strong>
            {ticket.staffName
              ? "Olive Staff is assigned."
              : "Looking for an available staff member…"}
          </strong>
          <div className="toolbar-actions">
            <Button variant="outline" onClick={() => {
              if (ticket.conversationId && accounts.identity) {
                session.setRequestedConversation({ id: ticket.conversationId, uid: accounts.identity.uid });
              }
              session.setPage("Messages");
            }}>
              {ticket.ticketNumber !== undefined ? `Support Ticket #${ticket.ticketNumber}` : "Open support ticket"}
            </Button>
            <Button
              variant="quiet"
              onClick={() =>
                void session.perform(async () => {
                  const result = await callable<{ ticket: typeof ticket }>(
                    "staffSupportRequest",
                    { action: "stop", conversationId: ticket.conversationId },
                  );
                  setTicket(result.ticket);
                })
              }
            >
              Cancel request
            </Button>
          </div>
        </div>
      ) : (
        <Button
          disabled={session.busy}
          onClick={() =>
            void session.perform(async () => {
              const result = await callable<{ ticket: typeof ticket }>(
                "staffSupportRequest",
                { action: "request" },
              );
              setTicket(result.ticket);
            })
          }
        >
          Request help from staff
        </Button>
      )}
    </section>
  );
}

type Position = { latitude: number; longitude: number; accuracy: number };
// Shows the account's saved places and the browser's current location.
export function LocationPage() {
  const [position, setPosition] = useState<Position | null>(null);
  const [locating, setLocating] = useState(false);
  const [error, setError] = useState("");
  // Asks the browser for a fresh GPS reading and displays its accuracy.
  const locate = () => {
    setError("");
    if (typeof navigator === "undefined" || !navigator.geolocation) {
      setError("Location services are not available in this browser.");
      return;
    }
    setLocating(true);
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => {
        setLocating(false);
        setPosition({
          latitude: coords.latitude,
          longitude: coords.longitude,
          accuracy: coords.accuracy,
        });
      },
      () => {
        setLocating(false);
        setError(
          "Location is unavailable. Check this site's location permission.",
        );
      },
      { enableHighAccuracy: true, timeout: 15000, maximumAge: 5000 },
    );
  };
  useEffect(locate, []);
  return (
    <section className="safe-feature-page">
      <div className="panel feature-banner">
        <div className="feature-banner-copy">
          <span className="feature-icon-badge" aria-hidden="true">
            <MapPin size={20} />
          </span>
          <div>
            <h2>Your current location</h2>
            <p>
              The browser requests location only while this page is open. Android
              remains responsible for background live sharing and navigation.
            </p>
          </div>
        </div>
        <Button onClick={locate} disabled={locating}>
          <LocateFixed size={17} /> {locating ? "Updating location…" : "Update location"}
        </Button>
        {error && (
          <p role="alert" className="form-error full">
            {error}
          </p>
        )}
      </div>
      {position ? (
        <div className="panel safe-map">
          <FadedMap className="current-location-map" label="Current location map" current={position} />
          <p className="safe-map-meta">
            <MapPin size={16} /> Accuracy about {Math.round(position.accuracy)}{" "}
            m · {position.latitude.toFixed(4)}, {position.longitude.toFixed(4)}
          </p>
        </div>
      ) : (
        <Empty title={error ? "Location paused." : locating ? "Finding your location…" : "Waiting for location."}>
          {error
            ? "Grant location access in your browser settings, then select Update location."
            : "Allow location access to show your position."}
        </Empty>
      )}
    </section>
  );
}

// Lists encrypted account files and opens them in the safe document viewer.
export function DocumentsPage() {
  const session = useSession();
  const [documents, setDocuments] = useState<BrowserDocument[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [uploadProgress, setUploadProgress] = useState<number | null>(null);
  const [viewerDocument, setViewerDocument] = useState<BrowserDocument | null>(null);
  const [viewerUrl, setViewerUrl] = useState("");
  useEffect(() => {
    if (!viewerUrl) return;
    return () => URL.revokeObjectURL(viewerUrl);
  }, [viewerUrl]);
  // Reloads live-location details while this web map page is open.
  const refresh = async () => {
    const identity = accounts.identity;
    if (!identity) return;
    setLoading(true);
    setError("");
    try {
      setDocuments(await listBrowserDocuments(identity));
    } catch (failure) {
      setError(
        failure instanceof Error
          ? failure.message
          : "Unable to load encrypted documents.",
      );
    } finally {
      setLoading(false);
    }
  };
  useEffect(() => {
    const identity = accounts.identity;
    if (!identity) return;
    let active = true;
    let stop: (() => void) | undefined;
    void observeBrowserDocuments(
      identity,
      (value) => {
        if (!active) return;
        setDocuments(value);
        setLoading(false);
      },
      (failure) => {
        if (!active) return;
        setError(failure.message);
        setLoading(false);
      },
    ).then((cleanup) => {
      if (active) stop = cleanup;
      else cleanup();
    }).catch((failure) => {
      if (active) {
        setError(failure instanceof Error ? failure.message : "Unable to watch encrypted documents.");
        setLoading(false);
      }
    });
    return () => {
      active = false;
      stop?.();
    };
  }, []);
  // Opens a decrypted file inside this safe-app page, keeping the user in the account.
  const open = (document: BrowserDocument) =>
    void session.perform(async () => {
      const url = await openBrowserDocument(document);
      setViewerDocument(document);
      setViewerUrl(url);
    });
  return (
    <section className="safe-feature-page">
      <div className="panel documents-heading feature-banner">
        <div className="feature-banner-copy">
          <span className="feature-icon-badge" aria-hidden="true">
            <Upload size={20} />
          </span>
          <div>
            <h2>Encrypted documents</h2>
            <p>
              Files stay encrypted in cloud storage and open for the signed-in
              account on phone or web.
            </p>
          </div>
        </div>
        <div className="toolbar-actions" data-walkthrough-id="documents-upload">
          <Button
            variant="outline"
            onClick={() => void refresh()}
            disabled={loading}
          >
            <RefreshCw size={16} /> Refresh
          </Button>
          <label className="button outline">
            <Upload size={16} /> Upload a file
            <input
              className="sr-only"
              type="file"
              disabled={session.busy}
              onChange={(event) => {
                const file = event.target.files?.[0];
                if (!file) return;
                event.target.value = "";
                void session.perform(async () => {
                  try {
                    if (!accounts.identity)
                      throw new Error("Sign in again before uploading files.");
                    setError("");
                    setUploadProgress(0);
                    await uploadBrowserDocument(
                      file,
                      accounts.identity,
                      setUploadProgress,
                    );
                    await refresh();
                  } catch (failure) {
                    setError(
                      failure instanceof Error
                        ? failure.message
                        : "Unable to upload this file.",
                    );
                  } finally {
                    setUploadProgress(null);
                  }
                });
              }}
            />
          </label>
        </div>
      </div>
      {error && (
        <p className="form-error" role="alert">
          {error}
        </p>
      )}
      {uploadProgress !== null && (
        <div className="panel" role="status">
          <p>Encrypting and saving: {Math.round(uploadProgress * 100)}%</p>
          <progress
            className="progress-bar"
            max={100}
            value={Math.round(uploadProgress * 100)}
          />
        </div>
      )}
      {loading ? (
        <Empty title="Loading documents…">
          Checking your account’s encrypted files.
        </Empty>
      ) : documents.length === 0 ? (
        <Empty title="No documents yet.">
          Upload a document from the Android app and it will appear here.
        </Empty>
      ) : (
        <div className="document-grid">
          {documents.map((document) => (
            <article className="panel browser-document" key={document.id}>
              <button
                type="button"
                className="browser-document-preview-button"
                disabled={!document.approved || session.busy}
                onClick={() => open(document)}
                aria-label={`Preview ${document.name}`}
              >
                <BlurredDocumentPreview
                  document={document}
                  identity={accounts.identity}
                  showEvidenceBadge
                />
              </button>
              <div className="browser-document-info">
                <h3>{document.name}</h3>
                <p>
                  {document.approved
                    ? "Ready to open securely on this device."
                    : document.approvalMessage}
                </p>
              </div>
              <label className="document-evidence-toggle">
                <input
                  type="checkbox"
                  checked={document.evidence}
                  disabled={document.ownerUid !== accounts.identity?.uid || session.busy}
                  onChange={(event) => {
                    const evidence = event.target.checked;
                    void session.perform(async () => {
                      await setBrowserDocumentEvidence(document.id, evidence);
                      setDocuments((current) => current.map((item) =>
                        item.id === document.id ? { ...item, evidence } : item,
                      ));
                    });
                  }}
                />
                Evidence
              </label>
              <Button
                variant={document.approved ? "primary" : "outline"}
                disabled={!document.approved || session.busy}
                onClick={() => open(document)}
              >
                {document.approved ? "Open document" : "Unavailable on this device"}
              </Button>
            </article>
          ))}
        </div>
      )}
      {viewerDocument && viewerUrl && (
        <SafeMediaViewer
          document={viewerDocument}
          url={viewerUrl}
          onClose={() => {
            setViewerDocument(null);
            setViewerUrl("");
          }}
        />
      )}
    </section>
  );
}
