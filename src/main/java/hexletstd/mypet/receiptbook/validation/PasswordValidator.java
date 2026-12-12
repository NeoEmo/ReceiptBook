package hexletstd.mypet.receiptbook.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Валидатор аннотации {@link ValidPassword}.
 */
public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {
	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		return value == null || PasswordPolicy.isValid(value);
	}
}
