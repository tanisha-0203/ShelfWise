package com.selfwise.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.selfwise.model.Book;
import com.selfwise.repository.BookRepository;

@Service
@Transactional
public class BookService {

    @Autowired
    private BookRepository bookRepository;


    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    public Optional<Book> getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    // public List<Book> getAvailableBooks() {
    //     return bookRepository.findAvailableBooks();
    // }

    public List<Book> getAvailableBooks() {
    // Temporary: return all books to test dropdown
    List<Book> allBooks = bookRepository.findAll();
    System.out.println("BookService: Returning " + allBooks.size() + " books");
    return allBooks;
    
    // Original code (comment this out for now):
    // return bookRepository.findAvailableBooks();
}

    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllBooks();
        }
        return bookRepository.searchBooks(keyword.trim());
    }

    public List<Book> findByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<Book> findByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }

    // public Book saveBook(Book book) {
    //     if (book.getAvailableCopies() == null) {
    //         book.setAvailableCopies(book.getTotalCopies());
    //     }
    //     return bookRepository.save(book);
    // }

    public Book saveBook(Book book) {
    // Fix: Check for both null AND zero values
    if (book.getAvailableCopies() == null || book.getAvailableCopies() <= 0) {
        book.setAvailableCopies(book.getTotalCopies());
    }
    return bookRepository.save(book);
}

    public Book updateBook(Long id, Book bookDetails) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));

        book.setTitle(bookDetails.getTitle());
        book.setAuthor(bookDetails.getAuthor());
        book.setIsbn(bookDetails.getIsbn());
        book.setPublicationDate(bookDetails.getPublicationDate());

        int issuedCopies = book.getTotalCopies() - book.getAvailableCopies();
        book.setTotalCopies(bookDetails.getTotalCopies());
        book.setAvailableCopies(Math.max(0, bookDetails.getTotalCopies() - issuedCopies));

        return bookRepository.save(book);
    }

    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new RuntimeException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
    }


    public boolean isIsbnExists(String isbn) {
        return bookRepository.existsByIsbn(isbn);
    }

    public boolean isIsbnExistsForOtherBook(String isbn, Long bookId) {
        Optional<Book> existingBook = bookRepository.findByIsbn(isbn);
        return existingBook.isPresent() && !existingBook.get().getId().equals(bookId);
    }

    public boolean issueBook(Long bookId) {
        Optional<Book> bookOpt = bookRepository.findById(bookId);
        if (bookOpt.isPresent()) {
            Book book = bookOpt.get();
            if (book.getAvailableCopies() > 0) {
                book.setAvailableCopies(book.getAvailableCopies() - 1);
                bookRepository.save(book);
                return true;
            }
        }
        return false;
    }

    public void returnBook(Long bookId) {
        Optional<Book> bookOpt = bookRepository.findById(bookId);
        if (bookOpt.isPresent()) {
            Book book = bookOpt.get();
            if (book.getAvailableCopies() < book.getTotalCopies()) {
                book.setAvailableCopies(book.getAvailableCopies() + 1);
                bookRepository.save(book);
            }
        }
    }
}
