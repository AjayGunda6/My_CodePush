package com.bookstore.util;

import com.bookstore.model.Book;
import com.bookstore.model.Order;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class CSVUtil {
    private static final String BOOKS_FILE = "data/books.csv";
    private static final String ORDERS_FILE = "data/orders.csv";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public CSVUtil() {
        initializeFiles();
    }

    private void initializeFiles() {
        try {
            Files.createDirectories(Paths.get("data"));
            
            if (!Files.exists(Paths.get(BOOKS_FILE))) {
                try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(BOOKS_FILE))) {
                    writer.write("id,title,author,isbn,price,stock,description,imageUrl\n");
                    // Sample data
                    writer.write("1,The Great Gatsby,F. Scott Fitzgerald,978-0743273565,10.99,50,Classic American novel,https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=300\n");
                    writer.write("2,To Kill a Mockingbird,Harper Lee,978-0061120084,12.99,45,Pulitzer Prize winner,https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=300\n");
                    writer.write("3,1984,George Orwell,978-0451524935,14.99,60,Dystopian classic,https://images.unsplash.com/photo-1495446815901-a7297e633e8d?w=300\n");
                }
            }
            
            if (!Files.exists(Paths.get(ORDERS_FILE))) {
                try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(ORDERS_FILE))) {
                    writer.write("id,customerName,customerEmail,shippingAddress,items,totalAmount,status,orderDate\n");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Book operations
    public synchronized List<Book> readBooks() {
        List<Book> books = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(BOOKS_FILE))) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                books.add(parseBook(line));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return books;
    }

    public synchronized void writeBooks(List<Book> books) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(BOOKS_FILE))) {
            writer.write("id,title,author,isbn,price,stock,description,imageUrl\n");
            for (Book book : books) {
                writer.write(bookToCsv(book) + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Book parseBook(String line) {
        String[] parts = line.split(",", -1);
        return new Book(
            Long.parseLong(parts[0]),
            parts[1],
            parts[2],
            parts[3],
            Double.parseDouble(parts[4]),
            Integer.parseInt(parts[5]),
            parts[6],
            parts[7]
        );
    }

    private String bookToCsv(Book book) {
        return String.format("%d,%s,%s,%s,%.2f,%d,%s,%s",
            book.getId(),
            escapeCsv(book.getTitle()),
            escapeCsv(book.getAuthor()),
            escapeCsv(book.getIsbn()),
            book.getPrice(),
            book.getStock(),
            escapeCsv(book.getDescription()),
            escapeCsv(book.getImageUrl())
        );
    }

    // Order operations
    public synchronized List<Order> readOrders() {
        List<Order> orders = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(ORDERS_FILE))) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                orders.add(parseOrder(line));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public synchronized void writeOrders(List<Order> orders) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(ORDERS_FILE))) {
            writer.write("id,customerName,customerEmail,shippingAddress,items,totalAmount,status,orderDate\n");
            for (Order order : orders) {
                writer.write(orderToCsv(order) + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Order parseOrder(String line) {
        String[] parts = line.split(",", -1);
        Order order = new Order();
        order.setId(Long.parseLong(parts[0]));
        order.setCustomerName(parts[1]);
        order.setCustomerEmail(parts[2]);
        order.setShippingAddress(parts[3]);
        order.setTotalAmount(Double.parseDouble(parts[5]));
        order.setStatus(parts[6]);
        order.setOrderDate(LocalDateTime.parse(parts[7], DATE_FORMATTER));
        return order;
    }

    private String orderToCsv(Order order) {
        return String.format("%d,%s,%s,%s,%s,%.2f,%s,%s",
            order.getId(),
            escapeCsv(order.getCustomerName()),
            escapeCsv(order.getCustomerEmail()),
            escapeCsv(order.getShippingAddress()),
            "items",
            order.getTotalAmount(),
            order.getStatus(),
            order.getOrderDate().format(DATE_FORMATTER)
        );
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        return value.replace(",", ";");
    }

    public synchronized Long getNextBookId() {
        List<Book> books = readBooks();
        return books.stream().mapToLong(Book::getId).max().orElse(0L) + 1;
    }

    public synchronized Long getNextOrderId() {
        List<Order> orders = readOrders();
        return orders.stream().mapToLong(Order::getId).max().orElse(0L) + 1;
    }
}