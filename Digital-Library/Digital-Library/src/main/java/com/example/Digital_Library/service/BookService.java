package com.example.Digital_Library.service;

import com.example.Digital_Library.model.Book;
import com.example.Digital_Library.model.Author;
import com.example.Digital_Library.repository.BookRepository;
import com.example.Digital_Library.repository.AuthorRepository;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    @Autowired
    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    /**
     * CRUD operations with caching
     */

    // When a book is created, invalidate the 'all_books' cache so the next findAll() hits the DB.
    @CacheEvict(value = "all_books", allEntries = true)
    public Book createBook(Book book) {
        // Find if the author already exists by their name
        Optional<Author> existingAuthor = authorRepository.findByName(book.getAuthor().getName());
        Author authorToSave;

        if (existingAuthor.isEmpty()) {
            // If the author doesn't exist, save the new one
            authorToSave = authorRepository.save(book.getAuthor());
        } else {
            // If the author exists, use the existing one
            authorToSave = existingAuthor.get();
        }

        // Set the author on the book object before saving the book
        book.setAuthor(authorToSave);

        return bookRepository.save(book);
    }

    @Cacheable(key = "#id", value = "books")
    public Optional<Book> findById(Long id) {
        System.out.println("--- FETCHING BOOK ID " + id + " FROM DATABASE ---");
        return bookRepository.findById(id);
    }

    /**
     * Updates an existing book and evicts the specific entry and the 'all_books' cache.
     */
    @CacheEvict(value = {"books", "all_books"}, key = "#book.id", allEntries = true)
    @Transactional
    public Optional<Book> updateBook(Book book) {
        if (book.getId() == null || !bookRepository.existsById(book.getId())) {
            return Optional.empty();
        }
        // Save automatically updates if an ID is present
        return Optional.of(bookRepository.save(book));
    }

    /**
     * Deletes a book and evicts its specific entry and the 'all_books' cache.
     * It's inefficient but prioritizes data consistency over efficiency
     */
    @CacheEvict(value = {"books", "all_books"}, key = "#id", allEntries = true)
    public void deleteById(Long id) {
        bookRepository.deleteById(id);
    }


    public Optional<Book> save(Book book) {
        return Optional.of(bookRepository.save(book));
    }


    // Cache the result of finding all books.
    @Cacheable(value = "all_books")
    public List<Book> findAll() {
        System.out.println("--- FETCHING ALL BOOKS FROM DATABASE ---");
        // Ensure you return the result from the repository
        return bookRepository.findAll();
    }
}