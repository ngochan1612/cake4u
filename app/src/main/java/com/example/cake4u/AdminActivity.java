package com.example.cake4u;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class AdminActivity extends AppCompatActivity {

    Button btnOrder, btnReport, btnCustom, btnAdd, btnEditList, btnSaveConfig;
    Switch swSale, swNew;
    EditText etSalePercent;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        db = new DatabaseHelper(this);

        // Nút Back
        findViewById(R.id.btnBackAdmin).setOnClickListener(v -> finish());

        // 1. Nút Quản lý đơn hàng
        btnOrder = findViewById(R.id.btnMenuOrder);
        btnOrder.setOnClickListener(v -> startActivity(new Intent(this, AdminOrderActivity.class)));

        // 2. Nút Báo cáo
        btnReport = findViewById(R.id.btnMenuReport);
        btnReport.setOnClickListener(v -> startActivity(new Intent(this, ReportActivity.class)));

        // 3. Nút Quản lý Đặt bánh riêng (MỚI THÊM)
        btnCustom = findViewById(R.id.btnMenuCustom);
        btnCustom.setOnClickListener(v -> startActivity(new Intent(this, AdminCustomActivity.class)));

        // 4. Nút Thêm sản phẩm
        btnAdd = findViewById(R.id.btnMenuAdd);
        btnAdd.setOnClickListener(v -> startActivity(new Intent(this, AddProductActivity.class)));

        // 5. Nút Danh sách & Chỉnh sửa
        btnEditList = findViewById(R.id.btnMenuEdit);
        btnEditList.setOnClickListener(v -> startActivity(new Intent(this, ManageProductActivity.class)));


        // --- PHẦN CẤU HÌNH TRANG CHỦ ---
        swSale = findViewById(R.id.swShowSale);
        swNew = findViewById(R.id.swShowNew);
        etSalePercent = findViewById(R.id.etSalePercent);
        btnSaveConfig = findViewById(R.id.btnSaveConfig);

        loadConfig();

        btnSaveConfig.setOnClickListener(v -> {
            String percentStr = etSalePercent.getText().toString();
            if(percentStr.isEmpty()) percentStr="0";
            db.updateConfig(swSale.isChecked(), Integer.parseInt(percentStr), swNew.isChecked());
            Toast.makeText(this, "Đã lưu cấu hình!", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadConfig() {
        Cursor c = db.getConfig();
        if (c != null && c.moveToFirst()) {
            swSale.setChecked(c.getInt(1) == 1);
            etSalePercent.setText(String.valueOf(c.getInt(2)));
            swNew.setChecked(c.getInt(3) == 1);
            c.close();
        }
    }
}