package com.example.checkpoint.model;
//import java.time.LocalDate;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ActivityItem {
    private long id;
    private String title;
    private String category;
    private String startDate;
    private ActivityStatus status;
    private String finalComment;

    public ActivityItem(String title, String category){
        this(title, category, getTodayDate());
    }

    private static String getTodayDate() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return formatter.format(new Date());
    }

    public ActivityItem(String title, String category, String startDate ){
        setTitle(title);
        setCategory(category);
        setStartDate(startDate);
        this.status = ActivityStatus.IN_PROGRESS;
        this.finalComment = "";
    }

    public long getId() {
        return id;
    }

    public void setId(long id){
        this.id = id;
    }

    public String getTitle(){
        return title;
    }

    public void setTitle(String title){
        if(title == null || title.trim().isEmpty()){
            throw new IllegalArgumentException("O título da atividade não pode estar vazio.");
        }
        this.title = title.trim();
    }

    public String getCategory(){
        return category;
    }

    public void setCategory(String category){
        if(category == null || category.trim().isEmpty()){
            this.category = "Geral";
        } else {
            this.category = category.trim();
        }
    }

    public String getStartDate(){
        return startDate;
    }

    public void setStartDate(String startDate){
        if(startDate == null || startDate.trim().isEmpty()){
            throw new IllegalArgumentException("A data de início é obrigatória.");
        }
        this.startDate = startDate.trim();
    }

    public ActivityStatus getStatus() {
        return status;
    }

    public void setStatus(ActivityStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("O status não pode ser nulo.");
        }
        this.status = status;
    }

    public String getFinalComment() {
        return finalComment;
    }

    public void setFinalComment(String finalComment) {
        if (finalComment == null) {
            this.finalComment = "";
        } else {
            this.finalComment = finalComment.trim();
        }
    }
}
