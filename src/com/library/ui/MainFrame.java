package com.library.ui;

import com.library.model.Book;
import com.library.model.Borrowable;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.service.Library;

import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;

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
        refreshTable();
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

        itemTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        JScrollPane scrollPane = new JScrollPane(itemTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        addButton = new JButton("Add");
        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");
        borrowButton = new JButton("Borrow");
        returnButton = new JButton("Return");

        addButton.addActionListener(e -> addBook());
        editButton.addActionListener(e -> editBook());
        deleteButton.addActionListener(e -> deleteBook());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);
        add(buttonPanel, BorderLayout.SOUTH);

        ActionListener searchAction = e -> performSearch();
        searchButton.addActionListener(searchAction);
        searchField.addActionListener(searchAction);
        clearSearchButton.addActionListener(e -> clearSearch());

        borrowButton.addActionListener(e -> borrowItem());
        returnButton.addActionListener(e -> returnItem());

        itemTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showSelectedItemDetails(e);
                }
            }
        });

        itemTable.setAutoCreateRowSorter(true);

        initMenuBar();
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem loadItem = new JMenuItem("Load");
        JMenuItem exitItem = new JMenuItem("Exit");

        saveItem.addActionListener(e -> handleSaveFile());
        loadItem.addActionListener(e -> handleLoadFile());
        exitItem.addActionListener(e -> dispose());

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    private void refreshTable() {
        refreshTable(library.getAll());
    }

    private void refreshTable(List<LibraryItem> items) {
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

    private LibraryItem getSelectedItem() {
        int selectedViewRow = itemTable.getSelectedRow();
        if (selectedViewRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a book first.",
                    "No Selection",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return null;
        }

        int modelRow = itemTable.convertRowIndexToModel(selectedViewRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        return library.findById(id);
    }

    private void populateFormFromSelection() {
        int selectedViewRow = itemTable.getSelectedRow();
        if (selectedViewRow == -1) {
            return;
        }

        int modelRow = itemTable.convertRowIndexToModel(selectedViewRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        LibraryItem item = library.findById(id);

        if (item instanceof Book book) {
            titleField.setText(book.getTitle());
            authorField.setText(book.getAuthor());
            yearField.setText(String.valueOf(book.getYear()));
            genreComboBox.setSelectedItem(book.getGenre());
        }
    }

    private Book buildValidatedBook(int id) {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String yearText = yearField.getText().trim();
        String genre = (String) genreComboBox.getSelectedItem();

        if (title.isEmpty()) {
            showError("Title cannot be empty.", titleField);
            return null;
        }

        if (author.isEmpty()) {
            showError("Author cannot be empty.", authorField);
            return null;
        }

        int year;
        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException ex) {
            showError("Year must be a valid whole number (e.g., 2024).", yearField);
            return null;
        }

        try {
            return new Book(id, year, title, author, genre);
        } catch (IllegalArgumentException ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : "Invalid book details.";
            String lower = msg.toLowerCase();
            if (lower.contains("year")) {
                showError(msg, yearField);
            } else if (lower.contains("author")) {
                showError(msg, authorField);
            } else {
                showError(msg, titleField);
            }
            return null;
        }
    }

    private void addBook() {
        Book book = buildValidatedBook(library.nextId());
        if (book == null) {
            return;
        }

        library.add(book);
        refreshTable();
        clearForm();
    }

    private void editBook() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) {
            return;
        }

        if (!(selected instanceof Book book)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Magazines cannot be edited using the book form.",
                    "Unsupported Action",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        Book validatedBook = buildValidatedBook(book.getId());
        if (validatedBook == null) {
            return;
        }

        book.setTitle(validatedBook.getTitle());
        book.setAuthor(validatedBook.getAuthor());
        book.setYear(validatedBook.getYear());
        book.setGenre(validatedBook.getGenre());

        refreshTable();
    }

    private void deleteBook() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete \"" + selected.getTitle() + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        library.removeById(selected.getId());
        refreshTable();
        clearForm();
    }

    private void showError(String message, Component focusTarget) {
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

    private void performSearch() {
        String keyword = searchField.getText();
        List<LibraryItem> results = library.search(keyword);
        refreshTable(results);
    }

    private void clearSearch() {
        searchField.setText("");
        clearForm();
        refreshTable();
    }

    private void borrowItem() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) {
            return;
        }

        if (!(selected instanceof Borrowable borrowable)) {
            JOptionPane.showMessageDialog(
                    this,
                    "This item cannot be borrowed.",
                    "Not Borrowable",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        if (borrowable.isBorrowed()) {
            JOptionPane.showMessageDialog(
                    this,
                    "\"" + selected.getTitle() + "\" is already borrowed.",
                    "Already Borrowed",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String borrower = JOptionPane.showInputDialog(
                this,
                "Enter borrower's name:",
                "Borrow Item",
                JOptionPane.QUESTION_MESSAGE
        );

        if (borrower == null) {
            return;
        }

        try {
            borrowable.borrow(borrower);
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), null);
        }
    }

    private void returnItem() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) {
            return;
        }

        if (!(selected instanceof Borrowable borrowable)) {
            JOptionPane.showMessageDialog(
                    this,
                    "This item cannot be returned.",
                    "Not Borrowable",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        if (!borrowable.isBorrowed()) {
            JOptionPane.showMessageDialog(
                    this,
                    "\"" + selected.getTitle() + "\" is not currently borrowed.",
                    "Not Borrowed",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        borrowable.returnItem();
        refreshTable();
    }

    private void showSelectedItemDetails(MouseEvent e) {
        int viewRow = itemTable.rowAtPoint(e.getPoint());
        if (viewRow == -1) {
            return;
        }

        int modelRow = itemTable.convertRowIndexToModel(viewRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        LibraryItem item = library.findById(id);
        if (item == null) {
            return;
        }

        JOptionPane.showMessageDialog(
                this,
                item.getDetails(),
                "Item Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void handleSaveFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Library");

        int result = fileChooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = fileChooser.getSelectedFile();
        try {
            library.saveToFile(file);
            JOptionPane.showMessageDialog(
                    this,
                    "Library saved successfully.",
                    "Save Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException | SecurityException ex) {
            showError("Could not save file: " + ex.getMessage(), null);
        }
    }

    private void handleLoadFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Load Library");

        int result = fileChooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = fileChooser.getSelectedFile();
        try {
            library.loadFromFile(file);
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(
                    this,
                    "Library loaded successfully.",
                    "Load Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException | IllegalArgumentException | SecurityException ex) {
            showError("Could not load file: " + ex.getMessage(), null);
        }
    }
}