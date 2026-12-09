package com.example.smartcart;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.flexbox.FlexboxLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class MainActivity extends AppCompatActivity {

    private static final String KEY_SHOPPING_LIST = "shopping_list";

    private SharedPreferences prefs;

    private TextView tvGreeting, tvName, tvNoFilters, tvListCount, tvEmptyList;
    private FlexboxLayout chipGroup;
    private EditText etSearch, etNewItem;

    private final List<ShoppingItem> shoppingItems = new ArrayList<>();
    private ShoppingListAdapter shoppingAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        prefs = getSharedPreferences(PreferencesActivity.PREFS, MODE_PRIVATE);

        tvGreeting = findViewById(R.id.tvGreeting);
        tvName = findViewById(R.id.tvName);
        tvNoFilters = findViewById(R.id.tvNoFilters);
        tvListCount = findViewById(R.id.tvListCount);
        tvEmptyList = findViewById(R.id.tvEmptyList);
        chipGroup = findViewById(R.id.chipGroup);
        etSearch = findViewById(R.id.etSearch);
        etNewItem = findViewById(R.id.etNewItem);

        setupHeader();
        setupSearchAndScan();
        setupShoppingList();

        findViewById(R.id.btnProfile).setOnClickListener(v -> openProfile());
        findViewById(R.id.tvEditFilters).setOnClickListener(v -> openPreferences());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload every time we come back, e.g. after editing preferences
        loadFilters();
    }

    // ---------- Header ----------

    private void setupHeader() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting;
        if (hour < 12) greeting = "Good morning";
        else if (hour < 18) greeting = "Good afternoon";
        else greeting = "Good evening";
        tvGreeting.setText(greeting);

        String name = prefs.getString("user_name", "");
        tvName.setText(name.isEmpty() ? "Hi there" : "Hi, " + name);
    }

    // ---------- Search + scan ----------

    private void setupSearchAndScan() {
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String query = etSearch.getText().toString().trim();
                if (!query.isEmpty()) {
                    // TODO: open a search results screen
                    Toast.makeText(this, "Search for \"" + query + "\" is coming soon",
                            Toast.LENGTH_SHORT).show();
                }
                return true;
            }
            return false;
        });

        findViewById(R.id.cardScan).setOnClickListener(v -> {
            // TODO: open the barcode scanner screen
            Toast.makeText(this, "Barcode scanner is coming soon", Toast.LENGTH_SHORT).show();
        });
    }

    // ---------- Filters (from the Preferences screen) ----------

    private void loadFilters() {
        chipGroup.removeAllViews();

        // TreeSet keeps the chips in alphabetical order
        Set<String> diets = new TreeSet<>(prefs.getStringSet("diets", new HashSet<>()));
        Set<String> allergens = new TreeSet<>(prefs.getStringSet("allergens", new HashSet<>()));

        for (String diet : diets) {
            addChip(diet, false);
        }
        for (String allergen : allergens) {
            addChip("No " + allergen, true);
        }
        if (prefs.getBoolean("nutri_guard", false)) {
            addChip("Nutri-Score guard", false);
        }
        if (prefs.getBoolean("flag_upf", false)) {
            addChip("Flag ultra-processed", false);
        }

        boolean empty = chipGroup.getChildCount() == 0;
        tvNoFilters.setVisibility(empty ? View.VISIBLE : View.GONE);
        chipGroup.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void addChip(String text, boolean isAllergen) {
        TextView chip = new TextView(this);
        chip.setText(text);
        chip.setTextSize(12);
        chip.setPadding(dp(12), dp(6), dp(12), dp(6));
        chip.setBackgroundResource(isAllergen ? R.drawable.bg_chip_allergen : R.drawable.bg_chip);
        chip.setTextColor(ContextCompat.getColor(this, isAllergen ? R.color.sc_red : R.color.primary));

        FlexboxLayout.LayoutParams lp = new FlexboxLayout.LayoutParams(
                FlexboxLayout.LayoutParams.WRAP_CONTENT, FlexboxLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(4), dp(8), dp(4));
        chipGroup.addView(chip, lp);
    }

    private void openPreferences() {
        startActivity(new Intent(this, PreferencesActivity.class));
    }

    private void openProfile() {
        startActivity(new Intent(this, ProfileActivity.class));
    }

    // ---------- Shopping list ----------

    private void setupShoppingList() {
        loadShoppingList();

        shoppingAdapter = new ShoppingListAdapter(shoppingItems, this::onShoppingListChanged);
        RecyclerView rv = findViewById(R.id.rvShopping);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(shoppingAdapter);

        findViewById(R.id.btnAddItem).setOnClickListener(v -> addItem());
        etNewItem.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addItem();
                return true;
            }
            return false;
        });

        findViewById(R.id.tvClearDone).setOnClickListener(v -> clearDoneItems());

        updateListSummary();
    }

    private void addItem() {
        String name = etNewItem.getText().toString().trim();
        if (name.isEmpty()) {
            etNewItem.setError("Type an item first");
            return;
        }
        shoppingItems.add(new ShoppingItem(name, false));
        shoppingAdapter.notifyItemInserted(shoppingItems.size() - 1);
        etNewItem.setText("");
        onShoppingListChanged();
    }

    private void clearDoneItems() {
        boolean removedAny = false;
        for (int i = shoppingItems.size() - 1; i >= 0; i--) {
            if (shoppingItems.get(i).isChecked()) {
                shoppingItems.remove(i);
                shoppingAdapter.notifyItemRemoved(i);
                removedAny = true;
            }
        }
        if (removedAny) {
            onShoppingListChanged();
        } else {
            Toast.makeText(this, "No ticked items to clear", Toast.LENGTH_SHORT).show();
        }
    }

    private void onShoppingListChanged() {
        saveShoppingList();
        updateListSummary();
    }

    private void updateListSummary() {
        int total = shoppingItems.size();
        int done = 0;
        for (ShoppingItem item : shoppingItems) {
            if (item.isChecked()) done++;
        }

        String count = total + (total == 1 ? " item" : " items");
        if (done > 0) count += " · " + done + " done";
        tvListCount.setText(count);

        tvEmptyList.setVisibility(total == 0 ? View.VISIBLE : View.GONE);
    }

    /** Saves the list on the phone as JSON, e.g. [{"name":"Milk","checked":false}] */
    private void saveShoppingList() {
        JSONArray array = new JSONArray();
        try {
            for (ShoppingItem item : shoppingItems) {
                JSONObject obj = new JSONObject();
                obj.put("name", item.getName());
                obj.put("checked", item.isChecked());
                array.put(obj);
            }
        } catch (JSONException e) {
            return;
        }
        prefs.edit().putString(KEY_SHOPPING_LIST, array.toString()).apply();
    }

    private void loadShoppingList() {
        shoppingItems.clear();
        String json = prefs.getString(KEY_SHOPPING_LIST, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                shoppingItems.add(new ShoppingItem(
                        obj.getString("name"), obj.optBoolean("checked", false)));
            }
        } catch (JSONException e) {
            // Saved data was broken; start with an empty list
            shoppingItems.clear();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
