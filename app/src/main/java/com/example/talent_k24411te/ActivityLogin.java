package com.example.talent_k24411te;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ActivityLogin extends AppCompatActivity {

    public static final String EXTRA_AUTHENTICATED =
            "com.example.talent_k24411te.EXTRA_AUTHENTICATED";

    private static final String DEMO_USERNAME = "baohg";
    private static final String DEMO_PASSWORD = "1234";

    private static boolean authenticated = false;

    private View mainRoot;
    private MaterialCardView cardLogo;
    private View heroContent;
    private View tvLoginTitle;
    private View tvLoginSubtitle;
    private MaterialCardView cardLoginForm;
    private TextInputLayout tilUsername;
    private TextInputLayout tilPassword;
    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private MaterialButton btnSignIn;
    private MaterialButton btnCancel;
    private TextView tvForgotPassword;
    private TextView tvDemoNote;

    public static boolean isAuthenticated() {
        return authenticated;
    }

    public static void logout() {
        authenticated = false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        authenticated = false;
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);

        bindViews();
        applyEdgeToEdgeInsets();
        playEntranceAnimations();
        setupListeners();
    }

    private void bindViews() {
        mainRoot = findViewById(R.id.main);
        findViewById(R.id.headerBackdrop).setClipToOutline(true);
        cardLogo = findViewById(R.id.cardLogo);
        heroContent = findViewById(R.id.heroContent);
        tvLoginTitle = findViewById(R.id.tvLoginTitle);
        tvLoginSubtitle = findViewById(R.id.tvLoginSubtitle);
        cardLoginForm = findViewById(R.id.cardLoginForm);
        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnSignIn = findViewById(R.id.btnSignIn);
        btnCancel = findViewById(R.id.btnCancel);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvDemoNote = findViewById(R.id.tvDemoNote);
    }

    private void applyEdgeToEdgeInsets() {
        final int initialHeroTopMargin =
                ((ConstraintLayout.LayoutParams) heroContent.getLayoutParams()).topMargin;

        ViewCompat.setOnApplyWindowInsetsListener(mainRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);

            ConstraintLayout.LayoutParams heroParams =
                    (ConstraintLayout.LayoutParams) heroContent.getLayoutParams();
            heroParams.topMargin = initialHeroTopMargin + systemBars.top;
            heroContent.setLayoutParams(heroParams);
            return insets;
        });
    }

    private void playEntranceAnimations() {
        Animation logoPop = AnimationUtils.loadAnimation(this, R.anim.anim_logo_pop);
        Animation cardSlideUp = AnimationUtils.loadAnimation(this, R.anim.anim_card_slide_up);

        cardLogo.startAnimation(logoPop);
        cardLoginForm.startAnimation(cardSlideUp);

        tvLoginTitle.setAlpha(0f);
        tvLoginTitle.setTranslationY(16f);
        tvLoginTitle.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(120)
                .setDuration(420)
                .start();

        tvLoginSubtitle.setAlpha(0f);
        tvLoginSubtitle.setTranslationY(16f);
        tvLoginSubtitle.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(200)
                .setDuration(420)
                .start();

        tvDemoNote.setAlpha(0f);
        tvDemoNote.animate()
                .alpha(1f)
                .setStartDelay(380)
                .setDuration(420)
                .start();
    }

    private void setupListeners() {
        etUsername.addTextChangedListener(createErrorClearWatcher(tilUsername));
        etPassword.addTextChangedListener(createErrorClearWatcher(tilPassword));

        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        btnSignIn.setOnClickListener(v -> v.animate()
                .scaleX(0.96f)
                .scaleY(0.96f)
                .setDuration(85)
                .withEndAction(() -> {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(85).start();
                    attemptLogin();
                })
                .start());

        btnCancel.setOnClickListener(v -> finish());

        tvForgotPassword.setOnClickListener(v ->
                Snackbar.make(mainRoot, R.string.login_forgot_message, Snackbar.LENGTH_SHORT)
                        .show());

        tvDemoNote.setOnClickListener(v -> {
            etUsername.setText(DEMO_USERNAME);
            etPassword.setText(DEMO_PASSWORD);
            tilUsername.setError(null);
            tilPassword.setError(null);
        });
    }

    private TextWatcher createErrorClearWatcher(TextInputLayout inputLayout) {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                inputLayout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
    }

    private void attemptLogin() {
        String username = etUsername.getText() != null
                ? etUsername.getText().toString().trim()
                : "";
        String password = etPassword.getText() != null
                ? etPassword.getText().toString()
                : "";

        boolean emptyUsername = username.isEmpty();
        boolean emptyPassword = password.isEmpty();

        if (emptyUsername) {
            tilUsername.setError(getString(R.string.login_error_empty_username));
        }
        if (emptyPassword) {
            tilPassword.setError(getString(R.string.login_error_empty_password));
        }

        if (emptyUsername || emptyPassword) {
            playShakeError();
            return;
        }

        if (DEMO_USERNAME.equals(username) && DEMO_PASSWORD.equals(password)) {
            authenticated = true;
            Toast.makeText(
                    this,
                    getString(R.string.login_success_message, username),
                    Toast.LENGTH_SHORT
            ).show();
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra(EXTRA_AUTHENTICATED, true);
            ActivityOptions options = ActivityOptions.makeCustomAnimation(
                    this, android.R.anim.fade_in, android.R.anim.fade_out);
            startActivity(intent, options.toBundle());
            finish();
        } else {
            tilPassword.setError(getString(R.string.login_error_invalid_credentials));
            playShakeError();
        }
    }

    private void playShakeError() {
        Animation shake = AnimationUtils.loadAnimation(this, R.anim.anim_shake);
        cardLoginForm.startAnimation(shake);
    }
}
