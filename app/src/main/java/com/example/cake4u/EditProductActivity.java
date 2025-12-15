package com.example.cake4u;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class EditProductActivity extends AppCompatActivity {

    EditText etName, etPrice, etDesc, etCat;
    ImageView imgPreview;
    Button btnUpdate, btnDelete, btnChangeImage;

    DatabaseHelper db;
    int productId;
    String currentImageUri = ""; // Lưu đường dẫn ảnh

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_product);

        db = new DatabaseHelper(this);

        // Ánh xạ
        etName = findViewById(R.id.etEditName);
        etPrice = findViewById(R.id.etEditPrice);
        etDesc = findViewById(R.id.etEditDesc);
        etCat = findViewById(R.id.etEditCat);
        imgPreview = findViewById(R.id.imgPreviewEdit);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnChangeImage = findViewById(R.id.btnChangeImage);

        findViewById(R.id.btnBackEdit).setOnClickListener(v -> finish());

        // NHẬN DỮ LIỆU TỪ TRANG ADMIN
        Intent intent = getIntent();
        productId = intent.getIntExtra("id", -1);
        etName.setText(intent.getStringExtra("name"));
        etPrice.setText(String.format("%.0f", intent.getDoubleExtra("price", 0)));
        etDesc.setText(intent.getStringExtra("desc"));
        etCat.setText(intent.getStringExtra("cat"));
        currentImageUri = intent.getStringExtra("imageUri");

        // Hiển thị ảnh cũ
        if (currentImageUri != null && !currentImageUri.isEmpty()) {
            try { imgPreview.setImageURI(Uri.parse(currentImageUri)); } catch (Exception e) {}
        }

        // 1. ĐỔI ẢNH
        btnChangeImage.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            launcher.launch(i);
        });

        // 2. CẬP NHẬT (SỬA)
        btnUpdate.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String priceStr = etPrice.getText().toString();
            String desc = etDesc.getText().toString();
            String cat = etCat.getText().toString();

            if(name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên và giá!", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = db.updateProduct(productId, name, desc, Double.parseDouble(priceStr), cat, currentImageUri);
            if (success) {
                Toast.makeText(this, "Đã cập nhật thành công!", Toast.LENGTH_SHORT).show();
                finish(); // Quay về Admin
            } else {
                Toast.makeText(this, "Lỗi cập nhật!", Toast.LENGTH_SHORT).show();
            }
        });

        // 3. XÓA SẢN PHẨM
        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc chắn muốn xóa vĩnh viễn sản phẩm này?")
                    .setPositiveButton("Xóa ngay", (dialog, which) -> {
                        db.deleteProduct(productId);
                        Toast.makeText(this, "Đã xóa sản phẩm!", Toast.LENGTH_SHORT).show();
                        finish(); // Quay về Admin
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    // Tool chọn ảnh (Giống hệt các trang kia)
    ActivityResultLauncher<Intent> launcher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    try {
                        Uri uri = result.getData().getData();
                        imgPreview.setImageURI(uri);
                        currentImageUri = saveImageToInternalStorage(uri); // Lưu ảnh mới
                    } catch (Exception e) { e.printStackTrace(); }
                }
            }
    );

    private String saveImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            File directory = getDir("cake_images", MODE_PRIVATE);
            File mypath = new File(directory, "img_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream fos = new FileOutputStream(mypath);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
            fos.close();
            return mypath.getAbsolutePath();
        } catch (Exception e) { return ""; }
    }
}