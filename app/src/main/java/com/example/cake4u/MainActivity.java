package com.example.cake4u;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    GridView gvHotProducts;
    Button btnAdmin;

    // Khai báo các nút điều hướng phụ
    Button btnNavAbout, btnNavCustom;

    DatabaseHelper db;
    ArrayList<Product> productList;
    ProductAdapter adapter;
    BottomNavigationView bottomNavigationView;
    ViewFlipper viewFlipper;

    // Khai báo các View cấu hình
    androidx.cardview.widget.CardView cvSale, cvNew;
    TextView tvSaleText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        // 1. Ánh xạ View chính
        gvHotProducts = findViewById(R.id.gvHotProducts);
        btnAdmin = findViewById(R.id.btnAdminPanel);
        bottomNavigationView = findViewById(R.id.bottom_nav);
        viewFlipper = findViewById(R.id.viewFlipper);

        // 2. Ánh xạ View cấu hình (Giảm giá/Hàng mới)
        cvSale = findViewById(R.id.cvSale);
        cvNew = findViewById(R.id.cvNew);
        tvSaleText = findViewById(R.id.tvSaleText);

        // 3. Ánh xạ Nút Điều hướng (MỚI THÊM)
        btnNavAbout = findViewById(R.id.btnNavAbout);
        btnNavCustom = findViewById(R.id.btnNavCustom);

        // --- CẤU HÌNH BANNER ---
        viewFlipper.setInAnimation(this, android.R.anim.slide_in_left);
        viewFlipper.setOutAnimation(this, android.R.anim.slide_out_right);
        viewFlipper.setFlipInterval(3000);
        viewFlipper.setAutoStart(true);

        // --- KIỂM TRA QUYỀN ADMIN ---
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String role = prefs.getString("current_role", "user");

        if (role.equals("admin")) {
            btnAdmin.setVisibility(View.VISIBLE);
            btnAdmin.setOnClickListener(v -> startActivity(new Intent(this, AdminActivity.class)));
        }

        // --- XỬ LÝ SỰ KIỆN CÁC NÚT ĐIỀU HƯỚNG (MỚI) ---

        // Nút Về Shop -> Mở AboutActivity
        if (btnNavAbout != null) {
            btnNavAbout.setOnClickListener(v -> startActivity(new Intent(this, AboutActivity.class)));
        }

        // Nút Đặt Riêng -> Mở CustomOrderActivity (Cần đăng nhập)
        if (btnNavCustom != null) {
            btnNavCustom.setOnClickListener(v -> {
                int userId = prefs.getInt("current_user_id", -1);
                if (userId == -1) {
                    Toast.makeText(this, "Vui lòng đăng nhập để đặt bánh!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, LoginActivity.class));
                } else {
                    startActivity(new Intent(this, CustomOrderActivity.class));
                }
            });
        }

        // --- LOAD DỮ LIỆU ---
        loadHotProducts();
        updateUIFromConfig();

        // Sự kiện click sản phẩm
        gvHotProducts.setOnItemClickListener((parent, view, position, id) -> {
            Product selected = productList.get(position);
            Intent intent = new Intent(MainActivity.this, ProductDetailActivity.class);
            intent.putExtra("id", selected.getId());
            intent.putExtra("name", selected.getName());
            intent.putExtra("price", selected.getPrice());
            intent.putExtra("desc", selected.getDescription());
            intent.putExtra("imageUri", selected.getImageUri());
            startActivity(intent);
        });

        // Menu Navigation
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) return true;
            else if (itemId == R.id.nav_product) {
                startActivity(new Intent(this, ProductActivity.class));
                overridePendingTransition(0, 0); return true;
            } else if (itemId == R.id.nav_cart) {
                startActivity(new Intent(this, CartActivity.class));
                overridePendingTransition(0, 0); return true;
            } else if (itemId == R.id.nav_account) {
                startActivity(new Intent(this, AccountActivity.class));
                overridePendingTransition(0, 0); return true;
            }
            return false;
        });
    }

    private void updateUIFromConfig() {
        Cursor c = db.getConfig();
        if (c != null && c.moveToFirst()) {
            boolean showSale = c.getInt(1) == 1;
            int percent = c.getInt(2);
            boolean showNew = c.getInt(3) == 1;

            if (showSale) {
                cvSale.setVisibility(View.VISIBLE);
                tvSaleText.setText("GIẢM GIÁ\n" + percent + "%\n" + "CHO TẤT CẢ\n ĐƠN HÀNG");
            } else {
                cvSale.setVisibility(View.GONE);
            }

            if (showNew) {
                cvNew.setVisibility(View.VISIBLE);
            } else {
                cvNew.setVisibility(View.GONE);
            }
            c.close();
        }
    }

    private void loadHotProducts() {
        productList = new ArrayList<>();
        Cursor cursor = db.getHotProducts();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                String desc = cursor.getString(2);
                double price = cursor.getDouble(3);
                String cat = cursor.getString(4);
                String imageUri = cursor.getString(5);
                productList.add(new Product(id, name, desc, price, cat, imageUri));
            } while (cursor.moveToNext());
            cursor.close();
        }
        adapter = new ProductAdapter(this, productList);
        gvHotProducts.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
        loadHotProducts();
        updateUIFromConfig();

        if (viewFlipper != null && !viewFlipper.isFlipping()) {
            viewFlipper.startFlipping();
        }
    }
}