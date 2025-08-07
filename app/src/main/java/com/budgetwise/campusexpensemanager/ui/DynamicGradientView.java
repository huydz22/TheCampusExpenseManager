package com.budgetwise.campusexpensemanager.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.core.content.ContextCompat;

import com.budgetwise.campusexpensemanager.R;

public class DynamicGradientView extends View {
    
    private Paint paint;
    private LinearGradient gradient;
    private ValueAnimator animator;
    private float animationProgress = 0f;
    
    // Color arrays for smooth transitions
    private int[] colors1 = {
        0xFFFFFFFF, // White
        0xFFE3F2FD, // Light Blue
        0xFF2196F3  // Blue
    };
    
    private int[] colors2 = {
        0xFFE1F5FE, // Light Blue
        0xFFBBDEFB, // Lighter Blue
        0xFF42A5F5  // Medium Blue
    };
    
    private int[] colors3 = {
        0xFFF3E5F5, // Light Purple
        0xFFE8EAF6, // Light Indigo
        0xFF3F51B5  // Indigo
    };
    
    private int[] colors4 = {
        0xFFE8F5E8, // Light Green
        0xFFC8E6C9, // Lighter Green
        0xFF4CAF50  // Green
    };
    
    private int[] colors5 = {
        0xFFFFF3E0, // Light Orange
        0xFFFFE0B2, // Lighter Orange
        0xFFFF9800  // Orange
    };
    
    private int[] currentColors;
    private int[] nextColors;
    
    public DynamicGradientView(Context context) {
        super(context);
        init();
    }
    
    public DynamicGradientView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    
    public DynamicGradientView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }
    
    private void init() {
        paint = new Paint();
        paint.setAntiAlias(true);
        
        currentColors = colors1;
        nextColors = colors2;
        
        setupAnimation();
    }
    
    private void setupAnimation() {
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(6000); // 6 seconds per transition for smoother effect
        animator.setInterpolator(new LinearInterpolator());
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setRepeatMode(ValueAnimator.RESTART);
        
        animator.addUpdateListener(animation -> {
            animationProgress = (Float) animation.getAnimatedValue();
            invalidate();
        });
        
        // Add listener to cycle colors when animation completes
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationRepeat(android.animation.Animator animation) {
                cycleColors();
            }
        });
    }
    
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        updateGradient();
    }
    
    private void updateGradient() {
        if (getWidth() == 0 || getHeight() == 0) return;
        
        // Interpolate between current and next colors
        int[] interpolatedColors = new int[currentColors.length];
        for (int i = 0; i < currentColors.length; i++) {
            interpolatedColors[i] = interpolateColor(currentColors[i], nextColors[i], animationProgress);
        }
        
        gradient = new LinearGradient(
            0, 0, getWidth(), getHeight(),
            interpolatedColors,
            null,
            Shader.TileMode.CLAMP
        );
        paint.setShader(gradient);
    }
    
    private int interpolateColor(int color1, int color2, float ratio) {
        int a1 = (color1 >> 24) & 0xFF;
        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;
        
        int a2 = (color2 >> 24) & 0xFF;
        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;
        
        int a = (int) (a1 + (a2 - a1) * ratio);
        int r = (int) (r1 + (r2 - r1) * ratio);
        int g = (int) (g1 + (g2 - g1) * ratio);
        int b = (int) (b1 + (b2 - b1) * ratio);
        
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
    
    @Override
    protected void onDraw(Canvas canvas) {
        updateGradient();
        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
    }
    
    public void startAnimation() {
        if (animator != null && !animator.isRunning()) {
            animator.start();
        }
    }
    
    public void stopAnimation() {
        if (animator != null && animator.isRunning()) {
            animator.cancel();
        }
    }
    
    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startAnimation();
    }
    
    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopAnimation();
    }
    
    // Method to cycle through different color schemes
    public void cycleColors() {
        if (currentColors == colors1) {
            currentColors = colors2;
            nextColors = colors3;
        } else if (currentColors == colors2) {
            currentColors = colors3;
            nextColors = colors4;
        } else if (currentColors == colors3) {
            currentColors = colors4;
            nextColors = colors5;
        } else if (currentColors == colors4) {
            currentColors = colors5;
            nextColors = colors1;
        } else {
            currentColors = colors1;
            nextColors = colors2;
        }
    }
} 