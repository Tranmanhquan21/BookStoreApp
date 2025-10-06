package com.example.myapplication.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.OrderAdapter;
import com.example.myapplication.dao.OrderDAO;
import com.example.myapplication.model.Order;

import java.util.ArrayList;
import java.util.List;

public class OrderHistoryFragment extends Fragment {

    private RecyclerView rvOrders;
    private TextView tvEmpty;

    private OrderDAO orderDAO;
    private List<Order> orderList;
    private OrderAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_order_history, container, false);

        rvOrders = view.findViewById(R.id.rvOrders);
        tvEmpty = view.findViewById(R.id.tvEmptyOrders);

        orderDAO = new OrderDAO(getContext());
        orderList = new ArrayList<>();

        ImageButton btnBack = view.findViewById(R.id.btnBackOrderHistory);
        btnBack.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        // Load dữ liệu
        loadOrders();

        adapter = new OrderAdapter(getContext(), orderList, orderDAO);

        rvOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        rvOrders.setAdapter(adapter);

        checkEmpty();

        return view;
    }

    private void loadOrders() {
        SharedPreferences sp = requireActivity().getSharedPreferences("MyAppPrefs", getActivity().MODE_PRIVATE);
        int userId = sp.getInt("user_id", -1);
        boolean isAdmin = sp.getBoolean("isAdmin", false);

        orderList.clear();
        if (isAdmin) {
            orderList.addAll(orderDAO.getAllOrders());
        } else {
            orderList.addAll(orderDAO.getOrdersByUserId(userId));
        }
    }

    private void checkEmpty() {
        if (orderList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvOrders.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvOrders.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadOrders();
        adapter.notifyDataSetChanged();
        checkEmpty();
    }
}
