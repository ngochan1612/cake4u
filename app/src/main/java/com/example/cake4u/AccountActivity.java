package com.example.cake4u;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AccountActivity extends AppCompatActivity {

    TextView tvEmail, tvRole;
    Button btnLogout;
    Button btnOrderHistory;
    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        // Ánh xạ View
        tvEmail = findViewById(R.id.tvAccountEmail);
        tvRole = findViewById(R.id.tvAccountRole);
        btnLogout = findViewById(R.id.btnLogout);
        bottomNavigationView = findViewById(R.id.bottom_nav);
        btnOrderHistory = findViewById(R.id.btnOrderHistory);

        // Lấy thông tin user
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String email = prefs.getString("current_email", "Không xác định");
        String role = prefs.getString("current_role", "user");

        tvEmail.setText(email);
        tvRole.setText(role.equals("admin") ? "QUẢN TRỊ VIÊN" : "Khách hàng");

        // --- 1. SỰ KIỆN XEM LỊCH SỬ ĐƠN HÀNG ---
        btnOrderHistory.setOnClickListener(v -> {
            startActivity(new Intent(AccountActivity.this, OrderHistoryActivity.class));
        });

        // --- 2. XỬ LÝ ĐĂNG XUẤT (FIX LỖI GHI NHỚ) ---
        btnLogout.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();

            // CHỈ XÓA THÔNG TIN PHIÊN LÀM VIỆC HIỆN TẠI
            editor.remove("current_user_id");
            editor.remove("current_email");
            editor.remove("current_role");
            // GIỮ LẠI: "remember", "saved_email", "saved_pass"

            editor.apply();

            // Chuyển về trang Login và xóa Back Stack
            Intent intent = new Intent(AccountActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            Toast.makeText(this, "Đã đăng xuất!", Toast.LENGTH_SHORT).show();
            finish();
        });

        // --- 3. XỬ LÝ MENU DƯỚI ĐÁY ---
        bottomNavigationView.setSelectedItemId(R.id.nav_account);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            // Nếu không phải trang hiện tại, thì chuyển trang
            if (id == R.id.nav_home) {
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                overridePendingTransition(0, 0); // Hiệu ứng mượt
                return true;
            } else if (id == R.id.nav_product) {
                startActivity(new Intent(getApplicationContext(), ProductActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(getApplicationContext(), CartActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_account) {
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Cần đảm bảo UI được refresh nếu quay lại (vì có thể cần check lại vai trò)
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String email = prefs.getString("current_email", "Không xác định");
        String role = prefs.getString("current_role", "user");

        tvEmail.setText(email);
        tvRole.setText(role.equals("admin") ? "QUẢN TRỊ VIÊN" : "KHÁCH HÀNG");

        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_account);
        }
    }
}