const test = require("node:test");
const assert = require("node:assert/strict");
const opaque = require("@serenity-kit/opaque");

const projectId = process.env.GCLOUD_PROJECT || "demo-olive-rules";
process.env.GCLOUD_PROJECT = projectId;
process.env.FIREBASE_CONFIG = JSON.stringify({
  projectId,
  storageBucket: `${projectId}.appspot.com`,
  databaseURL: `https://${projectId}.firebaseio.com`,
});

const opaqueRecovery = require("./src/opaqueRecovery");
const { db } = require("./src/firebaseAdminClient");

const auth = (uid) => ({
  uid,
  token: { auth_time: Math.floor(Date.now() / 1000), email: `${uid}@example.com` },
});
const b64 = (size, value = 7) => Buffer.alloc(size, value).toString("base64");

test("opaque recovery callable lifecycle: register, unlock, rotate, and removal safeguard", {
  skip: process.env.FIRESTORE_EMULATOR_HOST ? false : "Run when Firestore emulator is active.",
}, async () => {
  await opaque.ready;
  process.env.OPAQUE_SERVER_SETUP = opaque.server.createSetup();
  const uid = `opaque-user-${Date.now()}`;
  const password = "correct-recovery-password-123";
  const userAuth = auth(uid);
  const originalKeyset = {
    version: 1,
    accountId: uid,
    keyId: "123e4567-e89b-12d3-a456-426614174000",
    epoch: 1,
    algorithm: "RSA-OAEP-256",
    publicKey: b64(400, 4),
    iv: b64(12, 5),
    ciphertext: b64(1600, 6),
  };
  await db.collection("accountKeysets").doc(uid).set(originalKeyset);

  // 1. Client starts registration
  const clientReg = opaque.client.startRegistration({ password });

  // 2. opaqueRecoveryBeginRegistration
  const beginRegResult = await opaqueRecovery.opaqueRecoveryBeginRegistration.run({
    auth: userAuth,
    data: { registrationRequest: clientReg.registrationRequest },
  });
  assert.ok(beginRegResult.registrationResponse);

  // 3. Client finishes registration locally to obtain exportKey and registrationRecord
  const finishRegResult = opaque.client.finishRegistration({
    clientRegistrationState: clientReg.clientRegistrationState,
    registrationResponse: beginRegResult.registrationResponse,
    password,
  });
  assert.ok(finishRegResult.exportKey);
  assert.ok(finishRegResult.registrationRecord);

  const opaqueRecordId = "rec_opaque_" + Date.now() + "_abcdef";
  const envelope = {
    version: 1,
    accountId: uid,
    opaqueRecordId,
    algorithm: "OPAQUE-3DH-HKDF-SHA256-AES-256-GCM",
    salt: b64(32, 1),
    iv: b64(12, 2),
    ciphertext: b64(48, 3),
  };

  // 4. opaqueRecoveryFinishRegistration
  const finishRegCallable = await opaqueRecovery.opaqueRecoveryFinishRegistration.run({
    auth: userAuth,
    data: {
      opaqueRecordId,
      registrationRecord: finishRegResult.registrationRecord,
      envelope,
    },
  });
  assert.equal(finishRegCallable.success, true);

  // 5. Verify Firestore record creation
  const opaqueDoc = await db.collection("accountRecoveryOpaqueRecords").doc(uid).get();
  assert.equal(opaqueDoc.exists, true);
  assert.equal(opaqueDoc.data().recordId, opaqueRecordId);

  const keysetDoc = await db.collection("accountKeysets").doc(uid).get();
  assert.equal(keysetDoc.exists, true);
  for (const [field, value] of Object.entries(originalKeyset)) {
    assert.deepEqual(keysetDoc.data()[field], value);
  }
  assert.deepEqual(keysetDoc.data().passwordRecovery.ciphertext, envelope.ciphertext);

  // 6. Client starts unlock flow on new device
  const clientLogin = opaque.client.startLogin({ password });
  const beginUnlock = await opaqueRecovery.opaqueRecoveryBeginUnlock.run({
    auth: userAuth,
    data: { startLoginRequest: clientLogin.startLoginRequest },
  });
  assert.ok(beginUnlock.sessionId);
  assert.ok(beginUnlock.loginResponse);

  // 7. Client finishes login locally
  const clientFinishLogin = opaque.client.finishLogin({
    clientLoginState: clientLogin.clientLoginState,
    loginResponse: beginUnlock.loginResponse,
    password,
  });
  assert.ok(clientFinishLogin.exportKey);
  assert.equal(clientFinishLogin.exportKey, finishRegResult.exportKey);

  // 8. opaqueRecoveryFinishUnlock
  const unlockResult = await opaqueRecovery.opaqueRecoveryFinishUnlock.run({
    auth: userAuth,
    data: {
      sessionId: beginUnlock.sessionId,
      finishLoginRequest: clientFinishLogin.finishLoginRequest,
    },
  });
  assert.deepEqual(unlockResult.envelope, envelope);

  // 9. Recovery password cannot be removed once enabled (OPAQUE is the sole recovery factor)
  await assert.rejects(
    opaqueRecovery.opaqueRecoveryRemove.run({ auth: userAuth, data: {} }),
    /Account recovery password cannot be removed once enabled/i
  );

  const keysetAfter = await db.collection("accountKeysets").doc(uid).get();
  assert.ok(keysetAfter.data().passwordRecovery);
  const opaqueAfter = await db.collection("accountRecoveryOpaqueRecords").doc(uid).get();
  assert.equal(opaqueAfter.exists, true);
});


