package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.util.CSVUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    @Autowired
    private CSVUtil csvUtil;

    public List<Book> getAllBooks() {
        return csvUtil.readBooks();
    }

    public Optional<Book> getBookById(Long id) {
        return csvUtil.readBooks().stream()
                .filter(book -> book.getId().equals(id))
                .findFirst();
    }

    public Book createBook(Book book) {
        List<Book> books = csvUtil.readBooks();
        book.setId(csvUtil.getNextBookId());
        books.add(book);
        csvUtil.writeBooks(books);
        return book;
    }

    public Book updateBook(Long id, Book updatedBook) {
        List<Book> books = csvUtil.readBooks();
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId().equals(id)) {
                updatedBook.setId(id);
                books.set(i, updatedBook);
                csvUtil.writeBooks(books);
                return updatedBook;
            }
        }
        return null;
    }

    public boolean deleteBook(Long id) {
        List<Book> books = csvUtil.readBooks();
        boolean removed = books.removeIf(book -> book.getId().equals(id));
        if (removed) {
            csvUtil.writeBooks(books);
        }
        return removed;
    }

    public boolean updateStock(Long id, int quantity) {
        List<Book> books = csvUtil.readBooks();
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId().equals(id)) {
                Book book = books.get(i);
                book.setStock(book.getStock() - quantity);
                books.set(i, book);
                csvUtil.writeBooks(books);
                return true;
            }
        }
        return false;
    }
}