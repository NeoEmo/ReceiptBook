package hexletstd.mypet.receiptbook.mapper;

import hexletstd.mypet.receiptbook.model.BaseEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.mapstruct.TargetType;
import org.springframework.stereotype.Component;

@Component
public class ReferenceMapper {
	@PersistenceContext
	private EntityManager entityManager;

	public <T extends BaseEntity> T toEntity(Long id, @TargetType Class<T> entityClass) {
		return id == null ? null : entityManager.find(entityClass, id);
	}

	public Long toId(BaseEntity entity) {
		return entity == null ? null : entity.getId();
	}
}
