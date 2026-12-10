package com.example.smartcart;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;
import java.util.List;
import android.os.Handler;
import android.os.Looper;
public class onboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private LinearLayout dotsLayout;
    private int dotCount;

    private static final long SLIDE_DELAY = 3000;

    private final Handler slideHandler = new Handler(Looper.getMainLooper());
    private final Runnable slideRunnable = new Runnable() {
        @Override
        public void run() {
            int next = viewPager.getCurrentItem() + 1;
            if (next >= dotCount) {
                next = 0;
            }
            viewPager.setCurrentItem(next, true);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (SessionGuard.shouldAutoLogin(this)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.viewPager);
        dotsLayout = findViewById(R.id.dotsLayout);

        List<OnboardingItem> items = new ArrayList<>();
        items.add(new OnboardingItem(R.drawable.onboarding3,
                "Scan or Search Instantly",
                "Maintaining good health should be the primary focus of everyone."));
        items.add(new OnboardingItem(R.drawable.onboarding1,
                "Know What You Eat",
                "Point your camera at any barcode or search by name to get product details in seconds."));
        items.add(new OnboardingItem(R.drawable.onboarding2,
                "Shop Smarter, Never Forget",
                "Save items to your personal shopping list and keep every grocery trip organized."));

        viewPager.setAdapter(new OnboardingAdapter(items));

        dotCount = items.size();
        setupDots();
        updateDots(0);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateDots(position);
                slideHandler.removeCallbacks(slideRunnable);
                slideHandler.postDelayed(slideRunnable, SLIDE_DELAY);
            }
        });

        findViewById(R.id.btnGetStarted).setOnClickListener(v -> {
             startActivity(new Intent(this, RegisterActivity.class));
//             finish();
        });

        setupLoginText();
    }

    private void setupDots() {
        dotsLayout.removeAllViews();
        for (int i = 0; i < dotCount; i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(10), dp(10));
            lp.setMargins(dp(4), 0, dp(4), 0);
            dot.setLayoutParams(lp);
            dotsLayout.addView(dot);
        }
    }

    private void updateDots(int selected) {
        for (int i = 0; i < dotsLayout.getChildCount(); i++) {
            View dot = dotsLayout.getChildAt(i);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) dot.getLayoutParams();
            if (i == selected) {
                lp.width = dp(24);
                dot.setBackgroundResource(R.drawable.dot_active);
            } else {
                lp.width = dp(10);
                dot.setBackgroundResource(R.drawable.dot_inactive);
            }
            dot.setLayoutParams(lp);
        }
    }

    private void setupLoginText() {
        TextView tvLogin = findViewById(R.id.tvLogin);
        String full = "Already Have An Account? Log In";
        String link = "Log In";
        SpannableString ss = new SpannableString(full);
        int start = full.indexOf(link);
        int end = start + link.length();

        ss.setSpan(new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                Intent intent = new Intent(onboardingActivity.this, LoginActivity.class);
                 startActivity(intent);
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                ds.setUnderlineText(false);
            }
        }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        ss.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.secondary)),
                start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        tvLogin.setText(ss);
        tvLogin.setMovementMethod(LinkMovementMethod.getInstance());
        tvLogin.setHighlightColor(android.graphics.Color.TRANSPARENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onPause() {
        super.onPause();
        slideHandler.removeCallbacks(slideRunnable);
    }

    @Override
    protected void onResume() {
        super.onResume();
        slideHandler.postDelayed(slideRunnable, SLIDE_DELAY);
    }
}