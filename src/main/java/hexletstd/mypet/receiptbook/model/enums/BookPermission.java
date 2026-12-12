package hexletstd.mypet.receiptbook.model.enums;

/**
 * Права со-автора книги.
 * <p>
 * {@code WRITE} и {@code DELETE} неявно дают доступ на чтение.
 */
public enum BookPermission {
	READ,
	WRITE,
	DELETE,
}
