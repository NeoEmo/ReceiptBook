package hexletstd.mypet.receiptbook.api.controller;

import hexletstd.mypet.receiptbook.dto.common.PageDTO;
import hexletstd.mypet.receiptbook.dto.proposal.ProposalCreateDTO;
import hexletstd.mypet.receiptbook.dto.proposal.ProposalDTO;
import hexletstd.mypet.receiptbook.security.CurrentUser;
import hexletstd.mypet.receiptbook.service.ProposalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProposalController {
	private final ProposalService proposalService;
	private final CurrentUser currentUser;

	public ProposalController(ProposalService proposalService, CurrentUser currentUser) {
		this.proposalService = proposalService;
		this.currentUser = currentUser;
	}

	@PostMapping("/recipes/{recipeId}/proposals")
	public ResponseEntity<ProposalDTO> create(
			@PathVariable Long recipeId,
			@Valid @RequestBody ProposalCreateDTO dto
	) {
		return ResponseEntity
			.status(HttpStatus.CREATED)
		 .body(proposalService.create(recipeId, dto, currentUser.require()));
	}

	@GetMapping("/recipes/{recipeId}/proposals")
	public ResponseEntity<PageDTO<ProposalDTO>> findByRecipe(
			@PathVariable Long recipeId,
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "20") int size
	) {
		return ResponseEntity.ok(proposalService.findByRecipe(recipeId, page, size, currentUser.require()));
	}

	@GetMapping("/proposals/{id}")
	public ResponseEntity<ProposalDTO> findById(@PathVariable Long id) {
		return ResponseEntity.ok(proposalService.findById(id, currentUser.require()));
	}

	@PostMapping("/proposals/{id}/accept")
	public ResponseEntity<ProposalDTO> accept(@PathVariable Long id) {
		return ResponseEntity.ok(proposalService.accept(id, currentUser.require()));
	}

	@PostMapping("/proposals/{id}/reject")
	public ResponseEntity<ProposalDTO> reject(@PathVariable Long id) {
		return ResponseEntity.ok(proposalService.reject(id, currentUser.require()));
	}

	@PostMapping("/proposals/{id}/withdraw")
	public ResponseEntity<ProposalDTO> withdraw(@PathVariable Long id) {
		return ResponseEntity.ok(proposalService.withdraw(id, currentUser.require()));
	}
}
