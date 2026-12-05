package com.example.hotel111;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

public class HomeActivity extends AppCompatActivity {

    private DrawerLayout drawer;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // ---------- Toolbar (hosts the hamburger + three-dot options menu) ----------
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            // The big "111 Hotel" title is already in the page content
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // ---------- Existing home content ----------
        String name = getSharedPreferences("user", MODE_PRIVATE).getString("name", "Admin");
        TextView tvHello = findViewById(R.id.tvHello);
        tvHello.setText("Hello, " + name + "!");

        // Category cards open the food menu on the matching tab
        findViewById(R.id.cardBuckets).setOnClickListener(v -> openMenu(MenuActivity.TAB_BUCKETS));
        findViewById(R.id.cardBurgers).setOnClickListener(v -> openMenu(MenuActivity.TAB_BURGERS));
        findViewById(R.id.cardSnacks).setOnClickListener(v -> openMenu(MenuActivity.TAB_SNACKS));
        findViewById(R.id.cardDrinks).setOnClickListener(v -> openMenu(MenuActivity.TAB_DRINKS));
        findViewById(R.id.cardDeals).setOnClickListener(v -> showToast("Deals"));

        View.OnClickListener openProfile = v ->
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
        findViewById(R.id.cardProfile).setOnClickListener(openProfile);
        findViewById(R.id.btnProfile).setOnClickListener(openProfile);

        // ---------- Navigation drawer ----------
        drawer = findViewById(R.id.drawerLayout);
        toolbar.setNavigationOnClickListener(v -> drawer.openDrawer(GravityCompat.START));

        NavigationView navigation = findViewById(R.id.navigationView);
        navigation.setCheckedItem(R.id.drawerHome);
        navigation.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.drawerHome) {
                // Already on Home
            } else if (id == R.id.drawerMenu) {
                openMenu(MenuActivity.TAB_BUCKETS);
            } else if (id == R.id.drawerOrders) {
                startActivity(new Intent(this, CartActivity.class));
            } else if (id == R.id.drawerProfile) {
                startActivity(new Intent(this, ProfileActivity.class));
            } else if (id == R.id.drawerLogout) {
                logout();
            } else {
                showToast(item.getTitle().toString());
            }

            drawer.closeDrawer(GravityCompat.START);
            // Only keep "Home" highlighted, since the others open new screens
            return id == R.id.drawerHome;
        });

        // Back button closes the drawer first
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                    setEnabled(true);
                }
            }
        });

        // ---------- Bottom navigation ----------
        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                return true;
            }

            if (id == R.id.nav_menu) {
                openMenu(MenuActivity.TAB_BUCKETS);
                return true;
            }

            if (id == R.id.nav_deals) {
                showToast("Deals");
                return true;
            }

            if (id == R.id.nav_profile) {
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
                return true;
            }

            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Coming back from another screen, highlight Home again
        bottomNav.setSelectedItemId(R.id.nav_home);
    }

    // ---------- Three-dot options menu ----------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.actionCart) {
            startActivity(new Intent(this, CartActivity.class));
            return true;
        }

        if (id == R.id.actionSettings) {
            showToast("Settings");
            return true;
        }

        if (id == R.id.actionHelp) {
            showToast("Help");
            return true;
        }

        if (id == R.id.actionLogout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void openMenu(int tab) {
        Intent intent = new Intent(this, MenuActivity.class);
        intent.putExtra(MenuActivity.EXTRA_TAB, tab);
        startActivity(intent);
    }

    private void logout() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showToast(String item) {
        Toast.makeText(this, item + " coming soon", Toast.LENGTH_SHORT).show();
    }
}
