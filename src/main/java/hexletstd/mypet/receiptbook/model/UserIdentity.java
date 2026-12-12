package hexletstd.mypet.receiptbook.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Связь пользователя с внешним identity-провайдером.
 * <p>
 * Пара {@code (provider, subject)} уникальна: один Google-аккаунт
 * соответствует одной записи.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Table(
		name = "user_identities",
		uniqueConstraints = @UniqueConstraint(columnNames = {"provider", "subject"})
)
public class UserIdentity extends SuperObject {
	/**
	 * Пользователь ReceiptBook.
	 */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;
	/**
	 * Имя провайдера, например {@code GOOGLE}.
	 */
	@Column(nullable = false, length = 32)
	private String provider;
	/**
	 * Стабильный идентификатор пользователя у провайдера.
	 */
	@Column(nullable = false, length = 255)
	private String subject;
	/**
	 * Момент привязки identity.
	 */
	@CreatedDate
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;
}
