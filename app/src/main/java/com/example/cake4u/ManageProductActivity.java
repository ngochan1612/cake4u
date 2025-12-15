package com.example.cake4u;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ListView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class ManageProductActivity extends AppCompatActivity {

    ListView lvProducts;
    DatabaseHelper db;
    ArrayList<Product> productList;
    ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_product);

        db = new DatabaseHelper(this);
        lvProducts = findViewById(R.id.lvManageProducts);

        findViewById(R.id.btnBackManage).setOnClickListener(v -> finish());

        loadData();

        // Sự kiện: Bấm để SỬA
        lvProducts.setOnItemClickListener((parent, view, position, id) -> {
            Product p = productList.get(position);
            Intent intent = new Intent(this, EditProductActivity.class);
            // Gửi dữ liệu sang trang sửa
            intent.putExtra("id", p.getId());
            intent.putExtra("name", p.getName());
            intent.putExtra("price", p.getPrice());
            intent.putExtra("desc", p.getDescription());
            intent.putExtra("cat", p.getCategory());
            intent.putExtra("imageUri", p.getImageUri());
            startActivity(intent);
        });

        // Sự kiện: Nhấn giữ để XÓA
        lvProducts.setOnItemLongClickListener((parent, view, position, id) -> {
            Product p = productList.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn muốn xóa bánh: " + p.getName() + "?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        db.deleteProduct(p.getId());
                        loadData(); // Load lại list
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); // Load lại khi sửa xong quay về
    }

    private void loadData() {
        productList = new ArrayList<>();
        Cursor cursor = db.getAllProducts();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                String desc = cursor.getString(2);
                double price = cursor.getDouble(3);
                String cat = cursor.getString(4);
                String img = cursor.getString(5);
                productList.add(new Product(id, name, desc, price, cat, img));
            } while (cursor.moveToNext());
            cursor.close();
        }
        adapter = new ProductAdapter(this, productList);
        lvProducts.setAdapter(adapter);
    }
}