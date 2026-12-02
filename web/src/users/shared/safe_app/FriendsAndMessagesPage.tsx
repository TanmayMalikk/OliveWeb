import { FriendInviteControls } from "./FriendInviteControls";
// All safe-app roles: shows friends and direct messages in the web safe app.
import { useEffect, useId, useRef, useState } from "react";
import {
  ArrowLeft,
  FileLock2,
  FileText,
  MapPin,
  MessageCircle,
  Send,
  ShieldCheck,
} from "lucide-react";
import { Button, Empty, Form, Modal } from "../../../components/SharedComponents";
import { useSession } from "../../../session/SessionProvider";
import { accounts, cloudMode } from "../../../services/AccountService";
import * as messaging from "../../../services/MessagingService";
import {
  listBrowserDocuments,
  loadBrowserDocumentById,
  openBrowserDocument,
  type BrowserDocument,
} from "../../../services/MediaService";
import { loadSharedPrivateEntry } from "../../../services/SharedPrivateEntryService";
import type { Entry } from "../../../domain/DomainModels";
import { VoiceMessageBubble, VoiceMessageComposer } from "./VoiceMessages";
import { SafeMediaViewer } from "./SafeMediaViewer";
import {
  BlurredDocumentPreview,
  NoteAttachmentPreviewGrid,
} from "../../../components/BlurredDocumentPreview";
import { sharedMessage } from "./SharedMessageContent";
import { useChatDeviceKey, useChatTimeline, useMembershipHistory } from "../useChatTimeline";
import { useWalkthroughAction } from "./WalkthroughCoachmark";
import type {
  Friend,
  Request,
  Message,
  Conversation,
} from "../../../services/MessagingService";

const chatTabs = [
  { id: "dms", label: "DMs" },
  { id: "tickets", label: "Ticket chats" },
] as const;
type ChatTab = (typeof chatTabs)[number]["id"];

