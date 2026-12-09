package hexletStd.myPet.recipebook.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Сущность пользователя системы.
 * <p>
 * Пользователь является автором книг рецептов и самих рецептов. Для обмена данными
 * с клиентом используются DTO:
 * <ul>
 *   <li>{@code UserDTO} — безопасное представление пользователя в ответах;</li>
 *   <li>{@code UserCreateDTO} — регистрация нового пользователя;</li>
 *   <li>{@code UserPatchDTO} — частичное обновление профиля;</li>
 *   <li>{@code UserAuthDTO} — данные для входа (email и пароль);</li>
 *   <li>{@code TokenDTO} — ответ с JWT после успешного входа.</li>
 * </ul>
 * Пароль в ответах не передаётся.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Table(name = "users")
public class User extends SuperObject {
	/**
	 * Полное имя пользователя.
	 */
	private String fullName;

	/**
	 * Адрес электронной почты; используется как логин.
	 */
	@Email private String email;

	/**
	 * Дата и время создания пользователя.
	 */
	@CreatedDate
	private LocalDateTime createdAt;

	/**
	 * Дата и время последнего обновления пользователя.
	 */
	@LastModifiedDate
	private LocalDateTime updatedAt;
}
