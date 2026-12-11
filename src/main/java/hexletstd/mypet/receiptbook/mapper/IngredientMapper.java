package hexletstd.mypet.receiptbook.mapper;

import hexletstd.mypet.receiptbook.dto.ingredient.IngredientCreateDTO;
import hexletstd.mypet.receiptbook.dto.ingredient.IngredientDTO;
import hexletstd.mypet.receiptbook.model.Ingredient;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
		componentModel = MappingConstants.ComponentModel.SPRING,
		unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface IngredientMapper {
	IngredientDTO toDTO(Ingredient ingredient);

	List<IngredientDTO> toDTOList(List<Ingredient> ingredients);

	@Mapping(target = "id", ignore = true)
	Ingredient toEntity(IngredientCreateDTO dto);
}
