package hexletstd.mypet.receiptbook.util;

import java.util.Locale;

/**
 * Построение шаблонов для SQL-оператора {@code LIKE}.
 * <p>
 * Экранирует служебные символы {@code %}, {@code _} и сам символ экранирования,
 * чтобы пользовательский запрос не превращался в произвольный шаблон.
 */
public final class LikePattern {
	private static final char ESCAPE = '!';

	private LikePattern() {
	}

	/**
	 * Возвращает шаблон для поиска подстроки без учёта регистра.
	 *
	 * @param value пользовательская строка
	 * @return шаблон вида {@code %значение%} с экранированными спецсимволами
	 */
	public static String contains(String value) {
		String normalized = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
		StringBuilder pattern = new StringBuilder(normalized.length() + 2);
		pattern.append('%');
		for (int i = 0; i < normalized.length(); i++) {
			char current = normalized.charAt(i);
			if (current == ESCAPE || current == '%' || current == '_') {
				pattern.append(ESCAPE);
			}
			pattern.append(current);
		}
		pattern.append('%');
		return pattern.toString();
	}

	/**
	 * Возвращает символ экранирования для использования в {@code LIKE ... ESCAPE}.
	 *
	 * @return символ экранирования
	 */
	public static char escapeChar() {
		return ESCAPE;
	}
}
