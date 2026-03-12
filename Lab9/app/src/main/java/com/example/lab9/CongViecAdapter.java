package com.example.lab9;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;

public class CongViecAdapter extends RecyclerView.Adapter<CongViecAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<CongViec> arrayCongViec;
    private final Database database;

    public CongViecAdapter(Context context, ArrayList<CongViec> arrayCongViec) {
        this.context = context;
        this.arrayCongViec = arrayCongViec;
        this.database = new Database(context, "GhiChu.sqlite", null, 1);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.dong_cong_viec, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CongViec congViec = arrayCongViec.get(position);
        holder.tvTenCongViec.setText(congViec.getTenCV());

        holder.btnSua.setOnClickListener(v -> DialogSua(congViec));
        holder.btnXoa.setOnClickListener(v -> DialogXoa(congViec));
    }

    @Override
    public int getItemCount() {
        return arrayCongViec.size();
    }

    private void DialogSua(CongViec congViec) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_sua_cong_viec, null);
        TextInputEditText edtTenCV = view.findViewById(R.id.edtTenCVSua);
        edtTenCV.setText(congViec.getTenCV());
        edtTenCV.setSelection(congViec.getTenCV().length());

        new MaterialAlertDialogBuilder(context)
                .setTitle("Cập nhật công việc")
                .setView(view)
                .setPositiveButton("Cập nhật", (dialog, which) -> {
                    String tenMoi = edtTenCV.getText() != null
                            ? edtTenCV.getText().toString().trim() : "";
                    if (!tenMoi.isEmpty()) {
                        database.QueryData("UPDATE CongViec SET TenCV = '" + tenMoi + "' WHERE id = " + congViec.getId());
                        congViec.setTenCV(tenMoi);
                        notifyDataSetChanged();
                        Toast.makeText(context, "✓ Cập nhật thành công", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Tên công việc không được trống!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void DialogXoa(CongViec congViec) {
        new MaterialAlertDialogBuilder(context)
                .setTitle("Xóa công việc")
                .setMessage("Bạn có chắc muốn xóa \"" + congViec.getTenCV() + "\" không? Hành động này không thể hoàn tác.")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    database.QueryData("DELETE FROM CongViec WHERE id = " + congViec.getId());
                    arrayCongViec.remove(congViec);
                    notifyDataSetChanged();
                    Toast.makeText(context, "✓ Đã xóa công việc", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTenCongViec;
        ImageButton btnSua;
        ImageButton btnXoa;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTenCongViec = itemView.findViewById(R.id.tvTenCongViec);
            btnSua = itemView.findViewById(R.id.btnSua);
            btnXoa = itemView.findViewById(R.id.btnXoa);
        }
    }
}


