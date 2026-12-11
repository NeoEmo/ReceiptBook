package hexletstd.mypet.receiptbook.api.controller;

import hexletstd.mypet.receiptbook.dto.user.UserCreateDTO;
import hexletstd.mypet.receiptbook.dto.user.UserDTO;
import hexletstd.mypet.receiptbook.dto.user.UserPatchDTO;
import hexletstd.mypet.receiptbook.model.User;
import hexletstd.mypet.receiptbook.security.CurrentUser;
import hexletstd.mypet.receiptbook.service.UserService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/users")
public class UserController {
	private final UserService userService;
	private final CurrentUser currentUser;

	public UserController(UserService userService, CurrentUser currentUser) {
		this.userService = userService;
		this.currentUser = currentUser;
	}

	@PostMapping
	public ResponseEntity<UserDTO> register(@Valid @RequestBody UserCreateDTO dto) {
		UserDTO created = userService.register(dto);
		URI location =
				ServletUriComponentsBuilder
			.fromCurrentRequest()
		 .path("/{id}")
		 .buildAndExpand(created.getId())
		 .toUri();
		return ResponseEntity.created(location).body(created);
	}

	@GetMapping("/me")
	public ResponseEntity<UserDTO> me() {
		return ResponseEntity.ok(userService.getProfile(currentUser.require()));
	}

	@PatchMapping("/me")
	public ResponseEntity<UserDTO> updateMe(@Valid @RequestBody UserPatchDTO dto) {
		User user = currentUser.require();
		return ResponseEntity.ok(userService.update(user.getId(), dto, user));
	}
}
