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
	@Query("select t from RefreshToken t where t.tokenHash = :tokenHash")
	Optional<RefreshToken> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query(
			"update RefreshToken t set t.revokedAt = :revokedAt"
			+ " where t.user.id = :userId and t.revokedAt is null"
	)
	int revokeAllByUserId(@Param("userId") Long userId, @Param("revokedAt") Instant revokedAt);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("delete from RefreshToken t where t.expiresAt < :now or t.revokedAt < :revokedBefore")
	int deleteExpiredAndRevoked(@Param("now") Instant now, @Param("revokedBefore") Instant revokedBefore);
}
