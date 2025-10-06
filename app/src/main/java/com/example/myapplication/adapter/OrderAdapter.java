package com.example.myapplication.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.Order;
import com.example.myapplication.model.OrderItem;
import com.example.myapplication.dao.OrderDAO;

import java.text.DecimalFormat;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private final Context context;
    private final List<Order> orders;
    private final OrderDAO orderDAO;
    private final RecyclerView.RecycledViewPool viewPool = new RecyclerView.RecycledViewPool();

    public OrderAdapter(Context context, List<Order> orders, OrderDAO orderDAO) {
        this.context = context;
        this.orders = orders;
        this.orderDAO = orderDAO;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);

        holder.tvOrderId.setText("Mã đơn: " + order.getId());
        holder.tvOrderDate.setText("Ngày đặt: " + order.getDate());
        holder.tvOrderStatus.setText("Trạng thái: " + order.getStatus());

        // Lấy danh sách OrderItem từ DB
        List<OrderItem> orderItems = orderDAO.getOrderItems(order.getId());

        // Tính tổng tiền
        double total = 0;
        for (OrderItem item : orderItems) {
            total += item.getPrice() * item.getQuantity();
        }

        DecimalFormat df = new DecimalFormat("#,###");
        holder.tvOrderTotal.setText("Tổng: " + df.format(total) + " đ");

        // RecyclerView con hiển thị sản phẩm trong đơn
        LinearLayoutManager layoutManager = new LinearLayoutManager(
                holder.rvOrderItems.getContext(),
                LinearLayoutManager.VERTICAL,
                false
        );
        layoutManager.setInitialPrefetchItemCount(orderItems.size());

        OrderItemAdapter itemAdapter = new OrderItemAdapter(context, orderItems);
        holder.rvOrderItems.setLayoutManager(layoutManager);
        holder.rvOrderItems.setAdapter(itemAdapter);
        holder.rvOrderItems.setRecycledViewPool(viewPool);
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderDate, tvOrderStatus, tvOrderTotal;
        RecyclerView rvOrderItems;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
            rvOrderItems = itemView.findViewById(R.id.rvOrderItems);
        }
    }
}
