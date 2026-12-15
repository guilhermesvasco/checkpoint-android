package com.example.checkpoint;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.checkpoint.data.CheckPointDbHelper;
import com.example.checkpoint.model.ActivityItem;
import com.example.checkpoint.model.ActivityStatus;
import com.example.checkpoint.model.CheckPointEntry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class CheckPointDbHelperTest {

    private CheckPointDbHelper dbHelper;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(CheckPointDbHelper.DATABASE_NAME);
        dbHelper = new CheckPointDbHelper(context);
    }

    @After
    public void tearDown() {
        dbHelper.close();
    }

    @Test
    public void shouldInsertListUpdateAndAddEntries() {
        ActivityItem item = new ActivityItem("Estudar SQLite", "Estudo");
        long activityId = dbHelper.insertActivity(item);

        assertTrue(activityId > 0);

        List<ActivityItem> activities = dbHelper.getAllActivities();
        assertEquals(1, activities.size());
        assertEquals("Estudar SQLite", activities.get(0).getTitle());
        assertEquals(ActivityStatus.IN_PROGRESS, activities.get(0).getStatus());

        CheckPointEntry entry = new CheckPointEntry(
                activityId,
                "Criei as tabelas e testei inserção",
                "Ficou bem claro"
        );
        long entryId = dbHelper.insertEntry(entry);
        assertTrue(entryId > 0);

        List<CheckPointEntry> entries = dbHelper.getEntriesByActivityId(activityId);
        assertEquals(1, entries.size());
        assertEquals("Criei as tabelas e testei inserção", entries.get(0).getProgressNote());

        dbHelper.updateActivityStatus(activityId, ActivityStatus.COMPLETED, "Base concluída");
        List<ActivityItem> updated = dbHelper.getAllActivities();
        assertEquals(ActivityStatus.COMPLETED, updated.get(0).getStatus());
        assertEquals("Base concluída", updated.get(0).getFinalComment());
    }
}
