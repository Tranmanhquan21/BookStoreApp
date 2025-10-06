package com.example.myapplication.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.adapter.NotificationAdapter;
import com.example.myapplication.model.NotificationItem;

import java.util.ArrayList;
import java.util.List;

public class NotificationsFragment extends Fragment {
    private RecyclerView recyclerNotifications;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notifications, container, false);

        recyclerNotifications = view.findViewById(R.id.recyclerNotifications);
        recyclerNotifications.setLayoutManager(new LinearLayoutManager(getContext()));

        // Tạo dữ liệu mẫu
        List<NotificationItem> sampleNotifications = new ArrayList<>();
        sampleNotifications.add(new NotificationItem("Chào mừng!", "Bạn đã đăng ký thành công ứng dụng BookStore."));
        sampleNotifications.add(new NotificationItem("Khuyến mãi", "Giảm giá 20% cho tất cả sách mới trong tuần này."));
        sampleNotifications.add(new NotificationItem("Cập nhật mới", "Phiên bản 1.1 đã được phát hành với nhiều cải tiến."));

        // Set adapter
        NotificationAdapter adapter = new NotificationAdapter(sampleNotifications);
        recyclerNotifications.setAdapter(adapter);

        return view;
    }
}
