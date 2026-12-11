package hexletstd.mypet.receiptbook.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Сущность тега для книг и рецептов.
 * <p>
 * Теги общие для всех пользователей. Для работы с ними используются DTO:
 * <ul>
 *   <li>{@code TagDTO} — представление тега в ответах;</li>
 *   <li>{@code TagCreateDTO} — создание нового тега.</li>
 * </ul>
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Table(name = "tags", uniqueConstraints = {@UniqueConstraint(columnNames = "title")})
public class Tag extends SuperObject {
	/**
	 * Название тега.
	 */
	private String title;
}
