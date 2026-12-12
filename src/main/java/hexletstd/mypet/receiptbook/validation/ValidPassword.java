package hexletstd.mypet.receiptbook.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Проверяет пароль по {@link PasswordPolicy}.
 */
@Documented
@Constraint(validatedBy = PasswordValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPassword {
	/**
	 * Сообщение об ошибке по умолчанию.
	 *
	 * @return текст ошибки
	 */
	String message() default "Password must contain at least 8 characters and not exceed 72 bytes";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
