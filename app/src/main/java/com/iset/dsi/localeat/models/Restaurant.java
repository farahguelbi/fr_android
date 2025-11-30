package com.iset.dsi.localeat.models;

import java.util.List;

public class Restaurant {
    private String placeId;
    private String name;
    private String address;
    private double latitude;
    private double longitude;
    private String photoReference;
    private float rating;
    private boolean isOpen;
    private String phoneNumber;
    private String website;
    private List<String> types; // NEW: to store place types
    private String displayType; // NEW: user-friendly type display

    // Constructor
    public Restaurant(String placeId, String name, String address,
                      double lat, double lng) {
        this.placeId = placeId;
        this.name = name;
        this.address = address;
        this.latitude = lat;
        this.longitude = lng;
    }

    // Existing getters...
    public String getPlaceId() { return placeId; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getPhotoReference() { return photoReference; }
    public float getRating() { return rating; }

    // NEW getters and setters
    public List<String> getTypes() { return types; }
    public void setTypes(List<String> types) {
        this.types = types;
        this.displayType = getDisplayTypeFromTypes(types);
    }

    public String getDisplayType() { return displayType; }

    // Existing setters...
    public void setPhotoReference(String photoReference) {
        this.photoReference = photoReference;
    }
    public void setRating(float rating) { this.rating = rating; }
    public void setOpen(boolean open) { isOpen = open; }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    public void setWebsite(String website) { this.website = website; }

    // NEW: Convert API types to user-friendly display
    private String getDisplayTypeFromTypes(List<String> types) {
        if (types == null || types.isEmpty()) return "Restaurant";

        // Priority order for display
        if (types.contains("cafe") || types.contains("coffee_shop")) {
            return "Café";
        } else if (types.contains("bakery")) {
            return "Bakery";
        } else if (types.contains("bar")) {
            return "Bar";
        } else if (types.contains("night_club")) {
            return "Night Club";
        } else if (types.contains("meal_takeaway")) {
            return "Takeaway";
        } else if (types.contains("restaurant")) {
            return "Restaurant";
        } else if (types.contains("food")) {
            return "Food & Drink";
        }

        return "Restaurant";
    }
}