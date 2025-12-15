package com.example.cake4u;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    EditText etEmail, etPass;
    Button btnLogin, btnReg;
    CheckBox cbRemember;
    TextView tvForgot;
    DatabaseHelper db;
    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);

        // Ánh xạ View
        etEmail = findViewById(R.id.etEmail);
        etPass = findViewById(R.id.etPass);
        btnLogin = findViewById(R.id.btnLogin);
        btnReg = findViewById(R.id.btnRegisterNav);
        cbRemember = findViewById(R.id.cbRemember);
        tvForgot = findViewById(R.id.tvForgot);

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // Kiểm tra Ghi nhớ đăng nhập (Tự động điền nếu đã lưu trước đó)
        if (sharedPreferences.getBoolean("remember", false)) {
            etEmail.setText(sharedPreferences.getString("saved_email", ""));
            etPass.setText(sharedPreferences.getString("saved_pass", ""));
            cbRemember.setChecked(true);
        }

        // XỬ LÝ ĐĂNG NHẬP
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString().trim();

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 1. Kiểm tra đăng nhập (Trả về User ID)
            int userId = db.checkLogin(email, pass);

            if (userId != -1) {
                // Đăng nhập thành công -> Lấy Role (Quyền hạn)
                String role = db.getUserRole(userId);

                // 2. Lưu thông tin phiên làm việc
                SharedPreferences.Editor editor = sharedPreferences.edit();

                // Lưu thông tin phiên hiện tại (QUAN TRỌNG)
                editor.putInt("current_user_id", userId); // Dùng để lọc giỏ hàng
                editor.putString("current_email", email);
                editor.putString("current_role", role);   // Dùng để hiện nút Admin

                // Xử lý "Ghi nhớ đăng nhập" (Lưu riêng để lần sau mở app tự điền)
                if (cbRemember.isChecked()) {
                    editor.putBoolean("remember", true);
                    editor.putString("saved_email", email);
                    editor.putString("saved_pass", pass);
                } else {
                    editor.remove("remember");
                    editor.remove("saved_email");
                    editor.remove("saved_pass");
                }

                editor.apply(); // Lưu tất cả thay đổi

                // Chuyển sang màn hình chính
                Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish(); // Đóng Login để không back lại được
            } else {
                Toast.makeText(this, "Sai tài khoản hoặc mật khẩu!", Toast.LENGTH_SHORT).show();
            }
        });

        // Chuyển sang trang Đăng ký
        btnReg.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));

        // Quên mật khẩu
        tvForgot.setOnClickListener(v -> {
            // Chuyển sang màn hình ForgotPasswordActivity
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }
}