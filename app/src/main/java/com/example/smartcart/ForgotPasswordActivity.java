package com.example.smartcart;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Patterns;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

public class ForgotPasswordActivity extends AppCompatActivity {
    private static final long RESEND_SECONDS = 30;

    private EditText etEmail;
    private Button btnSend;
    private TextView tvResend;
    private CountDownTimer timer;
    private String sentEmail = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        etEmail = findViewById(R.id.etEmail);
        btnSend = findViewById(R.id.btnSend);
        tvResend = findViewById(R.id.tvResend);

        // Prefill the email typed on the Login page
        String prefill = getIntent().getStringExtra("email");
        if (prefill != null) etEmail.setText(prefill);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnSend.setOnClickListener(v -> submit());
        etEmail.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_ACTION_SEND) {
                submit();
                return true;
            }
            return false;
        });

        // Tapping "Resend link" sends again to the same address
        tvResend.setOnClickListener(v -> {
            if (sentEmail != null && v.isEnabled()) sendReset(sentEmail);
        });
    }

    private void submit() {
        String email = etEmail.getText().toString().trim();
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return;
        }
        sendReset(email);
    }

    private void sendReset(String email) {
        btnSend.setEnabled(false);
        tvResend.setEnabled(false);

        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                .addOnSuccessListener(v -> onSent(email))
                .addOnFailureListener(e -> {
                    // Same result for "no such account", so nobody can probe which emails exist
                    if (e instanceof FirebaseAuthInvalidUserException) {
                        onSent(email);
                        return;
                    }
                    btnSend.setEnabled(true);
                    tvResend.setEnabled(sentEmail != null && timer == null);
                    if (e instanceof FirebaseNetworkException) {
                        Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show();
                    } else if (e instanceof FirebaseTooManyRequestsException) {
                        Toast.makeText(this, "Too many attempts. Try again later.",
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Could not send email: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void onSent(String email) {
        sentEmail = email;
        Toast.makeText(this,
                "If an account exists for " + email + ", a reset link has been sent",
                Toast.LENGTH_LONG).show();
        startCooldown();
    }

    private void startCooldown() {
        if (timer != null) timer.cancel();
        btnSend.setEnabled(true);
        tvResend.setEnabled(false);

        timer = new CountDownTimer(RESEND_SECONDS * 1000, 1000) {
            @Override
            public void onTick(long ms) {
                tvResend.setText("Resend in " + (ms / 1000 + 1) + "s");
            }

            @Override
            public void onFinish() {
                timer = null;
                tvResend.setText("Resend link");
                tvResend.setEnabled(true);
            }
        }.start();
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }
}