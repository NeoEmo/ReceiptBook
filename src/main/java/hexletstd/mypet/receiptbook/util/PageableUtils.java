package hexletstd.mypet.receiptbook.util;

import hexletstd.mypet.receiptbook.exceptions.BadRequestException;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Утилиты для безопасного построения {@link Pageable}.
 * <p>
 * Нормализует номер страницы и размер, проверяет поле и направление сортировки
 * по белому списку. При некорректном явно переданном {@code sort} выбрасывает
 * {@link BadRequestException}, чтобы клиент получил 400, а не 500.
 */
public final class PageableUtils {
	private PageableUtils() {
	}

	/**
	 * Создаёт {@link Pageable} из query-параметров.
	 * <p>
	 * Номер страницы приводится к диапазону от 1, размер — к диапазону 1..100.
	 * Если {@code sort} не передан, используется {@code defaultField/defaultDirection}.
	 * Неизвестное поле или направление сортировки приводит к {@link BadRequestException}.
	 *
	 * @param page номер страницы, начиная с 1
	 * @param size размер страницы
	 * @param sort строка сортировки в формате {@code field,asc|desc}
	 * @param allowedFields допустимые поля сортировки
	 * @param defaultField поле сортировки по умолчанию
	 * @param defaultDirection направление сортировки по умолчанию
	 * @return нормализованный {@link Pageable}
	 * @throws BadRequestException если поле или направление сортировки недопустимы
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
		String directionValue = parts.length > 1 ? parts[1].trim() : "asc";
		Sort.Direction direction = switch (directionValue.toLowerCase()) {
			case "asc" -> Sort.Direction.ASC;
			case "desc" -> Sort.Direction.DESC;
			default -> throw new BadRequestException("Invalid sort direction: " + directionValue);
		};

		if (!allowedFields.contains(field)) {
			throw new BadRequestException("Invalid sort field: " + field);
		}

		return PageRequest.of(safePage - 1, safeSize, Sort.by(direction, field));
	}
}
