package com.example.cake4u;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class OrderHistoryActivity extends AppCompatActivity {

    ListView lvOrders;
    DatabaseHelper db;
    int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        db = new DatabaseHelper(this);
        lvOrders = findViewById(R.id.lvUserOrders);

        View btnBack = findViewById(R.id.btnBackHistory);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = prefs.getInt("current_user_id", -1);

        loadUserOrders();
    }

    private void loadUserOrders() {
        if (currentUserId == -1) return;
        Cursor cursor = db.getUserOrders(currentUserId);
        HistoryAdapter adapter = new HistoryAdapter(this, cursor);
        lvOrders.setAdapter(adapter);
    }

    // --- ADAPTER ---
    class HistoryAdapter extends CursorAdapter {
        public HistoryAdapter(Context context, Cursor c) { super(context, c, 0); }

        @Override
        public View newView(Context context, Cursor cursor, ViewGroup parent) {
            return LayoutInflater.from(context).inflate(R.layout.item_user_order, parent, false);
        }

        @Override
        public void bindView(View view, Context context, Cursor cursor) {
            TextView tvId = view.findViewById(R.id.tvUserOrderId);
            TextView tvDate = view.findViewById(R.id.tvUserOrderDate);
            TextView tvTotal = view.findViewById(R.id.tvUserOrderTotal);
            TextView tvStatus = view.findViewById(R.id.tvUserOrderStatus);
            ImageView imgStatus = view.findViewById(R.id.imgStatusIcon);

            TextView tvReason = view.findViewById(R.id.tvCancelReason);
            Button btnCancel = view.findViewById(R.id.btnUserCancel);

            // MỚI: Ánh xạ nút Nhận hàng
            Button btnReceipt = view.findViewById(R.id.btnConfirmReceipt);

            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
            double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
            int status = cursor.getInt(cursor.getColumnIndexOrThrow("status"));

            // Lấy lý do hủy
            String reason = "";
            int reasonIndex = cursor.getColumnIndex("cancel_reason");
            if (reasonIndex != -1) {
                reason = cursor.getString(reasonIndex);
            }

            tvId.setText("Đơn hàng #" + id);
            tvDate.setText(date);
            tvTotal.setText(String.format("%,.0f VND", total));

            // --- LOGIC HIỂN THỊ ---

            if (status == 0) {
                // 0: ĐANG CHỜ
                tvStatus.setText("Đang chờ xác nhận");
                tvStatus.setTextColor(Color.parseColor("#FF9800")); // Cam
                imgStatus.setColorFilter(Color.parseColor("#FF9800"));

                btnReceipt.setVisibility(View.GONE); // Chưa giao chưa được nhận
                btnCancel.setVisibility(View.VISIBLE);
                btnCancel.setText("HỦY ĐƠN HÀNG");
                tvReason.setVisibility(View.GONE);

                btnCancel.setOnClickListener(v -> showCancelDialog(context, id));

            } else if (status == 1) {
                // 1: ĐANG GIAO (Admin đã duyệt)
                tvStatus.setText("Đã xác nhận & Đang giao");
                tvStatus.setTextColor(Color.parseColor("#2196F3")); // Xanh dương
                imgStatus.setColorFilter(Color.parseColor("#2196F3"));

                // HIỆN NÚT NHẬN HÀNG
                btnReceipt.setVisibility(View.VISIBLE);

                // Vẫn cho hủy (theo ý bạn)
                btnCancel.setVisibility(View.VISIBLE);
                btnCancel.setText("HỦY ĐƠN ĐANG GIAO");
                tvReason.setVisibility(View.GONE);

                // Xử lý nút Nhận hàng
                btnReceipt.setOnClickListener(v -> {
                    new AlertDialog.Builder(context)
                            .setTitle("Xác nhận đã nhận hàng")
                            .setMessage("Bạn xác nhận đã nhận được món hàng này?")
                            .setPositiveButton("Đồng ý", (dialog, which) -> {
                                // Cập nhật trạng thái thành 3 (Thành công)
                                db.updateOrderStatus(id, 3, null);
                                Toast.makeText(context, "Cảm ơn bạn đã mua hàng!", Toast.LENGTH_SHORT).show();
                                loadUserOrders(); // Load lại list
                            })
                            .setNegativeButton("Chưa", null)
                            .show();
                });

                btnCancel.setOnClickListener(v -> showCancelDialog(context, id));

            } else if (status == 3) {
                // 3: GIAO THÀNH CÔNG (MỚI THÊM)
                tvStatus.setText("Giao hàng thành công ✅");
                tvStatus.setTextColor(Color.parseColor("#4CAF50")); // Xanh lá
                imgStatus.setColorFilter(Color.parseColor("#4CAF50"));

                // Ẩn hết nút vì đơn đã xong
                btnReceipt.setVisibility(View.GONE);
                btnCancel.setVisibility(View.GONE);
                tvReason.setVisibility(View.GONE);

            } else {
                // 2: ĐÃ HỦY
                tvStatus.setText("Đã bị hủy");
                tvStatus.setTextColor(Color.parseColor("#F44336")); // Đỏ
                imgStatus.setColorFilter(Color.parseColor("#F44336"));

                btnReceipt.setVisibility(View.GONE);
                btnCancel.setVisibility(View.GONE);

                if (reason != null && !reason.isEmpty()) {
                    tvReason.setText("Lý do: " + reason);
                    tvReason.setVisibility(View.VISIBLE);
                } else {
                    tvReason.setVisibility(View.GONE);
                }
            }
        }

        private void showCancelDialog(Context context, int orderId) {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Hủy đơn hàng này?");
            builder.setMessage("Nhập lý do bạn muốn hủy đơn:");

            final EditText input = new EditText(context);
            input.setHint("Lý do...");
            builder.setView(input);

            builder.setPositiveButton("Xác nhận hủy", (dialog, which) -> {
                String reason = input.getText().toString();
                if(reason.isEmpty()) reason = "Khách hàng đổi ý";

                // Cập nhật trạng thái thành 2 (Hủy)
                db.updateOrderStatus(orderId, 2, "Khách hủy: " + reason);
                Toast.makeText(context, "Đã hủy đơn thành công!", Toast.LENGTH_SHORT).show();
                loadUserOrders();
            });
            builder.setNegativeButton("Quay lại", (dialog, which) -> dialog.cancel());
            builder.show();
        }
    }
}