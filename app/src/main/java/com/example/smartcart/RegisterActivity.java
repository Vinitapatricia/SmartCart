package com.example.smartcart;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.LinkMovementMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Patterns;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword;
    private ImageView btnTogglePassword, imgStrength;
    private TextView tvStrength;
    private CheckBox cbTerms;
    private View[] bars;
    private boolean passwordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        imgStrength = findViewById(R.id.imgStrength);
        tvStrength = findViewById(R.id.tvStrength);
        cbTerms = findViewById(R.id.cbTerms);

        bars = new View[]{
                findViewById(R.id.bar1), findViewById(R.id.bar2),
                findViewById(R.id.bar3), findViewById(R.id.bar4)
        };

        findViewById(R.id.btnBack).setOnClickListener(v ->{
            startActivity(new Intent(RegisterActivity.this, onboardingActivity.class));
        });

        btnTogglePassword.setOnClickListener(v -> togglePassword());

        etPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                updateStrength(s.toString());
            }
        });

        findViewById(R.id.btnContinue).setOnClickListener(v -> validateAndContinue());

        setupTermsText();
        setupSignInText();
        updateStrength("");
    }

    private void togglePassword() {
        passwordVisible = !passwordVisible;
        if (passwordVisible) {
            etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            btnTogglePassword.setImageResource(R.drawable.ic_visibility_off);
        } else {
            etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            btnTogglePassword.setImageResource(R.drawable.ic_visibility);
        }
        etPassword.setSelection(etPassword.getText().length());
    }

    /** Returns 0 to 4 */
    private int calculateStrength(String p) {
        if (p.isEmpty()) return 0;
        int score = 0;
        if (p.length() >= 8) score++;
        if (p.matches(".*\\d.*")) score++;
        if (p.matches(".*[a-z].*") && p.matches(".*[A-Z].*")) score++;
        if (p.matches(".*[^A-Za-z0-9].*")) score++;
        return Math.max(score, 1);
    }

    private void updateStrength(String password) {
        int score = calculateStrength(password);

        int color;
        String label;
        if (score == 0) {
            color = ContextCompat.getColor(this, R.color.sc_hint);
            label = "Enter a password";
        } else if (score <= 1) {
            color = ContextCompat.getColor(this, R.color.sc_weak);
            label = "Weak password";
        } else if (score <= 2) {
            color = ContextCompat.getColor(this, R.color.sc_medium);
            label = "Medium password";
        } else {
            color = ContextCompat.getColor(this, R.color.primary);
            label = "Strong password";
        }

        for (int i = 0; i < bars.length; i++) {
            if (i < score) {
                bars[i].setBackgroundColor(color);
            } else {
                bars[i].setBackgroundResource(R.drawable.bg_bar);
            }
        }
        tvStrength.setText(label);
        tvStrength.setTextColor(color);
        imgStrength.setColorFilter(color);
    }

    private void validateAndContinue() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (name.isEmpty()) {
            etName.setError("Please enter your name");
            etName.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return;
        }
        if (password.length() < 8 || !password.matches(".*\\d.*")) {
            etPassword.setError("At least 8 chars and 1 number");
            etPassword.requestFocus();
            return;
        }
        if (!cbTerms.isChecked()) {
            Toast.makeText(this, "Please accept the Terms of Service & Privacy Policy",
                    Toast.LENGTH_SHORT).show();
            return;
        }


     // Save the name so the Main screen can greet the user
     getSharedPreferences(PreferencesActivity.PREFS, MODE_PRIVATE).edit()
             .putString("user_name", name)
             .apply();

     Intent i = new Intent(this, PreferencesActivity.class);
//     i.putExtra("name", name);
     startActivity(i);
//        Toast.makeText(this, "Account step done", Toast.LENGTH_SHORT).show();
    }

    private void setupTermsText() {
        TextView tv = findViewById(R.id.tvTerms);
        String full = "I agree to the Terms of Service & Privacy Policy";
        SpannableString ss = new SpannableString(full);

        applyLink(ss, full, "Terms of Service", () -> {
            // TODO: open Terms screen
        });
        applyLink(ss, full, "Privacy Policy", () -> {
            // TODO: open Privacy screen
        });

        tv.setText(ss);
        tv.setMovementMethod(LinkMovementMethod.getInstance());
        tv.setHighlightColor(Color.TRANSPARENT);
    }

    private void setupSignInText() {
        TextView tv = findViewById(R.id.tvSignIn);
        String full = "Already have an account? Sign In";
        SpannableString ss = new SpannableString(full);

        applyLink(ss, full, "Sign In", () -> {
             startActivity(new Intent(this, LoginActivity.class));
        });

        tv.setText(ss);
        tv.setMovementMethod(LinkMovementMethod.getInstance());
        tv.setHighlightColor(Color.TRANSPARENT);
    }

    private void applyLink(SpannableString ss, String full, String target, Runnable action) {
        int start = full.indexOf(target);
        int end = start + target.length();

        ss.setSpan(new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                action.run();
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                ds.setUnderlineText(false);
            }
        }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        ss.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.primary)),
                start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }
}