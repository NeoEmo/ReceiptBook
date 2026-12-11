package hexletstd.mypet.receiptbook.mapper;

import hexletstd.mypet.receiptbook.dto.recipe.RecipeIngredientCreateDTO;
import hexletstd.mypet.receiptbook.dto.recipe.RecipeIngredientDTO;
import hexletstd.mypet.receiptbook.model.RecipeIngredient;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(
		uses = {ReferenceMapper.class},
		componentModel = MappingConstants.ComponentModel.SPRING,
		unmappedTargetPolicy = ReportingPolicy.IGNORE,
		nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface RecipeIngredientMapper {
	@Mapping(target = "ingredientId", source = "ingredient.id")
	@Mapping(target = "ingredientName", source = "ingredient.name")
	@Mapping(target = "unitLabel", source = "unit.russianName")
	RecipeIngredientDTO toDTO(RecipeIngredient entity);

	List<RecipeIngredientDTO> toDTOList(List<RecipeIngredient> entities);

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "recipe", ignore = true)
	@Mapping(target = "ingredient", source = "ingredientId")
	RecipeIngredient toEntity(RecipeIngredientCreateDTO dto);

	List<RecipeIngredient> toEntityList(List<RecipeIngredientCreateDTO> dtos);
}
