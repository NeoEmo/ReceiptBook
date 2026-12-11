package hexletstd.mypet.receiptbook.service;

import hexletstd.mypet.receiptbook.dto.tag.TagCreateDTO;
import hexletstd.mypet.receiptbook.dto.tag.TagDTO;
import hexletstd.mypet.receiptbook.exceptions.BadRequestException;
import hexletstd.mypet.receiptbook.exceptions.ResourceAlreadyExistsException;
import hexletstd.mypet.receiptbook.exceptions.ResourceNotFoundException;
import hexletstd.mypet.receiptbook.mapper.TagMapper;
import hexletstd.mypet.receiptbook.model.Tag;
import hexletstd.mypet.receiptbook.repository.TagRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TagService {
	private static final int MAX_LIMIT = 50;
	private final TagRepository tagRepository;
	private final TagMapper tagMapper;

	public TagService(TagRepository tagRepository, TagMapper tagMapper) {
		this.tagRepository = tagRepository;
		this.tagMapper = tagMapper;
	}

	public List<TagDTO> search(String q, int limit) {
		Pageable pageable = PageRequest.of(0, safeLimit(limit), Sort.by(Sort.Direction.ASC, "title"));
		if (q == null || q.isBlank()) {
			return tagMapper.toDTOList(tagRepository.findAll(pageable).getContent());
		}
		return tagMapper.toDTOList(tagRepository.findByTitleContainingIgnoreCase(q.trim(), pageable));
	}

	/**
	 * Возвращает тег по идентификатору.
	 *
	 * @param id идентификатор тега
	 * @return DTO тега
	 * @throws hexletstd.mypet.receiptbook.exceptions.ResourceNotFoundException если тег не найден
	 */
	public TagDTO findById(Long id) {
		return tagMapper.toDTO(tagRepository
			.findById(id)
		 .orElseThrow(() -> new ResourceNotFoundException("Tag with id " + id + " not found"))
		);
	}

	@Transactional
	public TagDTO create(TagCreateDTO dto) {
		String title = dto.getTitle() == null ? null : dto.getTitle().trim();
		if (title == null || title.isBlank()) {
			throw new BadRequestException("Tag title must not be blank");
		}
		if (tagRepository.existsByTitleIgnoreCase(title)) {
			throw new ResourceAlreadyExistsException("Tag with title \"" + title + "\" already exists");
		}

		Tag tag = tagMapper.toEntity(dto);
		tag.setTitle(title);
		return tagMapper.toDTO(tagRepository.save(tag));
	}

	private int safeLimit(int limit) {
		return Math.min(Math.max(limit, 1), MAX_LIMIT);
	}
}
