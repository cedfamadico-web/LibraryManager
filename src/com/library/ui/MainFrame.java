package com.library.ui;

import com.library.service.Library;
import com.library.model.Book;
import com.library.model.Borrowable;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

public class MainFrame extends JFrame {
    private final Library library = new Library();

    private JTextField titleField;
    private JTextField authorField;
    private JTextField yearField;
    private JComboBox<String> genreComboBox;

    private JTextField searchField;
    private JButton searchButton;
    private JButton clearSearchButton;

    private DefaultTableModel tableModel;
    private JTable itemTable;

    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton borrowButton;
    private JButton returnButton;

    public MainFrame() {
        setTitle("Personal Library Manager");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        initComponents();
    }

    private void initComponents() {
        JPanel northContainer = new JPanel(new BorderLayout(0, 8));
        northContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 8, 8));
        titleField = new JTextField();
        authorField = new JTextField();
        yearField = new JTextField();

        String[] genres = {
                "Fiction",
                "Non-Fiction",
                "Programming",
                "Science",
                "History",
                "Fantasy"
        };
        genreComboBox = new JComboBox<>(genres);

        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Author:"));
        formPanel.add(authorField);
        formPanel.add(new JLabel("Year:"));
        formPanel.add(yearField);
        formPanel.add(new JLabel("Genre:"));
        formPanel.add(genreComboBox);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchField = new JTextField(22);
        searchButton = new JButton("Search");
        clearSearchButton = new JButton("Clear");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearSearchButton);

        northContainer.add(formPanel, BorderLayout.CENTER);
        northContainer.add(searchPanel, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);

        String[] columns = {"ID", "Title", "Author", "Year", "Genre", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        itemTable = new JTable(tableModel);

        TableColumn idColumn = itemTable.getColumnModel().getColumn(0);
        itemTable.getColumnModel().removeColumn(idColumn);

        JScrollPane scrollPane = new JScrollPane(itemTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        addButton = new JButton("Add");
        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");
        borrowButton = new JButton("Borrow");
        returnButton = new JButton("Return");

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);
        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addBook());
    }

    private void refreshTable() {
        refreshTable(library.getAll());
    }

    public void refreshTable(List<LibraryItem> items) {
        tableModel.setRowCount(0);

        for (LibraryItem item : items) {
            String author = "—";
            String genre = "—";

            if (item instanceof Book book) {
                author = book.getAuthor();
                genre = book.getGenre();
            } else if (item instanceof Magazine magazine) {
                genre = "Magazine (#" + magazine.getIssueNumber() + ")";
            }

            String status;
            if (item instanceof Borrowable borrowable) {
                status = borrowable.isBorrowed() ? "Borrowed" : "Available";
            } else {
                status = "Reference";
            }

            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getTitle(),
                    author,
                    item.getYear(),
                    genre,
                    status
            });
        }
    }

    private void addBook() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String yearText = yearField.getText().trim();
        String genre = (String) genreComboBox.getSelectedItem();

        if (title.isEmpty()) {
            showError("Title cannot be empty.", titleField);
            return;
        }

        if (author.isEmpty()) {
            showError("Author cannot be empty.", authorField);
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException ex) {
            showError("Year must be a valid whole number (e.g., 2024).", yearField);
            return;
        }

        try {
            Book book = new Book(library.nextId(), year, title, author, genre);
            library.add(book);
            refreshTable();
            clearForm();
        } catch (IllegalArgumentException ex) {
            if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("year")) {
                showError(ex.getMessage(), yearField);
            } else if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("author")) {
                showError(ex.getMessage(), authorField);
            } else if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("title")) {
                showError(ex.getMessage(), titleField);
            } else {
                showError(ex.getMessage(), titleField);
            }
        }
    }

    private void showError(String message, java.awt.Component focusTarget) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
        if (focusTarget != null) {
            focusTarget.requestFocusInWindow();
        }
    }

    private void clearForm() {
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        if (genreComboBox.getItemCount() > 0) {
            genreComboBox.setSelectedIndex(0);
        }
        titleField.requestFocusInWindow();
    }
}