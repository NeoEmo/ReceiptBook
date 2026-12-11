package hexletstd.mypet.receiptbook.model;

import hexletstd.mypet.receiptbook.model.enums.Unit;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Ингредиент в составе конкретного рецепта.
 * <p>
 * Связующая сущность между рецептом и ингредиентом: хранит количество и единицу измерения.
 * DTO:
 * <ul>
 *   <li>{@code RecipeIngredientDTO} — ингредиент в ответах;</li>
 *   <li>{@code RecipeIngredientCreateDTO} — ингредиент при создании или обновлении рецепта.</li>
 * </ul>
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Table(
		name = "recipe_ingredients",
		uniqueConstraints = @UniqueConstraint(columnNames = {"recipe_id", "ingredient_id"})
)
public class RecipeIngredient extends SuperObject {
	/**
	 * Рецепт, в котором используется ингредиент.
	 */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "recipe_id")
	private Recipe recipe;
	/**
	 * Справочный ингредиент.
	 */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ingredient_id")
	private Ingredient ingredient;
	/**
	 * Количество ингредиента.
	 */
	private double amount;
	/**
	 * Единица измерения количества.
	 */
	@Enumerated(EnumType.STRING)
	private Unit unit;
}
