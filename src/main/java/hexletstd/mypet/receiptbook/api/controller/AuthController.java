package hexletstd.mypet.receiptbook.api.controller;

import hexletstd.mypet.receiptbook.config.RefreshCookie;
import hexletstd.mypet.receiptbook.dto.auth.TokenDTO;
import hexletstd.mypet.receiptbook.dto.user.UserAuthDTO;
import hexletstd.mypet.receiptbook.exceptions.ResourceNotFoundException;
import hexletstd.mypet.receiptbook.exceptions.UnauthorizedException;
import hexletstd.mypet.receiptbook.model.User;
import hexletstd.mypet.receiptbook.repository.UserRepository;
import hexletstd.mypet.receiptbook.security.JWTUtils;
import hexletstd.mypet.receiptbook.service.RefreshTokenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.CookieValue;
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
	private final RefreshTokenService refreshTokenService;
	private final RefreshCookie refreshCookie;

	public AuthController(
			AuthenticationManager authenticationManager,
			UserRepository userRepository,
			JWTUtils jwtUtils,
			RefreshTokenService refreshTokenService,
			RefreshCookie refreshCookie
	) {
		this.authenticationManager = authenticationManager;
		this.userRepository = userRepository;
		this.jwtUtils = jwtUtils;
		this.refreshTokenService = refreshTokenService;
		this.refreshCookie = refreshCookie;
	}

	@PostMapping("/login")
	public ResponseEntity<TokenDTO> login(@Valid @RequestBody UserAuthDTO dto) {
		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
		);

		User user = userRepository
			.findByEmailIgnoreCase(dto.getEmail())
		 .orElseThrow(() -> new ResourceNotFoundException(
				 "User with email \"" + dto.getEmail() + "\" not found"
		 ));
		String refreshToken = refreshTokenService.create(user);
		return ResponseEntity
			.ok()
		 .header(HttpHeaders.SET_COOKIE, refreshCookie.create(refreshToken).toString())
		 .body(jwtUtils.generateToken(user));
	}

	@PostMapping("/refresh")
	public ResponseEntity<TokenDTO> refresh(
			@CookieValue(name = RefreshCookie.NAME, required = false) String refreshToken
	) {
		if (refreshToken == null || refreshToken.isBlank()) {
			throw new UnauthorizedException("Refresh token is required");
		}
		RefreshTokenService.RefreshResult result = refreshTokenService.refresh(refreshToken);
		return ResponseEntity
			.ok()
		 .header(HttpHeaders.SET_COOKIE, refreshCookie.create(result.refreshToken()).toString())
		 .body(result.token());
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(
			@CookieValue(name = RefreshCookie.NAME, required = false) String refreshToken
	) {
		refreshTokenService.revoke(refreshToken);
		return ResponseEntity
			.noContent()
		 .header(HttpHeaders.SET_COOKIE, refreshCookie.clear().toString())
		 .build();
	}
}
