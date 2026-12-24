package com.example.talent_k24411te;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class ActivityProfile extends AppCompatActivity {

    private View mainRoot;
    private View topBar;
    private View decorCircleOne;
    private View decorCircleTwo;
    private MaterialCardView btnBack;
    private MaterialCardView cardAvatar;
    private MaterialCardView cardProfile;
    private View cardInfoStudentId;
    private View cardInfoClass;
    private View cardInfoUniversity;
    private View cardInfoFaculty;
    private MaterialButton btnLogout;

    private ObjectAnimator decorOneAnimator;
    private ObjectAnimator decorTwoAnimator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        boolean isAuth = ActivityLogin.isAuthenticated()
                && getIntent().getBooleanExtra(ActivityLogin.EXTRA_AUTHENTICATED, false);
        if (!isAuth) {
            redirectToLogin();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_profile);

        bindViews();
        applyEdgeToEdgeInsets();
        playEntranceAnimations();
        startHeaderDecorAnimations();
        setupListeners();
    }

    private void bindViews() {
        mainRoot = findViewById(R.id.main);
        findViewById(R.id.headerBackdrop).setClipToOutline(true);
        topBar = findViewById(R.id.topBar);
        decorCircleOne = findViewById(R.id.decorCircleOne);
        decorCircleTwo = findViewById(R.id.decorCircleTwo);
        btnBack = findViewById(R.id.btnBack);
        cardAvatar = findViewById(R.id.cardAvatar);
        cardProfile = findViewById(R.id.cardProfile);
        cardInfoStudentId = findViewById(R.id.cardInfoStudentId);
        cardInfoClass = findViewById(R.id.cardInfoClass);
        cardInfoUniversity = findViewById(R.id.cardInfoUniversity);
        cardInfoFaculty = findViewById(R.id.cardInfoFaculty);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void applyEdgeToEdgeInsets() {
        final int initialTopBarMargin =
                ((ConstraintLayout.LayoutParams) topBar.getLayoutParams()).topMargin;

        ViewCompat.setOnApplyWindowInsetsListener(mainRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);

            ConstraintLayout.LayoutParams topBarParams =
                    (ConstraintLayout.LayoutParams) topBar.getLayoutParams();
            topBarParams.topMargin = initialTopBarMargin + systemBars.top;
            topBar.setLayoutParams(topBarParams);
            return insets;
        });
    }

    private void playEntranceAnimations() {
        mainRoot.setAlpha(0f);
        mainRoot.animate()
                .alpha(1f)
                .setDuration(260)
                .start();

        Animation avatarBounce = AnimationUtils.loadAnimation(this, R.anim.anim_avatar_bounce);
        cardAvatar.startAnimation(avatarBounce);

        Animation profileSlideUp = AnimationUtils.loadAnimation(this, R.anim.anim_card_slide_up);
        cardProfile.startAnimation(profileSlideUp);

        View[] infoCards = new View[]{
                cardInfoStudentId,
                cardInfoClass,
                cardInfoUniversity,
                cardInfoFaculty,
                btnLogout
        };

        DecelerateInterpolator decelerate = new DecelerateInterpolator();
        for (int i = 0; i < infoCards.length; i++) {
            View item = infoCards[i];
            item.setAlpha(0f);
            item.setTranslationY(32f);
            item.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(180L + (i * 75L))
                    .setDuration(380)
                    .setInterpolator(decelerate)
                    .start();
        }
    }

    private void startHeaderDecorAnimations() {
        decorOneAnimator = ObjectAnimator.ofPropertyValuesHolder(
                decorCircleOne,
                PropertyValuesHolder.ofFloat(View.TRANSLATION_X, 0f, -14f),
                PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, 0f, 12f)
        );
        decorOneAnimator.setDuration(3600);
        decorOneAnimator.setRepeatCount(ValueAnimator.INFINITE);
        decorOneAnimator.setRepeatMode(ValueAnimator.REVERSE);
        decorOneAnimator.start();

        decorTwoAnimator = ObjectAnimator.ofPropertyValuesHolder(
                decorCircleTwo,
                PropertyValuesHolder.ofFloat(View.TRANSLATION_X, 0f, 12f),
                PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, 0f, -10f)
        );
        decorTwoAnimator.setDuration(4200);
        decorTwoAnimator.setRepeatCount(ValueAnimator.INFINITE);
        decorTwoAnimator.setRepeatMode(ValueAnimator.REVERSE);
        decorTwoAnimator.start();
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> animateTap(v, () -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                overrideActivityTransition(
                        OVERRIDE_TRANSITION_CLOSE,
                        android.R.anim.fade_in,
                        android.R.anim.fade_out
                );
            }
            finish();
        }));

        btnLogout.setOnClickListener(v -> animateTap(v, () -> {
            ActivityLogin.logout();
            redirectToLogin();
        }));
    }

    private void animateTap(View view, Runnable endAction) {
        view.animate()
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(80)
                .withEndAction(() -> {
                    view.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
                    endAction.run();
                })
                .start();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, ActivityLogin.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        ActivityOptions options = ActivityOptions.makeCustomAnimation(
                this, android.R.anim.fade_in, android.R.anim.fade_out);
        startActivity(intent, options.toBundle());
        finish();
    }

    @Override
    protected void onDestroy() {
        if (decorOneAnimator != null) {
            decorOneAnimator.cancel();
        }
        if (decorTwoAnimator != null) {
            decorTwoAnimator.cancel();
        }
        super.onDestroy();
    }
}
