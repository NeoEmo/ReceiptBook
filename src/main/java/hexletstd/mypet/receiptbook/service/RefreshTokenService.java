package hexletstd.mypet.receiptbook.service;

import hexletstd.mypet.receiptbook.config.AuthProperties;
import hexletstd.mypet.receiptbook.dto.auth.TokenDTO;
import hexletstd.mypet.receiptbook.exceptions.UnauthorizedException;
import hexletstd.mypet.receiptbook.model.RefreshToken;
import hexletstd.mypet.receiptbook.model.User;
import hexletstd.mypet.receiptbook.repository.RefreshTokenRepository;
import hexletstd.mypet.receiptbook.security.JWTUtils;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Выдача, ротация и отзыв refresh-токенов.
 * <p>
 * Токен является случайной строкой; в базе хранится только его SHA-256 хеш.
 */
@Service
public class RefreshTokenService {
	private static final int TOKEN_BYTES = 32;
	private static final SecureRandom RANDOM = new SecureRandom();
	private final RefreshTokenRepository refreshTokenRepository;
	private final JWTUtils jwtUtils;
	private final AuthProperties authProperties;

	public RefreshTokenService(
			RefreshTokenRepository refreshTokenRepository,
			JWTUtils jwtUtils,
			AuthProperties authProperties
	) {
		this.refreshTokenRepository = refreshTokenRepository;
		this.jwtUtils = jwtUtils;
		this.authProperties = authProperties;
	}

	/**
	 * Создаёт новый refresh-токен для пользователя.
	 *
	 * @param user пользователь
	 * @return значение токена, которое передаётся клиенту
	 */
	@Transactional
	public String create(User user) {
		String rawToken = generateRawToken();
		RefreshToken token = new RefreshToken();
		token.setUser(user);
		token.setTokenHash(hash(rawToken));
		token.setExpiresAt(Instant.now().plus(authProperties.getRefreshTokenTtl()));
		refreshTokenRepository.save(token);
		return rawToken;
	}

	/**
	 * Проверяет refresh-токен, отзывает его и выдаёт новую пару токенов.
	 *
	 * @param rawToken значение refresh-токена из cookie
	 * @return новый access-токен и новый refresh-токен
	 * @throws UnauthorizedException если токен неизвестен, просрочен или уже использован
	 */
	@Transactional(noRollbackFor = UnauthorizedException.class)
	public RefreshResult refresh(String rawToken) {
		RefreshToken token = refreshTokenRepository
			.findByTokenHashForUpdate(hash(rawToken))
		 .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

		if (token.getRevokedAt() != null) {
			refreshTokenRepository.revokeAllByUserId(token.getUser().getId(), Instant.now());
			throw new UnauthorizedException("Refresh token has already been used");
		}
		if (!token.getExpiresAt().isAfter(Instant.now())) {
			throw new UnauthorizedException("Refresh token expired");
		}

		Instant now = Instant.now();
		String newRawToken = generateRawToken();
		RefreshToken newToken = new RefreshToken();
		newToken.setUser(token.getUser());
		newToken.setTokenHash(hash(newRawToken));
		newToken.setExpiresAt(now.plus(authProperties.getRefreshTokenTtl()));
		newToken = refreshTokenRepository.save(newToken);

		token.setRevokedAt(now);
		token.setReplacedById(newToken.getId());
		return new RefreshResult(jwtUtils.generateToken(token.getUser()), newRawToken);
	}

	/**
	 * Отзывает refresh-токен, если он существует.
	 *
	 * @param rawToken значение токена или {@code null}
	 */
	@Transactional
	public void revoke(String rawToken) {
		if (rawToken == null || rawToken.isBlank()) {
			return;
		}
		refreshTokenRepository
			.findByTokenHashForUpdate(hash(rawToken))
		 .filter(token -> token.getRevokedAt() == null)
		 .ifPresent(token -> token.setRevokedAt(Instant.now()));
	}

	/**
	 * Отзывает все активные refresh-токены пользователя.
	 *
	 * @param user пользователь
	 */
	@Transactional
	public void revokeAllForUser(User user) {
		if (user == null || user.getId() == null) {
			return;
		}
		refreshTokenRepository.revokeAllByUserId(user.getId(), Instant.now());
	}

	/**
	 * Удаляет просроченные и давно отозванные токены.
	 */
	@Scheduled(cron = "${app.auth.refresh-cleanup-cron:0 0 3 * * *}")
	@Transactional
	public void cleanupExpiredTokens() {
		Instant now = Instant.now();
		refreshTokenRepository.deleteExpiredAndRevoked(now, now.minus(authProperties.getRefreshTokenTtl()));
	}

	private String generateRawToken() {
		byte[] bytes = new byte[TOKEN_BYTES];
		RANDOM.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	private String hash(String rawToken) {
		try {
			byte[] digest = MessageDigest
				.getInstance("SHA-256")
			 .digest(rawToken.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 is not available", e);
		}
	}

	/**
	 * Результат обновления сессии.
	 *
	 * @param token новый access-токен
	 * @param refreshToken новый refresh-токен
	 */
	public record RefreshResult(TokenDTO token, String refreshToken) {}
}
