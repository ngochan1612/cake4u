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
import androidx.appcompat.app.AppCompatActivity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class AddProductActivity extends AppCompatActivity {

    EditText etName, etPrice, etDesc, etCat;
    ImageView imgPreview;
    Button btnSave, btnPick;
    TextView tvTitle;

    DatabaseHelper db;
    String selectedImageUri = "";
    int productId = -1; // -1 là thêm mới, >-1 là sửa

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        db = new DatabaseHelper(this);

        // Ánh xạ
        etName = findViewById(R.id.etProdName);
        etPrice = findViewById(R.id.etProdPrice);
        etDesc = findViewById(R.id.etProdDesc);
        etCat = findViewById(R.id.etProdCat);
        imgPreview = findViewById(R.id.imgPreview);
        btnSave = findViewById(R.id.btnSaveProduct);
        btnPick = findViewById(R.id.btnPickImage);
        tvTitle = findViewById(R.id.tvTitle);

        findViewById(R.id.btnBackAdd).setOnClickListener(v -> finish());

        // KIỂM TRA XEM LÀ THÊM HAY SỬA
        Intent intent = getIntent();
        if (intent.hasExtra("id")) {
            // Chế độ SỬA
            productId = intent.getIntExtra("id", -1);
            etName.setText(intent.getStringExtra("name"));
            etPrice.setText(String.format("%.0f", intent.getDoubleExtra("price", 0)));
            etDesc.setText(intent.getStringExtra("desc"));
            etCat.setText(intent.getStringExtra("cat"));
            selectedImageUri = intent.getStringExtra("imageUri");

            if (selectedImageUri != null && !selectedImageUri.isEmpty()) {
                try { imgPreview.setImageURI(Uri.parse(selectedImageUri)); } catch (Exception e) {}
            }

            tvTitle.setText("CHỈNH SỬA SẢN PHẨM");
            btnSave.setText("CẬP NHẬT");
        }

        // Chọn ảnh
        btnPick.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            launcher.launch(i);
        });

        // Lưu
        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String priceStr = etPrice.getText().toString();
            String desc = etDesc.getText().toString();
            String cat = etCat.getText().toString();

            if(name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên và giá!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (productId == -1) {
                // Thêm mới
                db.addProduct(name, desc, Double.parseDouble(priceStr), cat, selectedImageUri);
                Toast.makeText(this, "Thêm thành công!", Toast.LENGTH_SHORT).show();
            } else {
                // Cập nhật
                db.updateProduct(productId, name, desc, Double.parseDouble(priceStr), cat, selectedImageUri);
                Toast.makeText(this, "Đã cập nhật!", Toast.LENGTH_SHORT).show();
            }
            finish(); // Đóng trang này quay về Admin
        });
    }

    ActivityResultLauncher<Intent> launcher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    try {
                        Uri uri = result.getData().getData();
                        imgPreview.setImageURI(uri);
                        selectedImageUri = saveImageToInternalStorage(uri);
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