import { doc, serverTimestamp } from 'firebase/firestore'
import { db } from './firebase'

export function writePushJob(writer, kind, conversationId, targetId, senderUid) {
  const key = kind === 'call' ? `call:${targetId}` : `message:${conversationId}:${targetId}`
  writer.set(doc(db, 'pushOutbox', key), {
    kind, conversationId, targetId, senderUid,
    queuedAt: serverTimestamp(), nextAttemptAt: serverTimestamp()
  })
}
