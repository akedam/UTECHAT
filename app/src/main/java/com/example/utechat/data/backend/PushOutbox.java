package com.example.utechat.data.backend;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.Map;

public final class PushOutbox {
    private PushOutbox() { }

    public static void write(FirebaseFirestore firestore, WriteBatch batch, String kind,
                             String conversationId, String targetId, String senderUid) {
        String key = kind.equals("call") ? "call:" + targetId : "message:" + conversationId + ":" + targetId;
        batch.set(firestore.collection("pushOutbox").document(key), Map.of(
                "kind", kind, "conversationId", conversationId, "targetId", targetId, "senderUid", senderUid,
                "queuedAt", FieldValue.serverTimestamp(), "nextAttemptAt", FieldValue.serverTimestamp()));
    }
}
