package com.example.myapplication.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.dao.OrderDAO;
import com.example.myapplication.dao.UserDAO;
import com.example.myapplication.model.OrderItem;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReportActivity extends AppCompatActivity {

    private BarChart barChartUsers, barChartSales;
    private Spinner spUserFilterType, spSalesFilterType;
    private UserDAO userDAO;
    private OrderDAO orderDAO;
    private TextView tvTotalUsers, tvTotalSales, tvTotalRevenue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        // Ánh xạ view
        barChartUsers = findViewById(R.id.barChartUsers);
        barChartSales = findViewById(R.id.barChartSales);
        spUserFilterType = findViewById(R.id.spUserFilterType);
        spSalesFilterType = findViewById(R.id.spSalesFilterType);
        tvTotalUsers = findViewById(R.id.tvTotalUsers);
        tvTotalSales = findViewById(R.id.tvTotalSales);
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);

        userDAO = new UserDAO(this);
        orderDAO = new OrderDAO(this);

        // Nút Back
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // Spinner Users
        spUserFilterType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 0: loadUserRegistrationChart(); break;
                    case 1:
                        Calendar c = Calendar.getInstance();
                        int year = c.get(Calendar.YEAR);
                        new DatePickerDialog(ReportActivity.this,
                                (dp, y, m, d) -> loadUserRegistrationChart(y),
                                year, c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
                        break;
                    case 2: showUserDateRangePicker(); break;
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Spinner Sales
        spSalesFilterType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 0: loadSalesByProductChart(); break;
                    case 1:
                        Calendar c = Calendar.getInstance();
                        int year = c.get(Calendar.YEAR);
                        new DatePickerDialog(ReportActivity.this,
                                (dp, y, m, d) -> loadSalesByProductChart(y),
                                year, c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
                        break;
                    case 2: showSalesDateRangePicker(); break;
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Load mặc định
        loadUserRegistrationChart();
        loadSalesByProductChart();
    }

    // ================== USER CHART ==================
    private void loadUserRegistrationChart() {
        Map<Integer, Integer> registrations = userDAO.getRegistrationsByMonth();
        drawUserChart(registrations, "Người đăng ký theo tháng (năm hiện tại)");
    }

    private void loadUserRegistrationChart(int year) {
        Map<Integer, Integer> registrations = userDAO.getRegistrationsByMonth(year);
        drawUserChart(registrations, "Người đăng ký theo tháng (năm " + year + ")");
    }

    private void loadUserRegistrationByDate(String startDate, String endDate) {
        int count = userDAO.getRegistrationsByDate(startDate, endDate);
        Map<Integer, Integer> range = new HashMap<>();
        range.put(0, count);
        drawUserChart(range, "Đăng ký từ " + startDate + " đến " + endDate);
    }

    private void drawUserChart(Map<Integer, Integer> registrations, String label) {
        List<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        List<Integer> keys = new ArrayList<>(registrations.keySet());
        Collections.sort(keys);

        int total = 0, index = 0;
        for (int key : keys) {
            int value = registrations.get(key);
            total += value;
            entries.add(new BarEntry(index, value));
            labels.add(key == 0 ? "Khoảng ngày" : "Tháng " + key);
            index++;
        }
        tvTotalUsers.setText("Tổng đăng ký: " + total);

        BarDataSet dataSet = new BarDataSet(entries, label);
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);

        barChartUsers.setData(new BarData(dataSet));
        setupXAxis(barChartUsers, labels, -30);
    }

    // ================== SALES CHART ==================
    private void loadSalesByProductChart() {
        List<OrderItem> items = orderDAO.getSalesByProduct();
        double revenue = orderDAO.calculateTotalRevenue(); // tổng tất cả
        drawSalesChart(items, "Sản phẩm đã bán", revenue);
    }

    private void loadSalesByProductChart(int year) {
        String startDate = year + "-01-01";
        String endDate = year + "-12-31";
        List<OrderItem> items = orderDAO.getSalesByProduct(startDate, endDate);
        double revenue = orderDAO.calculateTotalRevenue(startDate, endDate);
        drawSalesChart(items, "Sản phẩm đã bán (năm " + year + ")", revenue);
    }

    private void loadSalesByProductByDate(String startDate, String endDate) {
        List<OrderItem> items = orderDAO.getSalesByProduct(startDate, endDate);
        double revenue = orderDAO.calculateTotalRevenue(startDate, endDate);
        drawSalesChart(items, "Bán từ " + startDate + " đến " + endDate, revenue);
    }

    private void drawSalesChart(List<OrderItem> items, String label, double revenue) {
        // Sắp xếp sản phẩm theo số lượng giảm dần
        Collections.sort(items, (a, b) -> b.getQuantity() - a.getQuantity());

        // Giới hạn Top 10 sản phẩm
        if (items.size() > 10) {
            items = items.subList(0, 10);
        }

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        int index = 0, totalSales = 0;
        for (OrderItem item : items) {
            entries.add(new BarEntry(index, item.getQuantity()));
            totalSales += item.getQuantity();
            // Rút gọn tên sản phẩm nếu quá dài
            labels.add(item.getTitle().length() > 12 ? item.getTitle().substring(0, 12) + "..." : item.getTitle());
            index++;
        }

        // Hiển thị tổng sản phẩm + doanh thu
        tvTotalSales.setText("Tổng sản phẩm đã bán: " + totalSales);
        tvTotalRevenue.setText("Tổng doanh thu: " + String.format(Locale.getDefault(), "%,.0f VNĐ", revenue));

        // Tạo dataset
        BarDataSet dataSet = new BarDataSet(entries, label);
        dataSet.setColors(ColorTemplate.COLORFUL_COLORS);
        dataSet.setValueTextSize(12f);

        // Gắn dữ liệu vào chart
        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f); // độ rộng cột
        barChartSales.setData(barData);

        // Cho phép kéo ngang nếu nhiều cột
        barChartSales.setDragEnabled(true);
        barChartSales.setVisibleXRangeMaximum(5); // hiển thị tối đa 5 cột trên màn hình

        // Setup trục X
        XAxis xAxis = barChartSales.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(labels.size());
        xAxis.setLabelRotationAngle(-90); // xoay chữ dọc cho dễ đọc

        // Ẩn description
        barChartSales.getDescription().setEnabled(false);

        // Animation
        barChartSales.animateY(1000);
        barChartSales.invalidate();
    }


    // ================== HELPER ==================
    private void setupXAxis(BarChart chart, ArrayList<String> labels, float angle) {
        XAxis xAxis = chart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(labels.size());
        xAxis.setLabelRotationAngle(angle);

        chart.setFitBars(true);
        chart.getDescription().setEnabled(false);
        chart.animateY(1000);
        chart.invalidate();
    }

    // ================== DATE RANGE PICKERS ==================
    private void showUserDateRangePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (dp, y, m, d) -> {
            String startDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m+1, d);
            new DatePickerDialog(this, (dp2, y2, m2, d2) -> {
                String endDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", y2, m2+1, d2);
                loadUserRegistrationByDate(startDate, endDate);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showSalesDateRangePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (dp, y, m, d) -> {
            String startDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m+1, d);
            new DatePickerDialog(this, (dp2, y2, m2, d2) -> {
                String endDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", y2, m2+1, d2);
                loadSalesByProductByDate(startDate, endDate);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }
}
