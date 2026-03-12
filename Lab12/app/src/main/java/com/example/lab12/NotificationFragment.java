package com.example.lab12;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

/**
 * NotificationFragment – Hiển thị giá trị số từ SharedViewModel.
 */
public class NotificationFragment extends Fragment {

    private SharedViewModel sharedViewModel;
    private TextView tvNumber;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_notification, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvNumber = view.findViewById(R.id.tv_number);

        // Lấy ViewModel dùng chung theo scope của Activity
        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);

        // Observe LiveData dùng Fragment lifecycle (this) thay vì getViewLifecycleOwner()
        // để LiveData vẫn active khi Fragment đang bị hide bởi BottomNavigation.
        sharedViewModel.getNumber().observe(this, number -> {
            tvNumber.setText(String.valueOf(number));
        });
    }
}

