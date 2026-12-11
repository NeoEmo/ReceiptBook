package hexletstd.mypet.receiptbook.mapper;

import hexletstd.mypet.receiptbook.dto.recipe.StepCreateDTO;
import hexletstd.mypet.receiptbook.dto.recipe.StepDTO;
import hexletstd.mypet.receiptbook.model.Step;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
		componentModel = MappingConstants.ComponentModel.SPRING,
		unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface StepMapper {
	StepDTO toDTO(Step step);

	List<StepDTO> toDTOList(List<Step> steps);

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "stepNumber", ignore = true)
	@Mapping(target = "recipe", ignore = true)
	Step toEntity(StepCreateDTO dto);

	List<Step> toEntityList(List<StepCreateDTO> dtos);
}