async function enrolledRecovery() {
  await opaque.ready;
  process.env.OPAQUE_SERVER_SETUP = opaque.server.createSetup();
  const uid = `recovery-${require("node:crypto").randomUUID()}`;
  const userAuth = auth(uid);
  const password = "OriginalPassword123!";
  await db.collection("accountKeysets").doc(uid).set({
    version: 1, accountId: uid, keyId: "123e4567-e89b-12d3-a456-426614174000",
    epoch: 1, algorithm: "RSA-OAEP-256", publicKey: b64(400), iv: b64(12), ciphertext: b64(1600),
  });
  async function registration(secret, stage = false) {
    const client = opaque.client.startRegistration({password: secret});
    const begin = await opaqueRecovery.opaqueRecoveryBeginRegistration.run({
      auth: userAuth, data: {registrationRequest: client.registrationRequest},
    });
    const finish = opaque.client.finishRegistration({clientRegistrationState: client.clientRegistrationState,
      registrationResponse: begin.registrationResponse, password: secret});
    const id = `rec_${require("node:crypto").randomUUID().replaceAll("-", "")}`;
    const envelope = {version: 1, accountId: uid, opaqueRecordId: id,
      algorithm: "OPAQUE-3DH-HKDF-SHA256-AES-256-GCM", salt: b64(32), iv: b64(12), ciphertext: b64(48)};
    const callable = stage ? opaqueRecovery.opaqueRecoveryPrepareRotation : opaqueRecovery.opaqueRecoveryFinishRegistration;
    await callable.run({auth: userAuth, data: {opaqueRecordId: id,
      registrationRecord: finish.registrationRecord, envelope, ...(stage ? {prepareOnly: true} : {})}});
    return {id, envelope};
  }
  const original = await registration(password);
  async function begin(secret) {
    const client = opaque.client.startLogin({password: secret});
    const response = await opaqueRecovery.opaqueRecoveryBeginUnlock.run({auth: userAuth,
      data: {startLoginRequest: client.startLoginRequest}});
    const finish = (pending = false) => opaque.client.finishLogin({
      clientLoginState: client.clientLoginState,
      loginResponse: pending ? response.pendingLoginResponse : response.loginResponse, password: secret,
    });
    return {response, finish};
  }
  return {uid, userAuth, password, original, registration, begin};
}

const emulatorOnly = {skip: !process.env.FIRESTORE_EMULATOR_HOST && "Requires Firestore emulator."};

test("abandoned and locally rejected guesses consume all five reservations; the fifth can still finish", emulatorOnly, async () => {
  const f = await enrolledRecovery();
  for (let i = 0; i < 4; i++) {
    const login = await f.begin("WrongPassword123!");
    assert.ok(!login.finish()); // No finish callable, exactly like a wrong-password client.
  }
  const fifth = await f.begin(f.password);
  const finish = fifth.finish();
  assert.ok(finish);
  await assert.rejects(f.begin(f.password), /Too many recovery attempts/);
  const result = await opaqueRecovery.opaqueRecoveryFinishUnlock.run({auth: f.userAuth,
    data: {sessionId: fifth.response.sessionId, finishLoginRequest: finish.finishLoginRequest}});
  assert.deepEqual(result.envelope, f.original.envelope);
  // Successful completion cannot erase other reservations.
  await assert.rejects(f.begin(f.password), /Too many recovery attempts/);
  await db.collection("accountRecoveryOpaqueThrottle").doc(f.uid).update({lockedUntil: Date.now() - 1});
  assert.ok((await f.begin(f.password)).finish());
});

