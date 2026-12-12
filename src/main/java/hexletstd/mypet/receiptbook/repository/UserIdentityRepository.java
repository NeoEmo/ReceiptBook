package hexletstd.mypet.receiptbook.repository;

import hexletstd.mypet.receiptbook.model.UserIdentity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserIdentityRepository extends JpaRepository<UserIdentity, Long> {
	Optional<UserIdentity> findByProviderAndSubject(String provider, String subject);
}
