package hexletstd.mypet.receiptbook.api;

import hexletstd.mypet.receiptbook.model.Book;
import hexletstd.mypet.receiptbook.model.User;
import hexletstd.mypet.receiptbook.model.enums.BookVisibility;
import hexletstd.mypet.receiptbook.model.enums.Role;
import hexletstd.mypet.receiptbook.repository.BookRepository;
import hexletstd.mypet.receiptbook.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.RollbackException;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Проверяет оптимистичную блокировку сущностей через {@code @Version}.
 */
@SpringBootTest
@ActiveProfiles("test")
class OptimisticLockingTest {
	@Autowired
	private EntityManagerFactory entityManagerFactory;
	@Autowired
	private BookRepository bookRepository;
	@Autowired
	private UserRepository userRepository;
	private Long bookId;
	private Long userId;

	/**
	 * Два параллельных изменения одной книги: второе должно упасть на версии.
	 */
	@Test
	void staleUpdateFailsOnVersion() {
		setupBook();

		EntityManager first = entityManagerFactory.createEntityManager();
		EntityManager second = entityManagerFactory.createEntityManager();
		try {
			first.getTransaction().begin();
			second.getTransaction().begin();

			Book firstBook = first.find(Book.class, bookId);
			Book secondBook = second.find(Book.class, bookId);
			firstBook.setTitle("Первое изменение");
			secondBook.setTitle("Второе изменение");

			first.getTransaction().commit();

			Assertions.assertThrows(RollbackException.class, () -> second.getTransaction().commit());
		} finally {
			if (first.getTransaction().isActive()) {
				first.getTransaction().rollback();
			}
			if (second.getTransaction().isActive()) {
				second.getTransaction().rollback();
			}
			first.close();
			second.close();
		}
	}

	@AfterEach
	void cleanup() {
		if (bookId != null) {
			bookRepository.deleteById(bookId);
		}
		if (userId != null) {
			userRepository.deleteById(userId);
		}
	}

	private void setupBook() {
		EntityManager entityManager = entityManagerFactory.createEntityManager();
		try {
			entityManager.getTransaction().begin();

			User user = new User();
			user.setFullName("Optimistic Lock");
			user.setEmail("optimistic-" + UUID.randomUUID() + "@example.com");
			user.setRole(Role.USER);
			entityManager.persist(user);

			Book book = new Book();
			book.setTitle("Версионная книга");
			book.setVisibility(BookVisibility.PRIVATE);
			book.setAuthor(user);
			entityManager.persist(book);

			entityManager.getTransaction().commit();
			userId = user.getId();
			bookId = book.getId();
		} finally {
			entityManager.close();
		}
	}
}
