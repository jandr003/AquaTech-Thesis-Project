package com.example.aquatech;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

public class ServiceRequestStepAnimator {

    public static void animateCardColor(View card, int fromColor, int toColor) {
        if (card == null || fromColor == toColor) {
            if (card != null) {
                card.setBackgroundColor(toColor);
            }
            return;
        }

        ValueAnimator anim = ValueAnimator.ofObject(new ArgbEvaluator(), fromColor, toColor);
        anim.setDuration(250);
        anim.addUpdateListener(animator -> card.setBackgroundColor((int) animator.getAnimatedValue()));
        anim.start();
    }

    public static void animateLineColor(View line, int fromColor, int toColor) {
        if (line == null || fromColor == toColor) {
            if (line != null) {
                line.setBackgroundColor(toColor);
            }
            return;
        }

        ValueAnimator anim = ValueAnimator.ofObject(new ArgbEvaluator(), fromColor, toColor);
        anim.setDuration(300);
        anim.addUpdateListener(animator -> line.setBackgroundColor((int) animator.getAnimatedValue()));
        anim.start();
    }

    public static void animateTextColor(TextView tv, int fromColor, int toColor) {
        if (tv == null || fromColor == toColor) {
            if (tv != null) {
                tv.setTextColor(toColor);
            }
            return;
        }

        ValueAnimator anim = ValueAnimator.ofObject(new ArgbEvaluator(), fromColor, toColor);
        anim.setDuration(250);
        anim.addUpdateListener(animator -> tv.setTextColor((int) animator.getAnimatedValue()));
        anim.start();
    }

    public static void animateCirclePulseAndCheckmark(View card, TextView tv, String text) {
        if (card != null) {
            card.animate()
                    .scaleX(1.18f)
                    .scaleY(1.18f)
                    .setDuration(150)
                    .setInterpolator(new OvershootInterpolator())
                    .withEndAction(() -> {
                        if (card != null) {
                            card.animate()
                                    .scaleX(1.0f)
                                    .scaleY(1.0f)
                                    .setDuration(120)
                                    .start();
                        }
                    })
                    .start();
        }

        if (tv != null) {
            String currentText = tv.getText() != null ? tv.getText().toString() : "";
            if (text != null && !text.equals(currentText)) {
                tv.setAlpha(0f);
                tv.setText(text);
                tv.animate()
                        .alpha(1f)
                        .scaleX(1.2f)
                        .scaleY(1.2f)
                        .setDuration(160)
                        .withEndAction(() -> {
                            if (tv != null) {
                                tv.animate()
                                        .scaleX(1.0f)
                                        .scaleY(1.0f)
                                        .setDuration(100)
                                        .start();
                            }
                        })
                        .start();
            } else if (text != null) {
                tv.setText(text);
            }
        }
    }
}
