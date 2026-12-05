package com.example.hotel111;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * SQLite database for the app.
 *  - "foods" table: the menu. Filled once from the external file assets/foods.json.
 *  - "cart"  table: items the user added to the cart (My Orders).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "hotel111.db";
    private static final int DB_VERSION = 1;

    private final Context context;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context.getApplicationContext();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE foods (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, emoji TEXT, price INTEGER, category TEXT, description TEXT)");

        db.execSQL("CREATE TABLE cart (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "food_id INTEGER UNIQUE, name TEXT, emoji TEXT, price INTEGER, quantity INTEGER)");

        loadFoodsFromJson(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS foods");
        db.execSQL("DROP TABLE IF EXISTS cart");
        onCreate(db);
    }

    // ---------- External data source: read assets/foods.json and insert into SQLite ----------
    private void loadFoodsFromJson(SQLiteDatabase db) {
        try (InputStream in = context.getAssets().open("foods.json")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int n;
            while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            String json = out.toString(StandardCharsets.UTF_8.name());

            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                ContentValues values = new ContentValues();
                values.put("name", o.getString("name"));
                values.put("emoji", o.getString("emoji"));
                values.put("price", o.getInt("price"));
                values.put("category", o.getString("category"));
                values.put("description", o.getString("description"));
                db.insert("foods", null, values);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------- Foods ----------
    public ArrayList<Food> getFoods(String category, String orderBy) {
        ArrayList<Food> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query("foods", null, "category = ?", new String[]{category},
                null, null, orderBy);
        while (c.moveToNext()) {
            list.add(new Food(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("name")),
                    c.getString(c.getColumnIndexOrThrow("emoji")),
                    c.getInt(c.getColumnIndexOrThrow("price")),
                    c.getString(c.getColumnIndexOrThrow("category")),
                    c.getString(c.getColumnIndexOrThrow("description"))));
        }
        c.close();
        return list;
    }

    // ---------- Cart ----------
    public void addToCart(Food food) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.rawQuery("SELECT quantity FROM cart WHERE food_id = ?",
                new String[]{String.valueOf(food.id)});
        if (c.moveToFirst()) {
            // Already in cart: increase quantity
            db.execSQL("UPDATE cart SET quantity = quantity + 1 WHERE food_id = ?",
                    new Object[]{food.id});
        } else {
            ContentValues values = new ContentValues();
            values.put("food_id", food.id);
            values.put("name", food.name);
            values.put("emoji", food.emoji);
            values.put("price", food.price);
            values.put("quantity", 1);
            db.insert("cart", null, values);
        }
        c.close();
    }

    public ArrayList<CartItem> getCart() {
        ArrayList<CartItem> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM cart ORDER BY id", null);
        while (c.moveToNext()) {
            list.add(new CartItem(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("name")),
                    c.getString(c.getColumnIndexOrThrow("emoji")),
                    c.getInt(c.getColumnIndexOrThrow("price")),
                    c.getInt(c.getColumnIndexOrThrow("quantity"))));
        }
        c.close();
        return list;
    }

    public int getCartCount() {
        Cursor c = getReadableDatabase().rawQuery("SELECT SUM(quantity) FROM cart", null);
        int count = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return count;
    }

    public void updateQuantity(int cartId, int quantity) {
        if (quantity <= 0) {
            deleteCartItem(cartId);
            return;
        }
        ContentValues values = new ContentValues();
        values.put("quantity", quantity);
        getWritableDatabase().update("cart", values, "id = ?", new String[]{String.valueOf(cartId)});
    }

    public void deleteCartItem(int cartId) {
        getWritableDatabase().delete("cart", "id = ?", new String[]{String.valueOf(cartId)});
    }

    public void clearCart() {
        getWritableDatabase().delete("cart", null, null);
    }
}
