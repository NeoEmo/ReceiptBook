package hexletstd.mypet.receiptbook.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Refresh-токен пользователя.
 * <p>
 * В базе хранится только SHA-256 хеш токена. Токен одноразовый: при обновлении
 * сессии старый отзывается, а вместо него выдаётся новый.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Table(name = "refresh_tokens")
public class RefreshToken extends SuperObject {
	/**
	 * Пользователь, которому принадлежит токен.
	 */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;
	/**
	 * SHA-256 хеш значения токена.
	 */
	@Column(name = "token_hash", nullable = false, unique = true, length = 64)
	private String tokenHash;
	/**
	 * Момент истечения срока действия токена.
	 */
	@Column(name = "expires_at", nullable = false)
	private Instant expiresAt;
	/**
	 * Момент создания токена.
	 */
	@CreatedDate
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;
	/**
	 * Момент отзыва токена; {@code null}, если токен ещё активен.
	 */
	@Column(name = "revoked_at")
	private Instant revokedAt;
	/**
	 * Идентификатор токена, который был выдан вместо этого при ротации.
	 */
	@Column(name = "replaced_by_id")
	private Long replacedById;
	/**
	 * Версия сущности для оптимистичной блокировки.
	 */
	@Version
	private Long version;
}
