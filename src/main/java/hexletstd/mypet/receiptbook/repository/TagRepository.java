package hexletstd.mypet.receiptbook.repository;

import hexletstd.mypet.receiptbook.model.Tag;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
	Optional<Tag> findByTitleIgnoreCase(String title);

	boolean existsByTitleIgnoreCase(String title);

	@Query("SELECT t FROM Tag t WHERE LOWER(t.title) LIKE :pattern ESCAPE '!'")
	List<Tag> search(@Param("pattern") String pattern, Pageable pageable);
}
