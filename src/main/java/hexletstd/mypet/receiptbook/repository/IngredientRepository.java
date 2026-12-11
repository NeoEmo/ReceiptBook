package hexletstd.mypet.receiptbook.repository;

import hexletstd.mypet.receiptbook.model.Ingredient;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
	Optional<Ingredient> findByNameIgnoreCase(String name);

	boolean existsByNameIgnoreCase(String name);

	@Query("select i from Ingredient i where lower(i.name) like :pattern escape '!'")
	List<Ingredient> search(@Param("pattern") String pattern, Pageable pageable);
}
