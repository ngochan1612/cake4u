package com.example.cake4u;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class ForgotPasswordActivity extends AppCompatActivity {

    LinearLayout layoutEmail, layoutOtp, layoutReset;
    EditText etEmail, etOtp, etNewPass;
    Button btnSendCode, btnVerifyOtp, btnResetPass, btnBack;

    DatabaseHelper db;
    String generatedOtp; // Lưu mã OTP hệ thống tạo ra
    String userEmail;    // Lưu email người dùng nhập

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        db = new DatabaseHelper(this);

        // Ánh xạ
        layoutEmail = findViewById(R.id.layoutEmail);
        layoutOtp = findViewById(R.id.layoutOtp);
        layoutReset = findViewById(R.id.layoutReset);

        etEmail = findViewById(R.id.etForgotEmail);
        etOtp = findViewById(R.id.etOtp);
        etNewPass = findViewById(R.id.etNewPass);

        btnSendCode = findViewById(R.id.btnSendCode);
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp);
        btnResetPass = findViewById(R.id.btnResetPass);
        btnBack = findViewById(R.id.btnBackLogin);

        // 1. GỬI MÃ
        btnSendCode.setOnClickListener(v -> {
            userEmail = etEmail.getText().toString().trim();
            if (userEmail.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập Email!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Kiểm tra Email có trong DB không (Hàm này có trong DatabaseHelper chưa?)
            // Nếu chưa có hàm checkEmail, bạn tạm thời bỏ qua dòng if này để test gửi mail trước
            // if (!db.checkEmail(userEmail)) { ... }

            // Tạo mã OTP 6 số ngẫu nhiên
            Random random = new Random();
            int otp = random.nextInt(900000) + 100000;
            generatedOtp = String.valueOf(otp);

            // Gửi Mail (Chạy ngầm)
            sendEmail(userEmail, generatedOtp);

            // Chuyển giao diện sang nhập mã
            layoutEmail.setVisibility(View.GONE);
            layoutOtp.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Đang gửi mã... Vui lòng kiểm tra Email!", Toast.LENGTH_LONG).show();
        });

        // 2. XÁC THỰC MÃ
        btnVerifyOtp.setOnClickListener(v -> {
            String inputOtp = etOtp.getText().toString().trim();
            if (inputOtp.equals(generatedOtp)) {
                Toast.makeText(this, "Xác thực thành công!", Toast.LENGTH_SHORT).show();
                layoutOtp.setVisibility(View.GONE);
                layoutReset.setVisibility(View.VISIBLE);
            } else {
                Toast.makeText(this, "Mã xác thực không đúng!", Toast.LENGTH_SHORT).show();
            }
        });

        // 3. ĐỔI MẬT KHẨU
        btnResetPass.setOnClickListener(v -> {
            String newPass = etNewPass.getText().toString().trim();
            if (newPass.isEmpty()) {
                Toast.makeText(this, "Nhập mật khẩu mới!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Cập nhật mật khẩu trong DB
            boolean success = db.updatePassword(userEmail, newPass);
            if (success) {
                Toast.makeText(this, "Đổi mật khẩu thành công! Hãy đăng nhập lại.", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Lỗi hệ thống, thử lại sau!", Toast.LENGTH_SHORT).show();
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void sendEmail(String email, String otp) {
        String subject = "Mã xác thực Cake4U";
        String message = "Xin chào,\nMã xác thực đặt lại mật khẩu của bạn là: " + otp + "\n\nVui lòng không chia sẻ mã này.";

        JavaMailAPI javaMailAPI = new JavaMailAPI(this, email, subject, message);
        javaMailAPI.execute();
    }
}