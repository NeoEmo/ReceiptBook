package hexletstd.mypet.receiptbook.dto.common;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PageDTO<T> {
	private List<T> items;
	private int page;
	private int size;
	private long total;
	private int totalPages;

	public static <T> PageDTO<T> of(List<T> items, int page, int size, long total) {
		PageDTO<T> dto = new PageDTO<>();
		dto.setItems(items);
		dto.setPage(page);
		dto.setSize(size);
		dto.setTotal(total);
		dto.setTotalPages(size == 0 ? 0 : (int) Math.ceil((double) total / size));
		return dto;
	}
}
