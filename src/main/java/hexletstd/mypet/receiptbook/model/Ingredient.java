package hexletstd.mypet.receiptbook.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Сущность ингредиента.
 * <p>
 * Ингредиенты общие для всех рецептов. Для работы с ними используются DTO:
 * <ul>
 *   <li>{@code IngredientDTO} — представление ингредиента в ответах;</li>
 *   <li>{@code IngredientCreateDTO} — создание нового ингредиента.</li>
 * </ul>
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@BatchSize(size = 50)
@Table(name = "ingredients", uniqueConstraints = {@UniqueConstraint(columnNames = "name")})
public class Ingredient extends SuperObject {
	/**
	 * Название ингредиента.
	 */
	private String name;
}
