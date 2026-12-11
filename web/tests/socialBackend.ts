import type { Friend, Request } from "../src/services/MessagingService";
import { friend } from "./safetyPlanBackend";

const identity = { uid: "owner", username: "Owner" };
const candidate = { uid: "candidate", username: "new_contact", publicKey: "fixture-key" };
const requests = (sender: { uid: string; username: string }, recipient: { uid: string; username: string }): Request => ({
  id: sender.uid + ":" + recipient.uid,
  senderUid: sender.uid, senderUsername: sender.username,
  recipientUid: recipient.uid, recipientUsername: recipient.username,
  friendshipId: "friendship-" + sender.uid,
});
const asking = { uid: "asking", username: "request_contact" };
const ignoring = { uid: "ignoring", username: "decline_contact" };
const state = { friends: [friend] as Friend[], incoming: [requests(asking, identity), requests(ignoring, identity)], outgoing: [] as Request[] };
const observers = new Set<(social: typeof state) => void>();
const broadcast = () => observers.forEach(update => update(structuredClone(state)));
export async function subscribeSocial(_uid: string, update: (social: typeof state) => void) {
  observers.add(update);
  update(structuredClone(state));
  return () => observers.delete(update);
}
export async function dismissRequest(request: Request) {
  state.incoming = state.incoming.filter(row => row.id !== request.id);
  state.outgoing = state.outgoing.filter(row => row.id !== request.id);
  broadcast();
}
export async function acceptRequest(_identity: typeof identity, request: Request) {
  state.friends.push({ friendUid: request.senderUid, friendUsername: request.senderUsername, friendshipId: request.friendshipId });
  await dismissRequest(request);
}

let inviteSequence = 0;
let currentInvite: {code: string; link: string; expiresAt: number} | undefined;
let claimed = false;
export async function createFriendInvite(refresh = false) {
  if (!currentInvite || refresh) {
    const code = `ExampleCode${++inviteSequence}`;
    currentInvite = {code, link: `https://yourolivebranch.ca/get/?invite=${code}`, expiresAt: Date.now() + 48 * 60 * 60 * 1000};
  }
  return currentInvite;
}
export async function claimFriendInvite(code: string) {
  if (code !== "FreshCode1" || claimed) throw new Error("This invite has expired or been used.");
  claimed = true;
  state.friends.push({friendUid: candidate.uid, friendUsername: candidate.username, friendshipId: "invite-friend"});
  broadcast();
  return {friendshipId: "invite-friend", username: candidate.username};
}
export async function subscribeFriendInvite(_uid: string, _update: unknown) { return () => {}; }
