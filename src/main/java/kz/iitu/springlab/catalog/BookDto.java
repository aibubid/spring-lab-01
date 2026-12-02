package kz.iitu.springlab.catalog;

import java.io.Serializable;

public record BookDto(Long id, String title, String author, Integer year, boolean available)
        implements Serializable {

    public static BookDto from(Book b) {
        return new BookDto(b.getId(), b.getTitle(), b.getAuthor(), b.getYear(), b.isAvailable());
    }
}