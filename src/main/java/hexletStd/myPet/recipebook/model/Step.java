package hexletStd.myPet.recipebook.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Шаг приготовления рецепта.
 * <p>
 * Не является самостоятельным ресурсом API: всегда вложен в рецепт.
 * DTO:
 * <ul>
 *   <li>{@code StepDTO} — шаг в ответах;</li>
 *   <li>{@code StepCreateDTO} — шаг при создании или обновлении рецепта.</li>
 * </ul>
 * Номер шага назначается сервисом по порядку в списке.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Table(name = "steps")
public class Step extends SuperObject {
	/**
	 * Порядковый номер шага.
	 */
	private int stepNumber;

	/**
	 * Описание действия.
	 */
	private String description;

	/**
	 * Рецепт, к которому относится шаг.
	 */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "recipe_id")
	private Recipe recipe;
}
