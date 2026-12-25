package com.example.todolistapp;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    private static final String PREFS_NAME = "TaskFlowRoyalPrefs";
    private static final String KEY_TASKS = "tasks_list_v2";

    private List<TaskItem> allTasks = new ArrayList<>();
    private TaskAdapter adapter;
    private String currentFilter = "ALL";
    private String searchQuery = "";

    private TextView tvTaskCount, tvProgressPercent;
    private ProgressBar progressBarTasks;
    private Button btnFilterAll, btnFilterPending, btnFilterDone, btnClearDone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTaskCount = findViewById(R.id.tvTaskCount);
        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        progressBarTasks = findViewById(R.id.progressBarTasks);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterPending = findViewById(R.id.btnFilterPending);
        btnFilterDone = findViewById(R.id.btnFilterDone);
        btnClearDone = findViewById(R.id.btnClearDone);
        EditText etSearch = findViewById(R.id.etSearch);
        RecyclerView recyclerView = findViewById(R.id.recyclerViewTasks);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddTask);

        loadTasks();

        adapter = new TaskAdapter(new ArrayList<>(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        updateFilterUI();
        refreshList();

        fabAdd.setOnClickListener(v -> {
            animateButtonPop(v);
            showTaskDialog(null);
        });

        btnFilterAll.setOnClickListener(v -> {
            animateButtonPop(v);
            currentFilter = "ALL";
            updateFilterUI();
            refreshList();
        });

        btnFilterPending.setOnClickListener(v -> {
            animateButtonPop(v);
            currentFilter = "PENDING";
            updateFilterUI();
            refreshList();
        });

        btnFilterDone.setOnClickListener(v -> {
            animateButtonPop(v);
            currentFilter = "DONE";
            updateFilterUI();
            refreshList();
        });

        btnClearDone.setOnClickListener(v -> {
            animateButtonPop(v);
            new AlertDialog.Builder(this)
                    .setTitle("Clear Completed Tasks")
                    .setMessage("Remove all completed tasks from your list?")
                    .setPositiveButton("Clear", (dialog, which) -> {
                        allTasks.removeIf(TaskItem::isDone);
                        saveTasks();
                        refreshList();
                        Toast.makeText(this, "Completed tasks cleared", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim().toLowerCase();
                refreshList();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void animateButtonPop(View v) {
        v.animate()
                .scaleX(0.92f)
                .scaleY(0.92f)
                .setDuration(80)
                .withEndAction(() -> v.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(120)
                        .start())
                .start();
    }

    private void showTaskDialog(TaskItem existingTask) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(existingTask == null ? "Add New Task" : "Edit Task");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 10);

        EditText etTitle = new EditText(this);
        etTitle.setHint("Enter task name...");
        if (existingTask != null) etTitle.setText(existingTask.getTitle());
        layout.addView(etTitle);

        // Priority Spinner
        Spinner spinnerPriority = new Spinner(this);
        String[] priorities = {"High", "Medium", "Low"};
        spinnerPriority.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, priorities));
        if (existingTask != null) {
            for (int i = 0; i < priorities.length; i++) {
                if (priorities[i].equals(existingTask.getPriority())) {
                    spinnerPriority.setSelection(i);
                    break;
                }
            }
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = 24;
        spinnerPriority.setLayoutParams(params);
        layout.addView(spinnerPriority);

        // Category Spinner
        Spinner spinnerCategory = new Spinner(this);
        String[] categories = {"Study", "Work", "Personal", "Health"};
        spinnerCategory.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, categories));
        if (existingTask != null && existingTask.getCategory() != null) {
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(existingTask.getCategory())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        }
        spinnerCategory.setLayoutParams(params);
        layout.addView(spinnerCategory);

        // Due Date Picker Button
        final String[] selectedDate = {existingTask != null && existingTask.getDueDate() != null ? existingTask.getDueDate() : "No date"};
        Button btnPickDate = new Button(this);
        btnPickDate.setText("Due Date: " + selectedDate[0]);
        btnPickDate.setAllCaps(false);
        btnPickDate.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E6F4EF")));
        btnPickDate.setTextColor(Color.parseColor("#064E3B"));
        btnPickDate.setLayoutParams(params);
        btnPickDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            DatePickerDialog dpd = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        selectedDate[0] = dayOfMonth + "/" + (month + 1) + "/" + year;
                        btnPickDate.setText("Due Date: " + selectedDate[0]);
                    },
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
            dpd.show();
        });
        layout.addView(btnPickDate);

        builder.setView(layout);

        builder.setPositiveButton(existingTask == null ? "Add" : "Save", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String priority = spinnerPriority.getSelectedItem().toString();
            String category = spinnerCategory.getSelectedItem().toString();

            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter a task name", Toast.LENGTH_SHORT).show();
                return;
            }

            if (existingTask == null) {
                allTasks.add(0, new TaskItem(title, priority, category, selectedDate[0], false));
            } else {
                existingTask.setTitle(title);
                existingTask.setPriority(priority);
                existingTask.setCategory(category);
                existingTask.setDueDate(selectedDate[0]);
            }
            saveTasks();
            refreshList();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    @Override
    public void onToggleDone(TaskItem task) {
        saveTasks();
        refreshList();
    }

    @Override
    public void onEdit(TaskItem task) {
        showTaskDialog(task);
    }

    @Override
    public void onDelete(TaskItem task) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete this task?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    allTasks.remove(task);
                    saveTasks();
                    refreshList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void refreshList() {
        List<TaskItem> filtered = new ArrayList<>();
        int doneCount = 0;

        for (TaskItem item : allTasks) {
            if (item.isDone()) doneCount++;

            boolean matchesFilter = currentFilter.equals("ALL")
                    || (currentFilter.equals("PENDING") && !item.isDone())
                    || (currentFilter.equals("DONE") && item.isDone());

            boolean matchesSearch = searchQuery.isEmpty()
                    || item.getTitle().toLowerCase().contains(searchQuery)
                    || (item.getCategory() != null && item.getCategory().toLowerCase().contains(searchQuery));

            if (matchesFilter && matchesSearch) {
                filtered.add(item);
            }
        }

        int total = allTasks.size();
        int percent = total == 0 ? 0 : (doneCount * 100) / total;
        tvTaskCount.setText(doneCount + " of " + total + " completed");
        tvProgressPercent.setText(percent + "%");
        progressBarTasks.setProgress(percent, true);

        adapter.updateList(filtered);
    }

    private void updateFilterUI() {
        setButtonStyle(btnFilterAll, currentFilter.equals("ALL"));
        setButtonStyle(btnFilterPending, currentFilter.equals("PENDING"));
        setButtonStyle(btnFilterDone, currentFilter.equals("DONE"));
    }

    private void setButtonStyle(Button btn, boolean isSelected) {
        if (isSelected) {
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#064E3B")));
            btn.setTextColor(Color.WHITE);
        } else {
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E6F4EF")));
            btn.setTextColor(Color.parseColor("#064E3B"));
        }
    }

    private void saveTasks() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String json = new Gson().toJson(allTasks);
        prefs.edit().putString(KEY_TASKS, json).apply();
    }

    private void loadTasks() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String json = prefs.getString(KEY_TASKS, null);
        if (json != null) {
            Type type = new TypeToken<ArrayList<TaskItem>>() {}.getType();
            allTasks = new Gson().fromJson(json, type);
        }
        if (allTasks == null) {
            allTasks = new ArrayList<>();
        }
    }
}
