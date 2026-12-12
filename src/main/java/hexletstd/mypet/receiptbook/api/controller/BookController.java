package hexletstd.mypet.receiptbook.api.controller;

import hexletstd.mypet.receiptbook.dto.book.BookCreateDTO;
import hexletstd.mypet.receiptbook.dto.book.BookDTO;
import hexletstd.mypet.receiptbook.dto.book.BookParamsDTO;
import hexletstd.mypet.receiptbook.dto.book.BookPatchDTO;
import hexletstd.mypet.receiptbook.dto.common.PageDTO;
import hexletstd.mypet.receiptbook.security.CurrentUser;
import hexletstd.mypet.receiptbook.service.BookService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/books")
public class BookController {
	private final BookService bookService;
	private final CurrentUser currentUser;

	public BookController(BookService bookService, CurrentUser currentUser) {
		this.bookService = bookService;
		this.currentUser = currentUser;
	}

	@GetMapping
	public ResponseEntity<PageDTO<BookDTO>> findAll(@ModelAttribute BookParamsDTO params) {
		return ResponseEntity.ok(bookService.findAll(params, currentUser.getOrNull()));
	}

	@GetMapping("/{id}")
	public ResponseEntity<BookDTO> findById(@PathVariable Long id) {
		return ResponseEntity.ok(bookService.findById(id, currentUser.getOrNull()));
	}

	@PostMapping
	public ResponseEntity<BookDTO> create(@Valid @RequestBody BookCreateDTO dto) {
		BookDTO created = bookService.create(dto, currentUser.require());
		URI location =
				ServletUriComponentsBuilder
			.fromCurrentRequest()
		 .path("/{id}")
		 .buildAndExpand(created.getId())
		 .toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PatchMapping("/{id}")
	public ResponseEntity<BookDTO> update(@PathVariable Long id, @Valid @RequestBody BookPatchDTO dto) {
		return ResponseEntity.ok(bookService.update(id, dto, currentUser.require()));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		bookService.delete(id, currentUser.require());
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/{id}/fork")
	public ResponseEntity<BookDTO> fork(@PathVariable Long id) {
		BookDTO created = bookService.fork(id, currentUser.require());
		URI location = ServletUriComponentsBuilder
			.fromCurrentContextPath()
		 .path("/api/books/{id}")
		 .buildAndExpand(created.getId())
		 .toUri();
		return ResponseEntity.created(location).body(created);
	}
}
