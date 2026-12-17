package com.example.checkpoint;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.checkpoint.data.CheckPointDbHelper;
import com.example.checkpoint.model.ActivityItem;
import com.example.checkpoint.model.ActivityStatus;
import com.example.checkpoint.model.CheckPointEntry;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private CheckPointDbHelper dbHelper;
    private ActivityAdapter adapter;
    private RecyclerView recyclerActivities;
    private TextView textEmptyState;
    private ChipGroup chipGroupStatusFilter;

    private final List<ActivityItem> allActivities = new ArrayList<>();

    private Map<Long, Integer> entryCounts = new HashMap<>();
    @Nullable
    private ActivityStatus activeFilter = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new CheckPointDbHelper(this);

        recyclerActivities = findViewById(R.id.recyclerActivities);
        textEmptyState = findViewById(R.id.textEmptyState);
        chipGroupStatusFilter = findViewById(R.id.chipGroupStatusFilter);
        FloatingActionButton fabAddActivity = findViewById(R.id.fabAddActivity);

        adapter = new ActivityAdapter(this::showActivityActionsDialog);
        adapter.setOnActivityLongClickListener(item -> {
            showActivityActionsDialog(item);
            return true;
        });

        recyclerActivities.setLayoutManager(new LinearLayoutManager(this));
        recyclerActivities.setAdapter(adapter);

        setupStatusFilter();
        fabAddActivity.setOnClickListener(v -> showAddActivityDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadActivities();
    }

    private void setupStatusFilter() {
        chipGroupStatusFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = checkedIds.isEmpty() ? R.id.chipFilterAll : checkedIds.get(0);

            if (checkedId == R.id.chipFilterInProgress) {
                activeFilter = ActivityStatus.IN_PROGRESS;
            } else if (checkedId == R.id.chipFilterSuspended) {
                activeFilter = ActivityStatus.SUSPENDED;
            } else if (checkedId == R.id.chipFilterCompleted) {
                activeFilter = ActivityStatus.COMPLETED;
            } else {
                activeFilter = null;
            }

            applyFilter();
        });
    }

    private void showActivityActionsDialog(ActivityItem item) {
        String[] options = {
                "Add Progress Log",
                "View Progress History",
                "Change Status",
                "Edit Activity",
                "Delete Activity"
        };

        new MaterialAlertDialogBuilder(this)
                .setTitle(item.getTitle())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showAddEntryDialog(item);
                    } else if (which == 1) {
                        openEntryHistoryScreen(item);
                    } else if (which == 2) {
                        showStatusDialog(item);
                    } else if (which == 3) {
                        showEditActivityDialog(item);
                    } else if (which == 4) {
                        showDeleteConfirmationDialog(item);
                    }
                })
                .show();
    }

    private void showAddEntryDialog(ActivityItem item) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_entry, null, false);
        EditText editProgressNote = dialogView.findViewById(R.id.editProgressNote);
        EditText editEntryComment = dialogView.findViewById(R.id.editEntryComment);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Log Progress • " + item.getTitle())
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String progressNote = editProgressNote.getText() != null
                    ? editProgressNote.getText().toString().trim() : "";
            String comment = editEntryComment.getText() != null
                    ? editEntryComment.getText().toString().trim() : "";

            if (TextUtils.isEmpty(progressNote)) {
                editProgressNote.setError("Progress note is required");
                return;
            }

            CheckPointEntry entry = new CheckPointEntry(item.getId(), progressNote, comment);
            long insertedId = dbHelper.insertEntry(entry);

            if (insertedId != -1) {
                Toast.makeText(this, "Progress logged", Toast.LENGTH_SHORT).show();
                loadActivities();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Could not save progress log", Toast.LENGTH_SHORT).show();
            }
        }));

        dialog.show();
    }

    private void openEntryHistoryScreen(ActivityItem item) {
        Intent intent = new Intent(this, ActivityHistoryActivity.class);
        intent.putExtra(ActivityHistoryActivity.EXTRA_ACTIVITY_ID, item.getId());
        intent.putExtra(ActivityHistoryActivity.EXTRA_ACTIVITY_TITLE, item.getTitle());
        startActivity(intent);
    }

    private void showStatusDialog(ActivityItem item) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_update_status, null, false);
        RadioGroup radioGroup = dialogView.findViewById(R.id.radioGroupStatus);
        View layoutFinalComment = dialogView.findViewById(R.id.layoutFinalComment);
        EditText editFinalComment = dialogView.findViewById(R.id.editFinalComment);

        boolean hasFinalStatus = item.getStatus() == ActivityStatus.COMPLETED
                || item.getStatus() == ActivityStatus.SUSPENDED;

        if (item.getStatus() == ActivityStatus.COMPLETED) {
            radioGroup.check(R.id.radioCompleted);
        } else if (item.getStatus() == ActivityStatus.SUSPENDED) {
            radioGroup.check(R.id.radioSuspended);
        } else {
            radioGroup.check(R.id.radioInProgress);
        }

        if (hasFinalStatus) {
            editFinalComment.setText(item.getFinalComment());
            layoutFinalComment.setVisibility(View.VISIBLE);
        } else {
            editFinalComment.setText("");
            layoutFinalComment.setVisibility(View.GONE);
        }

        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            boolean showComment = checkedId == R.id.radioCompleted
                    || checkedId == R.id.radioSuspended;
            layoutFinalComment.setVisibility(showComment ? View.VISIBLE : View.GONE);
            if (!showComment) {
                editFinalComment.setText("");
            }
        });

        new MaterialAlertDialogBuilder(this)
                .setTitle("Update Status")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Apply", (dialog, which) -> {
                    int checkedId = radioGroup.getCheckedRadioButtonId();
                    ActivityStatus chosen;
                    String finalComment = "";

                    if (checkedId == R.id.radioCompleted) {
                        chosen = ActivityStatus.COMPLETED;
                    } else if (checkedId == R.id.radioSuspended) {
                        chosen = ActivityStatus.SUSPENDED;
                    } else {
                        chosen = ActivityStatus.IN_PROGRESS;
                    }

                    if (chosen == ActivityStatus.COMPLETED || chosen == ActivityStatus.SUSPENDED) {
                        finalComment = editFinalComment.getText() != null
                                ? editFinalComment.getText().toString().trim() : "";
                    }

                    int updated = dbHelper.updateActivityStatus(item.getId(), chosen, finalComment);
                    if (updated > 0) {
                        loadActivities();
                    } else {
                        Toast.makeText(this, "Could not update status", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showEditActivityDialog(ActivityItem item) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_activity, null, false);
        EditText editTitle = dialogView.findViewById(R.id.editActivityTitle);
        EditText editCategory = dialogView.findViewById(R.id.editActivityCategory);

        editTitle.setText(item.getTitle());
        editCategory.setText(item.getCategory());

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Edit Activity")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String title = editTitle.getText() != null ? editTitle.getText().toString().trim() : "";
            String category = editCategory.getText() != null ? editCategory.getText().toString().trim() : "";

            if (TextUtils.isEmpty(title)) {
                editTitle.setError("Title is required");
                return;
            }

            int updated = dbHelper.updateActivityDetails(item.getId(), title, category);
            if (updated > 0) {
                loadActivities();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Could not update activity", Toast.LENGTH_SHORT).show();
            }
        }));

        dialog.show();
    }

    private void showDeleteConfirmationDialog(ActivityItem item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Activity")
                .setMessage("Delete \"" + item.getTitle() + "\" and all its progress entries?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    int deleted = dbHelper.deleteActivity(item.getId());
                    if (deleted > 0) {
                        loadActivities();
                    } else {
                        Toast.makeText(this, "Could not delete activity", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showAddActivityDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_activity, null, false);
        EditText editTitle = dialogView.findViewById(R.id.editActivityTitle);
        EditText editCategory = dialogView.findViewById(R.id.editActivityCategory);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("New Activity")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String title = editTitle.getText() != null ? editTitle.getText().toString().trim() : "";
            String category = editCategory.getText() != null ? editCategory.getText().toString().trim() : "";

            if (TextUtils.isEmpty(title)) {
                editTitle.setError("Title is required");
                return;
            }

            if (TextUtils.isEmpty(category)) {
                category = "General";
            }

            String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            ActivityItem newItem = new ActivityItem(title, category, currentDate);
            long insertedId = dbHelper.insertActivity(newItem);

            if (insertedId != -1) {
                loadActivities();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Could not save activity", Toast.LENGTH_SHORT).show();
            }
        }));

        dialog.show();
    }

    private void loadActivities() {
        allActivities.clear();
        List<ActivityItem> loaded = dbHelper.getAllActivities();
        if (loaded != null) {
            allActivities.addAll(loaded);
        }
        entryCounts = dbHelper.getEntryCountsByActivity();
        applyFilter();
    }

    private void applyFilter() {
        List<ActivityItem> filtered = new ArrayList<>();
        for (ActivityItem item : allActivities) {
            if (activeFilter == null || item.getStatus() == activeFilter) {
                filtered.add(item);
            }
        }

        adapter.setItems(filtered, entryCounts);

        boolean isEmpty = filtered.isEmpty();
        textEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerActivities.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
}