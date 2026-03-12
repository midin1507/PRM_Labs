package com.example.lab12;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

/**
 * SharedViewModel – ViewModel dùng chung giữa các Fragment.
 *
 * ViewModel giữ dữ liệu tồn tại qua các thay đổi cấu hình (rotation, ...).
 * LiveData là một "observable data holder": khi giá trị thay đổi, tất cả
 * observer đang active (Fragment/Activity) sẽ tự động nhận cập nhật.
 */
public class SharedViewModel extends ViewModel {

    // MutableLiveData cho phép thay đổi giá trị từ bên trong ViewModel
    private final MutableLiveData<Integer> number = new MutableLiveData<>(0);

    /** Trả về LiveData để các Fragment observe (chỉ đọc). */
    public MutableLiveData<Integer> getNumber() {
        return number;
    }

    /** Tăng giá trị số lên 1. */
    public void incrementNumber() {
        Integer current = number.getValue();
        number.setValue(current != null ? current + 1 : 1);
    }
}

