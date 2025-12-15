package com.example.cake4u;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Patterns; // Import thư viện Patterns

public class RegisterActivity extends AppCompatActivity {
    // Khai báo biến giao diện
    EditText etEmail, etPass, etConfirm;
    Button btnReg, btnLoginNav;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register); // Kết nối với file XML

        // Khởi tạo Database
        db = new DatabaseHelper(this);

        // Ánh xạ ID từ XML sang Java
        etEmail = findViewById(R.id.etRegEmail);
        etPass = findViewById(R.id.etRegPass);
        etConfirm = findViewById(R.id.etRegConfirm);
        btnReg = findViewById(R.id.btnRegister);
        btnLoginNav = findViewById(R.id.btnLoginNavBack);

        // Xử lý sự kiện khi nhấn nút Đăng Ký
        btnReg.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString().trim();
            String confirm = etConfirm.getText().toString().trim();

            // 1. Kiểm tra dữ liệu rỗng (Thêm kiểm tra etConfirm)
            if(email.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 2. KIỂM TRA ĐỊNH DẠNG EMAIL (MỚI THÊM)
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Địa chỉ email không hợp lệ! Vui lòng kiểm tra lại.", Toast.LENGTH_LONG).show();
                return;
            }

            // 3. Kiểm tra mật khẩu xác nhận
            if (!pass.equals(confirm)) {
                Toast.makeText(this, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 4. Gọi Database để thêm user
            if(db.registerUser(email, pass)) {
                Toast.makeText(this, "Đăng ký thành công! Hãy đăng nhập.", Toast.LENGTH_LONG).show();
                finish(); // Đóng màn hình đăng ký, quay lại màn hình trước (Login)
            } else {
                Toast.makeText(this, "Email này đã được sử dụng!", Toast.LENGTH_SHORT).show();
            }
        });

        // Xử lý nút quay lại đăng nhập
        btnLoginNav.setOnClickListener(v -> finish());
    }
}