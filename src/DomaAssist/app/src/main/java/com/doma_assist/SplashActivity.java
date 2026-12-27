package com.doma_assist;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Apresenta a animação de abertura e encaminha o usuário ao menu principal.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DURATION = 1500;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private View splashLogo;
    private View splashTitle;
    private View splashProgress;

    private boolean navigationStarted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_splash);

        splashLogo = findViewById(R.id.splashLogo);
        splashTitle = findViewById(R.id.splashTitle);
        splashProgress = findViewById(R.id.splashProgress);

        configureAnimation();
    }

    @Override
    protected void onStart() {

        super.onStart();

        if (!navigationStarted) {

            startAnimation();

            handler.postDelayed(
                    this::openMainActivity,
                    SPLASH_DURATION
            );
        }
    }


    private void configureAnimation() {

        splashLogo.setAlpha(0f);
        splashLogo.setScaleX(0.85f);
        splashLogo.setScaleY(0.85f);

        splashTitle.setAlpha(0f);
        splashProgress.setAlpha(0f);
    }


    private void startAnimation() {

        configureAnimation();

        splashLogo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(0)
                .setDuration(450)
                .start();

        splashTitle.animate()
                .alpha(1f)
                .setStartDelay(150)
                .setDuration(400)
                .start();

        splashProgress.animate()
                .alpha(1f)
                .setStartDelay(300)
                .setDuration(350)
                .start();
    }


    // Remove a abertura da pilha de navegação após encaminhar ao menu.
    private void openMainActivity() {

        if (navigationStarted || isFinishing()) {
            return;
        }

        navigationStarted = true;

        Intent intent = new Intent(
                this,
                MainActivity.class
        );

        startActivity(intent);

        finish();
    }

    @Override
    protected void onStop() {

        handler.removeCallbacksAndMessages(null);

        splashLogo.animate().cancel();
        splashTitle.animate().cancel();
        splashProgress.animate().cancel();

        super.onStop();
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        super.onDestroy();
    }
}