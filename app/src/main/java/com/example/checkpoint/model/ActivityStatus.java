package com.example.checkpoint.model;

public enum ActivityStatus {
    IN_PROGRESS("Em andamento"),
    SUSPENDED("Suspenso"),
    COMPLETED("Concluído");

    private final String label;

    ActivityStatus(String label){
        this.label = label;
    }

    public String getLabel(){
        return label;
    }
}
