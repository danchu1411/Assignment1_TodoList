package com.example.assigment1_todolist.classes;

import com.example.assigment1_todolist.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.chip.Chip;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {
    private List<Task> taskList;
    private OnItemClickListener listener;
    private Context context;

    public interface OnItemClickListener {
        void onDeleteClick(Task task, int position);
        void onEditClick(Task task, int position);
        void onCompleteChanged(Task task, boolean isCompleted);
    }

    public TaskAdapter(List<Task> taskList, Context context) {
        this.taskList = taskList;
        this.context = context;
    }

    public void setOnClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ConstraintLayout header;
        Chip chipPriority, chipDeadline;
        MaterialButton btnEdit, btnDelete;
        MaterialCheckBox cbComplete;
        TextView tvTitle, tvDescription;

        public ViewHolder(View itemView) {
            super(itemView);
            header = itemView.findViewById(R.id.header);
            chipPriority = itemView.findViewById(R.id.chipPriority);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            cbComplete = itemView.findViewById(R.id.cbComplete);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            chipDeadline = itemView.findViewById(R.id.chipDeadline);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Task currentTask = taskList.get(position);
        // Set text for title, priority, and checkbox
        holder.tvTitle.setText(currentTask.getTitle());
        holder.chipPriority.setText(currentTask.getPriority().name());
        holder.cbComplete.setChecked(currentTask.isCompleted());
        // Set visibility and text for description
        if(currentTask.getDescription() != null && !currentTask.getDescription().isEmpty()) {
            holder.tvDescription.setVisibility(View.VISIBLE);
            holder.tvDescription.setText(currentTask.getDescription());
        } else {
            holder.tvDescription.setVisibility(View.GONE);
        }
        // Set visibility and text for deadline
        if (currentTask.getDeadline() != null && !currentTask.getDeadline().isEmpty()) {
            holder.chipDeadline.setVisibility(View.VISIBLE);
            holder.chipDeadline.setText(String.format("Deadline: %s", currentTask.getDeadline()));
        } else {
            holder.chipDeadline.setVisibility(View.GONE);
        }
        // Change background color of header based on priority
        int headerColorRes;
        switch (currentTask.getPriority()) {
            case HIGH:
                headerColorRes = R.color.priority_high_container;
                break;
            case MEDIUM:
                headerColorRes = R.color.priority_medium_container;
                break;
            case LOW:
                headerColorRes = R.color.priority_low_container;
                break;
            default:
                headerColorRes = R.color.priority_low_container;
                break;
        }
        holder.header.setBackgroundResource(headerColorRes);
        // Draw line when task completed
        if (currentTask.isCompleted()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.itemView.setAlpha(0.7f);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.itemView.setAlpha(1.0f);
        }
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }
}
