package com.example.assigment1_todolist;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.assigment1_todolist.classes.Priority;
import com.example.assigment1_todolist.classes.Task;
import com.example.assigment1_todolist.classes.TaskAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnItemClickListener {
    private RecyclerView recyclerView;
    private TaskAdapter adapter;

    private List<Task> fullTaskList;
    private List<Task> displayedTaskList;

    private TextInputEditText etSearch;
    private TabLayout tabPriority;
    private FloatingActionButton fabAdd;
    private TextView tvCounters;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        loadTasks();

        adapter = new TaskAdapter(displayedTaskList, this);
        recyclerView.setAdapter(adapter);

        setupListeners();
        updateTaskCounters();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerTasks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        etSearch = findViewById(R.id.etSearch);
        tabPriority = findViewById(R.id.tabPriority);
        fabAdd = findViewById(R.id.fabAdd);
        tvCounters = findViewById(R.id.tvCounters);
    }

    private void loadTasks() {
        fullTaskList = new ArrayList<>();
        displayedTaskList = new ArrayList<>();

        fullTaskList.add(new Task(1, "Submit Android Assignment", "...", Priority.HIGH, "...", false));
        fullTaskList.add(new Task(2, "Buy Groceries", "...", Priority.MEDIUM, "...", false));
        fullTaskList.add(new Task(3, "Call the doctor", "...", Priority.MEDIUM, null, true));
        fullTaskList.add(new Task(4, "Water the plants", null, Priority.LOW, "...", false));
        fullTaskList.add(new Task(5, "Read a book", "...", Priority.LOW, null, false));

        displayedTaskList.addAll(fullTaskList);
    }

    private void setupListeners() {
        adapter.setOnClickListener(this);

        fabAdd.setOnClickListener(v -> {
            Toast.makeText(this, "Add new task clicked!", Toast.LENGTH_SHORT).show();
        });

        tabPriority.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterTasks();
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterTasks();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterTasks() {
        String searchQuery = etSearch.getText().toString().toLowerCase().trim();
        int selectedTabPosition = tabPriority.getSelectedTabPosition();

        displayedTaskList.clear();

        for (Task task : fullTaskList) {
            boolean priorityMatch = false;
            boolean searchMatch = task.getTitle().toLowerCase().contains(searchQuery);

            if (selectedTabPosition == 0) { // All
                priorityMatch = true;
            } else if (selectedTabPosition == 1 && task.getPriority() == Priority.HIGH) {
                priorityMatch = true;
            } else if (selectedTabPosition == 2 && task.getPriority() == Priority.MEDIUM) {
                priorityMatch = true;
            } else if (selectedTabPosition == 3 && task.getPriority() == Priority.LOW) {
                priorityMatch = true;
            }

            if (priorityMatch && searchMatch) {
                displayedTaskList.add(task);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void showEditDialog(final Task task, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_task, null);
        builder.setView(dialogView).setTitle("Edit Task");

        final EditText etEditTitle = dialogView.findViewById(R.id.etEditTitle);
        final EditText etEditDescription = dialogView.findViewById(R.id.etEditDescription);
        final Spinner spinnerEditPriority = dialogView.findViewById(R.id.spinnerEditPriority);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this,
                R.array.priority_array, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEditPriority.setAdapter(spinnerAdapter);

        etEditTitle.setText(task.getTitle());
        etEditDescription.setText(task.getDescription());
        if (task.getPriority() != null) {
            spinnerEditPriority.setSelection(spinnerAdapter.getPosition(task.getPriority().name()));
        }

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newTitle = etEditTitle.getText().toString();
            String newDescription = etEditDescription.getText().toString();
            Priority newPriority = Priority.valueOf(spinnerEditPriority.getSelectedItem().toString());

            task.setTitle(newTitle);
            task.setDescription(newDescription);
            task.setPriority(newPriority);

            filterTasks(); // Cải thiện: Lọc lại danh sách sau khi sửa
            Toast.makeText(MainActivity.this, "Task updated!", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void updateTaskCounters() {
        int completedCount = 0;
        for (Task task : fullTaskList) {
            if (task.isCompleted()) {
                completedCount++;
            }
        }
        int incompleteCount = fullTaskList.size() - completedCount;
        tvCounters.setText(String.format("%d completed / %d incomplete", completedCount, incompleteCount));
    }

    @Override
    public void onEditClick(Task task, int position) {
        // Cần tìm vị trí gốc trong displayedTaskList để truyền vào dialog
        int displayedPosition = displayedTaskList.indexOf(task);
        if (displayedPosition != -1) {
            showEditDialog(task, displayedPosition);
        }
    }

    @Override
    public void onDeleteClick(Task task, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete this task?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    int displayedPosition = displayedTaskList.indexOf(task);
                    if (displayedPosition != -1) {
                        displayedTaskList.remove(displayedPosition);
                        adapter.notifyItemRemoved(displayedPosition);
                    }
                    fullTaskList.remove(task);
                    updateTaskCounters();
                    Toast.makeText(this, "Task deleted!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onCompleteChanged(Task task, boolean isCompleted) {
        task.setCompleted(isCompleted);
        updateTaskCounters();
        String status = isCompleted ? "completed" : "marked as not complete";
        Toast.makeText(this, task.getTitle() + " " + status, Toast.LENGTH_SHORT).show();
    }
}