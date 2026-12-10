package hexletstd.mypet.receiptbook.service;

import hexletstd.mypet.receiptbook.dto.ingredient.IngredientCreateDTO;
import hexletstd.mypet.receiptbook.dto.ingredient.IngredientDTO;
import hexletstd.mypet.receiptbook.exceptions.BadRequestException;
import hexletstd.mypet.receiptbook.exceptions.ResourceAlreadyExistsException;
import hexletstd.mypet.receiptbook.mapper.IngredientMapper;
import hexletstd.mypet.receiptbook.model.Ingredient;
import hexletstd.mypet.receiptbook.repository.IngredientRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class IngredientService {
	private static final int MAX_LIMIT = 50;
	private final IngredientRepository ingredientRepository;
	private final IngredientMapper ingredientMapper;

	public IngredientService(IngredientRepository ingredientRepository, IngredientMapper ingredientMapper) {
		this.ingredientRepository = ingredientRepository;
		this.ingredientMapper = ingredientMapper;
	}

	public List<IngredientDTO> search(String q, int limit) {
		Pageable pageable = PageRequest.of(0, safeLimit(limit), Sort.by(Sort.Direction.ASC, "name"));
		if (q == null || q.isBlank()) {
			return ingredientMapper.toDTOList(ingredientRepository.findAll(pageable).getContent());
		}
		return ingredientMapper.toDTOList(ingredientRepository.findByNameContainingIgnoreCase(
				q.trim(),
				pageable
		));
	}

	@Transactional
	public IngredientDTO create(IngredientCreateDTO dto) {
		String name = dto.getName() == null ? null : dto.getName().trim();
		if (name == null || name.isBlank()) {
			throw new BadRequestException("Ingredient name must not be blank");
		}
		if (ingredientRepository.existsByNameIgnoreCase(name)) {
			throw new ResourceAlreadyExistsException("Ingredient with name \"" + name + "\" already exists");
		}

		Ingredient ingredient = ingredientMapper.toEntity(dto);
		ingredient.setName(name);
		return ingredientMapper.toDTO(ingredientRepository.save(ingredient));
	}

	private int safeLimit(int limit) {
		return Math.min(Math.max(limit, 1), MAX_LIMIT);
	}
}
