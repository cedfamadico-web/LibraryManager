package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Library {
    private final ArrayList<LibraryItem> items = new ArrayList<>();
    private int nextId = 1;

    public int nextId() {
        return nextId++;
    }

    public void add(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        items.add(item);
        if (item.getId() >= nextId) {
            nextId = item.getId() + 1;
        }
    }

    public boolean removeById(int id) {
        return items.removeIf(item -> item.getId() == id);
    }

    public LibraryItem findById(int id) {
        for (LibraryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    public boolean updateBook(int id, String title, int year, String author, String genre) {
        LibraryItem existing = findById(id);
        if (!(existing instanceof Book book)) {
            return false;
        }
        book.setTitle(title);
        book.setYear(year);
        book.setAuthor(author);
        book.setGenre(genre);
        return true;
    }

    public boolean updateMagazine(int id, String title, int year, int issueNumber) {
        LibraryItem existing = findById(id);
        if (!(existing instanceof Magazine magazine)) {
            return false;
        }
        magazine.setTitle(title);
        magazine.setYear(year);
        magazine.setIssueNumber(issueNumber);
        return true;
    }

    public List<LibraryItem> getAll() {
        return Collections.unmodifiableList(items);
    }

    public List<LibraryItem> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>(items);
        }

        String normalized = keyword.trim().toLowerCase();
        List<LibraryItem> matches = new ArrayList<>();

        for (LibraryItem item : items) {
            boolean matchesTitle = item.getTitle().toLowerCase().contains(normalized);
            boolean matchesAuthor = false;

            if (item instanceof Book book) {
                matchesAuthor = book.getAuthor().toLowerCase().contains(normalized);
            }

            if (matchesTitle || matchesAuthor) {
                matches.add(item);
            }
        }

        return matches;
    }
}