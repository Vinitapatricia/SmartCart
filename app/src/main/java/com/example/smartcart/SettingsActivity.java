package com.example.smartcart;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public class SettingsActivity extends AppCompatActivity {

    public static final String KEY_ENERGY = "energy_unit";

    private SharedPreferences sp;
    private FirebaseUser user;

    private EditText etName, etEmail, etPassword;
    private ImageView btnTogglePassword;
    private TextView tvKcal, tvKj, tvDietarySub, tvDietaryCount;
    private boolean passwordVisible = false;
    private String originalName = "", originalEmail = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);


        sp = getSharedPreferences(PreferencesActivity.PREFS, MODE_PRIVATE);
        user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
            return;
        }

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        tvKcal = findViewById(R.id.tvKcal);
        tvKj = findViewById(R.id.tvKj);
        tvDietarySub = findViewById(R.id.tvDietarySub);
        tvDietaryCount = findViewById(R.id.tvDietaryCount);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnTogglePassword.setOnClickListener(v -> togglePassword());
        findViewById(R.id.btnSave).setOnClickListener(v -> saveChanges());

        findViewById(R.id.rowDietary).setOnClickListener(v ->
                startActivity(new Intent(this, PreferencesActivity.class)));

        setupEnergyUnit();
        loadAccount();

    }

    @Override
    protected void onResume() {
        super.onResume();
        if (user != null) refreshDietary(); // updates after returning from Preferences
    }

    private void setupEnergyUnit() {
        applyEnergy(sp.getString(KEY_ENERGY, "kcal"));
        tvKcal.setOnClickListener(v -> applyEnergy("kcal"));
        tvKj.setOnClickListener(v -> applyEnergy("kj"));
    }

    private void applyEnergy(String unit) {
        sp.edit().putString(KEY_ENERGY, unit).apply();
        tvKcal.setSelected("kcal".equals(unit));
        tvKj.setSelected("kj".equals(unit));
    }

    private void refreshDietary() {
        Set<String> diets = sp.getStringSet("diets", Collections.emptySet());
        Set<String> allergens = sp.getStringSet("allergens", Collections.emptySet());

        int total = diets.size() + allergens.size();
        tvDietaryCount.setText(total + " active");

        StringBuilder sb = new StringBuilder();
        int shown = 0;
        for (String s : diets) {
            if (shown++ == 2) break;
            if (sb.length() > 0) sb.append(", ");
            sb.append(s);
        }
        for (String s : allergens) {
            if (shown++ >= 2) break;
            if (sb.length() > 0) sb.append(", ");
            sb.append(s);
        }
        tvDietarySub.setText(total == 0 ? "None set" : sb.toString());
    }

    private void loadAccount() {
        originalEmail = user.getEmail() != null ? user.getEmail() : "";
        etEmail.setText(originalEmail);

        originalName = sp.getString("user_name", "");
        etName.setText(originalName);

        FirebaseFirestore.getInstance().collection("users").document(user.getUid())
                .get().addOnSuccessListener(doc -> {
                    String name = doc.getString("name");
                    if (name != null) {
                        originalName = name;
                        etName.setText(name);
                    }
                });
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

    private void saveChanges() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String newPass = etPassword.getText().toString();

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
        if (!newPass.isEmpty() && (newPass.length() < 8 || !newPass.matches(".*\\d.*"))) {
            etPassword.setError("At least 8 chars and 1 number");
            etPassword.requestFocus();
            return;
        }

        boolean nameChanged = !name.equals(originalName);
        boolean emailChanged = !email.equalsIgnoreCase(originalEmail);
        boolean passChanged = !newPass.isEmpty();

        if (!nameChanged && !emailChanged && !passChanged) {
            Toast.makeText(this, "Nothing to save", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nameChanged) saveName(name);

        // Email and password changes need a recent login, so ask for the current password
        if (emailChanged || passChanged) {
            askCurrentPassword(current -> reauthAndApply(current, emailChanged ? email : null,
                    passChanged ? newPass : null));
        }
    }

    private void saveName(String name) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        FirebaseFirestore.getInstance().collection("users").document(user.getUid())
                .set(data, SetOptions.merge())
                .addOnSuccessListener(v -> {
                    originalName = name;
                    sp.edit().putString("user_name", name).apply();
                    Toast.makeText(this, "Name updated", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Could not save name: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void askCurrentPassword(Consumer<String> onPassword) {
        EditText input = new EditText(this);
        input.setHint("Current password");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        int pad = Math.round(20 * getResources().getDisplayMetrics().density);
        input.setPadding(pad, pad, pad, pad);

        new AlertDialog.Builder(this)
                .setTitle("Confirm it's you")
                .setMessage("Enter your current password to change your email or password.")
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Confirm", (d, w) -> {
                    String p = input.getText().toString();
                    if (!p.isEmpty()) onPassword.accept(p);
                })
                .show();
    }

    private void reauthAndApply(String currentPassword, String newEmail, String newPassword) {
        AuthCredential cred = EmailAuthProvider.getCredential(originalEmail, currentPassword);
        user.reauthenticate(cred)
                .addOnSuccessListener(v -> {
                    if (newEmail != null) {
                        // Sends a verification link; the email changes after the user taps it
                        user.verifyBeforeUpdateEmail(newEmail)
                                .addOnSuccessListener(x -> Toast.makeText(this,
                                        "Check " + newEmail + " to confirm the new email",
                                        Toast.LENGTH_LONG).show())
                                .addOnFailureListener(e -> Toast.makeText(this,
                                        "Email not changed: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show());
                    }
                    if (newPassword != null) {
                        user.updatePassword(newPassword)
                                .addOnSuccessListener(x -> {
                                    etPassword.setText("");
                                    Toast.makeText(this, "Password updated",
                                            Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e -> Toast.makeText(this,
                                        "Password not changed: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show());
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Current password is wrong",
                                Toast.LENGTH_SHORT).show());
    }
}