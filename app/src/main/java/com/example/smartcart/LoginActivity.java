package com.example.smartcart;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.biometrics.BiometricManager;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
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
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import org.jspecify.annotations.NonNull;


public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private ImageView btnTogglePassword;
    private CheckBox cbRemember;
    private boolean passwordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        cbRemember = findViewById(R.id.cbRemember);
        SharedPreferences sp = getSharedPreferences(PreferencesActivity.PREFS, MODE_PRIVATE);
        String savedEmail = SessionGuard.getRememberedEmail(this);
        if (savedEmail != null) {
            etEmail.setText(savedEmail);
            cbRemember.setChecked(true);
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (isTaskRoot()) {
                Intent intent = new Intent(this, onboardingActivity.class);
                startActivity(intent);
            }
            finish();
        });
        btnTogglePassword.setOnClickListener(v -> togglePassword());
        findViewById(R.id.btnSignIn).setOnClickListener(v -> validateAndSignIn());

        findViewById(R.id.tvForgot).setOnClickListener(v -> {
            Intent intent = new Intent(this, ForgotPasswordActivity.class);
            startActivity(intent);
        });

        setupSignUpText();
    }

    private void togglePassword() {
        passwordVisible = !passwordVisible;
        if (passwordVisible) {
            etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            btnTogglePassword.setImageResource(R.drawable.ic_visibility);
        } else {
            etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            btnTogglePassword.setImageResource(R.drawable.ic_visibility_off);
        }
        etPassword.setSelection(etPassword.getText().length());
    }

    private void validateAndSignIn() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Enter your password");
            etPassword.requestFocus();
            return;
        }

        View btn = findViewById(R.id.btnSignIn);
        btn.setEnabled(false);
        FirebaseAuth.getInstance()
                .signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    boolean remember = cbRemember.isChecked();
                    SharedPreferences.Editor ed = getSharedPreferences(PreferencesActivity.PREFS, MODE_PRIVATE).edit()
                            .putBoolean(SessionGuard.KEY_REMEMBER, remember);
                    if (remember){
                        ed.putString(SessionGuard.KEY_EMAIL, email);
                        ed.apply();
                        SessionGuard.markLoggedIn();
                    }
//                    else ed.remove(SessionGuard.KEY_EMAIL);

                    FirebaseUser user = result.getUser();
                    if (user == null) {
                        btn.setEnabled(true);
                        return;
                    }

                    // Ambil nama dari Firestore agar Main screen bisa menyapa user
                    FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(user.getUid())
                            .get()
                            .addOnSuccessListener(doc -> {
                                String name = doc.getString("name");
                                if (name != null) {
                                    getSharedPreferences(PreferencesActivity.PREFS, MODE_PRIVATE)
                                            .edit().putString("user_name", name).apply();
                                }
                                openNext();
                            })
                            .addOnFailureListener(e -> openNext()); // tetap lanjut walau nama gagal dimuat
                })
                .addOnFailureListener(e -> {
                    btn.setEnabled(true);
                    if (e instanceof FirebaseAuthInvalidUserException
                            || e instanceof FirebaseAuthInvalidCredentialsException) {
                        Toast.makeText(this, "Email or password is wrong",
                                Toast.LENGTH_SHORT).show();
                    } else if (e instanceof FirebaseNetworkException) {
                        Toast.makeText(this, "No internet connection",
                                Toast.LENGTH_SHORT).show();
                    } else if (e instanceof FirebaseTooManyRequestsException) {
                        Toast.makeText(this, "Too many attempts. Try again later.",
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Sign in failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void openNext() {
        SharedPreferences sp = getSharedPreferences(PreferencesActivity.PREFS, MODE_PRIVATE);
        boolean setupDone = sp.getBoolean("setup_done", false);

        Intent intent = new Intent(this,
                setupDone ? MainActivity.class : PreferencesActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setupSignUpText() {
        TextView tv = findViewById(R.id.tvSignUp);
        String full = "Don't have an account? Sign Up";
        SpannableString ss = new SpannableString(full);
        int start = full.indexOf("Sign Up");
        int end = start + "Sign Up".length();

        ss.setSpan(new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                ds.setUnderlineText(false);
            }
        }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        ss.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.primary)),
                start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        tv.setText(ss);
        tv.setMovementMethod(LinkMovementMethod.getInstance());
        tv.setHighlightColor(Color.TRANSPARENT);
    }
}