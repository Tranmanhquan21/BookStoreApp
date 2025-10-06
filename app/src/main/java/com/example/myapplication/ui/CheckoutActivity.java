package com.example.myapplication.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.CheckoutAdapter;
import com.example.myapplication.dao.CartDAO;
import com.example.myapplication.dao.OrderDAO;
import com.example.myapplication.model.CartItem;
import com.example.myapplication.model.Order;
import com.example.myapplication.model.OrderItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CheckoutActivity extends AppCompatActivity {

    private RecyclerView rvCheckout;
    private TextView tvTotalCheckout;
    private Button btnConfirmOrder;

    private CheckoutAdapter adapter;
    private List<CartItem> checkoutList;
    private CartDAO cartDAO;
    private OrderDAO orderDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        rvCheckout = findViewById(R.id.rvCheckout);
        tvTotalCheckout = findViewById(R.id.tvTotalCheckout);
        btnConfirmOrder = findViewById(R.id.btnConfirmOrder);

        cartDAO = new CartDAO(this);
        orderDAO = new OrderDAO(this);
        ImageButton btnBack = findViewById(R.id.btnBackCheckout);
        btnBack.setOnClickListener(v -> onBackPressed());


        // Kiểm tra Intent: có buyNowItem không?
        CartItem buyNowItem = (CartItem) getIntent().getSerializableExtra("buyNowItem");
        if (buyNowItem != null) {
            checkoutList = new ArrayList<>();
            checkoutList.add(buyNowItem); // chỉ thanh toán sản phẩm mua ngay
        } else {
            checkoutList = cartDAO.getSelectedItems();
            if (checkoutList == null) checkoutList = new ArrayList<>();
        }

        adapter = new CheckoutAdapter(this, checkoutList);
        rvCheckout.setLayoutManager(new LinearLayoutManager(this));
        rvCheckout.setAdapter(adapter);

        updateTotal();

        // Click Thanh toán
        btnConfirmOrder.setOnClickListener(v -> {
            if (checkoutList.isEmpty()) {
                Toast.makeText(this, "Bạn chưa chọn sản phẩm nào!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Hiển thị AlertDialog xác nhận
            new AlertDialog.Builder(this)
                    .setTitle("Xác nhận thanh toán")
                    .setMessage("Bạn có muốn thanh toán và xóa sản phẩm khỏi giỏ không?")
                    .setPositiveButton("Có", (dialog, which) -> processPayment(buyNowItem))
                    .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    private void processPayment(CartItem buyNowItem) {
        double total = 0;
        for (CartItem item : checkoutList) {
            total += item.getPrice() * item.getQuantity();
        }

        // Thời gian hiện tại
        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        // Lấy userId từ SharedPreferences
        int userId = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                .getInt("user_id", -1);

        Order order = new Order();
        order.setUserId(userId);       // ✅ Lưu userId
        order.setTotal(total);
        order.setDate(currentDate);
        order.setStatus("Pending");

        long orderId = orderDAO.insertOrder(order);

        if (orderId > 0) {
            for (CartItem item : checkoutList) {
                OrderItem orderItem = new OrderItem(
                        orderId,
                        item.getBookId(),
                        item.getTitle(),
                        item.getPrice(),
                        item.getQuantity(),
                        item.getImage()
                );
                orderDAO.insertOrderItem(orderItem);

                // Chỉ xóa khỏi giỏ nếu thanh toán từ giỏ
                if (buyNowItem == null) {
                    cartDAO.deleteItem(item.getId());
                }
            }

            Toast.makeText(this, "Thanh toán thành công!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Thanh toán thất bại!", Toast.LENGTH_SHORT).show();
        }
    }


    private void updateTotal() {
        double total = 0;
        for (CartItem item : checkoutList) {
            total += item.getPrice() * item.getQuantity();
        }
        tvTotalCheckout.setText("Tổng: " + total + " đ");
    }
}
