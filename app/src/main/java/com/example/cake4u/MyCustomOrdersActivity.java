package com.example.cake4u;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MyCustomOrdersActivity extends AppCompatActivity {

    ListView lvMyCustom;
    DatabaseHelper db;
    int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_custom_orders);

        db = new DatabaseHelper(this);
        lvMyCustom = findViewById(R.id.lvMyCustomOrders);
        findViewById(R.id.btnBackMyCustom).setOnClickListener(v -> finish());

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = prefs.getInt("current_user_id", -1);

        loadData();
    }

    private void loadData() {
        if (currentUserId == -1) return;
        // Gọi hàm lấy danh sách yêu cầu của riêng User
        Cursor cursor = db.getUserCustomOrders(currentUserId);
        MyCustomAdapter adapter = new MyCustomAdapter(this, cursor);
        lvMyCustom.setAdapter(adapter);
    }

    class MyCustomAdapter extends CursorAdapter {
        public MyCustomAdapter(Context context, Cursor c) { super(context, c, 0); }

        @Override
        public View newView(Context context, Cursor cursor, ViewGroup parent) {
            return LayoutInflater.from(context).inflate(R.layout.item_my_custom_order, parent, false);
        }

        @Override
        public void bindView(View view, Context context, Cursor cursor) {
            TextView tvDate = view.findViewById(R.id.tvMyCustomDate);
            TextView tvDesc = view.findViewById(R.id.tvMyCustomDesc);
            TextView tvStatus = view.findViewById(R.id.tvMyCustomStatus);
            ImageView img = view.findViewById(R.id.imgMyCustom);
            Button btnBuy = view.findViewById(R.id.btnAcceptPrice);

            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
            String desc = cursor.getString(cursor.getColumnIndexOrThrow("description"));
            String imgUri = cursor.getString(cursor.getColumnIndexOrThrow("image_uri"));
            int status = cursor.getInt(cursor.getColumnIndexOrThrow("status"));
            double adminPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("admin_price"));

            tvDate.setText("Ngày gửi: " + date);
            tvDesc.setText("Yêu cầu: " + desc);

            // Hiển thị ảnh
            if (imgUri != null && !imgUri.isEmpty()) {
                try { img.setImageURI(Uri.parse(imgUri)); } catch (Exception e) {
                    img.setImageResource(R.mipmap.ic_launcher);
                }
            }

            // Xử lý trạng thái
            if (status == 0) {
                tvStatus.setText("⏳ Đang chờ Cake4U báo giá...");
                tvStatus.setTextColor(Color.parseColor("#FF9800")); // Cam
                btnBuy.setVisibility(View.GONE);
            } else if (status == 1) {
                tvStatus.setText("✅ Cake4U đã báo giá: " + String.format("%,.0f VND", adminPrice));
                tvStatus.setTextColor(Color.parseColor("#388E3C")); // Xanh lá
                btnBuy.setVisibility(View.VISIBLE); // Hiện nút mua
            } else {
                tvStatus.setText("🎉 Đã thêm vào giỏ hàng!");
                tvStatus.setTextColor(Color.BLUE);
                btnBuy.setVisibility(View.GONE);
            }

            // Xử lý nút Mua
            btnBuy.setOnClickListener(v -> {
                new AlertDialog.Builder(context)
                        .setTitle("Xác nhận mua")
                        .setMessage("Bạn đồng ý với giá " + String.format("%,.0f VND", adminPrice) + " và muốn thêm vào giỏ hàng?")
                        .setPositiveButton("Đồng ý", (dialog, which) -> {

                            // Gọi hàm chuyển đổi Custom Order thành Sản phẩm trong giỏ
                            boolean success = db.confirmCustomOrderToCart(
                                    currentUserId,
                                    id,
                                    "Bánh đặt riêng (" + date + ")",
                                    desc,
                                    adminPrice,
                                    imgUri
                            );

                            if (success) {
                                Toast.makeText(context, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                                // Chuyển sang giỏ hàng luôn cho tiện
                                startActivity(new Intent(context, CartActivity.class));
                                finish();
                            } else {
                                Toast.makeText(context, "Lỗi thêm giỏ hàng", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Để sau", null)
                        .show();
            });
        }
    }
}