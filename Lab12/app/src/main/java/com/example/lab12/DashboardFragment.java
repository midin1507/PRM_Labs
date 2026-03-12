package com.example.lab12;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

/**
 * DashboardFragment – Chứa nút "Up Number" để tăng số trong SharedViewModel.
 */
public class DashboardFragment extends Fragment {

    private SharedViewModel sharedViewModel;
    private TextView tvNumber;
    private AppCompatButton btnUpNumber;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvNumber = view.findViewById(R.id.tv_number);
        btnUpNumber = view.findViewById(R.id.btn_up_number);

        // Lấy cùng instance ViewModel với scope Activity
        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);

        // Observe dùng Fragment lifecycle (this) để nhận update kể cả khi đang bị hide
        sharedViewModel.getNumber().observe(this, number -> {
            tvNumber.setText(String.valueOf(number));
        });

        // Khi nhấn nút → gọi incrementNumber() trong ViewModel
        btnUpNumber.setOnClickListener(v -> sharedViewModel.incrementNumber());
    }
}