export default function Messages() {
  const session = useSession();
  const [social, setSocial] = useState<{
    friends: Friend[];
    incoming: Request[];
    outgoing: Request[];
  }>({ friends: [], incoming: [], outgoing: [] });
  const [conversation, setConversation] = useState<Conversation | null>(null);
  const [chatTab, setChatTab] = useState<ChatTab>("dms");
  const wt = useWalkthroughAction();
  useEffect(() => {
    if (wt.action === "messages_tab_dms" || wt.action === "messages_open_invite") {
      setConversation(null);
      setChatTab("dms");
    } else if (wt.action === "messages_tab_tickets") {
      setConversation(null);
      setChatTab("tickets");
    }
  }, [wt.stepId, wt.action]);
  const tabsId = useId();
  const tabButtons = useRef<Partial<Record<ChatTab, HTMLButtonElement>>>({});
  const [conversations, setConversations] = useState<Conversation[]>([]);
  const [rows, setRows] = useState<Message[]>([]);

  const [feedback, setFeedback] = useState("");
  const [draft, setDraft] = useState("");
  const roomScope = conversation ? JSON.stringify([
    accounts.identity?.uid, conversation.id, conversation.participantIds,
  ]) : "";
  const [room, setRoom] = useState<{ scope: string; key: CryptoKey } | null>(null);
  const roomKey = room?.scope === roomScope ? room.key : null;
  const [viewerDocument, setViewerDocument] = useState<BrowserDocument | null>(null);
  const [viewerUrl, setViewerUrl] = useState("");
  const [viewerEntry, setViewerEntry] = useState<Entry | null>(null);
  const messageEnd = useRef<HTMLDivElement>(null);
  const identity = accounts.identity;
  const deviceKeyAvailable = useChatDeviceKey(conversation?.id, identity?.uid);
  const timeline = useChatTimeline(conversation?.id, identity?.uid, rows);
  const [managingTicket, setManagingTicket] = useState<string>();
  const [removingTicketFriend, setRemovingTicketFriend] = useState(false);
  const ownsOpenTicket = conversation?.type === "SUPPORT" && !conversation.closedAt &&
    (identity?.role === "USER" || identity?.role === "SAFE_CONTACT") && identity.uid === conversation.ownerUid;
  const isManagingTicket = ownsOpenTicket && managingTicket === conversation?.id;
  const ticketHistory = useMembershipHistory(isManagingTicket ? conversation?.id : undefined, identity?.uid, identity?.uid);
  const latestChanges = new Map(
    [...ticketHistory].sort((a, b) => a.createdAt - b.createdAt).map((event) => [event.participantUid, event]),
  );
  const removableFriends = [...latestChanges.values()].filter((event) =>
    event.action === "ADDED" && conversation?.participantIds.includes(event.participantUid) &&
    ![identity?.uid, conversation.staffUid, conversation.adminUid].includes(event.participantUid));
  useEffect(() => {
    const requested = session.requestedConversation;
    if (!requested || requested.uid !== identity?.uid) return;
    const ticket = conversations.find((item) => item.id === requested.id);
    if (!ticket) return;
    setChatTab(ticket.type === "SUPPORT" ? "tickets" : "dms");
    setConversation(ticket);
    session.setRequestedConversation(null);
  }, [conversations, identity?.uid, session.requestedConversation, session.setRequestedConversation]);
  useEffect(() => {
    messageEnd.current?.scrollIntoView({ block: "end" });
  }, [timeline, conversation?.id]);
  useEffect(() => {
    if (!viewerUrl) return;
    return () => URL.revokeObjectURL(viewerUrl);
  }, [viewerUrl]);
  // Restart secure-message listeners when the signed-in account changes.
  useEffect(() => {
    if (!cloudMode || !identity) return;
    let active = true;
    const stops: (() => void)[] = [];
    void messaging
      .register(identity)
      .then(() => messaging.prepareSupportTickets())
      .then(() =>
        messaging.subscribeSocial(
          identity.uid,
          (value) => {
            if (active) setSocial(value);
          },
          (error) => {
            if (active) setFeedback(error.message);
          },
        ),
      )
      .then((cleanup) => {
        if (!active) cleanup();
        else stops.push(cleanup);
      })
      .catch(() => {
        if (active)
          setFeedback(
            "Unable to connect. Sign in again to reconnect to messaging.",
          );
      });
    void messaging.subscribeConversations(
      identity.uid,
      (value) => {
        if (!active) return;
        setConversations(value);
        setConversation((current) => value.find((item) => item.id === current?.id) ?? null);
      },
      (error) => { if (active) setFeedback(error.message); },
    ).then((cleanup) => {
      if (!active) cleanup(); else stops.push(cleanup);
    });
    return () => {
      active = false;
      stops.forEach((stop) => stop());
    };
  }, [identity?.uid]);
  // Close every Firebase listener when the messaging page leaves.
  useEffect(() => {
    setRows([]);
    setDraft("");
    setRoom(null);
    setViewerDocument(null);
    setViewerUrl("");
    setViewerEntry(null);
    if (!conversation || !identity || conversation.participantIds.length < 2) return;
    let active = true;
    let stop: (() => void) | undefined;
    void messaging
      .roomKey(conversation.id, identity, conversation)
      .then((key) => {
        if (!active) return undefined;
        setRoom({ scope: roomScope, key });
        return messaging.subscribeMessages(
          conversation.id,
          key,
          (value) => {
            if (active) setRows(value);
          },
          (error) => {
            if (active) setFeedback(error.message);
          },
        );
      })
      .then((cleanup) => {
        if (!cleanup) return;
        if (!active) cleanup();
        else stop = cleanup;
      })
      .catch((error) => {
        if (active)
          setFeedback(
            error instanceof Error
              ? error.message
              : "Unable to open secure messages.",
          );
      });
    return () => {
      active = false;
      stop?.();
    };
  }, [roomScope, deviceKeyAvailable]);
  if (!cloudMode)
    return (
      <section className="panel compact-empty-card">
        <Empty
          title="Your conversations, connected."
          action={<span className="mode-pill">Browser-only account</span>}
        >
          Live messaging needs a Firebase-connected account. Local accounts stay
          in this browser and cannot contact other people.
        </Empty>
      </section>
    );
  if (!identity) return null;
  // Runs a messaging request through the shared busy and error handling.
  const action = (work: () => Promise<void>) => session.perform(work);
  // Opens a shared encrypted file with the same in-app viewer used by the Documents page.
  const openMedia = (id: string, preloaded?: BrowserDocument) =>
    void action(async () => {
      const document =
        preloaded ??
        await loadBrowserDocumentById(identity, id).catch(() => null) ??
        (await listBrowserDocuments(identity)).find((item) => item.id === id);
      if (!document)
        throw new Error("This shared file is not available to this account.");
      const url = await openBrowserDocument(document);
      setViewerDocument(document);
      setViewerUrl(url);
    });
  // Opens an incident or note owned by this account or shared through Firestore `privateEntries`.
  const openEntry = (id: string) => {
    const localEntry = session.history.private_entries.find((item) => item.id === id);
    if (localEntry) {
      setViewerEntry(localEntry);
      return;
    }
    void action(async () => {
      const sharedEntry = await loadSharedPrivateEntry(id, identity);
      if (sharedEntry) setViewerEntry(sharedEntry);
      else
        setFeedback(
          "This protected record could not be opened on this device yet.",
        );
    });
  };
  const tabConversations = conversations.filter((item) => (item.type === "SUPPORT") === (chatTab === "tickets"));
  const activeConversations = tabConversations.filter((item) => !item.closedAt);
  const archivedConversations = tabConversations.filter((item) => item.closedAt);
  function selectTab(tab: ChatTab) {
    if (tab !== chatTab) setConversation(null);
    setChatTab(tab);
  }
  return (
    <div className={`messages-layout ${conversation ? "chat-open" : ""}`}>
      <aside className="conversation-sidebar">
        <h2>People you trust.</h2>
        <div className="message-tabs" role="tablist" aria-label="Chat type">
          {chatTabs.map(({ id, label }) => (
            <button
              key={id}
              ref={(node) => { if (node) tabButtons.current[id] = node; }}
              id={`${tabsId}-${id}`}
              type="button"
              role="tab"
              aria-selected={chatTab === id}
              aria-controls={`${tabsId}-${id}-panel`}
              tabIndex={chatTab === id ? 0 : -1}
              onClick={() => selectTab(id)}
              onKeyDown={(event) => {
                const target = event.key === "Home" ? "dms" : event.key === "End" ? "tickets"
                  : event.key === "ArrowLeft" || event.key === "ArrowRight"
                    ? id === "dms" ? "tickets" : "dms"
                    : null;
                if (!target) return;
                event.preventDefault();
                selectTab(target);
                tabButtons.current[target]?.focus();
              }}
            >
              {label}
            </button>
          ))}
        </div>
        {chatTabs.filter(({ id }) => id !== chatTab).map(({ id }) => (
          <div key={id} role="tabpanel" id={`${tabsId}-${id}-panel`} aria-labelledby={`${tabsId}-${id}`} hidden />
        ))}
        <div role="tabpanel" id={`${tabsId}-${chatTab}-panel`} aria-labelledby={`${tabsId}-${chatTab}`} tabIndex={0}>
          {chatTab === "dms" && <>
            <FriendInviteControls />
            {social.incoming.length > 0 && <h3>Friend requests</h3>}
            {social.incoming.map((request) => (
              <div className="request-row" key={request.id}>
                <strong>@{request.senderUsername}</strong>
                <div>
                  <Button
                    variant="quiet"
                    onClick={() =>
                      void action(() => messaging.acceptRequest(identity, request))
                    }
                  >
                    Accept
                  </Button>
                  <Button
                    variant="quiet"
                    onClick={() =>
                      void action(() => messaging.dismissRequest(request))
                    }
                  >
                    Decline
                  </Button>
                </div>
              </div>
            ))}
            {social.outgoing.map((request) => (
              <div className="request-row" key={request.id}>
                <span>
                  @{request.recipientUsername}
                  <small> Request pending</small>
                </span>
                <Button
                  variant="quiet"
                  onClick={() =>
                    void action(() => messaging.dismissRequest(request))
                  }
                >
                  Cancel
                </Button>
              </div>
            ))}
          </>}
          <div className="conversation-list">
            {activeConversations.map((item) => (
              <button
                key={item.id}
                className={`friend-row ${item.type === "SUPPORT" ? "support-chat-row" : ""} ${conversation?.id === item.id ? "selected" : ""}`}
                onClick={() => setConversation(item)}
              >
                <span className="avatar">{item.type === "SUPPORT" ? "O" : messaging.conversationName(item, identity)[0]?.toUpperCase()}</span>
                <span>
                  {item.type !== "SUPPORT" && "@"}{messaging.conversationName(item, identity)}
                  <small>{item.lastMessage || "New conversation"}</small>
                </span>
                <MessageCircle size={17} />
              </button>
            ))}
            {archivedConversations.length > 0 && <h3>Archived chats</h3>}
            {archivedConversations.map((item) => (
              <button key={item.id} className={`friend-row ${conversation?.id === item.id ? "selected" : ""}`}
                onClick={() => setConversation(item)}>
                <span className="avatar">{item.type === "SUPPORT" ? "O" : messaging.conversationName(item, identity)[0]?.toUpperCase()}</span>
                <span>{messaging.conversationName(item, identity)}<small>Archived conversation</small></span>
                <MessageCircle size={17} />
              </button>
            ))}
            {!tabConversations.length && (
              <p className="help-note">
                {chatTab === "tickets" ? "No ticket chats yet." : "Find a username and accept a friend request to start a conversation."}
              </p>
            )}
          </div>
        </div>
      </aside>
      <section className="chat-panel">
        {conversation ? (
          <>
            <header className="chat-heading">
              <button
                className="icon-button"
                onClick={() => setConversation(null)}
                aria-label="Back to conversations"
              >
                <ArrowLeft size={18} />
              </button>
              <div className="chat-heading-title">
                <small>{conversation.type === "SUPPORT" ? "Support conversation" : "Direct message"}</small>
                <h2>{messaging.conversationName(conversation, identity)}</h2>
              </div>
              {ownsOpenTicket && (
                <Button type="button" variant="outline" className="chat-heading-action"
                  onClick={() => setManagingTicket(isManagingTicket ? undefined : conversation.id)}>
                  {isManagingTicket ? "Hide added friends" : "Manage added friends"}
                </Button>
              )}
            </header>
            {isManagingTicket && (
              <div className="organization-ticket-actions" aria-label="Friends added to this ticket">
                {removableFriends.length === 0 && <p className="help-note">No added friends to remove.</p>}
                {removableFriends.map((event) => (
                  <Button key={event.participantUid} type="button" variant="outline" disabled={removingTicketFriend}
                    onClick={async () => {
                      setRemovingTicketFriend(true);
                      setFeedback("");
                      try {
                        await messaging.removeTicketFriend(conversation.id, event.participantUid);
                      } catch (error) {
                        setFeedback(error instanceof Error ? error.message : "Could not remove this friend.");
                      } finally {
                        setRemovingTicketFriend(false);
                      }
                    }}>
                    Remove {event.participantName || "friend"}
                  </Button>
                ))}
              </div>
            )}
            <div
              className="chat-messages"
              aria-label="Conversation messages"
              role="log"
              aria-live="polite"
            >
              {timeline.map((item) => {
                if (item.kind === "membership") return (
                  <p key={`membership-${item.event.id}`} className="chat-membership-event">
                    {messaging.membershipEventText(conversation, item.event, identity.role)}
                  </p>
                );
                const { message } = item;
                const shared = !message.deleted ? sharedMessage(message.body) : null;
                const icon = shared?.kind === "media" ? <FileLock2 />
                  : shared?.kind === "incident" ? <ShieldCheck />
                    : shared?.kind === "location" ? <MapPin /> : <FileText />;
                return (
                  <article
                    key={message.id}
                    className={`chat-bubble ${message.senderUid === identity.uid ? "own" : ""}`}
                  >
                    <small>{messaging.chatSenderName(conversation, message, identity.role)}</small>
                    {shared?.kind === "voice" ? (
                      <VoiceMessageBubble key={identity.uid + shared.id} mediaId={shared.id} identity={identity} />
                    ) : shared ? (
                      <button
                        type="button"
                        className={`shared-message-card ${shared.kind === "media" ? "with-preview" : ""}`}
                        onClick={() => {
                          if (shared.kind === "media") openMedia(shared.id);
                          else if (shared.kind === "incident" || shared.kind === "note") openEntry(shared.id);
                          else if (shared.kind === "safety-plan") session.setPage("SafetyPlan");
                          else session.setPage("Location");
                        }}
                      >
                        {shared.kind === "media" && (
                          <BlurredDocumentPreview
                            documentId={shared.id}
                            identity={identity}
                            className="shared-message-preview"
                          />
                        )}
                        <div className="shared-message-row">
                          {icon}
                          <span>
                            <small>{shared.kind.replace("-", " ")}</small>
                            <strong>{shared.title}</strong>
                            <span>Open securely</span>
                          </span>
                        </div>
                        {(shared.kind === "note" || shared.kind === "incident") && (() => {
                          const linked = session.history.private_entries.find((e) => e.id === shared.id);
                          return linked?.attachmentIds?.length ? (
                            <NoteAttachmentPreviewGrid
                              attachmentIds={linked.attachmentIds}
                              identity={identity}
                              compact
                            />
                          ) : null;
                        })()}
                      </button>
                    ) : (
                      <p>{message.deleted ? "Message unsent" : message.body}</p>
                    )}
                    <footer className="chat-message-meta">
                      <time>
                        {new Date(message.clientSentAt).toLocaleTimeString([], {
                          hour: "2-digit",
                          minute: "2-digit",
                        })}
                      </time>
                      {message.senderUid === identity.uid && !message.deleted && (
                        <button
                          className="text-link"
                          onClick={() =>
                            void action(() =>
                              messaging.unsendMessage(conversation.id, message, identity),
                            )
                          }
                        >
                          Unsend
                        </button>
                      )}
                    </footer>
                  </article>
                );
              })}
              {!rows.length && (
                <div className="chat-empty-state">
                  <MessageCircle />
                  <strong>No messages yet</strong>
                  <span>Send a message when you are ready.</span>
                </div>
              )}
              <div ref={messageEnd} />
            </div>
            {!conversation.closedAt && (
              <div className="chat-composer-dock">
                <VoiceMessageComposer
                  key={`${identity.uid}:${conversation.id}`}
                  identity={identity}
                  conversation={conversation}
                  roomKey={roomKey}
                  disabled={session.busy || !roomKey || conversation.participantIds.length < 2}
                />
                <Form
                  className="chat-compose"
                  onSubmit={async () => {
                    await action(async () => {
                      await messaging.sendMessage(
                        conversation.id,
                        identity,
                        draft,
                        roomKey!,
                      );
                      setDraft("");
                    });
                  }}
                >
                  <label className="sr-only" htmlFor="message-draft">
                    Write a message
                  </label>
                  <textarea
                    id="message-draft"
                    value={draft}
                    onChange={(e) => setDraft(e.target.value)}
                    maxLength={2000}
                    placeholder="A message, at your pace…"
                    required
                  />
                  <Button
                    type="submit"
                    disabled={session.busy || !draft.trim() || !roomKey || Boolean(conversation.closedAt) || conversation.participantIds.length < 2}
                  >
                    <Send size={18} />
                    <span className="sr-only">Send message</span>
                  </Button>
                </Form>
              </div>
            )}
          </>
        ) : (
          <Empty title={chatTab === "tickets" ? "Select a ticket chat" : "A conversation starts with connection."}>
            {chatTab === "tickets" ? "Choose a ticket from the list to open it."
              : "Choose a trusted person or find an exact username to send a friend request."}
          </Empty>
        )}
      </section>
      {feedback && (
        <p className="form-error message-feedback" role="status">
          {feedback}
        </p>
      )}
      {viewerDocument && viewerUrl && (
        <SafeMediaViewer
          document={viewerDocument}
          url={viewerUrl}
          allowAudioPlayback
          onClose={() => {
            setViewerDocument(null);
            setViewerUrl("");
          }}
        />
      )}
      {viewerEntry && (
        <Modal title={viewerEntry.title} wide onClose={() => setViewerEntry(null)}>
          <article className="shared-entry-viewer">
            <span className="mode-pill">{viewerEntry.kind}</span>
            {viewerEntry.incidentDate && <p><strong>Date:</strong> {viewerEntry.incidentDate}</p>}
            {viewerEntry.incidentTime && <p><strong>Approximate time:</strong> {viewerEntry.incidentTime}</p>}
            {viewerEntry.incidentLocation && <p><strong>Location:</strong> {viewerEntry.incidentLocation}</p>}
            <p className="shared-entry-body">{viewerEntry.body}</p>
            {(viewerEntry.attachmentIds?.length ?? 0) > 0 && (
              <>
                <h3>Attachments ({viewerEntry.attachmentIds!.length})</h3>
                <NoteAttachmentPreviewGrid
                  attachmentIds={viewerEntry.attachmentIds}
                  identity={identity}
                  onOpen={(id, doc) => openMedia(id, doc)}
                />
              </>
            )}
          </article>
        </Modal>
      )}
    </div>
  );
}
