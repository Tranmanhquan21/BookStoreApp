package com.example.myapplication.ui;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.FlashSaleAdapter;
import com.example.myapplication.dao.BookDAO;
import com.example.myapplication.model.Book;

import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class FlashSaleActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FlashSaleAdapter adapter;
    private BookDAO bookDAO;
    private TextView tvCountdown;
    private long countdownSeconds; // ✅ tính theo thời gian thực
    private Timer timer;
    private ObjectAnimator blinkAnimator;
    private boolean isBlinking = false; // ✅ hiệu ứng nhấp nháy chỉ kích hoạt 1 lần

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flash_sale);

        recyclerView = findViewById(R.id.recyclerViewFlashSale);
        tvCountdown = findViewById(R.id.tvFlashSaleCountdown);

        // RecyclerView ngang (giống Shopee)
        LinearLayoutManager layoutManager =
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(layoutManager);

        // Lấy danh sách sách ngẫu nhiên
        bookDAO = new BookDAO(this);
        List<Book> books = bookDAO.getAllBooks();
        Collections.shuffle(books);

        adapter = new FlashSaleAdapter(this, books);
        recyclerView.setAdapter(adapter);

        // Nút Back
        ImageButton btnBack = findViewById(R.id.btnBackFlashSale);
        btnBack.setOnClickListener(v -> onBackPressed());

        // 🔹 Tính thời gian còn lại của khung Flash Sale 3 tiếng
        calculateCountdownSeconds();

        // 🔹 Bắt đầu đếm ngược
        startCountdown();
    }

    // 🔹 Xác định khung Flash Sale hiện tại (3 tiếng/lần)
    private void calculateCountdownSeconds() {
        long now = System.currentTimeMillis();
        Calendar calendar = Calendar.getInstance();

        int currentHour = calendar.get(Calendar.HOUR_OF_DAY);
        int startBlock = (currentHour / 3) * 3; // Ví dụ: 8h → khung bắt đầu 6h

        calendar.set(Calendar.HOUR_OF_DAY, startBlock + 3); // kết thúc sau 3 tiếng
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // Nếu thời gian đã qua, chuyển sang khung kế tiếp
        if (calendar.getTimeInMillis() <= now) {
            calendar.add(Calendar.HOUR_OF_DAY, 3);
        }

        countdownSeconds = (calendar.getTimeInMillis() - now) / 1000;
    }

    private void startCountdown() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                runOnUiThread(() -> {
                    if (countdownSeconds > 0) {
                        int hours = (int) (countdownSeconds / 3600);
                        int minutes = (int) ((countdownSeconds % 3600) / 60);
                        int seconds = (int) (countdownSeconds % 60);

                        // ✅ Hiển thị thời gian đúng định dạng HH:MM:SS
                        tvCountdown.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));

                        // 🔹 Khi còn <= 10 giây, kích hoạt hiệu ứng nhấp nháy 1 lần
                        if (countdownSeconds <= 10 && !isBlinking) {
                            startBlinkingEffect();
                            isBlinking = true;
                        }

                        countdownSeconds--;
                    } else {
                        // 🔹 Hết giờ: hiển thị thông báo & chuyển sang phiên kế tiếp
                        tvCountdown.setText("00:00:00");
                        Toast.makeText(FlashSaleActivity.this,
                                "⚡ Phiên Flash Sale đã kết thúc! Chuẩn bị cho phiên mới!",
                                Toast.LENGTH_SHORT).show();
                        recyclerView.setAlpha(0.5f);
                        stopBlinkingEffect();
                        timer.cancel();

                        // 🔁 Tự khởi động lại cho khung kế tiếp
                        startNextFlashSale();
                    }
                });
            }
        }, 0, 1000);
    }

    // 🔁 Tính lại khung kế tiếp và khởi động countdown mới
    private void startNextFlashSale() {
        calculateCountdownSeconds();
        recyclerView.setAlpha(1f);
        isBlinking = false;
        startCountdown();
    }

    // 🔴 Hiệu ứng nhấp nháy màu đỏ ↔ trắng khi sắp hết giờ
    private void startBlinkingEffect() {
        if (blinkAnimator == null) {
            blinkAnimator = ObjectAnimator.ofObject(
                    tvCountdown,
                    "textColor",
                    new ArgbEvaluator(),
                    0xFFFF0000, // đỏ
                    0xFFFFFFFF  // trắng
            );
            blinkAnimator.setDuration(500);
            blinkAnimator.setRepeatCount(ValueAnimator.INFINITE);
            blinkAnimator.setRepeatMode(ValueAnimator.REVERSE);
            blinkAnimator.start();
        }
    }

    private void stopBlinkingEffect() {
        if (blinkAnimator != null) {
            blinkAnimator.cancel();
            blinkAnimator = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        stopBlinkingEffect();
    }
}
