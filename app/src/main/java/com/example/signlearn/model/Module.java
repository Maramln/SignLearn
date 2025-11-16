package com.example.signlearn.model;

import java.io.Serializable;
import java.util.List;

public class Module implements Serializable {

    private String id;
    private String title;
    private String description;
    private int order;
    private List<Sign> signs; // sera rempli soit par SampleData, soit par Firestore

    public Module(String id, String title, String description, int order, List<Sign> signs) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.order = order;
        this.signs = signs;
    }

    public String getId() { return id; }

    public String getTitle() { return title; }

    public String getDescription() { return description; }

    public int getOrder() { return order; }

    public List<Sign> getSigns() { return signs; }

    public void setSigns(List<Sign> signs) { this.signs = signs; }
}
