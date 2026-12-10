package com.example.smartcart;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.smartcart.db.AppDatabase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvScanned, tvAdded;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvScanned = findViewById(R.id.tvScanned);
        tvAdded = findViewById(R.id.tvAdded);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.rowSettings).setOnClickListener(v -> {
            // Settings = halaman Preferences (diet, alergi, Nutri-Score guard)
            startActivity(new Intent(this, PreferencesActivity.class));
        });
        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());

        loadProfile();
        loadStats();
    }

    /** Statistik dibaca dari database Room (LiveData, otomatis update). */
    private void loadStats() {
        AppDatabase db = AppDatabase.get(this);
        db.scanHistoryDao().observeCount().observe(this, n -> tvScanned.setText(String.valueOf(n)));
        db.shoppingItemDao().observeCount().observe(this, n -> tvAdded.setText(String.valueOf(n)));
    }

    private void loadProfile() {
        // FIREBASE: ambil user yang sedang login
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            goToLogin();
            return;
        }

        tvEmail.setText(user.getEmail());

        FirebaseFirestore.getInstance().collection("users").document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;
                    String name = doc.getString("name");
                    if (name != null) tvName.setText(name);

                    Long scanned = doc.getLong("productsScanned");
                    Long added = doc.getLong("itemsAdded");
                    tvScanned.setText(String.valueOf(scanned != null ? scanned : 0));
                    tvAdded.setText(String.valueOf(added != null ? added : 0));
                });
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Log out")
                .setMessage("Are you sure you want to log out?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Log out", (d, w) -> {
                    FirebaseAuth.getInstance().signOut(); // FIREBASE
                    goToLogin();
                })
                .show();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}