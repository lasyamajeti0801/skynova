package com.airline.checkin.enums;

public enum BoardingGroup {
    GROUP_1("Group 1 - First Class & Diamond Priority"),
    GROUP_2("Group 2 - Business Class & Sapphire Priority"),
    GROUP_3("Group 3 - Main Cabin Forward"),
    GROUP_4("Group 4 - Main Cabin Aft");

    private final String description;

    BoardingGroup(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
