package com.pro.centralelectronics;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    View logo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        logo = findViewById(R.id.imgLogo);

        zoomIn();
    }

    private void zoomIn() {
        ObjectAnimator zoomInX = ObjectAnimator.ofFloat(logo, View.SCALE_X, 1f, 1.4f);
        ObjectAnimator zoomInY = ObjectAnimator.ofFloat(logo, View.SCALE_Y, 1f, 1.4f);

        zoomInX.setDuration(1000);
        zoomInY.setDuration(1000);

        zoomInX.setInterpolator(new AccelerateDecelerateInterpolator());
        zoomInY.setInterpolator(new AccelerateDecelerateInterpolator());

        zoomInX.start();
        zoomInY.start();

        zoomInY.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                zoomOut();
            }
        });
    }

    private void zoomOut() {
        ObjectAnimator zoomOutX = ObjectAnimator.ofFloat(logo, View.SCALE_X, 1.4f, 1f);
        ObjectAnimator zoomOutY = ObjectAnimator.ofFloat(logo, View.SCALE_Y, 1.4f, 1f);

        zoomOutX.setDuration(1000);
        zoomOutY.setDuration(1000);

        zoomOutX.setInterpolator(new AccelerateDecelerateInterpolator());
        zoomOutY.setInterpolator(new AccelerateDecelerateInterpolator());

        zoomOutX.start();
        zoomOutY.start();

        zoomOutY.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                zoomInAgain();
            }
        });
    }

    private void zoomInAgain() {
        ObjectAnimator zoomInX = ObjectAnimator.ofFloat(logo, View.SCALE_X, 1f, 1.3f);
        ObjectAnimator zoomInY = ObjectAnimator.ofFloat(logo, View.SCALE_Y, 1f, 1.3f);

        zoomInX.setDuration(1000);
        zoomInY.setDuration(1000);

        zoomInX.setInterpolator(new AccelerateDecelerateInterpolator());
        zoomInY.setInterpolator(new AccelerateDecelerateInterpolator());

        zoomInX.start();
        zoomInY.start();

        zoomInY.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                finish();
            }
        });
    }
}