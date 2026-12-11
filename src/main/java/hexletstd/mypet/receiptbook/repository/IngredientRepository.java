package hexletstd.mypet.receiptbook.repository;

import hexletstd.mypet.receiptbook.model.Ingredient;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
	Optional<Ingredient> findByNameIgnoreCase(String name);

	boolean existsByNameIgnoreCase(String name);

	List<Ingredient> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
