package com.library.model;

public abstract class LibraryItem {

    private final int id;
    private String title;
    private int year;

    private static int nextId = 1;

    public LibraryItem(String title, int year) {
        this(nextId++, title, year);
    }

    public LibraryItem(int id, String title, int year) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive.");
        }

        setTitle(title);
        setYear(year);

        this.id = id;

        if (id >= nextId) {
            nextId = id + 1;
        }
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Title cannot be empty."
            );
        }

        this.title = title.trim();
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        int currentYear = java.time.Year.now().getValue();

        if (year < 1450 || year > currentYear) {
            throw new IllegalArgumentException(
                    "Year must be between 1450 and "
                            + currentYear + "."
            );
        }

        this.year = year;
    }

    public abstract String getDetails();

    @Override
    public String toString() {
        return getDetails();
    }
}
