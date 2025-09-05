package com.example.hobbycat.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hobbycat.R;
import com.example.hobbycat.models.Hobby;

import java.util.List;

public class HobbyAdapter extends RecyclerView.Adapter<HobbyAdapter.ViewHolder> {
    private List<Hobby> hobbies;
    private OnHobbyClickListener listener;

    public interface OnHobbyClickListener {
        void onEditClick(Hobby hobby);
        void onDeleteClick(Hobby hobby);
    }

    public HobbyAdapter(List<Hobby> hobbies, OnHobbyClickListener listener) {
        this.hobbies = hobbies;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hobby, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Hobby hobby = hobbies.get(position);
        holder.tvNombre.setText(hobby.getNombre());
        holder.tvDificultad.setText(hobby.getDificultad());

        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(hobby));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(hobby));
    }

    @Override
    public int getItemCount() {
        return hobbies.size();
    }

    public void updateData(List<Hobby> newHobbies) {
        this.hobbies = newHobbies;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre;
        TextView tvDificultad;
        ImageButton btnEdit;
        ImageButton btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvDificultad = itemView.findViewById(R.id.tvDificultad);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
