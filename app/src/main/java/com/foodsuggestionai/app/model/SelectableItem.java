package com.foodsuggestionai.app.model;

public class SelectableItem {
    private String id;
    private String name;
    private String description;
    private String iconResource;
    private boolean selected;
    private boolean enabled;

    public SelectableItem(String id, String name) {
        this.id = id;
        this.name = name;
        this.description = "";
        this.iconResource = "";
        this.selected = false;
        this.enabled = true;
    }

    public SelectableItem(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.iconResource = "";
        this.selected = false;
        this.enabled = true;
    }

    public SelectableItem(String id, String name, String description, String iconResource) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.iconResource = iconResource;
        this.selected = false;
        this.enabled = true;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconResource() {
        return iconResource;
    }

    public void setIconResource(String iconResource) {
        this.iconResource = iconResource;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void toggleSelection() {
        if (enabled) {
            selected = !selected;
        }
    }
}
