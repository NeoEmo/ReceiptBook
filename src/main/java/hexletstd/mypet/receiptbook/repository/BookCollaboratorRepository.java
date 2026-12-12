package hexletstd.mypet.receiptbook.repository;

import hexletstd.mypet.receiptbook.model.BookCollaborator;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookCollaboratorRepository extends JpaRepository<BookCollaborator, Long> {
	@EntityGraph(attributePaths = {"permissions", "user"})
	Optional<BookCollaborator> findByBookIdAndUserId(Long bookId, Long userId);

	@EntityGraph(attributePaths = {"permissions", "user"})
	List<BookCollaborator> findByBookId(Long bookId);

	@EntityGraph(attributePaths = {"permissions", "user"})
	List<BookCollaborator> findByBookIdInAndUserId(Collection<Long> bookIds, Long userId);
}
