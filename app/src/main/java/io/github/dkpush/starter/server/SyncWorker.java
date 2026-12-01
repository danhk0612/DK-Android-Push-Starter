package io.github.dkpush.starter.server;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.*;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.messaging.FirebaseMessaging;
import io.github.dkpush.starter.R;
import io.github.dkpush.starter.StarterApp;
import io.github.dkpush.starter.identity.Installation;
import org.json.JSONException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class SyncWorker extends Worker {
    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    public static void enqueue(Context context) {
        if (!StarterApp.firebaseReady(context)) return;
        Constraints online = new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build();
        OneTimeWorkRequest work = new OneTimeWorkRequest.Builder(SyncWorker.class)
            .setConstraints(online).setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS).build();
        WorkManager.getInstance(context).enqueueUniqueWork("push-registration", ExistingWorkPolicy.REPLACE, work);
    }

    @NonNull @Override public Result doWork() {
        Context c = getApplicationContext();
        long revision = Installation.revision(c);
        if (!StarterApp.firebaseReady(c)) return Result.success();
        try {
            String token = Tasks.await(FirebaseMessaging.getInstance().getToken(), 30, TimeUnit.SECONDS);
            Registration r = Installation.snapshot(c, revision, token);
            if (r == null || isStopped()) return Result.success();
            revision = r.revision();
            if (c.getString(R.string.registration_url).isEmpty()) {
                Installation.finish(c, revision, "unconfigured", null);
                return Result.success();
            }
            String id = ((StarterApp) c).registrationClient().register(r);
            if (!isStopped()) Installation.finish(c, revision, "registered", id);
            return Result.success();
        } catch (HttpRegistration.HttpError e) {
            return outcome(c, revision, e.retryable());
        } catch (MalformedURLException | JSONException | IllegalArgumentException e) {
            return outcome(c, revision, false);
        } catch (IOException | ExecutionException | TimeoutException e) {
            return outcome(c, revision, true);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Result.retry();
        }
    }

    private Result outcome(Context c, long revision, boolean retry) {
        if (isStopped()) return Result.success();
        Installation.finish(c, revision, retry ? "retry" : "rejected", null);
        return retry ? Result.retry() : Result.failure();
    }
}
