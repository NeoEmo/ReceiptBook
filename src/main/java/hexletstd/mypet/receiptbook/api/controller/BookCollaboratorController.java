package hexletstd.mypet.receiptbook.api.controller;

import hexletstd.mypet.receiptbook.dto.book.BookCollaboratorCreateDTO;
import hexletstd.mypet.receiptbook.dto.book.BookCollaboratorDTO;
import hexletstd.mypet.receiptbook.dto.book.BookCollaboratorPatchDTO;
import hexletstd.mypet.receiptbook.security.CurrentUser;
import hexletstd.mypet.receiptbook.service.BookCollaboratorService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books/{bookId}/collaborators")
public class BookCollaboratorController {
	private final BookCollaboratorService collaboratorService;
	private final CurrentUser currentUser;

	public BookCollaboratorController(BookCollaboratorService collaboratorService, CurrentUser currentUser) {
		this.collaboratorService = collaboratorService;
		this.currentUser = currentUser;
	}

	@GetMapping
	public ResponseEntity<List<BookCollaboratorDTO>> findAll(@PathVariable Long bookId) {
		return ResponseEntity.ok(collaboratorService.findAll(bookId, currentUser.require()));
	}

	@PostMapping
	public ResponseEntity<BookCollaboratorDTO> create(
			@PathVariable Long bookId,
			@Valid @RequestBody BookCollaboratorCreateDTO dto
	) {
		BookCollaboratorDTO created = collaboratorService.create(bookId, dto, currentUser.require());
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	@PatchMapping("/{collaboratorId}")
	public ResponseEntity<BookCollaboratorDTO> update(
			@PathVariable Long bookId,
			@PathVariable Long collaboratorId,
			@Valid @RequestBody BookCollaboratorPatchDTO dto
	) {
		return ResponseEntity.ok(collaboratorService.update(bookId, collaboratorId, dto, currentUser.require())
		);
	}

	@DeleteMapping("/{collaboratorId}")
	public ResponseEntity<Void> delete(@PathVariable Long bookId, @PathVariable Long collaboratorId) {
		collaboratorService.delete(bookId, collaboratorId, currentUser.require());
		return ResponseEntity.noContent().build();
	}
}
