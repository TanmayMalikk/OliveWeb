const test = require("node:test");
const assert = require("node:assert/strict");

const projectId = process.env.GCLOUD_PROJECT || "demo-olive-rules";
process.env.FIREBASE_CONFIG = JSON.stringify({projectId, storageBucket: `${projectId}.appspot.com`,
  databaseURL: `https://${projectId}.firebaseio.com`});
const {db, auth} = require("./src/firebaseAdminClient");
const {conversationLeave} = require("./src/supportGroups");

test("leave callable atomically transfers ownership, deletes device keys and closes an empty group", {
  skip: process.env.FIRESTORE_EMULATOR_HOST ? false : "Requires Firestore emulator.",
}, async () => {
  assert.ok(process.env.FIRESTORE_EMULATOR_HOST, "Never run against production");
  const originalGetUser = auth.getUser;
  auth.getUser = async uid => ({uid, customClaims: {role: uid === "safe" ? "SAFE_CONTACT" : "USER"}});
  const group = db.collection("conversations").doc(`leave-test-${Date.now()}`);
  try {
    await group.set({type: "GROUP", ownerUid: "owner", participantIds: ["owner", "safe"],
      participantUsernames: {owner: "Owner", safe: "Safe"},
      roomKeys: {owner: "old", safe: "keep"}, participantPublicKeys: {owner: "public", safe: "keep"},
      accountRoomKeys: {owner: {wrappedKey: "old"}, safe: {wrappedKey: "keep"}}});
    await group.collection("deviceKeys").doc("owner-phone").set({uid: "owner", wrappedKey: "old"});
    await group.collection("deviceKeys").doc("safe-phone").set({uid: "safe", wrappedKey: "keep"});
    const request = uid => ({auth: {uid}, data: {conversationId: group.id}});
    await assert.rejects(conversationLeave.run(request("outsider")), {code: "permission-denied"});
    await conversationLeave.run(request("owner"));
    const remaining = (await group.get()).data();
    assert.equal(remaining.ownerUid, "safe");
    assert.deepEqual(remaining.participantIds, ["safe"]);
    for (const field of ["roomKeys", "participantPublicKeys", "accountRoomKeys"]) {
      assert.equal(Object.hasOwn(remaining[field], "owner"), false);
    }
    assert.equal((await group.collection("deviceKeys").doc("owner-phone").get()).exists, false);
    assert.equal((await group.collection("deviceKeys").doc("safe-phone").get()).exists, true);
    const events = await group.collection("membershipEvents").get();
    assert.equal(events.size, 1);
    assert.equal(events.docs[0].get("actorUid"), "owner");
    assert.equal(events.docs[0].get("participantUid"), "owner");
    await conversationLeave.run(request("safe"));
    const closed = (await group.get()).data();
    assert.deepEqual(closed.participantIds, []);
    assert.ok(closed.closedAt);
    assert.equal((await group.collection("deviceKeys").get()).empty, true);
  } finally {
    auth.getUser = originalGetUser;
    await db.recursiveDelete(group);
  }
});
