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
import com.example.checkpoint.model.CheckPointEntry;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class ActivityHistoryActivity extends AppCompatActivity {

    public static final String EXTRA_ACTIVITY_ID = "extra_activity_id";
    public static final String EXTRA_ACTIVITY_TITLE = "extra_activity_title";

    private CheckPointDbHelper dbHelper;
    private CheckPointEntryAdapter adapter;
    private RecyclerView recyclerHistoryEntries;
    private TextView textHistoryEmpty;
    private TextView textHistorySubtitle;

    private long activityId = -1L;
    private String activityTitle = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_history);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.historyRoot), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        activityId = getIntent().getLongExtra(EXTRA_ACTIVITY_ID, -1L);
        activityTitle = getIntent().getStringExtra(EXTRA_ACTIVITY_TITLE);

        if (activityId <= 0) {
            Toast.makeText(this, "Invalid activity", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = new CheckPointDbHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarHistory);
        toolbar.setTitle(TextUtils.isEmpty(activityTitle) ? "Progress History" : activityTitle);
        toolbar.setNavigationOnClickListener(v -> finish());

        textHistorySubtitle = findViewById(R.id.textHistorySubtitle);
        recyclerHistoryEntries = findViewById(R.id.recyclerHistoryEntries);
        textHistoryEmpty = findViewById(R.id.textHistoryEmpty);
        FloatingActionButton fabAddEntry = findViewById(R.id.fabAddEntryInHistory);

        adapter = new CheckPointEntryAdapter();
        recyclerHistoryEntries.setLayoutManager(new LinearLayoutManager(this));
        recyclerHistoryEntries.setAdapter(adapter);

        fabAddEntry.setOnClickListener(v -> showAddEntryDialog());

        loadEntries();
    }

    private void loadEntries() {
        List<CheckPointEntry> entries = dbHelper.getEntriesByActivityId(activityId);
        adapter.setEntries(entries);

        int count = entries != null ? entries.size() : 0;
        textHistorySubtitle.setText(count == 1 ? "1 recorded log" : count + " recorded logs");

        boolean isEmpty = count == 0;
        textHistoryEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerHistoryEntries.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void showAddEntryDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_entry, null, false);
        EditText editProgressNote = dialogView.findViewById(R.id.editProgressNote);
        EditText editEntryComment = dialogView.findViewById(R.id.editEntryComment);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Log Progress")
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

            CheckPointEntry entry = new CheckPointEntry(activityId, progressNote, comment);
            long insertedId = dbHelper.insertEntry(entry);

            if (insertedId != -1) {
                Toast.makeText(this, "Progress logged", Toast.LENGTH_SHORT).show();
                loadEntries();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Could not save progress log", Toast.LENGTH_SHORT).show();
            }
        }));

        dialog.show();
    }
}