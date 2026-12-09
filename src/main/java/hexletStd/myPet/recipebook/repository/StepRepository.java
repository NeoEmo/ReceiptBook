package hexletStd.myPet.recipebook.repository;

import hexletStd.myPet.recipebook.model.Step;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StepRepository extends JpaRepository<Step, Long> {
}
