package com.library.ui;

import com.library.model.*;
import com.library.service.Library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {

    Library library = new Library();

    JTextField titleField = new JTextField();
    JTextField authorField = new JTextField();
    JTextField yearField = new JTextField();
    JTextField searchField = new JTextField(15);

    JComboBox<String> genreCombo = new JComboBox<>(
            new String[]{
                    "Fiction",
                    "Non-Fiction",
                    "Science",
                    "Technology",
                    "History",
                    "Fantasy",
                    "Mystery"
            }
    );

    DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Title", "Author", "Year", "Genre", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    JTable table = new JTable(model);

    public MainFrame() {

        setTitle("Library Management System");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // Top panel
        JPanel topPanel = new JPanel(new GridLayout(2, 4, 5, 5));

        topPanel.add(new JLabel("Title:"));
        topPanel.add(new JLabel("Author:"));
        topPanel.add(new JLabel("Year:"));
        topPanel.add(new JLabel("Genre:"));

        topPanel.add(titleField);
        topPanel.add(authorField);
        topPanel.add(yearField);
        topPanel.add(genreCombo);

        add(topPanel, BorderLayout.NORTH);

        // Table
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Hide ID column
        table.removeColumn(table.getColumnModel().getColumn(0));

        // Bottom panel
        JPanel bottomPanel = new JPanel(new FlowLayout());

        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton borrowButton = new JButton("Borrow / Return");

        bottomPanel.add(addButton);
        bottomPanel.add(editButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(borrowButton);


        add(bottomPanel, BorderLayout.SOUTH);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout());

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        // Put search panel above the table
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Button events
        addButton.addActionListener(e -> addBook());
        editButton.addActionListener(e -> editBook());
        deleteButton.addActionListener(e -> deleteBook());
        borrowButton.addActionListener(e -> borrowReturn());


        searchButton.addActionListener(e -> searchBooks());

        showAllButton.addActionListener(e -> refreshTable());

        searchField.addActionListener(e -> searchBooks());


        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                LibraryItem item = getSelectedItem();

                if (item instanceof Book) {

                    Book book = (Book) item;

                    titleField.setText(book.getTitle());
                    authorField.setText(book.getAuthor());
                    yearField.setText("" + book.getYear());
                    genreCombo.setSelectedItem(book.getGenre());
                }
            }
        });


        table.addMouseListener(new java.awt.event.MouseAdapter() {

            public void mouseClicked(java.awt.event.MouseEvent e) {

                if (e.getClickCount() == 2) {

                    LibraryItem item = getSelectedItem();

                    if (item != null) {

                        JOptionPane.showMessageDialog(
                                null,
                                item.getDetails()
                        );
                    }
                }
            }
        });


    }

    // Add book
    public void addBook() {

        try {

            String title = titleField.getText();
            String author = authorField.getText();
            int year = Integer.parseInt(yearField.getText());
            String genre = (String) genreCombo.getSelectedItem();

            Book book = new Book(title, author, year, genre);

            library.add(book);

            refreshTable();


            JOptionPane.showMessageDialog(this, "Book added!");

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this, "Year must be a whole number!"
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Edit book
    public void editBook() {

        LibraryItem item = getSelectedItem();

        if (item == null) {
            JOptionPane.showMessageDialog(this, "Select a book first!");
            return;
        }

        if (!(item instanceof Book)) {
            JOptionPane.showMessageDialog(this, "Only books can be edited!");
            return;
        }

        try {

            String title = titleField.getText();
            String author = authorField.getText();
            int year = Integer.parseInt(yearField.getText());
            String genre = (String) genreCombo.getSelectedItem();

            // Validate before changing the selected book
            if (title == null || title.trim().isEmpty()) {
                throw new IllegalArgumentException("Title cannot be empty!");
            }

            if (author == null || author.trim().isEmpty()) {
                throw new IllegalArgumentException("Author cannot be empty!");
            }

            // Update selected book
            Book book = (Book) item;

            book.setTitle(title);
            book.setAuthor(author);
            book.setYear(year);
            book.setGenre(genre);

            library.update(book);

            refreshTable();


            JOptionPane.showMessageDialog(this, "Book updated!");

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this, "Year must be a whole number!"
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public void deleteBook() {

        LibraryItem item = getSelectedItem();

        if (item == null) {
            JOptionPane.showMessageDialog(this, "Select an item first!");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this item?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {

            library.remove(item.getId());

            refreshTable();

        }
    }

    public void borrowReturn() {

        LibraryItem item = getSelectedItem();

        if (item == null) {
            JOptionPane.showMessageDialog(this, "Select a book first!");
            return;
        }

        if (!(item instanceof Borrowable)) {
            JOptionPane.showMessageDialog(this, "This item cannot be borrowed!");
            return;
        }

        Borrowable book = (Borrowable) item;

        if (book.isBorrowed()) {

            book.returnItem();

            JOptionPane.showMessageDialog(this, "Book returned!");

        } else {

            String name = JOptionPane.showInputDialog(
                    this, "Enter borrower's name:"
            );

            if (name != null) {

                try {
                    book.borrow(name);

                    JOptionPane.showMessageDialog(this, "Book borrowed!");

                } catch (IllegalArgumentException e) {

                    JOptionPane.showMessageDialog(this, e.getMessage());
                }
            }
        }

        refreshTable();
    }

    public void searchBooks() {

        String keyword = searchField.getText();

        model.setRowCount(0);

        for (LibraryItem item : library.search(keyword)) {
            addRow(item);
        }
    }

    // Refresh table
    public void refreshTable() {

        model.setRowCount(0);

        for (LibraryItem item : library.getAll()) {
            addRow(item);
        }
    }

    public void addRow(LibraryItem item) {

        if (item instanceof Book) {

            Book book = (Book) item;

            model.addRow(new Object[]{
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getYear(),
                    book.getGenre(),
                    book.getStatus()
            });

        } else {

            model.addRow(new Object[]{
                    item.getId(),
                    item.getTitle(),
                    "N/A",
                    item.getYear(),
                    "Magazine",
                    "Available"
            });
        }
    }

    public LibraryItem getSelectedItem() {

        int row = table.getSelectedRow();

        if (row == -1) {
            return null;
        }

        int id = (int) model.getValueAt(row, 0);

        return library.getById(id);
    }
}
