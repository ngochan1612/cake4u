package com.example.cake4u;

import android.content.Intent;
import android.content.SharedPreferences;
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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

public class CustomOrderActivity extends AppCompatActivity {

    ImageView imgPreview;
    EditText etDesc;
    Button btnPick, btnSubmit, btnZalo, btnCall;

    // 1. KHAI BÁO BIẾN NÚT MỚI
    Button btnViewMyRequests;

    String selectedImageUri = "";
    DatabaseHelper db;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_order);

        db = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = prefs.getInt("current_user_id", -1);

        findViewById(R.id.btnBackCustom).setOnClickListener(v -> finish());

        imgPreview = findViewById(R.id.imgCustomPreview);
        etDesc = findViewById(R.id.etCustomDesc);
        btnPick = findViewById(R.id.btnPickCustomImage);
        btnSubmit = findViewById(R.id.btnSubmitCustom);
        btnZalo = findViewById(R.id.btnChatZalo);
        btnCall = findViewById(R.id.btnCallHotline);

        // 2. ÁNH XẠ NÚT XEM YÊU CẦU
        btnViewMyRequests = findViewById(R.id.btnViewMyRequests);

        // 3. XỬ LÝ SỰ KIỆN CLICK (Phần bạn đang thiếu)
        if (btnViewMyRequests != null) {
            btnViewMyRequests.setOnClickListener(v -> {
                // Chuyển sang trang danh sách yêu cầu của tôi
                startActivity(new Intent(CustomOrderActivity.this, MyCustomOrdersActivity.class));
            });
        }

        // 1. Chọn ảnh
        btnPick.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            launcher.launch(i);
        });

        // 2. Gửi yêu cầu
        btnSubmit.setOnClickListener(v -> {
            if (userId == -1) {
                Toast.makeText(this, "Vui lòng đăng nhập!", Toast.LENGTH_SHORT).show();
                return;
            }
            String desc = etDesc.getText().toString();
            if (desc.isEmpty() && selectedImageUri.isEmpty()) {
                Toast.makeText(this, "Vui lòng tải ảnh hoặc nhập mô tả!", Toast.LENGTH_SHORT).show();
                return;
            }

            String date = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

            if (db.createCustomRequest(userId, selectedImageUri, desc, date)) {
                Toast.makeText(this, "Đã gửi yêu cầu! Vui lòng chờ Admin báo giá.", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Lỗi gửi yêu cầu!", Toast.LENGTH_SHORT).show();
            }
        });

        // 3. Chat Zalo
        btnZalo.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("https://zalo.me/0395566131"));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Không tìm thấy ứng dụng Zalo", Toast.LENGTH_SHORT).show();
            }
        });

        // 4. Gọi Hotline
        btnCall.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:0395566131"));
            startActivity(intent);
        });
    }

    ActivityResultLauncher<Intent> launcher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    try {
                        Uri uri = result.getData().getData();
                        imgPreview.setImageURI(uri);
                        selectedImageUri = saveImage(uri);
                    } catch (Exception e) { e.printStackTrace(); }
                }
            }
    );

    private String saveImage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            File directory = getDir("custom_orders", MODE_PRIVATE);
            File mypath = new File(directory, "custom_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream fos = new FileOutputStream(mypath);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
            fos.close();
            return mypath.getAbsolutePath();
        } catch (Exception e) { return ""; }
    }
}