package hexletStd.myPet.recipebook.mapper;

import hexletStd.myPet.recipebook.model.BaseEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.mapstruct.TargetType;
import org.springframework.stereotype.Component;

@Component
public class ReferenceMapper {
	@PersistenceContext
	private EntityManager entityManager;

	public <T extends BaseEntity> T toEntity(Long id, @TargetType Class<T> entityClass) {
		return id == null ? null : entityManager.getReference(entityClass, id);
	}

	public Long toId(BaseEntity entity) {
		return entity == null ? null : entity.getId();
	}
}
