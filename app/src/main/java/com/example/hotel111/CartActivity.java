package com.example.hotel111;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;

public class CartActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private final ArrayList<CartItem> cart = new ArrayList<>();
    private ArrayAdapter<CartItem> adapter;
    private ListView cartList;
    private TextView tvTotal, tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        MaterialToolbar toolbar = findViewById(R.id.cartToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Cart");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);
        cartList = findViewById(R.id.cartList);
        tvTotal = findViewById(R.id.tvTotal);
        tvEmpty = findViewById(R.id.tvEmpty);

        // Default adapter: ArrayAdapter with Android's built-in row layout.
        // It shows CartItem.toString() for each row.
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, cart);
        cartList.setAdapter(adapter);

        // Normal tap on a row
        cartList.setOnItemClickListener((parent, view, position, id) ->
                Toast.makeText(this, "Long-press to edit " + cart.get(position).name,
                        Toast.LENGTH_SHORT).show());

        // Context menu appears on long-press of a list row
        registerForContextMenu(cartList);

        findViewById(R.id.btnPlaceOrder).setOnClickListener(v -> placeOrder());

        loadCart();
    }

    private void loadCart() {
        cart.clear();
        cart.addAll(db.getCart());
        adapter.notifyDataSetChanged();

        int total = 0;
        for (CartItem item : cart) total += item.total();
        tvTotal.setText("Total: Rs. " + total);

        boolean empty = cart.isEmpty();
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        cartList.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void placeOrder() {
        if (cart.isEmpty()) {
            Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Place order?")
                .setMessage(tvTotal.getText())
                .setPositiveButton("Confirm", (d, w) -> {
                    db.clearCart();
                    loadCart();
                    Toast.makeText(this, "Order placed! 🎉", Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ---------- Context menu (item-specific actions) ----------
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) menuInfo;
        menu.setHeaderTitle(cart.get(info.position).name);
        getMenuInflater().inflate(R.menu.cart_context, menu);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        CartItem selected = cart.get(info.position);
        int id = item.getItemId();

        if (id == R.id.ctxIncrease) {
            db.updateQuantity(selected.id, selected.quantity + 1);
        } else if (id == R.id.ctxDecrease) {
            db.updateQuantity(selected.id, selected.quantity - 1);   // 0 removes it
        } else if (id == R.id.ctxDelete) {
            db.deleteCartItem(selected.id);
            Toast.makeText(this, selected.name + " removed", Toast.LENGTH_SHORT).show();
        } else {
            return super.onContextItemSelected(item);
        }
        loadCart();
        return true;
    }

    // ---------- Options menu (screen-level actions) ----------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.cart_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        }
        if (id == R.id.actionAddMore) {
            startActivity(new Intent(this, MenuActivity.class));
            finish();
            return true;
        }
        if (id == R.id.actionClearCart) {
            db.clearCart();
            loadCart();
            Toast.makeText(this, "Cart cleared", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
