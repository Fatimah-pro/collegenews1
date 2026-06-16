package com.example.collegenews;

/**
 * Resource: Data model representing a news item or educational resource.
 * Holds information about the resource title, URL, description, type, rating, and date added.
 */
public class Resource {
    // Unique identifier for the resource
    private int id;
    // Name or title of the resource
    private String title;
    // Web link associated with the resource
    private String url;
    // Brief overview of what the resource offers
    private String description;
    // Category (e.g., Coaching, Nutrition, Fitness)
    private String resourceType;
    // Calculated average score based on user ratings
    private float averageRating;
    // The timestamp when the resource was first added
    private String addedDate;

    /**
     * Constructor to initialize a Resource object
     */
    public Resource(int id, String title, String url, String description, String resourceType, float averageRating, String addedDate) {
        this.id = id;
        this.title = title;
        this.url = url;
        this.description = description;
        this.resourceType = resourceType;
        this.averageRating = averageRating;
        this.addedDate = addedDate;
    }

    // Standard Getters and Setters
    
    public int getId() { return id; }
    
    public String getTitle() { return title; }
    
    public String getUrl() { return url; }
    
    public String getDescription() { return description; }
    
    public String getResourceType() { return resourceType; }
    
    public float getAverageRating() { return averageRating; }
    
    /**
     * Updates the average rating value
     */
    public void setAverageRating(float averageRating) { this.averageRating = averageRating; }

    public String getAddedDate() { return addedDate; }
}
