package hexletstd.mypet.receiptbook.model;

import hexletstd.mypet.receiptbook.model.enums.ProposalStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Предложение изменений рецепта.
 * <p>
 * Хранит сериализованный {@code RecipePatchDTO} и версию рецепта,
 * на которой основано предложение.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Table(name = "proposals")
public class Proposal extends SuperObject {
	/**
	 * Рецепт, к которому относится предложение.
	 */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "recipe_id", nullable = false)
	private Recipe targetRecipe;
	/**
	 * Пользователь, предложивший изменения.
	 */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "proposer_id", nullable = false)
	private User proposer;
	/**
	 * Пользователь, принявший решение по предложению.
	 */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "decided_by_id")
	private User decidedBy;
	/**
	 * Версия рецепта на момент создания предложения.
	 */
	@Column(name = "base_version", nullable = false)
	private Long baseVersion;
	/**
	 * JSON с изменениями {@code RecipePatchDTO}.
	 */
	@Column(nullable = false, length = 100000)
	private String payload;
	/**
	 * Статус предложения.
	 */
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private ProposalStatus status = ProposalStatus.PENDING;
	/**
	 * Комментарий автора предложения.
	 */
	@Column(length = 2000)
	private String comment;
	/**
	 * Момент создания предложения.
	 */
	@CreatedDate
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;
	/**
	 * Момент принятия решения.
	 */
	@Column(name = "decided_at")
	private Instant decidedAt;
}
