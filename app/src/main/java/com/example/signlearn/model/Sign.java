package com.example.signlearn.model;

import java.io.Serializable;

public class Sign implements Serializable {

    private String id;
    private String word;
    private String description;
    private String imageName;
    private int order;

    public Sign(String id, String word, String description, String imageName, int order) {
        this.id = id;
        this.word = word;
        this.description = description;
        this.imageName = imageName;
        this.order = order;
    }

    public String getId() { return id; }
    public String getWord() { return word; }
    public String getDescription() { return description; }
    public String getImageName() { return imageName; }
    public int getOrder() { return order; }
}
