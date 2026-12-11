package hexletstd.mypet.receiptbook.util;

/**
 * Ограничения для поисковых запросов.
 * <p>
 * Единая точка для максимального размера выборки в эндпоинтах поиска
 * тегов и ингредиентов.
 */
public final class SearchLimits {
	/**
	 * Максимальное количество элементов, которое можно запросить за один раз.
	 */
	public static final int MAX_SEARCH_LIMIT = 50;

	private SearchLimits() {
	}

	/**
	 * Приводит запрошенный лимит к допустимому диапазону.
	 *
	 * @param limit запрошенный лимит
	 * @return значение в диапазоне от 1 до {@link #MAX_SEARCH_LIMIT}
	 */
	public static int clamp(int limit) {
		return Math.clamp(limit, 1, MAX_SEARCH_LIMIT);
	}
}