test("concurrent starts cannot exceed the budget and a session is consumed once", emulatorOnly, async () => {
  const f = await enrolledRecovery();
  const results = await Promise.allSettled(Array.from({length: 8}, () => f.begin(f.password)));
  const admitted = results.filter(r => r.status === "fulfilled");
  assert.equal(admitted.length, 5);
  assert.equal(results.filter(r => r.status === "rejected").length, 3);
  const login = admitted[4].value;
  const proof = login.finish();
  const request = {auth: f.userAuth, data: {sessionId: login.response.sessionId, finishLoginRequest: proof.finishLoginRequest}};
  const finishes = await Promise.allSettled([
    opaqueRecovery.opaqueRecoveryFinishUnlock.run(request), opaqueRecovery.opaqueRecoveryFinishUnlock.run(request),
  ]);
  assert.equal(finishes.filter(r => r.status === "fulfilled").length, 1);
});

test("staged password update preserves old recovery and new-password unlock repairs lost finalization", emulatorOnly, async () => {
  const f = await enrolledRecovery();
  const staged = await f.registration("NewAccountPassword456!", true);
  let record = (await db.collection("accountRecoveryOpaqueRecords").doc(f.uid).get()).data();
  assert.equal(record.recordId, f.original.id);
  assert.equal(record.pendingRotation.recordId, staged.id);
  assert.ok(!JSON.stringify(record).includes("NewAccountPassword456!"));
  const old = await f.begin(f.password);
  assert.ok(old.finish());
  const next = await f.begin("NewAccountPassword456!");
  assert.ok(!next.finish());
  const proof = next.finish(true);
  assert.ok(proof);
  const recovered = await opaqueRecovery.opaqueRecoveryFinishUnlock.run({auth: f.userAuth,
    data: {sessionId: next.response.sessionId, finishLoginRequest: proof.finishLoginRequest, usePending: true}});
  assert.deepEqual(recovered.envelope, staged.envelope);
  record = (await db.collection("accountRecoveryOpaqueRecords").doc(f.uid).get()).data();
  assert.equal(record.recordId, staged.id);
  assert.equal(record.pendingRotation, undefined);
  const obsolete = await f.begin(f.password);
  assert.ok(!obsolete.finish());
  // A retry after a lost commit response is idempotent.
  assert.deepEqual(await opaqueRecovery.opaqueRecoveryCompleteRotation.run({auth: f.userAuth,
    data: {opaqueRecordId: staged.id}}), {success: true});
});

test("unlock sessions are account-bound, expiring, and carry a TTL timestamp", emulatorOnly, async () => {
  const f = await enrolledRecovery();
  const login = await f.begin(f.password);
  const ref = db.collection("accountRecoveryOpaqueSessions").doc(login.response.sessionId);
  const session = (await ref.get()).data();
  assert.ok(session.expiresAt.toMillis() > session.createdAt);
  const proof = login.finish();
  const data = {sessionId: ref.id, finishLoginRequest: proof.finishLoginRequest};
  await assert.rejects(opaqueRecovery.opaqueRecoveryFinishUnlock.run({auth: auth("another-user"), data}), /invalid/);
  assert.equal((await ref.get()).exists, true);
  await ref.update({createdAt: Date.now() - 6 * 60 * 1000});
  await assert.rejects(opaqueRecovery.opaqueRecoveryFinishUnlock.run({auth: f.userAuth, data}), /expired/);
  assert.equal((await ref.get()).exists, false);
});

test("prepared rotation abort and explicit commit preserve the correct credential", emulatorOnly, async () => {
  const f = await enrolledRecovery();
  const discarded = await f.registration("RejectedNewPassword456!", true);
  await opaqueRecovery.opaqueRecoveryCompleteRotation.run({auth: f.userAuth,
    data: {opaqueRecordId: discarded.id, abort: true}});
  let record = (await db.collection("accountRecoveryOpaqueRecords").doc(f.uid).get()).data();
  assert.equal(record.recordId, f.original.id);
  assert.equal(record.pendingRotation, undefined);
  const staged = await f.registration("AcceptedNewPassword456!", true);
  await assert.rejects(f.registration("ConcurrentPassword789!", true), /password update is pending/);
  await opaqueRecovery.opaqueRecoveryCompleteRotation.run({auth: f.userAuth, data: {opaqueRecordId: staged.id}});
  record = (await db.collection("accountRecoveryOpaqueRecords").doc(f.uid).get()).data();
  assert.equal(record.recordId, staged.id);
  assert.equal(record.pendingRotation, undefined);
  assert.ok((await f.begin("AcceptedNewPassword456!")).finish());
  assert.ok(!(await f.begin(f.password)).finish());
});
