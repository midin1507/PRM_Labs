package com.example.lab10;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PersonAdapter extends RecyclerView.Adapter<PersonAdapter.PersonViewHolder> {

    public interface OnPersonClickListener {
        void onPersonClick(Person person);
        void onDeleteClick(Person person);
    }

    private List<Person> persons = new ArrayList<>();
    private final OnPersonClickListener listener;

    public PersonAdapter(OnPersonClickListener listener) {
        this.listener = listener;
    }

    public void setPersons(List<Person> persons) {
        this.persons = persons;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PersonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_person, parent, false);
        return new PersonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PersonViewHolder holder, int position) {
        Person person = persons.get(position);

        String fullName = person.getFirstName() + " " + person.getLastName();
        String initials = "";
        if (person.getFirstName() != null && !person.getFirstName().isEmpty())
            initials += person.getFirstName().charAt(0);
        if (person.getLastName() != null && !person.getLastName().isEmpty())
            initials += person.getLastName().charAt(0);

        holder.tvAvatar.setText(initials.toUpperCase());
        holder.tvFullName.setText(fullName.trim());
        holder.tvPersonId.setText("ID: " + person.getUid());

        holder.itemView.setOnClickListener(v -> listener.onPersonClick(person));
        holder.ibtnDelete.setOnClickListener(v -> listener.onDeleteClick(person));
    }

    @Override
    public int getItemCount() {
        return persons.size();
    }

    static class PersonViewHolder extends RecyclerView.ViewHolder {
        TextView tvAvatar, tvFullName, tvPersonId;
        ImageButton ibtnDelete;

        PersonViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tvAvatar);
            tvFullName = itemView.findViewById(R.id.tvFullName);
            tvPersonId = itemView.findViewById(R.id.tvPersonId);
            ibtnDelete = itemView.findViewById(R.id.ibtnDelete);
        }
    }
}
