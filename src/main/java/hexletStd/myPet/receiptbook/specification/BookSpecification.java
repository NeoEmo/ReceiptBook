package hexletstd.mypet.receiptbook.specification;

import hexletstd.mypet.receiptbook.dto.book.BookParamsDTO;
import hexletstd.mypet.receiptbook.model.Book;
import hexletstd.mypet.receiptbook.model.Tag;
import hexletstd.mypet.receiptbook.model.User;
import hexletstd.mypet.receiptbook.model.enums.BookVisibility;
import hexletstd.mypet.receiptbook.model.enums.Role;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class BookSpecification {
	public Specification<Book> build(BookParamsDTO params, User currentUser) {
		return withVisibility(currentUser)
			.and(withQuery(params.getQ()))
		 .and(withAuthorId(params.getAuthorId()))
		 .and(withTagId(params.getTagId()));
	}

	private Specification<Book> withVisibility(User currentUser) {
		return (root, query, cb) -> {
			if (currentUser != null && currentUser.getRole() == Role.ADMIN) {
				return cb.conjunction();
			}

			List<Predicate> predicates = new ArrayList<>();
			predicates.add(cb.equal(root.get("visibility"), BookVisibility.PUBLIC));
			if (currentUser != null) {
				predicates.add(cb.equal(root.get("author").get("id"), currentUser.getId()));
			}
			return cb.or(predicates.toArray(new Predicate[0]));
		};
	}

	private Specification<Book> withQuery(String q) {
		return (root, query, cb) -> {
			if (q == null || q.isBlank()) {
				return cb.conjunction();
			}

			String pattern = "%" + q.trim().toLowerCase() + "%";
			return cb.or(
					cb.like(cb.lower(root.get("title")), pattern),
					cb.like(cb.lower(root.get("description")), pattern)
			);
		};
	}

	private Specification<Book> withAuthorId(Long authorId) {
		return (root, query, cb) -> authorId == null
				? cb.conjunction()
				: cb.equal(root.get("author").get("id"), authorId);
	}

	private Specification<Book> withTagId(Long tagId) {
		return (root, query, cb) -> {
			if (tagId == null) {
				return cb.conjunction();
			}

			Join<Book, Tag> join = root.join("tags");
			query.distinct(true);
			return cb.equal(join.get("id"), tagId);
		};
	}
}
