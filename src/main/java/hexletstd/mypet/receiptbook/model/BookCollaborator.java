package hexletstd.mypet.receiptbook.model;

import hexletstd.mypet.receiptbook.model.enums.BookPermission;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Со-автор книги и его права.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Table(
		name = "book_collaborators",
		uniqueConstraints = @UniqueConstraint(columnNames = {"book_id", "user_id"})
)
public class BookCollaborator extends SuperObject {
	/**
	 * Книга, к которой относится со-автор.
	 */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "book_id", nullable = false)
	private Book book;
	/**
	 * Пользователь-со-автор.
	 */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;
	/**
	 * Набор прав со-автора.
	 */
	@ElementCollection(fetch = FetchType.LAZY)
	@CollectionTable(
			name = "book_collaborator_permissions",
			joinColumns = @JoinColumn(name = "collaborator_id")
	)
	@Column(name = "permission", nullable = false, length = 16)
	@Enumerated(EnumType.STRING)
	private Set<BookPermission> permissions = new HashSet<>();
	/**
	 * Момент добавления со-автора.
	 */
	@CreatedDate
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;
}
