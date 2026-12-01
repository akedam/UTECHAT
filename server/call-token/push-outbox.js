"use strict";

const { randomUUID } = require("node:crypto");
const queue = "pushOutbox";
const millis = value => value instanceof Date ? value.getTime() : value?.toMillis?.();
const day = 24 * 60 * 60_000;

function queueMessagePush(db, writer, conversationId, targetId, senderUid, now) {
  const time = new Date(now);
  writer.set(db.doc(`${queue}/message:${conversationId}:${targetId}`), {
    kind: "message", conversationId, targetId, senderUid, queuedAt: time, nextAttemptAt: time,
  });
}

function createPushOutbox({ db, now, deliver, expireCall, onError }) {
  let running;

  async function processJob(ref) {
    const attemptId = randomUUID();
    const job = await db.runTransaction(async tx => {
      const current = (await tx.get(ref)).data();
      if (!current || millis(current.nextAttemptAt) > now()) return null;
      tx.update(ref, { attemptId, nextAttemptAt: new Date(now() + 30_000) });
      return current;
    });
    if (!job) return;
    const expiresAt = millis(job.queuedAt) + (job.kind === "call" ? 45_000 : day);
    let retryAt = null;
    try {
      if (expiresAt > now()) await deliver(job);
      else if (job.kind === "call") await expireCall(job.targetId);
    } catch (error) {
      const deadline = millis(job.queuedAt) + day;
      if (!(error.status >= 400 && error.status < 500) && deadline > now()) {
        const ringing = job.kind === "call" && expiresAt > now();
        const delay = ringing ? 3_000 : Math.min(300_000, 15_000 * 2 ** (job.retries || 0));
        retryAt = Math.min(ringing ? expiresAt : deadline, now() + delay);
      }
    }
    await db.runTransaction(async tx => {
      const current = (await tx.get(ref)).data();
      if (current?.attemptId !== attemptId) return;
      if (retryAt) tx.update(ref, { retries: (job.retries || 0) + 1, nextAttemptAt: new Date(retryAt) });
      else tx.delete(ref);
    });
  }

  function flush() {
    if (running) return running;
    running = (async () => {
      const batch = await db.collection(queue).where("nextAttemptAt", "<=", new Date(now())).limit(20).get();
      const results = await Promise.allSettled(batch.docs.map(doc => processJob(doc.ref)));
      for (const result of results) if (result.status === "rejected") onError(result.reason);
    })().finally(() => { running = null; });
    return running;
  }

  return { flush };
}

module.exports = { createPushOutbox, queueMessagePush };
