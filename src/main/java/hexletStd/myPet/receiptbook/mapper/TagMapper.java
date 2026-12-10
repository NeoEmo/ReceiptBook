package hexletstd.mypet.receiptbook.mapper;

import hexletstd.mypet.receiptbook.dto.tag.TagCreateDTO;
import hexletstd.mypet.receiptbook.dto.tag.TagDTO;
import hexletstd.mypet.receiptbook.model.Tag;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
		componentModel = MappingConstants.ComponentModel.SPRING,
		unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface TagMapper {
	TagDTO toDTO(Tag tag);

	List<TagDTO> toDTOList(List<Tag> tags);

	@Mapping(target = "id", ignore = true)
	Tag toEntity(TagCreateDTO dto);
}
