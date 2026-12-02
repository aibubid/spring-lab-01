package kz.iitu.springlab.catalog;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lab13/books")
class Lab13BookController {

    private final BookService service;

    Lab13BookController(BookService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    BookDto get(@PathVariable long id) {
        return service.byIdCached(id);
    }

    @PutMapping("/{id}")
    BookDto update(@PathVariable long id, @RequestBody BookRequest request) {
        return BookDto.from(service.replace(id, request));
    }
}