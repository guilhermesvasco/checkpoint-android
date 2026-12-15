package com.example.checkpoint.model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CheckPointEntry {
    private long id;
    private long activityId;
    private String entryDate;
    private String progressNote;
    private String comment;

    public CheckPointEntry(long activityId, String progressNote, String comment) {
        this(activityId, getTodayDate(), progressNote, comment);
    }

    public CheckPointEntry(long activityId, String entryDate, String progressNote, String comment) {
        setActivityId(activityId);
        setEntryDate(entryDate);
        setProgressNote(progressNote);
        setComment(comment);
    }

    private static String getTodayDate() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return formatter.format(new Date());
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        if (activityId < 0) {
            throw new IllegalArgumentException("O ID da atividade não pode ser negativo.");
        }
        this.activityId = activityId;
    }

    public String getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(String entryDate) {
        if (entryDate == null || entryDate.trim().isEmpty()) {
            throw new IllegalArgumentException("A data do registro é obrigatória.");
        }
        this.entryDate = entryDate.trim();
    }

    public String getProgressNote() {
        return progressNote;
    }

    public void setProgressNote(String progressNote) {
        if (progressNote == null || progressNote.trim().isEmpty()) {
            throw new IllegalArgumentException("O registro de progresso não pode ser vazio.");
        }
        this.progressNote = progressNote.trim();
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        if (comment == null) {
            this.comment = "";
        } else {
            this.comment = comment.trim();
        }
    }
}
