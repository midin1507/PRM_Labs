package com.example.lab11;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.lab11.model.Trainee;

import java.util.List;

public class TraineeAdapter extends ArrayAdapter<Trainee> {

    private final Context context;
    private final List<Trainee> trainees;

    public TraineeAdapter(Context context, List<Trainee> trainees) {
        super(context, R.layout.item_trainee, trainees);
        this.context = context;
        this.trainees = trainees;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_trainee, parent, false);
        }

        Trainee trainee = trainees.get(position);

        TextView tvName = convertView.findViewById(R.id.tvItemName);
        TextView tvEmail = convertView.findViewById(R.id.tvItemEmail);
        TextView tvPhone = convertView.findViewById(R.id.tvItemPhone);
        TextView tvGender = convertView.findViewById(R.id.tvItemGender);

        tvName.setText(trainee.getName());
        tvEmail.setText(trainee.getEmail());
        tvPhone.setText(trainee.getPhone());
        tvGender.setText(trainee.getGender());

        return convertView;
    }
}

