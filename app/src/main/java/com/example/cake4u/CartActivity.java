package com.example.cake4u;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;

public class CartActivity extends AppCompatActivity {

    ListView lvCartItems;
    TextView tvTotalPrice;
    Button btnCheckout;
    DatabaseHelper db;
    CartAdapter adapter;
    ArrayList<CartItem> cartList;
    BottomNavigationView bottomNavigationView;

    int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        db = new DatabaseHelper(this);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = prefs.getInt("current_user_id", -1);

        lvCartItems = findViewById(R.id.lvCartItems);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        btnCheckout = findViewById(R.id.btnCheckout);
        bottomNavigationView = findViewById(R.id.bottom_nav);

        if (currentUserId == -1) {
            Toast.makeText(this, "Vui lòng đăng nhập!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        loadCartData();

        // Xóa món (Sự kiện Long Click cũ - Vẫn giữ để dự phòng)
        lvCartItems.setOnItemLongClickListener((parent, view, position, id) -> {
            showDeleteConfirmDialog(cartList.get(position).getId());
            return true;
        });

        // --- XỬ LÝ NÚT THANH TOÁN ---
        btnCheckout.setOnClickListener(v -> {
            ArrayList<Integer> selectedIds = new ArrayList<>();
            double finalTotal = 0;

            for (CartItem item : cartList) {
                if (item.isSelected()) {
                    selectedIds.add(item.getId());
                    finalTotal += (item.getPrice() * item.getQuantity());
                }
            }

            if (selectedIds.isEmpty()) {
                Toast.makeText(CartActivity.this, "Vui lòng tích chọn món cần mua!", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
                intent.putExtra("TOTAL_AMOUNT", finalTotal);
                intent.putIntegerArrayListExtra("SELECTED_IDS", selectedIds);
                startActivity(intent);
            }
        });

        // Menu Navigation
        bottomNavigationView.setSelectedItemId(R.id.nav_cart);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                overridePendingTransition(0, 0); return true;
            } else if (id == R.id.nav_product) {
                startActivity(new Intent(getApplicationContext(), ProductActivity.class));
                overridePendingTransition(0, 0); return true;
            } else if (id == R.id.nav_cart) return true;
            else if (id == R.id.nav_account) {
                startActivity(new Intent(getApplicationContext(), AccountActivity.class));
                overridePendingTransition(0, 0); return true;
            }
            return false;
        });
    }

    private void loadCartData() {
        cartList = new ArrayList<>();

        Cursor cursor = db.getCartItems(currentUserId);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                try {
                    int cartId = cursor.getInt(0);
                    String name = cursor.getString(1);
                    double price = cursor.getDouble(2);
                    int quantity = cursor.getInt(3);
                    String imageUri = (cursor.getColumnCount() > 4) ? cursor.getString(4) : "";

                    cartList.add(new CartItem(cartId, name, price, quantity, imageUri));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
            cursor.close();
        }

        // --- GẮN ADAPTER VỚI INTERFACE MỚI ---
        adapter = new CartAdapter(this, cartList, new CartAdapter.OnCartChangeListener() {
            @Override
            public void onTotalChange() {
                calculateTotal(); // Tính lại tiền khi tích chọn
            }

            @Override
            public void onDelete(int cartId) {
                showDeleteConfirmDialog(cartId); // Gọi hàm xóa khi bấm thùng rác
            }
        });

        lvCartItems.setAdapter(adapter);
        calculateTotal();
    }

    private void calculateTotal() {
        double total = 0;
        for (CartItem item : cartList) {
            if (item.isSelected()) {
                total += (item.getPrice() * item.getQuantity());
            }
        }
        tvTotalPrice.setText(String.format("%,.0f VND", total));
    }

    private void showDeleteConfirmDialog(int cartId) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa sản phẩm")
                .setMessage("Bạn có muốn xóa món này khỏi giỏ hàng?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (db.deleteCartItem(cartId)) {
                        Toast.makeText(this, "Đã xóa!", Toast.LENGTH_SHORT).show();
                        loadCartData(); // Load lại danh sách sau khi xóa
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = prefs.getInt("current_user_id", -1);

        loadCartData();
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_cart);
        }
    }
}