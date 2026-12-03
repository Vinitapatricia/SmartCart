package com.example.smartcart;

public class SelectableItem {
    private final String name;
    private boolean selected;
    private int iconRes;

    public SelectableItem(String name, boolean selected) {
        this.name = name;
        this.selected = selected;
    }

    public SelectableItem(String name, int iconRes, boolean selected) {
        this.name = name;
        this.iconRes = iconRes;
        this.selected = selected;
    }

    public String getName() { return name; }
    public int getIconRes() { return iconRes; }
    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
}

