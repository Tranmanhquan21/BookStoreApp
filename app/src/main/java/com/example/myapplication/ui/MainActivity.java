package com.example.myapplication.ui;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.example.myapplication.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigation;
    private boolean isAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Lấy username từ intent LoginActivity
        String username = getIntent().getStringExtra("username");
        isAdmin = getIntent().getBooleanExtra("isAdmin", false);

        // Kiểm tra intent mở CartFragment
        String openFragment = getIntent().getStringExtra("openFragment");
        if ("cart".equals(openFragment)) {
            bottomNavigation.setSelectedItemId(R.id.nav_cart);
            loadFragment(new CartFragment(), true);  // Thêm vào Back Stack
        } else {
            loadFragment(new HomeFragment(), false);
        }

        // Xử lý BottomNavigation
        bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (id == R.id.nav_cart) {
                selectedFragment = new CartFragment();
            } else if (id == R.id.nav_account) {
                AccountFragment accountFragment = new AccountFragment();
                Bundle bundle = new Bundle();
                bundle.putString("username", username);
                bundle.putBoolean("isAdmin", isAdmin);
                accountFragment.setArguments(bundle);
                selectedFragment = accountFragment;
            } else if (id == R.id.nav_notifications) {
                selectedFragment = new NotificationsFragment();
            }

            return loadFragment(selectedFragment, false); // Tab chọn không cần Back Stack
        });
    }

    // Hàm load fragment, có tùy chọn addToBackStack
    private boolean loadFragment(Fragment fragment, boolean addToBackStack) {
        if (fragment != null) {
            FragmentTransaction transaction = getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, fragment);
            if (addToBackStack) {
                transaction.addToBackStack(null);
            }
            transaction.commit();
            return true;
        }
        return false;
    }
    public void selectCartTab() {
        bottomNavigation.setSelectedItemId(R.id.nav_cart);
    }
    public void selectNotificationTab() {
        bottomNavigation.setSelectedItemId(R.id.nav_notifications);
    }

}
