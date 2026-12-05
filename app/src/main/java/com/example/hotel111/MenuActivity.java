package com.example.hotel111;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;

public class MenuActivity extends AppCompatActivity implements FoodAdapter.Listener {

    public static final String EXTRA_TAB = "tab";
    public static final int TAB_BUCKETS = 0;
    public static final int TAB_BURGERS = 1;
    public static final int TAB_SNACKS = 2;
    public static final int TAB_DRINKS = 3;

    private static final String[] CATEGORIES = {"Buckets", "Burgers", "Snacks", "Drinks"};

    private DatabaseHelper db;
    private final ArrayList<Food> shownFoods = new ArrayList<>();
    private FoodAdapter adapter;
    private int currentTab = TAB_BUCKETS;
    private String orderBy = "id";   // SQL ORDER BY used when reading foods

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        MaterialToolbar toolbar = findViewById(R.id.menuToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Food Menu");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);  // back arrow
        }

        // Data source: SQLite database (filled from assets/foods.json on first run)
        db = new DatabaseHelper(this);

        // RecyclerView + custom adapter, 2-column grid
        RecyclerView foodList = findViewById(R.id.foodList);
        foodList.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new FoodAdapter(shownFoods, this);
        foodList.setAdapter(adapter);

        // Tab navigation: each tab shows one category
        TabLayout tabs = findViewById(R.id.categoryTabs);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                loadFoods();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });

        // Open on the tab the user tapped on the Home screen
        currentTab = getIntent().getIntExtra(EXTRA_TAB, TAB_BUCKETS);
        TabLayout.Tab startTab = tabs.getTabAt(currentTab);
        if (startTab != null) startTab.select();
        loadFoods();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void loadFoods() {
        shownFoods.clear();
        shownFoods.addAll(db.getFoods(CATEGORIES[currentTab], orderBy));
        adapter.notifyDataSetChanged();
    }

    // ---------- Options menu ----------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_food_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        }
        if (id == R.id.actionCart) {
            startActivity(new Intent(this, CartActivity.class));
            return true;
        }
        if (id == R.id.actionSortLow) {
            orderBy = "price ASC";
        } else if (id == R.id.actionSortHigh) {
            orderBy = "price DESC";
        } else if (id == R.id.actionSortDefault) {
            orderBy = "id";
        } else {
            return super.onOptionsItemSelected(item);
        }
        loadFoods();
        return true;
    }

    // ---------- Adapter callbacks ----------
    @Override
    public void onAddToCart(Food food) {
        db.addToCart(food);
        Toast.makeText(this, food.name + " added (" + db.getCartCount() + " in cart)",
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onShowDetails(Food food) {
        new AlertDialog.Builder(this)
                .setTitle(food.emoji + "  " + food.name)
                .setMessage(food.description + "\n\nPrice: Rs. " + food.price)
                .setPositiveButton("Add to cart", (d, w) -> onAddToCart(food))
                .setNegativeButton("Close", null)
                .show();
    }

    @Override
    public void onShare(Food food) {
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT,
                "Try the " + food.name + " at 111 Hotel - only Rs. " + food.price + "!");
        startActivity(Intent.createChooser(share, "Share via"));
    }
}
