package hexletstd.mypet.receiptbook.service;

import hexletstd.mypet.receiptbook.dto.common.PageDTO;
import hexletstd.mypet.receiptbook.dto.recipe.RecipeCreateDTO;
import hexletstd.mypet.receiptbook.dto.recipe.RecipeDTO;
import hexletstd.mypet.receiptbook.dto.recipe.RecipeIngredientCreateDTO;
import hexletstd.mypet.receiptbook.dto.recipe.RecipeParamsDTO;
import hexletstd.mypet.receiptbook.dto.recipe.RecipePatchDTO;
import hexletstd.mypet.receiptbook.dto.recipe.StepCreateDTO;
import hexletstd.mypet.receiptbook.exceptions.BadRequestException;
import hexletstd.mypet.receiptbook.exceptions.ResourceNotFoundException;
import hexletstd.mypet.receiptbook.mapper.RecipeMapper;
import hexletstd.mypet.receiptbook.model.Book;
import hexletstd.mypet.receiptbook.model.Recipe;
import hexletstd.mypet.receiptbook.model.RecipeIngredient;
import hexletstd.mypet.receiptbook.model.User;
import hexletstd.mypet.receiptbook.repository.BookRepository;
import hexletstd.mypet.receiptbook.repository.RecipeRepository;
import hexletstd.mypet.receiptbook.security.BookAccess;
import hexletstd.mypet.receiptbook.specification.RecipeSpecification;
import hexletstd.mypet.receiptbook.util.PageableUtils;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RecipeService {
	private static final Set<String> ALLOWED_SORT_FIELDS =
			Set.of("title", "createdAt", "updatedAt", "time", "calories");
	private final RecipeRepository recipeRepository;
	private final BookRepository bookRepository;
	private final RecipeMapper recipeMapper;
	private final RecipeSpecification recipeSpecification;
	private final BookAccess bookAccess;

	public RecipeService(
			RecipeRepository recipeRepository,
			BookRepository bookRepository,
			RecipeMapper recipeMapper,
			RecipeSpecification recipeSpecification,
			BookAccess bookAccess
	) {
		this.recipeRepository = recipeRepository;
		this.bookRepository = bookRepository;
		this.recipeMapper = recipeMapper;
		this.recipeSpecification = recipeSpecification;
		this.bookAccess = bookAccess;
	}

	public PageDTO<RecipeDTO> findAll(RecipeParamsDTO params, User currentUser) {
		Pageable pageable = PageableUtils.create(
				params.getPage(),
				params.getSize(),
				params.getSort(),
				ALLOWED_SORT_FIELDS,
				"createdAt",
				Sort.Direction.DESC
		);

		Page<Recipe> page = recipeRepository.findAll(recipeSpecification.build(params, currentUser), pageable);
		List<RecipeDTO> items = page.getContent().stream().map(recipeMapper::toDTO).toList();

		return PageDTO.of(items, pageable.getPageNumber() + 1, pageable.getPageSize(), page.getTotalElements());
	}

	public RecipeDTO findById(Long id, User currentUser) {
		Recipe recipe = findEntity(id);
		bookAccess.checkRead(recipe.getBook(), currentUser);
		return recipeMapper.toDTO(recipe);
	}

	@Transactional
	public RecipeDTO create(RecipeCreateDTO dto, User currentUser) {
		validateCreate(dto);
		User author = bookAccess.requireUser(currentUser);
		Book book = findBook(dto.getBookId());
		bookAccess.checkWrite(book, currentUser);

		Recipe recipe = recipeMapper.toEntity(dto);
		recipe.setBook(book);
		recipe.setAuthor(author);

		validateCategory(recipe, dto.getCategoryId());
		validateTags(recipe, dto.getTagIds());
		validateIngredients(recipe);

		Recipe saved = recipeRepository.save(recipe);
		return recipeMapper.toDTO(saved);
	}

	@Transactional
	public RecipeDTO update(Long id, RecipePatchDTO dto, User currentUser) {
		Recipe recipe = findEntity(id);
		bookAccess.checkWrite(recipe.getBook(), currentUser);

		validatePatch(dto);
		recipeMapper.update(dto, recipe);

		if (dto.getCategoryId() != null && dto.getCategoryId().isPresent()) {
			validateCategory(recipe, dto.getCategoryId().get());
		}
		if (dto.getTagIds() != null && dto.getTagIds().isPresent()) {
			validateTags(recipe, dto.getTagIds().get());
		}
		if (dto.getIngredients() != null && dto.getIngredients().isPresent()) {
			validateIngredients(recipe);
		}

		return recipeMapper.toDTO(recipe);
	}

	@Transactional
	public void delete(Long id, User currentUser) {
		Recipe recipe = findEntity(id);
		bookAccess.checkDelete(recipe.getBook(), currentUser);
		recipeRepository.delete(recipe);
	}

	private void validateCreate(RecipeCreateDTO dto) {
		if (dto.getTitle() == null || dto.getTitle().isBlank()) {
			throw new BadRequestException("Recipe title must not be blank");
		}
		if (dto.getCategoryId() == null) {
			throw new BadRequestException("Category is required");
		}
		if (dto.getDifficulty() == null) {
			throw new BadRequestException("Difficulty is required");
		}
		if (dto.getBookId() == null) {
			throw new BadRequestException("Book is required");
		}
		if (dto.getPortions() == null || dto.getPortions() < 1) {
			throw new BadRequestException("Portions must be at least 1");
		}
		if (dto.getCalories() == null || dto.getCalories() < 0) {
			throw new BadRequestException("Calories must not be negative");
		}
		if (dto.getTime() == null || dto.getTime() < 1) {
			throw new BadRequestException("Time must be at least 1");
		}

		validateSteps(dto.getSteps());
		validateIngredientDtos(dto.getIngredients());
	}

	private void validatePatch(RecipePatchDTO dto) {
		if (dto.getTitle() != null && dto.getTitle().isPresent()) {
			String title = dto.getTitle().get();
			if (title == null || title.isBlank()) {
				throw new BadRequestException("Recipe title must not be blank");
			}
		}
		if (dto.getCategoryId() != null
				&& dto.getCategoryId().isPresent()
				&& dto.getCategoryId().get() == null) {
			throw new BadRequestException("Category is required");
		}
		if (dto.getDifficulty() != null
				&& dto.getDifficulty().isPresent()
				&& dto.getDifficulty().get() == null) {
			throw new BadRequestException("Difficulty is required");
		}
		if (dto.getPortions() != null && dto.getPortions().isPresent()) {
			Integer portions = dto.getPortions().get();
			if (portions == null || portions < 1) {
				throw new BadRequestException("Portions must be at least 1");
			}
		}
		if (dto.getCalories() != null && dto.getCalories().isPresent()) {
			Integer calories = dto.getCalories().get();
			if (calories == null || calories < 0) {
				throw new BadRequestException("Calories must not be negative");
			}
		}
		if (dto.getTime() != null && dto.getTime().isPresent()) {
			Integer time = dto.getTime().get();
			if (time == null || time < 1) {
				throw new BadRequestException("Time must be at least 1");
			}
		}

		if (dto.getSteps() != null && dto.getSteps().isPresent()) {
			validateSteps(dto.getSteps().get());
		}
		if (dto.getIngredients() != null && dto.getIngredients().isPresent()) {
			validateIngredientDtos(dto.getIngredients().get());
		}
	}

	private void validateSteps(List<StepCreateDTO> steps) {
		if (steps == null) {
			return;
		}
		for (StepCreateDTO step : steps) {
			if (step == null || step.getDescription() == null || step.getDescription().isBlank()) {
				throw new BadRequestException("Step description must not be blank");
			}
		}
	}

	private void validateIngredientDtos(List<RecipeIngredientCreateDTO> ingredients) {
		if (ingredients == null) {
			return;
		}
		for (RecipeIngredientCreateDTO ingredient : ingredients) {
			if (ingredient == null || ingredient.getIngredientId() == null) {
				throw new BadRequestException("Ingredient id is required");
			}
			if (ingredient.getAmount() == null || ingredient.getAmount() <= 0) {
				throw new BadRequestException("Ingredient amount must be positive");
			}
			if (ingredient.getUnit() == null) {
				throw new BadRequestException("Ingredient unit is required");
			}
		}
	}

	private void validateCategory(Recipe recipe, Long categoryId) {
		if (categoryId == null) {
			throw new BadRequestException("Category is required");
		}
		if (recipe.getCategory() == null) {
			throw new ResourceNotFoundException("Category with id " + categoryId + " not found");
		}
	}

	private void validateTags(Recipe recipe, Set<Long> tagIds) {
		if (tagIds == null || tagIds.isEmpty()) {
			return;
		}
		if (recipe.getTags() == null || recipe.getTags().size() != tagIds.size()) {
			throw new ResourceNotFoundException("One or more tags not found");
		}
	}

	private void validateIngredients(Recipe recipe) {
		if (recipe.getRecipeIngredients() == null) {
			return;
		}
		for (RecipeIngredient ingredient : recipe.getRecipeIngredients()) {
			if (ingredient.getIngredient() == null) {
				throw new ResourceNotFoundException("One or more ingredients not found");
			}
		}
	}

	private Book findBook(Long id) {
		return bookRepository
			.findById(id)
		 .orElseThrow(() -> new ResourceNotFoundException("Book with id " + id + " not found"));
	}

	private Recipe findEntity(Long id) {
		return recipeRepository
			.findById(id)
		 .orElseThrow(() -> new ResourceNotFoundException("Recipe with id " + id + " not found"));
	}
}
