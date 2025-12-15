package com.example.cake4u;

import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

// Import thư viện biểu đồ
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class ReportActivity extends AppCompatActivity {

    BarChart barChart;
    Button btnMonth, btnQuarter, btnCheckDaily;
    EditText etDate;
    TextView tvDailyResult;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        db = new DatabaseHelper(this);

        // 1. Ánh xạ View
        barChart = findViewById(R.id.barChart);
        btnMonth = findViewById(R.id.btnChartMonth);
        btnQuarter = findViewById(R.id.btnChartQuarter);

        etDate = findViewById(R.id.etReportDate);
        btnCheckDaily = findViewById(R.id.btnCheckDaily);
        tvDailyResult = findViewById(R.id.tvDailyResult);

        // Nút Back
        findViewById(R.id.btnBackReport).setOnClickListener(v -> finish());

        // Auto điền ngày hôm nay (Định dạng dd/MM/yyyy)
        if(etDate != null) {
            etDate.setText(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date()));
        }

        // --- 2. XỬ LÝ TRA CỨU NGÀY (LOGIC MỚI - CHÍNH XÁC HƠN) ---
        // --- TRONG ReportActivity.java ---

        // --- Thay thế toàn bộ đoạn btnCheckDaily.setOnClickListener ---

        // --- Thay thế toàn bộ đoạn btnCheckDaily cũ ---

        btnCheckDaily.setOnClickListener(v -> {
            String dateInput = etDate.getText().toString().trim(); // Ví dụ: "03/12/2025"

            if(dateInput.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn ngày", Toast.LENGTH_SHORT).show();
                return;
            }

            Cursor cursor = db.getSuccessfulOrders();
            double totalRevenue = 0;
            int count = 0;
            String debugDateDB = ""; // Biến này để "soi" xem DB đang lưu cái gì

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    try {
                        // Lấy chuỗi ngày gốc từ DB. Ví dụ: "03/12/2025 14:30"
                        String dbFullDate = cursor.getString(0);
                        double price = cursor.getDouble(1);

                        // Lưu lại 1 mẫu để kiểm tra nếu tìm không ra
                        if (debugDateDB.isEmpty()) debugDateDB = dbFullDate;

                        // --- CÁCH XỬ LÝ MỚI: CẮT BỎ GIỜ PHÚT ---
                        // Tách chuỗi dựa vào khoảng trắng.
                        // Phần tử [0] sẽ là ngày, phần tử [1] là giờ.
                        String[] parts = dbFullDate.split("\\s+");

                        String dateOnly = "";
                        if (parts.length > 0) {
                            dateOnly = parts[0]; // Lấy phần ngày (ví dụ: "03/12/2025")
                        }

                        // So sánh:
                        // 1. So sánh bằng tuyệt đối (equals)
                        // 2. Hoặc so sánh kiểu "chứa" (contains) để phòng hờ
                        if (dateOnly.equals(dateInput) || dbFullDate.startsWith(dateInput)) {
                            totalRevenue += price;
                            count++;
                        } else {
                            // Xử lý trường hợp "3/12" vs "03/12" (Mất số 0 ở đầu)
                            // Nếu input là "03/..." mà db là "3/..." -> bỏ số 0 đầu đi để so sánh
                            if (dateInput.startsWith("0") && dateInput.substring(1).equals(dateOnly)) {
                                totalRevenue += price;
                                count++;
                            }
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } while (cursor.moveToNext());
                cursor.close();
            }

            if (count > 0) {
                tvDailyResult.setText("Tìm thấy " + count + " đơn.\nTổng: " + String.format("%,.0f VND", totalRevenue));
            } else {
                // --- QUAN TRỌNG: HIỆN THÔNG BÁO DEBUG ---
                // Dòng này sẽ cho bạn biết chính xác ngày trong DB đang viết ntn
                tvDailyResult.setText("Không có đơn: " + dateInput + "\n(DB đang lưu dạng: " + debugDateDB + ")");
            }
        });

        // --- 3. XỬ LÝ BIỂU ĐỒ ---
        loadDataByMonth();
        updateButtonColor(true);

        btnMonth.setOnClickListener(v -> {
            loadDataByMonth();
            updateButtonColor(true);
        });

        btnQuarter.setOnClickListener(v -> {
            loadDataByQuarter();
            updateButtonColor(false);
        });
    }

    // Hàm đổi màu nút bấm (Đã sửa lỗi cú pháp)
    private void updateButtonColor(boolean isMonth) {
        if(isMonth) {
            btnMonth.setBackgroundColor(Color.parseColor("#2196F3"));
            btnMonth.setTextColor(Color.WHITE);

            btnQuarter.setBackgroundColor(Color.parseColor("#E0E0E0"));
            btnQuarter.setTextColor(Color.BLACK);
        } else {
            btnMonth.setBackgroundColor(Color.parseColor("#E0E0E0"));
            btnMonth.setTextColor(Color.BLACK);

            btnQuarter.setBackgroundColor(Color.parseColor("#2196F3"));
            btnQuarter.setTextColor(Color.WHITE);
        }
    }

    // Logic tính toán theo THÁNG
    private void loadDataByMonth() {
        Cursor cursor = db.getSuccessfulOrders();
        Map<String, Float> dataMap = new TreeMap<>();

        SimpleDateFormat sdfInput = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        SimpleDateFormat sdfOutput = new SimpleDateFormat("MM/yyyy", Locale.getDefault());

        if (cursor != null && cursor.moveToFirst()) {
            do {
                try {
                    String dateStr = cursor.getString(0);
                    double total = cursor.getDouble(1);

                    Date date = sdfInput.parse(dateStr);
                    if (date != null) {
                        String keyMonth = sdfOutput.format(date);
                        if (dataMap.containsKey(keyMonth)) {
                            dataMap.put(keyMonth, dataMap.get(keyMonth) + (float) total);
                        } else {
                            dataMap.put(keyMonth, (float) total);
                        }
                    }
                } catch (Exception e) { e.printStackTrace(); }
            } while (cursor.moveToNext());
            cursor.close();
        }
        drawChart(dataMap, "Doanh Thu Theo Tháng");
    }

    // Logic tính toán theo QUÝ
    private void loadDataByQuarter() {
        Cursor cursor = db.getSuccessfulOrders();
        Map<String, Float> dataMap = new TreeMap<>();

        SimpleDateFormat sdfInput = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        Calendar cal = Calendar.getInstance();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                try {
                    String dateStr = cursor.getString(0);
                    double total = cursor.getDouble(1);

                    Date date = sdfInput.parse(dateStr);
                    if (date != null) {
                        cal.setTime(date);
                        int month = cal.get(Calendar.MONTH);
                        int year = cal.get(Calendar.YEAR);

                        int quarter = (month / 3) + 1;
                        String keyQuarter = "Q" + quarter + "/" + year;

                        if (dataMap.containsKey(keyQuarter)) {
                            dataMap.put(keyQuarter, dataMap.get(keyQuarter) + (float) total);
                        } else {
                            dataMap.put(keyQuarter, (float) total);
                        }
                    }
                } catch (Exception e) { e.printStackTrace(); }
            } while (cursor.moveToNext());
            cursor.close();
        }
        drawChart(dataMap, "Doanh Thu Theo Quý");
    }

    // Hàm vẽ biểu đồ chung
    private void drawChart(Map<String, Float> dataMap, String label) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        int index = 0;

        for (Map.Entry<String, Float> entry : dataMap.entrySet()) {
            entries.add(new BarEntry(index, entry.getValue()));
            labels.add(entry.getKey());
            index++;
        }

        BarDataSet dataSet = new BarDataSet(entries, label);
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.BLACK);

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(labels.size());
        xAxis.setDrawGridLines(false);

        barChart.getDescription().setEnabled(false);
        barChart.animateY(1000);
        barChart.invalidate();
    }
}