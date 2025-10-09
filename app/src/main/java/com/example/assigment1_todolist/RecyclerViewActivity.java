package com.example.assigment1_todolist;

import android.os.Bundle;
import android.widget.Toast;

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

    @Override
    public void onEditClick(Task task) {
        Toast.makeText(this, "Editing task: " + task.getTitle(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteClick(Task task, int position) {
        taskList.remove(position);
        adapter.notifyItemRemoved(position);
        Toast.makeText(this, "Deleted: " + task.getTitle(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onCompleteChanged(Task task, boolean isCompleted) {
        task.setCompleted(isCompleted);
        String status = isCompleted ? "completed" : "marked as not complete";
        Toast.makeText(this, task.getTitle() + " " + status, Toast.LENGTH_SHORT).show();
    }
}