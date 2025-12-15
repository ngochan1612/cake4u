package com.example.cake4u;

import android.content.Context;
import android.content.DialogInterface;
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

public class AdminCustomActivity extends AppCompatActivity {

    ListView lvCustom;
    DatabaseHelper db;
    CustomAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_custom); // Đảm bảo bạn đã tạo layout này

        db = new DatabaseHelper(this);

        // Ánh xạ
        lvCustom = findViewById(R.id.lvCustomOrders);
        View btnBack = findViewById(R.id.btnBackAdminCustom);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        loadData();
    }

    private void loadData() {
        Cursor cursor = db.getAllCustomOrders();
        adapter = new CustomAdapter(this, cursor);
        lvCustom.setAdapter(adapter);
    }

    // --- ADAPTER HIỂN THỊ DANH SÁCH ---
    class CustomAdapter extends CursorAdapter {
        public CustomAdapter(Context context, Cursor c) { super(context, c, 0); }

        @Override
        public View newView(Context context, Cursor cursor, ViewGroup parent) {
            // Đảm bảo bạn đã có file item_admin_custom.xml
            return LayoutInflater.from(context).inflate(R.layout.item_admin_custom, parent, false);
        }

        @Override
        public void bindView(View view, Context context, Cursor cursor) {
            // Ánh xạ View
            TextView tvEmail = view.findViewById(R.id.tvCustEmail);
            TextView tvDate = view.findViewById(R.id.tvCustDate);
            TextView tvDesc = view.findViewById(R.id.tvCustDesc);
            ImageView img = view.findViewById(R.id.imgCustomRequest);

            // Bạn nên thêm 1 TextView vào item_admin_custom.xml để hiện trạng thái/giá
            // Ví dụ: TextView tvStatus = view.findViewById(R.id.tvCustStatus);

            // Lấy dữ liệu
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id")); // ID của bảng custom_orders
            String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
            String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
            String desc = cursor.getString(cursor.getColumnIndexOrThrow("description"));
            String imgUri = cursor.getString(cursor.getColumnIndexOrThrow("image_uri"));

            int status = cursor.getInt(cursor.getColumnIndexOrThrow("status"));
            double adminPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("admin_price"));

            // Hiển thị
            tvEmail.setText(email);
            tvDate.setText(date);

            // Xử lý hiển thị trạng thái + giá
            String statusText = "";
            if (status == 0) {
                statusText = "⏳ Chờ báo giá (Chạm để nhập giá)";
                tvDesc.setTextColor(Color.RED);
            } else if (status == 1) {
                statusText = "✅ Đã báo giá: " + String.format("%,.0f VND", adminPrice);
                tvDesc.setTextColor(Color.parseColor("#388E3C")); // Xanh lá
            } else {
                statusText = "🎉 Khách đã chốt đơn!";
                tvDesc.setTextColor(Color.BLUE);
            }

            tvDesc.setText(desc + "\n\n" + statusText);

            // Hiển thị ảnh
            if (imgUri != null && !imgUri.isEmpty()) {
                try { img.setImageURI(Uri.parse(imgUri)); } catch (Exception e) {
                    img.setImageResource(R.mipmap.ic_launcher);
                }
            } else {
                img.setImageResource(R.mipmap.ic_launcher);
            }

            // --- SỰ KIỆN CLICK VÀO ITEM ĐỂ BÁO GIÁ ---
            view.setOnClickListener(v -> {
                if (status == 0 || status == 1) { // Chỉ cho sửa giá khi chưa chốt
                    showQuoteDialog(context, id, adminPrice);
                } else {
                    Toast.makeText(context, "Đơn này khách đã chốt mua, không thể sửa giá!", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Hộp thoại nhập giá
        private void showQuoteDialog(Context context, int customId, double currentPrice) {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Báo giá cho khách hàng");
            builder.setMessage("Nhập giá tiền bạn muốn làm cho chiếc bánh này:");

            final EditText input = new EditText(context);
            input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            if (currentPrice > 0) input.setText(String.valueOf((int)currentPrice));
            builder.setView(input);

            builder.setPositiveButton("Gửi báo giá", (dialog, which) -> {
                String priceStr = input.getText().toString();
                if (!priceStr.isEmpty()) {
                    double price = Double.parseDouble(priceStr);
                    // Gọi hàm update giá trong DB
                    if (db.updateCustomOrderPrice(customId, price)) {
                        Toast.makeText(context, "Đã báo giá thành công!", Toast.LENGTH_SHORT).show();
                        loadData(); // Load lại list
                    }
                }
            });

            builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());
            builder.show();
        }
    }
}