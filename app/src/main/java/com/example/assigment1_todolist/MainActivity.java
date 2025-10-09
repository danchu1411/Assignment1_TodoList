package com.example.assigment1_todolist;

import com.google.android.material.datepicker.MaterialDatePicker;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnItemClickListener {
    private RecyclerView recyclerView;
    private TaskAdapter adapter;

    // The master list containing ALL tasks
    private List<Task> fullTaskList;
    // The list containing only the tasks to be displayed after filtering
    private List<Task> displayedTaskList;

    private TextInputEditText etSearch;
    private TabLayout tabPriority;
    private FloatingActionButton fabAdd;
    private TextView tvCounters;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Find and reference all the Views
        initViews();

        // 2. Load sample data
        loadTasks();

        // 3. Initialize the Adapter with the list USED FOR DISPLAY
        adapter = new TaskAdapter(displayedTaskList, this);
        recyclerView.setAdapter(adapter);

        // 4. Set up all the event listeners
        setupListeners();

        // 5. Update the counters for the first time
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

        // Add sample data to the master list
        fullTaskList.add(new Task(1, "Submit Android Assignment", "...", Priority.HIGH, "2024-08-20", false));
        fullTaskList.add(new Task(2, "Buy Groceries", "...", Priority.MEDIUM, "2024-08-18", false));
        fullTaskList.add(new Task(3, "Call the doctor", "...", Priority.MEDIUM, null, true));
        fullTaskList.add(new Task(4, "Water the plants", null, Priority.LOW, "2024-08-19", false));
        fullTaskList.add(new Task(5, "Read a book", "...", Priority.LOW, null, false));

        // Initially, the displayed list contains all tasks
        displayedTaskList.addAll(fullTaskList);
    }

    private void setupListeners() {
        // Attach the listener from the Activity to the Adapter
        adapter.setOnClickListener(this);

        // Event for the add new task button
        fabAdd.setOnClickListener(v -> {
            Toast.makeText(this, "Add new task clicked!", Toast.LENGTH_SHORT).show();
            // Future: Open a dialog/activity to add a new task
        });

        // Event for tab selection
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

        // Event when the user types in the search box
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

    // The main filtering function, the heart of the display logic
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
        // Notify the adapter that the data set has changed completely
        adapter.notifyDataSetChanged();
    }

    // Show a dialog to edit a task
    private void showEditDialog(final Task task, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_task, null);
        builder.setView(dialogView).setTitle("Edit Task");

        final EditText etEditTitle = dialogView.findViewById(R.id.etEditTitle);
        final EditText etEditDescription = dialogView.findViewById(R.id.etEditDescription);
        final Spinner spinnerEditPriority = dialogView.findViewById(R.id.spinnerEditPriority);
        final EditText etEditDeadline = dialogView.findViewById(R.id.etEditDeadline);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this,
                R.array.priority_array, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEditPriority.setAdapter(spinnerAdapter);

        etEditTitle.setText(task.getTitle());
        etEditDescription.setText(task.getDescription());
        if (task.getPriority() != null) {
            spinnerEditPriority.setSelection(spinnerAdapter.getPosition(task.getPriority().name()));
        }
        etEditDeadline.setText(task.getDeadline());

        // Click event for the Deadline EditText to open the date picker
        etEditDeadline.setOnClickListener(v -> {
            MaterialDatePicker.Builder<Long> datePickerBuilder = MaterialDatePicker.Builder.datePicker();
            datePickerBuilder.setTitleText("Select a deadline");
            datePickerBuilder.setSelection(MaterialDatePicker.todayInUtcMilliseconds());
            final MaterialDatePicker<Long> datePicker = datePickerBuilder.build();

            datePicker.addOnPositiveButtonClickListener(selection -> {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                String formattedDate = sdf.format(selection);
                etEditDeadline.setText(formattedDate);
            });

            datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
        });

        // "Save" button for the Dialog
        builder.setPositiveButton("Save", (dialog, which) -> {
            String newTitle = etEditTitle.getText().toString();
            String newDescription = etEditDescription.getText().toString();
            Priority newPriority = Priority.valueOf(spinnerEditPriority.getSelectedItem().toString());
            String newDeadline = etEditDeadline.getText().toString();

            task.setTitle(newTitle);
            task.setDescription(newDescription);
            task.setPriority(newPriority);
            task.setDeadline(newDeadline);

            // Re-filter the list to ensure correct display after editing
            filterTasks();
            Toast.makeText(MainActivity.this, "Task updated!", Toast.LENGTH_SHORT).show();
        });

        // "Cancel" button for the Dialog
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    // Update the "x completed / y incomplete" counters
    private void updateTaskCounters() {
        int completedCount = 0;
        for (Task task : fullTaskList) {
            if (task.isCompleted()) {
                completedCount++;
            }
        }
        int incompleteCount = fullTaskList.size() - completedCount;
        tvCounters.setText(String.format(Locale.getDefault(), "%d completed / %d incomplete", completedCount, incompleteCount));
    }


    // --- Overridden methods from the Adapter's Interface ---

    @Override
    public void onEditClick(Task task, int position) {
        // Find the exact position of the task in the currently displayed list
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
                        // Notify the adapter to remove the item at a specific position
                        adapter.notifyItemRemoved(displayedPosition);
                    }
                    // Always remove from the master list
                    fullTaskList.remove(task);

                    updateTaskCounters();
                    Toast.makeText(this, "Task deleted!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onCompleteChanged(Task task, boolean isCompleted) {
        // Update the state of the task object
        task.setCompleted(isCompleted);
        // Update the counters
        updateTaskCounters();

        String status = isCompleted ? "completed" : "marked as not complete";
        Toast.makeText(this, "Task " + task.getTitle() + " " + status, Toast.LENGTH_SHORT).show();
    }
}