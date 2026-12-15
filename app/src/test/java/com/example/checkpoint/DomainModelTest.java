package com.example.checkpoint;

import com.example.checkpoint.model.ActivityItem;
import com.example.checkpoint.model.ActivityStatus;
import com.example.checkpoint.model.CheckPointEntry;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class DomainModelTest {

    // NOVO: testa criação padrão de uma atividade
    @Test
    public void shouldCreateActivityWithDefaultValues() {
        ActivityItem item = new ActivityItem("  Estudar Java e SQLite  ", "   ");

        assertEquals("Estudar Java e SQLite", item.getTitle());
        assertEquals("Geral", item.getCategory());
        assertEquals(ActivityStatus.IN_PROGRESS, item.getStatus());
        assertEquals("", item.getFinalComment());
    }

    // NOVO: testa bloqueio de título vazio
    @Test
    public void shouldRejectBlankActivityTitle() {
        assertThrows(IllegalArgumentException.class, () ->
                new ActivityItem("   ", "Estudo")
        );
    }

    // NOVO: testa registro de checkpoint válido e comentário vazio virando ""
    @Test
    public void shouldCreateCheckPointEntryWithOptionalComment() {
        CheckPointEntry entry = new CheckPointEntry(1L, "Li o capítulo 1", null);

        assertEquals(1L, entry.getActivityId());
        assertEquals("Li o capítulo 1", entry.getProgressNote());
        assertEquals("", entry.getComment());
    }

    // NOVO: testa bloqueio de progressNote vazio
    @Test
    public void shouldRejectBlankProgressNote() {
        assertThrows(IllegalArgumentException.class, () ->
                new CheckPointEntry(1L, "   ", "Comentário")
        );
    }
}