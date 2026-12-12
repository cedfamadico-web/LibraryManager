package com.library.model;

import java.time.Year;

public abstract class LibraryItem {
    private int id;
    private int year;
    private String title;

    public LibraryItem(int id, int year, String title){
        this.id = id;
        setYear(year);
        setTitle(title);
    }

    public int getId(){
        return id;
    }

    public int getYear(){
        return year;
    }

    public void setYear(int year){
        int currentYear = Year.now().getValue();
        if (year < 1450 || year > currentYear) {
            throw new IllegalArgumentException("Year must be between 1450 and " + currentYear + ".");
        }
        this.year = year;
    }

    public String getTitle(){
        return title;
    }

    public void setTitle(String title){
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public abstract String getDetails();

    @Override
    public String toString() {
        return id + " - " + title + " (" + year + ")";
    }
}

