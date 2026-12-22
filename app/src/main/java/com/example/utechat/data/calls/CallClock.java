package com.example.utechat.data.calls;

import android.os.SystemClock;
import androidx.annotation.NonNull;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/** Estimates Firebase server time and advances it with Android's monotonic clock. */
public final class CallClock {
    private static CallClock instance;
    private static final long RING_DURATION_MS = 45_000L;

    private static final class Sample {
        final long serverTime;
        final long elapsedTime;

        Sample(long serverTime, long elapsedTime) {
            this.serverTime = serverTime;
            this.elapsedTime = elapsedTime;
        }
    }

    private final TaskCompletionSource<Void> initialSync = new TaskCompletionSource<>();
    private volatile Sample sample;
    private Long offset;
    private boolean connected;

    private CallClock() {
        var database = FirebaseDatabase.getInstance();
        listen(database, ".info/serverTimeOffset", snapshot -> {
            offset = snapshot.getValue(Long.class);
            updateSample();
        });
        listen(database, ".info/connected", snapshot -> {
            connected = Boolean.TRUE.equals(snapshot.getValue(Boolean.class));
            updateSample();
        });
    }

    public static synchronized CallClock get() {
        if (instance == null) instance = new CallClock();
        return instance;
    }

    private static void listen(FirebaseDatabase database, String path, Consumer<DataSnapshot> update) {
        database.getReference(path).addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) { update.accept(snapshot); }
            @Override public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private void updateSample() {
        if (connected && offset != null) {
            sample = new Sample(System.currentTimeMillis() + offset, SystemClock.elapsedRealtime());
            initialSync.trySetResult(null);
        }
    }

    public Task<Void> ready() {
        return sample != null ? Tasks.forResult(null) : Tasks.withTimeout(initialSync.getTask(), 8, TimeUnit.SECONDS);
    }

    public long now() {
        Sample current = sample;
        return current == null ? 0L : current.serverTime + SystemClock.elapsedRealtime() - current.elapsedTime;
    }

    public long remaining(long expiresAt) {
        long time = now();
        return time == 0 ? RING_DURATION_MS : Math.max(0L, expiresAt - time);
    }
}
