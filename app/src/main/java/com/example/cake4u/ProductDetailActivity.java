package com.example.cake4u;

import android.content.SharedPreferences; // Import thêm cái này
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class ProductDetailActivity extends AppCompatActivity {
    TextView tvName, tvPrice, tvDesc, tvQuantity;
    ImageView imgDetail;
    Button btnAddToCart, btnPlus, btnMinus;

    DatabaseHelper db;
    int productId;

    // Biến lưu số lượng khách chọn (Mặc định 1)
    int currentQuantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        db = new DatabaseHelper(this);

        // Lấy dữ liệu từ Intent
        productId = getIntent().getIntExtra("id", -1);
        String name = getIntent().getStringExtra("name");
        double price = getIntent().getDoubleExtra("price", 0);
        String desc = getIntent().getStringExtra("desc");
        String imageUri = getIntent().getStringExtra("imageUri");

        // Ánh xạ View
        imgDetail = findViewById(R.id.imgProductDetail);
        tvName = findViewById(R.id.tvDetailName);
        tvPrice = findViewById(R.id.tvDetailPrice);
        tvDesc = findViewById(R.id.tvDetailDesc);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        ImageButton btnBack = findViewById(R.id.btnBack);

        // Ánh xạ bộ chọn số lượng
        tvQuantity = findViewById(R.id.tvQuantity);
        btnPlus = findViewById(R.id.btnPlus);
        btnMinus = findViewById(R.id.btnMinus);

        // Nút Back
        btnBack.setOnClickListener(v -> finish());

        // Hiển thị dữ liệu
        tvName.setText(name);
        tvPrice.setText(String.format("%,.0f VND", price));
        tvDesc.setText(desc);

        // Hiển thị ảnh
        if (imageUri != null && !imageUri.isEmpty()) {
            try {
                imgDetail.setImageURI(Uri.parse(imageUri));
            } catch (Exception e) { imgDetail.setImageResource(R.mipmap.ic_launcher); }
        } else {
            imgDetail.setImageResource(R.mipmap.ic_launcher);
        }

        // --- XỬ LÝ TĂNG GIẢM SỐ LƯỢNG ---
        btnPlus.setOnClickListener(v -> {
            currentQuantity++;
            tvQuantity.setText(String.valueOf(currentQuantity));
        });

        btnMinus.setOnClickListener(v -> {
            if (currentQuantity > 1) {
                currentQuantity--;
                tvQuantity.setText(String.valueOf(currentQuantity));
            }
        });

        // --- XỬ LÝ THÊM VÀO GIỎ (CẬP NHẬT) ---
        btnAddToCart.setOnClickListener(v -> {
            // 1. Lấy ID người dùng đang đăng nhập
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            int userId = prefs.getInt("current_user_id", -1);

            if (userId == -1) {
                Toast.makeText(this, "Phiên đăng nhập hết hạn, vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (productId != -1) {
                // 2. Truyền userId vào hàm addToCart
                boolean isAdded = db.addToCart(userId, productId, currentQuantity);

                if (isAdded) {
                    Toast.makeText(this, "Đã thêm " + currentQuantity + " bánh vào giỏ!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Lỗi khi thêm vào giỏ!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}