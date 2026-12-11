package hexletstd.mypet.receiptbook.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Сущность категории блюд (например, супы или десерты).
 * <p>
 * Категории — справочные данные. В прототипе доступны только для чтения
 * через {@code CategoryDTO}; управление ими появится позже.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Table(name = "categories", uniqueConstraints = {@UniqueConstraint(columnNames = "name")})
public class Category extends SuperObject {
	/**
	 * Название категории.
	 */
	private String name;
}
