package com.example.hotel111;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

// Custom adapter: shows each Food as a card in the RecyclerView
public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodHolder> {

    // The Activity implements this to react to clicks (it owns the database)
    public interface Listener {
        void onAddToCart(Food food);
        void onShowDetails(Food food);
        void onShare(Food food);
    }

    private final ArrayList<Food> foods;
    private final Listener listener;

    public FoodAdapter(ArrayList<Food> foods, Listener listener) {
        this.foods = foods;
        this.listener = listener;
    }

    public static class FoodHolder extends RecyclerView.ViewHolder {

        TextView name, emoji, price;
        Button add;
        ImageButton more;

        public FoodHolder(View view) {
            super(view);
            name = view.findViewById(R.id.tvFoodName);
            emoji = view.findViewById(R.id.tvFoodEmoji);
            price = view.findViewById(R.id.tvFoodPrice);
            add = view.findViewById(R.id.btnAdd);
            more = view.findViewById(R.id.btnMore);
        }
    }

    @NonNull
    @Override
    public FoodHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food, parent, false);
        return new FoodHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodHolder holder, int position) {
        Food food = foods.get(position);

        holder.name.setText(food.name);
        holder.emoji.setText(food.emoji);
        holder.price.setText("Rs. " + food.price);

        holder.add.setOnClickListener(v -> listener.onAddToCart(food));
        holder.itemView.setOnClickListener(v -> listener.onShowDetails(food));

        // PopupMenu: extra options for this one item, anchored to the ⋮ button
        holder.more.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(v.getContext(), v);
            popup.getMenuInflater().inflate(R.menu.food_popup, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.popupAdd) {
                    listener.onAddToCart(food);
                } else if (id == R.id.popupDetails) {
                    listener.onShowDetails(food);
                } else if (id == R.id.popupShare) {
                    listener.onShare(food);
                }
                return true;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return foods.size();
    }
}
