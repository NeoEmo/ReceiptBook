package hexletstd.mypet.receiptbook.api.controller;

import hexletstd.mypet.receiptbook.dto.auth.TokenDTO;
import hexletstd.mypet.receiptbook.dto.user.UserAuthDTO;
import hexletstd.mypet.receiptbook.exceptions.ResourceNotFoundException;
import hexletstd.mypet.receiptbook.model.User;
import hexletstd.mypet.receiptbook.repository.UserRepository;
import hexletstd.mypet.receiptbook.security.JWTUtils;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final AuthenticationManager authenticationManager;
	private final UserRepository userRepository;
	private final JWTUtils jwtUtils;

	public AuthController(
			AuthenticationManager authenticationManager,
			UserRepository userRepository,
			JWTUtils jwtUtils
	) {
		this.authenticationManager = authenticationManager;
		this.userRepository = userRepository;
		this.jwtUtils = jwtUtils;
	}

	@PostMapping("/login")
	public TokenDTO login(@Valid @RequestBody UserAuthDTO dto) {
		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
		);

		User user = userRepository
			.findByEmailIgnoreCase(dto.getEmail())
		 .orElseThrow(() -> new ResourceNotFoundException(
				 "User with email \"" + dto.getEmail() + "\" not found"
		 ));
		return jwtUtils.generateToken(user);
	}
}
