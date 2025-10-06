package com.example.myapplication.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.dao.UserDAO;
import com.example.myapplication.model.User;

import java.io.File;

public class AccountFragment extends Fragment {

    private TextView tvUserName, tvEmail;
    private ImageView ivAvatar;
    private LinearLayout layoutManageBooks, itemUserLayout, layoutReports;
    private int userId = -1;
    private boolean isAdmin = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_account, container, false);

        // Ánh xạ View
        itemUserLayout = view.findViewById(R.id.item_user_layout);
        tvUserName = view.findViewById(R.id.tvUserName);
        tvEmail = view.findViewById(R.id.tvEmail);
        ivAvatar = view.findViewById(R.id.ivAvatar);
        layoutManageBooks = view.findViewById(R.id.layoutManageBooks);
        layoutReports = view.findViewById(R.id.layoutReport);

        ImageView imgOrderHistory = view.findViewById(R.id.imgDoithanhtoan);
        ImageView ivSettings = view.findViewById(R.id.ivSettings);
        ImageView ivCart = view.findViewById(R.id.ivCart);
        ImageView ivNotification = view.findViewById(R.id.ivNotification);
        LinearLayout layoutLoginHistory = view.findViewById(R.id.layoutLoginHistory);

        // ✅ Lấy userId và isAdmin từ SharedPreferences
        SharedPreferences sp = requireActivity().getSharedPreferences("MyAppPrefs", getActivity().MODE_PRIVATE);
        userId = sp.getInt("user_id", -1);
        isAdmin = sp.getBoolean("isAdmin", false);

        // Lần đầu load user info
        loadUserInfo();

        // Lịch sử đăng nhập
        layoutLoginHistory.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LoginHistoryActivity.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        // 👉 Click vào avatar hoặc layout user để mở UserDetailActivity
        View.OnClickListener openProfile = v -> {
            if (userId != -1) {
                Intent intent = new Intent(getActivity(), UserDetailActivity.class);
                intent.putExtra("user_id", userId);
                startActivity(intent);
            } else {
                Toast.makeText(getActivity(), "Không tìm thấy thông tin user", Toast.LENGTH_SHORT).show();
            }
        };
        itemUserLayout.setOnClickListener(openProfile);
        ivAvatar.setOnClickListener(openProfile);

        // ✅ Hiển thị menu cho admin
        layoutManageBooks.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        layoutReports.setVisibility(isAdmin ? View.VISIBLE : View.GONE);

        // Báo cáo - Thống kê
        layoutReports.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ReportActivity.class);
            startActivity(intent);
        });

        // Quản lý sách
        layoutManageBooks.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), DashboardActivity.class);
            startActivity(intent);
        });

        // Settings
        ivSettings.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), SettingsActivity.class);
            intent.putExtra("user_id", userId);          // ✅ truyền user_id
            intent.putExtra("isAdmin", isAdmin);         // (tuỳ, nếu cần cho setting)
            startActivity(intent);
        });


        // Lịch sử đơn hàng
        imgOrderHistory.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new OrderHistoryFragment())
                    .addToBackStack(null)
                    .commit();
        });

        // Giỏ hàng
        ivCart.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectCartTab();
            }
        });

        // Thông báo
        ivNotification.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectNotificationTab();
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Khi quay lại từ UserDetailActivity → load lại thông tin
        loadUserInfo();
    }

    // ========================
    // 🔹 Hàm load User Info
    // ========================
    private void loadUserInfo() {
        if (userId != -1) {
            UserDAO userDAO = new UserDAO(getContext());
            User user = userDAO.getUserById(userId);
            if (user != null) {
                tvUserName.setText(user.getUsername());
                tvEmail.setText(user.getEmail());
                loadAvatar(user.getAvatar());
            }
        }
    }

    // ========================
    // 🔹 Hàm load Avatar (File → URL → Drawable → Default)
    // ========================
    private void loadAvatar(String avatarPath) {
        if (avatarPath != null && !avatarPath.isEmpty()) {
            File avatarFile = new File(avatarPath);

            if (avatarFile.exists()) {
                // ✅ File local
                Glide.with(requireContext())
                        .load(avatarFile)
                        .circleCrop()
                        .placeholder(R.drawable.ic_user)
                        .error(R.drawable.ic_user)
                        .into(ivAvatar);

            } else if (avatarPath.startsWith("http") || avatarPath.startsWith("https")) {
                // ✅ URL online
                Glide.with(requireContext())
                        .load(avatarPath)
                        .circleCrop()
                        .placeholder(R.drawable.ic_user)
                        .error(R.drawable.ic_user)
                        .into(ivAvatar);

            } else {
                // ✅ Drawable resource name (ví dụ: "avatar_male")
                int resId = getResources().getIdentifier(
                        avatarPath, "drawable", requireContext().getPackageName());
                if (resId != 0) {
                    ivAvatar.setImageResource(resId);
                } else {
                    ivAvatar.setImageResource(R.drawable.ic_user); // fallback
                }
            }
        } else {
            // ✅ Không có avatar
            ivAvatar.setImageResource(R.drawable.ic_user);
        }
    }
}
