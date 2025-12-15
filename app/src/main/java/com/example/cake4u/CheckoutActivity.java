package com.example.cake4u;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList; // Import ArrayList
import java.util.Calendar;
import java.util.Locale;

public class CheckoutActivity extends AppCompatActivity {

    EditText etName, etPhone, etAddress, etDate, etNote;
    TextView tvTotal;
    Button btnConfirm;
    RadioGroup rgPayment;
    LinearLayout layoutBankInfo;

    DatabaseHelper db;
    double totalAmount = 0;

    // Khai báo biến lưu danh sách ID các món đã chọn mua
    ArrayList<Integer> selectedIds;

    Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        db = new DatabaseHelper(this);

        findViewById(R.id.btnBackCheckout).setOnClickListener(v -> finish());

        // 1. Nhận dữ liệu từ Intent (Tổng tiền + Danh sách ID)
        totalAmount = getIntent().getDoubleExtra("TOTAL_AMOUNT", 0);
        selectedIds = getIntent().getIntegerArrayListExtra("SELECTED_IDS");

        // Ánh xạ View
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etAddress = findViewById(R.id.etAddress);
        etDate = findViewById(R.id.etDeliveryDate);
        etNote = findViewById(R.id.etNote);
        tvTotal = findViewById(R.id.tvCheckoutTotal);
        btnConfirm = findViewById(R.id.btnConfirmOrder);
        rgPayment = findViewById(R.id.rgPayment);
        layoutBankInfo = findViewById(R.id.layoutBankInfo);

        tvTotal.setText(String.format("%,.0f VND", totalAmount));

        // Xử lý hiện/ẩn thông tin ngân hàng
        rgPayment.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbTransfer) {
                layoutBankInfo.setVisibility(View.VISIBLE);
            } else {
                layoutBankInfo.setVisibility(View.GONE);
            }
        });

        // Xử lý chọn ngày giờ
        etDate.setOnClickListener(v -> showDateTimeDialog());

        // --- XỬ LÝ NÚT XÁC NHẬN ---
        btnConfirm.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String phone = etPhone.getText().toString();
            String address = etAddress.getText().toString();
            String date = etDate.getText().toString();
            String note = etNote.getText().toString();

            if(name.isEmpty() || phone.isEmpty() || address.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Lấy User ID
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            int userId = prefs.getInt("current_user_id", -1);

            if (userId == -1) {
                Toast.makeText(this, "Vui lòng đăng nhập lại!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Lấy phương thức thanh toán
            int selectedId = rgPayment.getCheckedRadioButtonId();
            String paymentMethod = "COD";
            if (selectedId == R.id.rbTransfer) {
                paymentMethod = "Chuyển khoản (Techcombank)";
            }

            String finalNote = "Khách: " + name + " | TT: " + paymentMethod + " | Note: " + note;

            // 2. LƯU ĐƠN HÀNG
            db.addOrder(userId, date, totalAmount, address, phone, finalNote);

            // 3. XÓA CHÍNH XÁC NHỮNG MÓN ĐÃ CHỌN MUA (Thay vì xóa hết)
            if (selectedIds != null && !selectedIds.isEmpty()) {
                for (int cartId : selectedIds) {
                    // Gọi hàm xóa theo ID của dòng trong giỏ hàng
                    db.deleteCartItem(cartId);
                }
            } else {
                // Dự phòng: Nếu không có list ID (trường hợp cũ), xóa hết của user đó
                db.clearCart(userId);
            }

            new AlertDialog.Builder(this)
                    .setTitle("Đặt hàng thành công!")
                    .setMessage("Đơn hàng đã được ghi nhận.\nPhương thức: " + paymentMethod + "\nChúng tôi sẽ liên hệ sớm!")
                    .setPositiveButton("Về trang chủ", (dialog, which) -> {
                        Intent intent = new Intent(CheckoutActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setCancelable(false)
                    .show();
        });
    }

    private void showDateTimeDialog() {
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, day) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, day);

            new TimePickerDialog(CheckoutActivity.this, (view1, hour, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hour);
                calendar.set(Calendar.MINUTE, minute);
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                etDate.setText(sdf.format(calendar.getTime()));
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
        };

        new DatePickerDialog(CheckoutActivity.this, dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }
}