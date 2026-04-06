package com.flc.model;

public class Service {
    private String id;
    private String name;
    private String description;
    private double price;
    private String icon;

    public Service() {}

    public Service(String id, String name, String description, double price, String icon) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.icon = icon;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getIcon() { return icon; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(double price) { this.price = price; }
    public void setIcon(String icon) { this.icon = icon; }
}
