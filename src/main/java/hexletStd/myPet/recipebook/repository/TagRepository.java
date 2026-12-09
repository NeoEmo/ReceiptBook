package hexletStd.myPet.recipebook.repository;

import hexletStd.myPet.recipebook.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
}
