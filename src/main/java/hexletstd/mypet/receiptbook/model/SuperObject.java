package hexletstd.mypet.receiptbook.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.proxy.HibernateProxy;
import org.hibernate.type.SqlTypes;

/**
 * Базовый класс JPA-сущностей с автогенерируемым идентификатором.
 * <p>
 * Содержит общую реализацию {@link #equals(Object)} и {@link #hashCode()},
 * учитывающую Hibernate-прокси. Наследуется всеми сущностями приложения.
 */
@Getter
@Setter
@MappedSuperclass
public abstract class SuperObject implements BaseEntity {
	/**
	 * Уникальный идентификатор сущности, генерируется базой данных.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(nullable = false)
	@JdbcTypeCode(SqlTypes.BIGINT)
	private Long id;

	/**
	 * Сравнивает сущности по фактическому классу и идентификатору.
	 * <p>
	 * Корректно работает с Hibernate-прокси. Несохранённые сущности
	 * с {@code null} в идентификаторе не считаются равными.
	 */
	@Override
	public final boolean equals(Object object) {
		if (this == object) {
			return true;
		}
		if (object == null) {
			return false;
		}

		Class<?> oEffectiveClass = object instanceof HibernateProxy
				? ((HibernateProxy) object).getHibernateLazyInitializer().getPersistentClass()
				: object.getClass();
		Class<?> thisEffectiveClass = this instanceof HibernateProxy
				? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass()
				: this.getClass();

		if (thisEffectiveClass != oEffectiveClass) {
			return false;
		}

		BaseEntity that = (BaseEntity) object;
		return getId() != null && Objects.equals(getId(), that.getId());
	}

	/**
	 * Возвращает хеш-код на основе фактического класса сущности.
	 * <p>
	 * Для Hibernate-прокси используется класс сохраняемой сущности.
	 */
	@Override
	public final int hashCode() {
		return this instanceof HibernateProxy
				? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
				: getClass().hashCode();
	}
}
