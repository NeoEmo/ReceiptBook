package hexletstd.mypet.receiptbook.util;

import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Утилиты для безопасного построения {@link Pageable}.
 * <p>
 * Нормализует номер страницы и размер, проверяет поле сортировки по белому списку
 * и подставляет значения по умолчанию, если параметры некорректны.
 */
public final class PageableUtils {
	private PageableUtils() {
	}

	/**
	 * Создаёт {@link Pageable} из query-параметров.
	 * <p>
	 * Номер страницы приводится к диапазону от 1, размер — к диапазону 1..100.
	 * Если поле сортировки отсутствует в {@code allowedFields}, используется
	 * пара {@code defaultField/defaultDirection}. Неизвестное направление
	 * трактуется как {@link Sort.Direction#ASC}.
	 *
	 * @param page номер страницы, начиная с 1
	 * @param size размер страницы
	 * @param sort строка сортировки в формате {@code field,asc|desc}
	 * @param allowedFields допустимые поля сортировки
	 * @param defaultField поле сортировки по умолчанию
	 * @param defaultDirection направление сортировки по умолчанию
	 * @return нормализованный {@link Pageable}
	 */
	public static Pageable create(
			int page,
			int size,
			String sort,
			Set<String> allowedFields,
			String defaultField,
			Sort.Direction defaultDirection
	) {
		int safePage = Math.max(page, 1);
		int safeSize = Math.clamp(size, 1, 100);
		String source = sort == null || sort.isBlank() ? defaultField + "," + defaultDirection.name() : sort;

		String[] parts = source.split(",", 2);
		String field = parts[0].trim();
		Sort.Direction direction = parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim())
				? Sort.Direction.DESC
				: Sort.Direction.ASC;

		if (!allowedFields.contains(field)) {
			field = defaultField;
			direction = defaultDirection;
		}

		return PageRequest.of(safePage - 1, safeSize, Sort.by(direction, field));
	}
}
