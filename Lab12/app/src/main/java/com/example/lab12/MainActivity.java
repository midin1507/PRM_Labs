package com.example.lab12;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * MainActivity – Quản lý Bottom Navigation và điều hướng giữa 3 Fragment.
 *
 * Mỗi Fragment được tạo một lần và được show/hide thay vì replace,
 * giúp giữ nguyên trạng thái của từng Fragment khi chuyển tab.
 */
public class MainActivity extends AppCompatActivity {

    private final HomeFragment homeFragment = new HomeFragment();
    private final DashboardFragment dashboardFragment = new DashboardFragment();
    private final NotificationFragment notificationFragment = new NotificationFragment();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Thêm tất cả Fragment vào back-stack, mặc định chỉ hiển thị HomeFragment
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.add(R.id.fragment_container, homeFragment, "home");
        ft.add(R.id.fragment_container, dashboardFragment, "dashboard").hide(dashboardFragment);
        ft.add(R.id.fragment_container, notificationFragment, "notification").hide(notificationFragment);
        ft.commit();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                showFragment(fm, homeFragment);
            } else if (id == R.id.nav_dashboard) {
                showFragment(fm, dashboardFragment);
            } else if (id == R.id.nav_notification) {
                showFragment(fm, notificationFragment);
            }
            return true;
        });
    }

    /**
     * Ẩn tất cả Fragment rồi chỉ hiển thị Fragment được chọn.
     */
    private void showFragment(FragmentManager fm, Fragment target) {
        FragmentTransaction ft = fm.beginTransaction();
        for (Fragment f : new Fragment[]{homeFragment, dashboardFragment, notificationFragment}) {
            if (f == target) {
                ft.show(f);
            } else {
                ft.hide(f);
            }
        }
        ft.commit();
    }
}