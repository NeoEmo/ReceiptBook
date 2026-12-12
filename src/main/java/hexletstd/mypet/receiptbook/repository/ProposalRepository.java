package hexletstd.mypet.receiptbook.repository;

import hexletstd.mypet.receiptbook.model.Proposal;
import hexletstd.mypet.receiptbook.model.enums.ProposalStatus;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProposalRepository extends JpaRepository<Proposal, Long> {
	@EntityGraph(attributePaths = {"targetRecipe", "proposer", "decidedBy"})
	Page<Proposal> findByTargetRecipeId(Long recipeId, Pageable pageable);

	@EntityGraph(attributePaths = {"targetRecipe", "proposer", "decidedBy"})
	Page<Proposal> findByTargetRecipeIdAndProposerId(Long recipeId, Long proposerId, Pageable pageable);

	boolean existsByTargetRecipeIdAndProposerIdAndStatus(
			Long recipeId,
			Long proposerId,
			ProposalStatus status
	);

	@Override
	@EntityGraph(attributePaths = {"targetRecipe", "proposer", "decidedBy"})
	Optional<Proposal> findById(Long id);
}
