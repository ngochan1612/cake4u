package com.example.cake4u;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.GridView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import android.graphics.Typeface;
import android.widget.EditText;
import android.widget.ImageView;

public class ProductActivity extends AppCompatActivity {

    GridView gvProducts;
    SearchView searchView;
    Button btnAll, btnSweet, btnSalt, btnCold;
    DatabaseHelper db;
    ArrayList<Product> productList;
    ProductAdapter adapter;
    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product);

        db = new DatabaseHelper(this);
        gvProducts = findViewById(R.id.gvAllProducts);
        searchView = findViewById(R.id.searchView);
        bottomNavigationView = findViewById(R.id.bottom_nav);

        // Ánh xạ nút lọc
        btnAll = findViewById(R.id.btnCatAll);
        btnSweet = findViewById(R.id.btnCatMousse);
        btnSalt = findViewById(R.id.btnCatZodiac);
        btnCold = findViewById(R.id.btnCatRose);

        // Mặc định chọn "Tất cả"
        loadProducts(null, null);
        updateFilterButtonUI(btnAll); // Sáng nút "Tất cả" đầu tiên

        // --- SỰ KIỆN LỌC DANH MỤC ---
        EditText searchEditText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);

        if (searchEditText != null) {
            // 2. Chỉnh màu chữ (Ví dụ màu đen)
            searchEditText.setTextColor(getResources().getColor(R.color.black));

            // 3. Chỉnh màu chữ gợi ý (Hint)
            searchEditText.setHintTextColor(Color.GRAY);

            // (Tùy chọn) Chỉnh cỡ chữ
            searchEditText.setTextSize(16);
        }
        ImageView searchIcon = searchView.findViewById(androidx.appcompat.R.id.search_mag_icon);
        if (searchIcon != null) {
            // Đổi sang màu Đen (hoặc màu bạn thích)
            searchIcon.setColorFilter(Color.BLACK);

            // Nếu muốn màu khác, ví dụ màu Cam:
            // searchIcon.setColorFilter(Color.parseColor("#FF9800"));
        }
        // (Mẹo thêm) Đổi màu luôn nút Xóa (dấu X) cho đồng bộ
        ImageView closeIcon = searchView.findViewById(androidx.appcompat.R.id.search_close_btn);
        if (closeIcon != null) {
            closeIcon.setColorFilter(Color.BLACK); // Màu đen
        }

        btnAll.setOnClickListener(v -> {
            loadProducts(null, null);
            updateFilterButtonUI(btnAll); // Đổi màu
        });

        btnSweet.setOnClickListener(v -> {
            loadProducts(null, "Bánh Mousse");
            updateFilterButtonUI(btnSweet);
        });

        btnSalt.setOnClickListener(v -> {
            loadProducts(null, "Bánh Kem Cung Hoàng Đạo"); // Sửa lại tên danh mục cho khớp XML của bạn
            updateFilterButtonUI(btnSalt);
        });

        btnCold.setOnClickListener(v -> {
            loadProducts(null, "Bánh Kem Hoa"); // Sửa lại tên danh mục cho khớp
            updateFilterButtonUI(btnCold);
        });

        // ... (Phần tìm kiếm và menu giữ nguyên) ...

        // --- TÌM KIẾM ---
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { loadProducts(query, null); return false; }
            @Override
            public boolean onQueryTextChange(String newText) { loadProducts(newText, null); return false; }
        });

        // Click xem chi tiết
        gvProducts.setOnItemClickListener((parent, view, position, id) -> {
            Product selected = productList.get(position);
            Intent intent = new Intent(ProductActivity.this, ProductDetailActivity.class);
            intent.putExtra("id", selected.getId());
            intent.putExtra("name", selected.getName());
            intent.putExtra("price", selected.getPrice());
            intent.putExtra("desc", selected.getDescription());
            intent.putExtra("imageUri", selected.getImageUri());
            startActivity(intent);
        });

        // --- MENU NAVIGATION ---
        bottomNavigationView.setSelectedItemId(R.id.nav_product);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_product) {
                return true;
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(this, CartActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_account) {
                startActivity(new Intent(this, AccountActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    // --- HÀM ĐỔI MÀU NÚT ---
    private void updateFilterButtonUI(Button selectedBtn) {
        // 1. Reset tất cả về màu xám (#9E9E9E)
        int colorGray = Color.parseColor("#9E9E9E");
        btnAll.setBackgroundTintList(ColorStateList.valueOf(colorGray));
        btnSweet.setBackgroundTintList(ColorStateList.valueOf(colorGray));
        btnSalt.setBackgroundTintList(ColorStateList.valueOf(colorGray));
        btnCold.setBackgroundTintList(ColorStateList.valueOf(colorGray));

        // 2. Đặt nút được chọn thành màu cam/xanh (#2196F3 hoặc #FF9800)
        int colorActive = Color.parseColor("#2196F3"); // Bạn có thể đổi thành mã màu bạn thích
        selectedBtn.setBackgroundTintList(ColorStateList.valueOf(colorActive));
    }

    private void loadProducts(String keyword, String category) {
        productList = new ArrayList<>();
        Cursor cursor;

        if (keyword != null && !keyword.isEmpty()) {
            cursor = db.searchProducts(keyword);
        } else if (category != null) {
            cursor = db.getProductsByCategory(category);
        } else {
            cursor = db.getAllProducts();
        }

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                String desc = cursor.getString(2);
                double price = cursor.getDouble(3);
                String cat = cursor.getString(4);
                String img = cursor.getString(5);
                productList.add(new Product(id, name, desc, price, cat, img));
            } while (cursor.moveToNext());
            cursor.close();
        }
        adapter = new ProductAdapter(this, productList);
        gvProducts.setAdapter(adapter);
    }
}