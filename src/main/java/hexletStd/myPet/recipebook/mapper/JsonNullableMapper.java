package hexletStd.myPet.recipebook.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.openapitools.jackson.nullable.JsonNullable;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface JsonNullableMapper {
	default <T> JsonNullable<T> wrap(T entity) {
        return JsonNullable.of(entity);
    }

    default <T>T unwrap(JsonNullable<T> entity) {
        return entity == null ? null : entity.orElse(null);
    }

    default <T> boolean isPresent(JsonNullable<T> entity) {
        return entity != null && entity.isPresent();
    }
}
