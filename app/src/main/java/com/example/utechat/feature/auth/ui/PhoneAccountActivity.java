package com.example.utechat.feature.auth.ui;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.utechat.BuildConfig;
import com.example.utechat.R;
import com.example.utechat.core.common.AppLanguage;
import com.example.utechat.core.common.AuthGate;
import com.example.utechat.data.auth.AuthRepositoryProvider;
import com.example.utechat.data.auth.PhoneAccountClient;
import com.example.utechat.data.auth.PhoneNumbers;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

public final class PhoneAccountActivity extends AppCompatActivity {
    public static final String EXTRA_MODE = "phone_auth_mode";
    public static final String CHANGE = "change";
    private static final String LOGIN = "login";
    private static final String REGISTER = "register";
    private static final String RESET = "reset";
    private static final String LOCAL_NETWORK_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK";
    private static final long RESEND_MS = 60_000;

    private String mode, requestedPhone, verificationId;
    private FirebaseUser account;
    private FirebaseAuth verifier;
    private PhoneAuthCredential automaticProof;
    private PhoneAuthProvider.ForceResendingToken resendToken;
    private long resendAt, loginRetryAt;
    private int verificationAttempt;
    private boolean busy;
    private LinearLayout form;
    private TextInputEditText phone, name, password, confirmation, code;
    private TextInputLayout codeLayout;
    private TextView feedback;
    private MaterialButton send, proceed, editPhone;
    private final Runnable countdown = this::render;
    private final ActivityResultLauncher<String> demoNetworkPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!alive()) return;
                if (!granted) failed(R.string.phone_otp_demo_network_denied);
                else if (LOGIN.equals(mode)) submit();
                else sendCode();
            });

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        mode = getIntent().getStringExtra(EXTRA_MODE);
        if (!REGISTER.equals(mode) && !RESET.equals(mode) && !CHANGE.equals(mode)) mode = LOGIN;
        if (AuthRepositoryProvider.isMock(this)) { AuthGate.replaceTask(this, LoginActivity.class); return; }
        account = FirebaseAuth.getInstance().getCurrentUser();
        if (CHANGE.equals(mode) && !PhoneAccountClient.hasVerifiedContact(account)) {
            AuthGate.openAfterAuth(this);
            return;
        }
        if (saved != null) {
            requestedPhone = saved.getString("requested_phone");
            verificationId = saved.getString("verification_id");
            resendAt = saved.getLong("resend_at");
            loginRetryAt = saved.getLong("login_retry_at");
        }
        createForm();
        render();
    }

    private void createForm() {
        ScrollView screen = new ScrollView(this);
        screen.setFillViewport(true);
        screen.setBackgroundColor(getColor(R.color.utechat_surface));
        ViewCompat.setOnApplyWindowInsetsListener(screen, (view, insets) -> {
            var margins = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            view.setPadding(margins.left, margins.top, margins.right, margins.bottom);
            return insets;
        });
        ConstraintLayout content = new ConstraintLayout(this);
        screen.addView(content);
        form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setFocusableInTouchMode(true);
        var frame = new ConstraintLayout.LayoutParams(0, -2);
        frame.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
        frame.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
        frame.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
        frame.matchConstraintMaxWidth = dp(386);
        frame.setMargins(dp(22), dp(26), dp(22), dp(24));
        content.addView(form, frame);
        setContentView(screen);
        var bars = WindowCompat.getInsetsController(getWindow(), screen);
        bars.setAppearanceLightStatusBars(true);
        bars.setAppearanceLightNavigationBars(true);
        form.requestFocus();
        addBrand();

        int heading = REGISTER.equals(mode) ? R.string.phone_create_account : CHANGE.equals(mode)
                ? R.string.account_change_password : RESET.equals(mode) ? R.string.phone_reset_title : R.string.btn_login;
        TextView title = new TextView(this);
        title.setText(heading);
        title.setTextSize(30);
        title.setTextColor(getColor(R.color.utechat_on_surface));
        title.setTypeface(null, Typeface.BOLD);
        ViewCompat.setAccessibilityHeading(title, true);
        form.addView(title);
        TextView description = addNote(LOGIN.equals(mode) ? R.string.phone_login_hint : REGISTER.equals(mode)
                ? R.string.phone_register_hint : R.string.phone_new_password_hint);
        description.setPadding(0, dp(4), 0, dp(8));
        if (BuildConfig.OTP_DEMO && !LOGIN.equals(mode)) {
            TextView demoHint = new TextView(this);
            demoHint.setText(R.string.phone_otp_demo_hint);
            form.addView(demoHint);
        }
        if (REGISTER.equals(mode)) name = field(R.string.label_display_name, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, "name", true);
        phone = field(R.string.phone_number, InputType.TYPE_CLASS_PHONE, "phone", true);
        if (CHANGE.equals(mode)) phone.setText(account.getPhoneNumber());
        if (requestedPhone != null) phone.setText(requestedPhone);
        if (!LOGIN.equals(mode)) addVerificationCard();
        password = field(LOGIN.equals(mode) || REGISTER.equals(mode) ? R.string.label_password : R.string.account_new_password,
                passwordType(), LOGIN.equals(mode) ? "password" : "newPassword", false);
        if (!LOGIN.equals(mode)) {
            confirmation = field(R.string.label_confirm_password, passwordType(), "newPassword", false);
            addNote(R.string.phone_password_minimum);
        }
        feedback = new TextView(this);
        feedback.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        feedback.setVisibility(View.GONE);
        form.addView(feedback);
        proceed = button(LOGIN.equals(mode) ? R.string.btn_login : R.string.phone_verify_continue, this::submit);
        if (LOGIN.equals(mode)) {
            textButton(R.string.forgot_password, () -> open(RESET));
            textButton(R.string.phone_create_account, () -> open(REGISTER));
        } else textButton(CHANGE.equals(mode) ? R.string.cd_back : R.string.phone_return_to_login, this::finish);
    }

    private void addBrand() {
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        var row = new LinearLayout.LayoutParams(-1, -2);
        row.bottomMargin = dp(24);
        form.addView(header, row);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.app_icon_artwork);
        logo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        GradientDrawable outline = new GradientDrawable();
        outline.setColor(getColor(R.color.utechat_surface));
        outline.setCornerRadius(dp(13));
        logo.setBackground(outline);
        logo.setClipToOutline(true);
        header.addView(logo, new LinearLayout.LayoutParams(dp(48), dp(48)));

        TextView brand = new TextView(this);
        brand.setText(R.string.app_name);
        brand.setTextColor(getColor(R.color.utechat_on_surface));
        brand.setTextSize(22);
        brand.setTypeface(null, Typeface.BOLD);
        var brandSpace = new LinearLayout.LayoutParams(0, -2, 1);
        brandSpace.setMarginStart(dp(10));
        header.addView(brand, brandSpace);

        if (LOGIN.equals(mode)) {
            MaterialButton language = new MaterialButton(this, null, androidx.appcompat.R.attr.borderlessButtonStyle);
            language.setText("en".equals(AppLanguage.tag(this)) ? R.string.app_language_english : R.string.app_language_vietnamese);
            language.setContentDescription(getString(R.string.app_language) + ", " + language.getText());
            language.setOnClickListener(view -> AppLanguage.showPicker(this));
            header.addView(language, new LinearLayout.LayoutParams(-2, -2));
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void addVerificationCard() {
        int gap = getResources().getDimensionPixelSize(R.dimen.space_md);
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(getColor(R.color.phone_otp_background));
        card.setCardElevation(0);
        card.setRadius(dp(14));
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(getColor(R.color.phone_otp_border));
        var layout = new LinearLayout.LayoutParams(-1, -2);
        layout.topMargin = gap;
        form.addView(card, layout);
        LinearLayout outer = form;
        form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(gap, gap, gap, gap);
        card.addView(form);
        TextView heading = addNote(R.string.phone_otp_section);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(getColor(R.color.chat_accent));
        ViewCompat.setAccessibilityHeading(heading, true);
        addNote(R.string.phone_otp_session_hint);
        code = field(R.string.phone_otp_code, InputType.TYPE_CLASS_NUMBER, "smsOTPCode", false);
        code.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});
        send = secondaryButton(R.string.phone_send_code, this::sendCode);
        if (!CHANGE.equals(mode)) editPhone = textButton(R.string.phone_edit_number, this::editPhone);
        form = outer;
    }

    private TextView addNote(int label) {
        TextView view = new TextView(this);
        view.setText(label);
        view.setTextSize(14);
        view.setTextColor(getColor(R.color.chat_meta));
        form.addView(view);
        return view;
    }

    private MaterialButton button(int label, Runnable click) {
        MaterialButton view = button(label, click, com.google.android.material.R.attr.materialButtonStyle);
        int[] disabledState = {-android.R.attr.state_enabled};
        int disabledBackground = getColor(R.color.utechat_surface_variant);
        ColorStateList current = view.getBackgroundTintList();
        if (current != null) disabledBackground = current.getColorForState(disabledState, disabledBackground);
        view.setBackgroundTintList(new ColorStateList(new int[][]{disabledState, {}},
                new int[]{disabledBackground, getColor(R.color.chat_accent)}));
        return view;
    }

    private MaterialButton secondaryButton(int label, Runnable click) {
        return button(label, click, com.google.android.material.R.attr.materialButtonOutlinedStyle);
    }

    private MaterialButton textButton(int label, Runnable click) {
        return button(label, click, androidx.appcompat.R.attr.borderlessButtonStyle);
    }

    private MaterialButton button(int label, Runnable click, int style) {
        MaterialButton view = new MaterialButton(this, null, style);
        view.setMinHeight(getResources().getDimensionPixelSize(R.dimen.touch_target_min));
        view.setCornerRadius(dp(11));
        view.setText(label);
        view.setOnClickListener(ignored -> click.run());
        var layout = new LinearLayout.LayoutParams(-1, -2);
        layout.topMargin = dp(6);
        form.addView(view, layout);
        return view;
    }

    private TextInputEditText field(int label, int inputType, String autofill, boolean save) {
        TextInputLayout wrapper = new TextInputLayout(this);
        wrapper.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        int corner = dp(12);
        wrapper.setBoxCornerRadii(corner, corner, corner, corner);
        wrapper.setBoxBackgroundColor(getColor(R.color.utechat_surface));
        wrapper.setBoxStrokeColor(getColor(R.color.chat_accent));
        wrapper.setHint(getString(label));
        TextInputEditText input = new TextInputEditText(wrapper.getContext());
        input.setSingleLine(true);
        input.setTextColor(getColor(R.color.utechat_on_surface));
        input.setInputType(inputType);
        input.setTypeface(Typeface.DEFAULT);
        input.setSaveEnabled(save);
        input.setId(label == R.string.phone_number ? R.id.phone_account_number : View.NO_ID);
        input.setAutofillHints(autofill);
        wrapper.addView(input);
        if (label == R.string.phone_otp_code) codeLayout = wrapper;
        if (inputType == passwordType()) wrapper.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(-1, -2);
        layout.topMargin = getResources().getDimensionPixelSize(R.dimen.space_sm);
        form.addView(wrapper, layout);
        return input;
    }

    private static int passwordType() { return InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD; }
    private String value(TextInputEditText field) { return field == null || field.getText() == null ? "" : field.getText().toString(); }
    private void open(String target) {
        Intent intent = new Intent(this, PhoneAccountActivity.class).putExtra(EXTRA_MODE, target);
        AuthGate.copyNotificationTarget(getIntent(), intent);
        startActivity(intent);
    }

    private String validPhone() {
        String number = PhoneNumbers.normalize(value(phone));
        if (number == null || (CHANGE.equals(mode) && !number.equals(account.getPhoneNumber()))) {
            phone.setError(getString(R.string.phone_invalid));
            return null;
        }
        return number;
    }

    private void sendCode() {
        if (busy || SystemClock.elapsedRealtime() < resendAt) return;
        String number = validPhone();
        if (number == null) return;
        if (!canReachDemoNetwork()) return;
        busy = true;
        render();
        PhoneAccountClient.checkAvailable(new PhoneAccountClient.Result<Boolean>() {
            @Override public void onSuccess(Boolean enabled) {
                if (!alive()) return;
                if (!enabled) { failed(R.string.phone_auth_unavailable); return; }
                verifier = PhoneAccountClient.verifier(PhoneAccountActivity.this);
                startVerification(number);
            }
            @Override public void onError(int message) { failed(message); }
        });
    }

    private void startVerification(String number) {
        if (!alive()) return;
        int attempt = ++verificationAttempt;
        verifier.setLanguageCode(AppLanguage.tag(this));
        var options = PhoneAuthOptions.newBuilder(verifier).setActivity(this).setPhoneNumber(number)
                .setTimeout(60L, TimeUnit.SECONDS).setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                        if (!alive() || attempt != verificationAttempt) return;
                        requestedPhone = number;
                        automaticProof = credential;
                        resendAt = SystemClock.elapsedRealtime() + RESEND_MS;
                        busy = false;
                        feedback.setText(R.string.phone_auto_verified);
                        render();
                    }
                    @Override public void onVerificationFailed(@NonNull FirebaseException error) {
                        if (!alive() || attempt != verificationAttempt) return;
                        if (error instanceof FirebaseTooManyRequestsException) resendAt = SystemClock.elapsedRealtime() + RESEND_MS;
                        failed(error instanceof FirebaseTooManyRequestsException ? R.string.phone_sms_limited : firebaseError(error));
                    }
                    @Override public void onCodeSent(@NonNull String id, @NonNull PhoneAuthProvider.ForceResendingToken token) {
                        if (!alive() || attempt != verificationAttempt) return;
                        requestedPhone = number;
                        verificationId = id;
                        automaticProof = null;
                        resendToken = token;
                        code.setText("");
                        resendAt = SystemClock.elapsedRealtime() + RESEND_MS;
                        busy = false;
                        feedback.setText(getString(BuildConfig.OTP_DEMO ? R.string.phone_otp_demo_ready : R.string.phone_code_sent, number));
                        render();
                    }
                });
        if (resendToken != null) options.setForceResendingToken(resendToken);
        try { PhoneAuthProvider.verifyPhoneNumber(options.build()); }
        catch (RuntimeException unavailable) { failed(R.string.phone_sms_error); }
    }

    private void editPhone() {
        verificationAttempt++;
        requestedPhone = verificationId = null;
        resendToken = null;
        automaticProof = null;
        code.setText("");
        feedback.setText("");
        render();
        phone.requestFocus();
    }

    private void submit() {
        if (busy || (LOGIN.equals(mode) && SystemClock.elapsedRealtime() < loginRetryAt)) return;
        String number = validPhone(), secret = value(password);
        if (number == null) return;
        if ((LOGIN.equals(mode) ? secret.isEmpty() : secret.codePointCount(0, secret.length()) < 8)
                || secret.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 256) {
            password.setError(getString(R.string.phone_password_policy));
            return;
        }
        if (confirmation != null && !secret.equals(value(confirmation))) {
            confirmation.setError(getString(R.string.error_password_mismatch));
            return;
        }
        String displayName = value(name).trim();
        if (name != null && (displayName.isEmpty() || displayName.length() > 80)) {
            name.setError(getString(R.string.error_name_required));
            return;
        }
        if (LOGIN.equals(mode)) {
            if (canReachDemoNetwork()) exchange(LOGIN, number, secret, null, null);
            return;
        }
        if (!number.equals(requestedPhone)) return;
        PhoneAuthCredential credential = automaticProof;
        if (credential == null) {
            if (verificationId == null || !value(code).matches("[0-9]{6}")) { code.setError(getString(R.string.phone_code_invalid)); return; }
            credential = PhoneAuthProvider.getCredential(verificationId, value(code));
        }
        busy = true;
        render();
        verifier = PhoneAccountClient.verifier(this);
        verifier.signInWithCredential(credential).addOnSuccessListener(this, result -> {
            FirebaseUser user = result.getUser();
            if (user == null || (CHANGE.equals(mode) && !account.getUid().equals(user.getUid()))) {
                clearVerifier();
                failed(R.string.phone_code_invalid);
                return;
            }
            String action = REGISTER.equals(mode) ? REGISTER : RESET;
            exchange(action, null, secret, REGISTER.equals(mode) ? displayName : null, user);
        }).addOnFailureListener(this, this::verificationError);
    }

    private boolean canReachDemoNetwork() {
        if (!BuildConfig.OTP_DEMO || Build.VERSION.SDK_INT < 37 || "127.0.0.1".equals(BuildConfig.OTP_DEMO_HOST)
                || checkSelfPermission(LOCAL_NETWORK_PERMISSION) == PackageManager.PERMISSION_GRANTED) return true;
        demoNetworkPermission.launch(LOCAL_NETWORK_PERMISSION);
        return false;
    }

    private void exchange(String action, String number, String secret, String displayName, FirebaseUser proof) {
        busy = true;
        render();
        PhoneAccountClient.exchange(action, number, secret, displayName, proof, new PhoneAccountClient.Result<String>() {
            @Override public void onSuccess(String token) {
                clearVerifier();
                if (!alive()) return;
                FirebaseAuth.getInstance().signInWithCustomToken(token).addOnSuccessListener(PhoneAccountActivity.this, result -> {
                    if (CHANGE.equals(mode) || RESET.equals(mode)) Toast.makeText(PhoneAccountActivity.this, R.string.account_password_changed, Toast.LENGTH_SHORT).show();
                    AuthGate.openAfterAuth(PhoneAccountActivity.this);
                }).addOnFailureListener(PhoneAccountActivity.this, error -> failed(R.string.auth_session_expired));
            }
            @Override public void onError(int message) { onError(message, 0); }

            @Override public void onError(int message, int retryAfterSeconds) {
                clearVerifier();
                if (message == R.string.phone_login_rate_limited && LOGIN.equals(mode)) {
                    loginRetryAt = SystemClock.elapsedRealtime() + (retryAfterSeconds > 0 ? retryAfterSeconds * 1000L : RESEND_MS);
                }
                if (!LOGIN.equals(mode)) { verificationId = null; automaticProof = null; }
                failed(message);
            }
        });
    }

    private void clearVerifier() {
        if (verifier != null) verifier.signOut();
    }

    private void verificationError(Exception error) {
        automaticProof = null;
        int message = firebaseError(error);
        failed(message != R.string.phone_sms_error ? message : error instanceof FirebaseAuthInvalidCredentialsException
                ? R.string.phone_code_invalid : message);
    }

    private int firebaseError(Exception error) {
        if (error instanceof FirebaseAuthException) {
            switch (((FirebaseAuthException) error).getErrorCode()) {
                case "ERROR_SESSION_EXPIRED": return R.string.phone_otp_expired;
                case "ERROR_QUOTA_EXCEEDED": return R.string.phone_sms_quota;
                case "ERROR_BILLING_NOT_ENABLED": return R.string.phone_sms_billing_disabled;
                case "ERROR_APP_NOT_AUTHORIZED":
                case "ERROR_INVALID_APP_CREDENTIAL":
                case "ERROR_MISSING_CLIENT_IDENTIFIER": return R.string.phone_app_verification_error;
                case "ERROR_INVALID_PHONE_NUMBER": return R.string.phone_invalid;
                default: break;
            }
        }
        return R.string.phone_sms_error;
    }

    private void failed(int message) {
        if (!alive()) return;
        busy = false;
        feedback.setText(message);
        render();
    }

    private void render() {
        if (proceed == null || !alive()) return;
        proceed.removeCallbacks(countdown);
        long remaining = Math.max(0, (LOGIN.equals(mode) ? loginRetryAt : resendAt) - SystemClock.elapsedRealtime());
        feedback.setVisibility(feedback.length() == 0 ? View.GONE : View.VISIBLE);
        phone.setEnabled(!busy && requestedPhone == null && !CHANGE.equals(mode));
        password.setEnabled(!busy);
        if (confirmation != null) confirmation.setEnabled(!busy);
        if (name != null) name.setEnabled(!busy);
        if (send != null) {
            send.setEnabled(!busy && remaining == 0);
            send.setText(remaining > 0 ? getString(R.string.verify_email_resend_wait, (remaining + 999) / 1000)
                    : getString(requestedPhone == null ? R.string.phone_send_code : R.string.phone_resend_code));
            codeLayout.setVisibility(verificationId != null ? View.VISIBLE : View.GONE);
            code.setEnabled(!busy && verificationId != null);
        }
        if (editPhone != null) {
            editPhone.setVisibility(requestedPhone == null ? View.GONE : View.VISIBLE);
            editPhone.setEnabled(!busy);
        }
        proceed.setEnabled(!busy && (LOGIN.equals(mode) ? remaining == 0 : verificationId != null || automaticProof != null));
        if (LOGIN.equals(mode)) {
            proceed.setText(remaining > 0 ? getString(R.string.phone_login_retry_wait, (remaining + 999) / 1000)
                    : getString(R.string.btn_login));
        }
        if (remaining > 0) proceed.postDelayed(countdown, Math.min(remaining, 1000));
    }

    private boolean alive() { return !isDestroyed() && !isFinishing(); }

    @Override protected void onSaveInstanceState(@NonNull Bundle state) {
        state.putString("requested_phone", requestedPhone);
        state.putString("verification_id", verificationId);
        state.putLong("resend_at", resendAt);
        state.putLong("login_retry_at", loginRetryAt);
        super.onSaveInstanceState(state);
    }

    @Override protected void onDestroy() {
        if (proceed != null) proceed.removeCallbacks(countdown);
        if (isFinishing()) clearVerifier();
        super.onDestroy();
    }
}
