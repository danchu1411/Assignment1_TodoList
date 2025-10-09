package com.example.assigment1_todolist;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.assigment1_todolist.classes.Priority;
import com.example.assigment1_todolist.classes.Task;
import com.example.assigment1_todolist.classes.TaskAdapter;

import java.util.ArrayList;
import java.util.List;

public class RecyclerViewActivity extends AppCompatActivity implements TaskAdapter.OnItemClickListener {
    private RecyclerView recyclerView;
    private TaskAdapter adapter;
    private List<Task> taskList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recycler_view);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // Load sample tasks
        loadTasks();
        // Initialize the adapter with the task list
        adapter = new TaskAdapter(taskList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter.setOnClickListener(this);
    }

    private void loadTasks() {
        taskList = new ArrayList<>();
        taskList.add(new Task(1, "Submit Android Assignment", "Complete the RecyclerView implementation and push to GitHub.", Priority.HIGH, "2024-08-15", false));
        taskList.add(new Task(2, "Buy Groceries", "Milk, Bread, Eggs, and Butter.", Priority.MEDIUM, "2024-08-12", false));
        taskList.add(new Task(3, "Call the doctor", "Schedule an appointment for next week.", Priority.MEDIUM, null, true)); // Task đã hoàn thành
        taskList.add(new Task(4, "Water the plants", null, Priority.LOW, "2024-08-11", false));
        taskList.add(new Task(5, "Read a book", "Finish chapter 3 of 'Clean Code'.", Priority.LOW, null, false));
    }

    private void showEditDialog(final Task task, final int position) {
        // Create Builder and Inflate layout
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_task, null);
        builder.setView(dialogView);
        builder.setTitle("Edit Task");

        // Set up Views in Dialog
        final EditText etEditTitle = dialogView.findViewById(R.id.etEditTitle);
        final EditText etEditDescription = dialogView.findViewById(R.id.etEditDescription);
        final Spinner spinnerEditPriority = dialogView.findViewById(R.id.spinnerEditPriority);

        // 3. Setup Spinner
        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this,
                R.array.priority_array, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEditPriority.setAdapter(spinnerAdapter);

        // Enter data into Views
        etEditTitle.setText(task.getTitle());
        etEditDescription.setText(task.getDescription());
        // Set spinner to selected priority
        if (task.getPriority() != null) {
            int spinnerPosition = spinnerAdapter.getPosition(task.getPriority().name());
            spinnerEditPriority.setSelection(spinnerPosition);
        }

        // Setup Buttons
        builder.setPositiveButton("Save", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Set new values for title, description, and priority
                String newTitle = etEditTitle.getText().toString();
                String newDescription = etEditDescription.getText().toString();
                String newPriorityString = spinnerEditPriority.getSelectedItem().toString();
                Priority newPriority = Priority.valueOf(newPriorityString);

                // Update task with new values
                task.setTitle(newTitle);
                task.setDescription(newDescription);
                task.setPriority(newPriority);

                // Notify adapter that data has changed
                adapter.notifyItemChanged(position);
                Toast.makeText(RecyclerViewActivity.this, "Task updated!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss(); // Close dialog
            }
        });

        // Show Dialog
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    public void onEditClick(Task task, int position) {
        showEditDialog(task, position);
    }

    @Override
    public void onDeleteClick(Task task, int position) {
        // Show confirmation dialog
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete this task?")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        taskList.remove(position);
                        adapter.notifyItemRemoved(position);
                        Toast.makeText(RecyclerViewActivity.this, "Task deleted!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null);
    }

    @Override
    public void onCompleteChanged(Task task, boolean isCompleted) {
        task.setCompleted(isCompleted);
        String status = isCompleted ? "completed" : "marked as not complete";
        Toast.makeText(this, task.getTitle() + " " + status, Toast.LENGTH_SHORT).show();
    }
}