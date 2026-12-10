package com.example.smartcart;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;

public class PreferencesActivity extends AppCompatActivity {

    public static final String PREFS = "smartcart_prefs";

    private SelectableAdapter dietAdapter, allergenAdapter;
    private SwitchCompat switchNutri, switchUpf;
    private TextView tvMetric, tvImperial;
    private boolean metric = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preferences);

        switchNutri = findViewById(R.id.switchNutri);
        switchUpf = findViewById(R.id.switchUpf);
        tvMetric = findViewById(R.id.tvMetric);
        tvImperial = findViewById(R.id.tvImperial);

        setupLists();
        setupUnits();

        loadSavedSwitches();

        // Go back to whichever screen opened this one (Register or the Main screen)
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
//        TextView tvSkip = findViewById(R.id.tvSkip);
        boolean setupDone = getSharedPreferences(PREFS, MODE_PRIVATE)
                .getBoolean("setup_done", false);

//        if (setupDone) {
//            // Opened from the Main screen: save changes and go back
//            tvSkip.setText("Done");
//            tvSkip.setOnClickListener(v -> {
//                savePreferences();
//                finish();
//            });
//        } else {
//            // First-time setup: keep "Skip for Now"
//            tvSkip.setOnClickListener(v -> {
//                markSetupDone();
//                openMain();
//            });
//        }
        findViewById(R.id.btnComplete).setOnClickListener(v -> {
            savePreferences();
            openMain();
        });
    }

    private void setupLists() {
        // Dietary lifestyles
        List<SelectableItem> diets = new ArrayList<>();
        diets.add(new SelectableItem("Vegetarian",  R.drawable.ic_diet_vegetarian,  false));
        diets.add(new SelectableItem("Dairy-Free",  R.drawable.ic_diet_dairy_free,  false));
        diets.add(new SelectableItem("Vegan",       R.drawable.ic_diet_vegan,       false));
        diets.add(new SelectableItem("Gluten-Free", R.drawable.ic_diet_gluten_free, false));
        diets.add(new SelectableItem("Halal",       R.drawable.ic_diet_halal,       false));
        diets.add(new SelectableItem("Low FODMAP",  R.drawable.ic_diet_fodmap,      false));
        diets.add(new SelectableItem("Keto",        R.drawable.ic_diet_keto,        false));
        applySavedSelection(diets, "diets");

        dietAdapter = new SelectableAdapter(diets, R.layout.item_diet);
        RecyclerView rvDiet = findViewById(R.id.rvDiet);
        FlexboxLayoutManager flex = new FlexboxLayoutManager(this);
        flex.setFlexDirection(FlexDirection.ROW);
        flex.setFlexWrap(FlexWrap.WRAP);
        flex.setJustifyContent(JustifyContent.FLEX_START);
        rvDiet.setLayoutManager(flex);
        rvDiet.setAdapter(dietAdapter);

        // Critical allergens
        List<SelectableItem> allergens = new ArrayList<>();
        allergens.add(new SelectableItem("Peanuts", false));
        allergens.add(new SelectableItem("Tree Nuts", false));
        allergens.add(new SelectableItem("Soy", false));
        allergens.add(new SelectableItem("Milk / Lactose", false));
        allergens.add(new SelectableItem("Eggs", false));
        allergens.add(new SelectableItem("Wheat", false));
        allergens.add(new SelectableItem("Shellfish", false));
        allergens.add(new SelectableItem("Sesame", false));
        applySavedSelection(allergens, "allergens");

        allergenAdapter = new SelectableAdapter(allergens, R.layout.item_allergen);
        RecyclerView rvAllergen = findViewById(R.id.rvAllergen);
        rvAllergen.setLayoutManager(new GridLayoutManager(this, 2));
        rvAllergen.setAdapter(allergenAdapter);
    }

    /** If the user saved choices before, show those instead of the defaults. */
    private void applySavedSelection(List<SelectableItem> items, String key) {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (!sp.contains(key)) return;
        Set<String> saved = sp.getStringSet(key, new HashSet<>());
        for (SelectableItem item : items) {
            item.setSelected(saved.contains(item.getName()));
        }
    }

    private void loadSavedSwitches() {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (sp.contains("nutri_guard")) switchNutri.setChecked(sp.getBoolean("nutri_guard", false));
        if (sp.contains("flag_upf")) switchUpf.setChecked(sp.getBoolean("flag_upf", false));
    }

    private void setupUnits() {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        metric = !"imperial".equals(sp.getString("units", "metric"));
        applyUnits();

        tvMetric.setOnClickListener(v -> {
            metric = true;
            applyUnits();
        });
        tvImperial.setOnClickListener(v -> {
            metric = false;
            applyUnits();
        });
    }

    private void applyUnits() {
        tvMetric.setSelected(metric);
        tvImperial.setSelected(!metric);
    }

    private void savePreferences() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putStringSet("diets", dietAdapter.getSelectedNames())
                .putStringSet("allergens", allergenAdapter.getSelectedNames())
                .putBoolean("nutri_guard", switchNutri.isChecked())
                .putBoolean("flag_upf", switchUpf.isChecked())
                .putString("units", metric ? "metric" : "imperial")
                .putBoolean("setup_done", true)
                .apply();
    }

    private void markSetupDone() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putBoolean("setup_done", true)
                .apply();
    }

    private void openMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}