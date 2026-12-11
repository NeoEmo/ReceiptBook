package hexletstd.mypet.receiptbook.mapper;

import hexletstd.mypet.receiptbook.dto.category.CategoryDTO;
import hexletstd.mypet.receiptbook.model.Category;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
		componentModel = MappingConstants.ComponentModel.SPRING,
		unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface CategoryMapper {
	CategoryDTO toDTO(Category category);

	List<CategoryDTO> toDTOList(List<Category> categories);
}
