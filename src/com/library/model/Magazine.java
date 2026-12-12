package com.library.model;

public class Magazine extends LibraryItem {
    private int issueNumber;

    public Magazine(int id, int year, String title, int issueNumber) {
        super(id, year, title);
        setIssueNumber(issueNumber);
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be a positive number.");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public String getDetails() {
        return "Title: " + getTitle()
                + " | Issue #" + issueNumber
                + " | Year: " + getYear()
                + " | Type: Magazine";
    }

    @Override
    public String toString() {
        return super.toString() + " - Issue #" + issueNumber;
    }
}