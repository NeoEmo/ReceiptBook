package hexletstd.mypet.receiptbook.repository;

import hexletstd.mypet.receiptbook.model.Step;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StepRepository extends JpaRepository<Step, Long> {
}
