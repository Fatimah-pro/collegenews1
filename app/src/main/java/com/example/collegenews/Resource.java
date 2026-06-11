package com.example.collegenews;

public class Resource {
    private int id;
    private String title;
    private String url;
    private String description;
    private String resourceType;
    private float averageRating;
    private String addedDate;

    public Resource(int id, String title, String url, String description, String resourceType, float averageRating, String addedDate) {
        this.id = id;
        this.title = title;
        this.url = url;
        this.description = description;
        this.resourceType = resourceType;
        this.averageRating = averageRating;
        this.addedDate = addedDate;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getUrl() { return url; }
    public String getDescription() { return description; }
    public String getResourceType() { return resourceType; }
    public float getAverageRating() { return averageRating; }
    public void setAverageRating(float averageRating) { this.averageRating = averageRating; }
    public String getAddedDate() { return addedDate; }
}
