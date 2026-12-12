package com.library.model;

public class Book extends LibraryItem implements Borrowable {
    private String author;
    private String genre;
    private boolean borrowed;
    private String borrowerName;

    public Book(int id, int year, String title, String author, String genre) {
        super(id, year, title);
        setAuthor(author);
        setGenre(genre);
        this.borrowed = false;
        this.borrowerName = null;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
        this.genre = genre.trim();
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    @Override
    public void borrow(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }
        if (borrowed) {
            throw new IllegalArgumentException("Book is already borrowed by " + borrowerName + ".");
        }
        this.borrowed = true;
        this.borrowerName = name.trim();
    }

    @Override
    public void returnItem() {
        this.borrowed = false;
        this.borrowerName = null;
    }

    @Override
    public boolean isBorrowed() {
        return borrowed;
    }

    @Override
    public String getDetails() {
        String status = borrowed ? "Borrowed by " + borrowerName : "Available";
        return "Title: " + getTitle()
                + " | Author: " + author
                + " | Year: " + getYear()
                + " | Genre: " + genre
                + " | Status: " + status;
    }

    @Override
    public String toString() {
        return super.toString() + " - " + author + " (" + genre + ")";
    }
}