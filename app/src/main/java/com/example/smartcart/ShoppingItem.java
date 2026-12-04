package com.example.smartcart;

public class ShoppingItem {
    private final String name;
    private boolean checked;

    public ShoppingItem(String name, boolean checked) {
        this.name = name;
        this.checked = checked;
    }

    public String getName() { return name; }
    public boolean isChecked() { return checked; }
    public void setChecked(boolean checked) { this.checked = checked; }
}
