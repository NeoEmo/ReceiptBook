package hexletstd.mypet.receiptbook.repository;

import hexletstd.mypet.receiptbook.model.RefreshToken;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT t FROM RefreshToken t WHERE t.tokenHash = :tokenHash")
	Optional<RefreshToken> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query(
			"UPDATE RefreshToken t SET t.revokedAt = :revokedAt"
			+ " WHERE t.user.id = :userId AND t.revokedAt IS NULL"
	)
	int revokeAllByUserId(@Param("userId") Long userId, @Param("revokedAt") Instant revokedAt);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM RefreshToken t WHERE t.expiresAt < :now OR t.revokedAt < :revokedBefore")
	int deleteExpiredAndRevoked(@Param("now") Instant now, @Param("revokedBefore") Instant revokedBefore);
}
