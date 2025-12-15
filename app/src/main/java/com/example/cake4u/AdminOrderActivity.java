package com.example.cake4u;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class AdminOrderActivity extends AppCompatActivity {

    ListView lvOrders;
    DatabaseHelper db;
    OrderAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_order);

        db = new DatabaseHelper(this);
        lvOrders = findViewById(R.id.lvOrders);

        // Xử lý nút Back
        View btnBack = findViewById(R.id.btnBackAdminOrder);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        loadOrders();
    }

    private void loadOrders() {
        Cursor cursor = db.getAllOrders();
        if (cursor != null) {
            adapter = new OrderAdapter(this, cursor);
            lvOrders.setAdapter(adapter);
        }
    }

    // --- INNER CLASS: ADAPTER ---
    public class OrderAdapter extends CursorAdapter {

        public OrderAdapter(Context context, Cursor c) {
            super(context, c, 0);
        }

        @Override
        public View newView(Context context, Cursor cursor, ViewGroup parent) {
            return LayoutInflater.from(context).inflate(R.layout.item_admin_order, parent, false);
        }

        @Override
        public void bindView(View view, Context context, Cursor cursor) {
            try {
                // Ánh xạ View
                TextView tvId = view.findViewById(R.id.tvOrderId);
                TextView tvInfo = view.findViewById(R.id.tvOrderInfo);
                TextView tvNote = view.findViewById(R.id.tvOrderNote);
                TextView tvStatus = view.findViewById(R.id.tvOrderStatus);
                Button btnApprove = view.findViewById(R.id.btnApprove);
                Button btnCancel = view.findViewById(R.id.btnCancel);

                // Lấy dữ liệu
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
                String note = cursor.getString(cursor.getColumnIndexOrThrow("note"));
                int status = cursor.getInt(cursor.getColumnIndexOrThrow("status"));

                // Lấy lý do hủy (nếu có)
                int reasonIdx = cursor.getColumnIndex("cancel_reason");
                String cancelReason = (reasonIdx != -1) ? cursor.getString(reasonIdx) : "";

                // Hiển thị thông tin
                tvId.setText("Đơn hàng #" + id);
                tvInfo.setText(date + " | " + String.format("%,.0f VND", total));

                String noteDisplay = "Ghi chú: " + (note.isEmpty() ? "Không có" : note);
                if (status == 2 && cancelReason != null && !cancelReason.isEmpty()) {
                    noteDisplay += "\n⛔ " + cancelReason;
                }
                tvNote.setText(noteDisplay);

                // --- XỬ LÝ TRẠNG THÁI ---

                if (status == 0) { // CHỜ XÁC NHẬN
                    tvStatus.setText("TRẠNG THÁI: CHỜ XÁC NHẬN");
                    tvStatus.setTextColor(Color.parseColor("#FF9800")); // Cam
                    btnApprove.setVisibility(View.VISIBLE);
                    btnCancel.setVisibility(View.VISIBLE);
                    btnCancel.setText("HỦY ĐƠN");
                }
                else if (status == 1) { // ĐANG GIAO
                    tvStatus.setText("TRẠNG THÁI: ĐANG GIAO HÀNG");
                    tvStatus.setTextColor(Color.parseColor("#2196F3")); // Xanh dương
                    btnApprove.setVisibility(View.GONE); // Đã duyệt rồi

                    // Vẫn cho Admin hủy giao nếu cần
                    btnCancel.setVisibility(View.VISIBLE);
                    btnCancel.setText("HỦY GIAO");
                }
                else if (status == 3) { // KHÁCH ĐÃ NHẬN (Thành công)
                    tvStatus.setText("TRẠNG THÁI: KHÁCH ĐÃ NHẬN HÀNG ✅");
                    tvStatus.setTextColor(Color.parseColor("#4CAF50")); // Xanh lá

                    // Đơn xong rồi thì ẩn hết nút
                    btnApprove.setVisibility(View.GONE);
                    btnCancel.setVisibility(View.GONE);
                }
                else { // ĐÃ HỦY (status = 2)
                    tvStatus.setText("TRẠNG THÁI: ĐÃ HỦY");
                    tvStatus.setTextColor(Color.parseColor("#F44336")); // Đỏ
                    btnApprove.setVisibility(View.GONE);
                    btnCancel.setVisibility(View.GONE);
                }

                // --- SỰ KIỆN CLICK ---

                // Duyệt đơn
                btnApprove.setOnClickListener(v -> {
                    db.updateOrderStatus(id, 1, null); // 1 = Duyệt
                    Toast.makeText(context, "ĐÃ DUYỆT ĐƠN #" + id, Toast.LENGTH_SHORT).show();
                    loadOrders();
                });

                // Hủy đơn
                btnCancel.setOnClickListener(v -> {
                    showAdminCancelDialog(context, id);
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // HỘP THOẠI HỦY ĐƠN CHO ADMIN
        private void showAdminCancelDialog(Context context, int orderId) {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Shop hủy đơn hàng #" + orderId);
            builder.setMessage("Vui lòng nhập lý do hủy:");

            final EditText input = new EditText(context);
            input.setHint("Ví dụ: Hết hàng, Khách không nghe máy...");
            builder.setView(input);

            builder.setPositiveButton("Xác nhận Hủy", (dialog, which) -> {
                String reason = input.getText().toString().trim();
                if (reason.isEmpty()) reason = "Shop hủy không nêu lý do";

                db.updateOrderStatus(orderId, 2, "Shop: " + reason);
                Toast.makeText(context, "Đã hủy đơn hàng!", Toast.LENGTH_SHORT).show();
                loadOrders();
            });

            builder.setNegativeButton("Đóng", (dialog, which) -> dialog.cancel());
            builder.show();
        }
    }
}