package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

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

    public void saveToFile(File file) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            for (LibraryItem item : items) {
                if (item instanceof Book book) {
                    boolean borrowed = book.isBorrowed();
                    String borrower = borrowed ? escape(book.getBorrowerName()) : "";
                    out.println(String.join("|",
                            "BOOK",
                            String.valueOf(book.getId()),
                            String.valueOf(book.getYear()),
                            escape(book.getTitle()),
                            escape(book.getAuthor()),
                            escape(book.getGenre()),
                            String.valueOf(borrowed),
                            borrower
                    ));
                } else if (item instanceof Magazine magazine) {
                    out.println(String.join("|",
                            "MAGAZINE",
                            String.valueOf(magazine.getId()),
                            String.valueOf(magazine.getYear()),
                            escape(magazine.getTitle()),
                            String.valueOf(magazine.getIssueNumber())
                    ));
                }
            }
        }
    }

    public void loadFromFile(File file) throws IOException {
        List<LibraryItem> parsedItems = new ArrayList<>();
        int maxId = 0;
        int lineNumber = 0;

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                lineNumber++;
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                List<String> parts = splitEscapedPipe(line);
                String type = parts.get(0);

                if ("BOOK".equals(type)) {
                    if (parts.size() != 8) {
                        throw new IllegalArgumentException("Invalid BOOK format at line " + lineNumber);
                    }
                    int id = parseIntStrict(parts.get(1), "ID", lineNumber);
                    int year = parseIntStrict(parts.get(2), "year", lineNumber);
                    String title = parts.get(3);
                    String author = parts.get(4);
                    String genre = parts.get(5);
                    boolean borrowed = parseBooleanStrict(parts.get(6), lineNumber);
                    String borrower = parts.get(7);

                    Book book = new Book(id, year, title, author, genre);
                    if (borrowed) {
                        book.borrow(borrower);
                    }
                    parsedItems.add(book);
                    if (id > maxId) {
                        maxId = id;
                    }
                } else if ("MAGAZINE".equals(type)) {
                    if (parts.size() != 5) {
                        throw new IllegalArgumentException("Invalid MAGAZINE format at line " + lineNumber);
                    }
                    int id = parseIntStrict(parts.get(1), "ID", lineNumber);
                    int year = parseIntStrict(parts.get(2), "year", lineNumber);
                    String title = parts.get(3);
                    int issueNumber = parseIntStrict(parts.get(4), "issue number", lineNumber);

                    Magazine magazine = new Magazine(id, year, title, issueNumber);
                    parsedItems.add(magazine);
                    if (id > maxId) {
                        maxId = id;
                    }
                } else {
                    throw new IllegalArgumentException("Unknown item type '" + type + "' at line " + lineNumber);
                }
            }
        }

        items.clear();
        items.addAll(parsedItems);
        nextId = Math.max(nextId, maxId + 1);
    }

    private static int parseIntStrict(String raw, String fieldName, int lineNumber) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Invalid " + fieldName + " '" + raw + "' at line " + lineNumber
            );
        }
    }

    private static boolean parseBooleanStrict(String raw, int lineNumber) {
        String normalized = raw.trim().toLowerCase();
        if ("true".equals(normalized)) {
            return true;
        }
        if ("false".equals(normalized)) {
            return false;
        }
        throw new IllegalArgumentException("Invalid borrowed flag '" + raw + "' at line " + lineNumber);
    }

    private static String escape(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("\\", "\\\\").replace("|", "\\|");
    }

    private static List<String> splitEscapedPipe(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaping = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escaping) {
                current.append(c);
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else if (c == '|') {
                tokens.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        if (escaping) {
            current.append('\\');
        }
        tokens.add(current.toString());
        return tokens;
    }
}
