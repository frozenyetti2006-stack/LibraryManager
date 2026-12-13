package com.library.service;

import com.library.model.LibraryItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Library {

    private final ArrayList<LibraryItem> items =
            new ArrayList<>();

    // Add an item
    public void add(LibraryItem item) {

        if (item == null) {
            throw new IllegalArgumentException(
                    "Item cannot be null."
            );
        }

        items.add(item);
    }

    public boolean remove(int id) {

        return items.removeIf(
                item -> item.getId() == id
        );
    }

    public boolean update(LibraryItem updatedItem) {

        if (updatedItem == null) {
            throw new IllegalArgumentException(
                    "Updated item cannot be null."
            );
        }

        for (int i = 0; i < items.size(); i++) {

            if (items.get(i).getId()
                    == updatedItem.getId()) {

                items.set(i, updatedItem);
                return true;
            }
        }

        return false;
    }

    public List<LibraryItem> getAll() {

        return Collections.unmodifiableList(
                new ArrayList<>(items)
        );
    }

    public LibraryItem getById(int id) {

        for (LibraryItem item : items) {

            if (item.getId() == id) {
                return item;
            }
        }

        return null;
    }

    public List<LibraryItem> search(String keyword) {

        List<LibraryItem> results =
                new ArrayList<>();

        String query = keyword == null
                ? ""
                : keyword.trim().toLowerCase();

        for (LibraryItem item : items) {

            String title =
                    item.getTitle().toLowerCase();

            String author = "";

            if (item instanceof com.library.model.Book) {

                author = ((com.library.model.Book) item)
                        .getAuthor().toLowerCase();
            }

            if (title.contains(query)
                    || author.contains(query)) {

                results.add(item);
            }
        }

        return results;
    }
}
