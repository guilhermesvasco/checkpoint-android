package com.example.checkpoint;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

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
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private CheckPointDbHelper dbHelper;
    private ActivityAdapter adapter;
    private RecyclerView recyclerActivities;
    private TextView textEmptyState;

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
        FloatingActionButton fabAddActivity = findViewById(R.id.fabAddActivity);

        adapter = new ActivityAdapter(item ->
                Toast.makeText(this, item.getTitle() + " (" + item.getStatus().name() + ")", Toast.LENGTH_SHORT).show()
        );

        recyclerActivities.setLayoutManager(new LinearLayoutManager(this));
        recyclerActivities.setAdapter(adapter);

        fabAddActivity.setOnClickListener(v -> showAddActivityDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadActivities();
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
        List<ActivityItem> activities = dbHelper.getAllActivities();
        adapter.setItems(activities);

        boolean isEmpty = activities == null || activities.isEmpty();
        textEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerActivities.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
}