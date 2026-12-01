package com.example.foodreview.ui;

public final class AddRestaurantUiState {
    public final String name;
    public final String address;
    public final String phone;
    public final String cuisine;
    public final String district;
    public final String openingHours;
    public final boolean saving;
    public final boolean saved;
    // Zero means no message; otherwise this is a string resource ID.
    public final int messageRes;

    public AddRestaurantUiState(String name, String address, String phone,
                                String cuisine, String district, String openingHours,
                                boolean saving, boolean saved, int messageRes) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.cuisine = cuisine;
        this.district = district;
        this.openingHours = openingHours;
        this.saving = saving;
        this.saved = saved;
        this.messageRes = messageRes;
    }
}
