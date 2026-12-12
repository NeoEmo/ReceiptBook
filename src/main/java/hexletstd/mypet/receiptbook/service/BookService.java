package hexletstd.mypet.receiptbook.service;

import hexletstd.mypet.receiptbook.dto.book.BookCreateDTO;
import hexletstd.mypet.receiptbook.dto.book.BookDTO;
import hexletstd.mypet.receiptbook.dto.book.BookParamsDTO;
import hexletstd.mypet.receiptbook.dto.book.BookPatchDTO;
import hexletstd.mypet.receiptbook.dto.common.PageDTO;
import hexletstd.mypet.receiptbook.exceptions.BadRequestException;
import hexletstd.mypet.receiptbook.exceptions.ResourceNotFoundException;
import hexletstd.mypet.receiptbook.mapper.BookMapper;
import hexletstd.mypet.receiptbook.model.Book;
import hexletstd.mypet.receiptbook.model.User;
import hexletstd.mypet.receiptbook.repository.BookRepository;
import hexletstd.mypet.receiptbook.repository.RecipeRepository;
import hexletstd.mypet.receiptbook.security.BookAccess;
import hexletstd.mypet.receiptbook.specification.BookSpecification;
import hexletstd.mypet.receiptbook.util.PageableUtils;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookService {
	private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("title", "createdAt", "updatedAt");
	private final BookRepository bookRepository;
	private final RecipeRepository recipeRepository;
	private final BookMapper bookMapper;
	private final BookSpecification bookSpecification;
	private final BookAccess bookAccess;

	public BookService(
			BookRepository bookRepository,
			RecipeRepository recipeRepository,
			BookMapper bookMapper,
			BookSpecification bookSpecification,
			BookAccess bookAccess
	) {
		this.bookRepository = bookRepository;
		this.recipeRepository = recipeRepository;
		this.bookMapper = bookMapper;
		this.bookSpecification = bookSpecification;
		this.bookAccess = bookAccess;
	}

	public PageDTO<BookDTO> findAll(BookParamsDTO params, User currentUser) {
		Pageable pageable = PageableUtils.create(
				params.getPage(),
				params.getSize(),
				params.getSort(),
				ALLOWED_SORT_FIELDS,
				"createdAt",
				Sort.Direction.DESC
		);

		Page<Book> page = bookRepository.findAll(bookSpecification.build(params, currentUser), pageable);
		List<Book> books = page.getContent();
		Map<Long, Long> recipeCounts = books.isEmpty()
				? Map.of()
				: recipeRepository
			.countByBookIds(books.stream().map(Book::getId).toList())
		 .stream()
		 .collect(Collectors.toMap(
				 RecipeRepository.BookRecipeCount::getBookId,
				 RecipeRepository.BookRecipeCount::getRecipeCount
		 ));
		List<BookDTO> items = books
			.stream()
		 .map(book -> bookMapper.toDTO(book, recipeCounts.getOrDefault(book.getId(), 0L)))
		 .toList();

		return PageDTO.of(items, pageable.getPageNumber() + 1, pageable.getPageSize(), page.getTotalElements());
	}

	public BookDTO findById(Long id, User currentUser) {
		Book book = findEntity(id);
		bookAccess.checkRead(book, currentUser);
		return toDto(book);
	}

	@Transactional
	public BookDTO create(BookCreateDTO dto, User currentUser) {
		validateCreate(dto);
		User author = bookAccess.requireUser(currentUser);

		Book book = bookMapper.toEntity(dto);
		book.setAuthor(author);
		validateTags(book, dto.getTagIds());

		Book saved = bookRepository.save(book);
		return bookMapper.toDTO(saved, 0);
	}

	@Transactional
	public BookDTO update(Long id, BookPatchDTO dto, User currentUser) {
		Book book = findEntity(id);
		bookAccess.checkWrite(book, currentUser);
		validatePatch(dto);

		bookMapper.update(dto, book);
		if (dto.getTagIds() != null && dto.getTagIds().isPresent()) {
			validateTags(book, dto.getTagIds().get());
		}
		return toDto(book);
	}

	@Transactional
	public void delete(Long id, User currentUser) {
		Book book = findEntity(id);
		bookAccess.checkDelete(book, currentUser);
		bookRepository.delete(book);
	}

	private BookDTO toDto(Book book) {
		return bookMapper.toDTO(book, recipeRepository.countByBookId(book.getId()));
	}

	private void validateCreate(BookCreateDTO dto) {
		if (dto.getTitle() == null || dto.getTitle().isBlank()) {
			throw new BadRequestException("Book title must not be blank");
		}
	}

	private void validatePatch(BookPatchDTO dto) {
		if (dto.getTitle() != null && dto.getTitle().isPresent()) {
			String title = dto.getTitle().get();
			if (title == null || title.isBlank()) {
				throw new BadRequestException("Book title must not be blank");
			}
		}
		if (dto.getVisibility() != null
				&& dto.getVisibility().isPresent()
				&& dto.getVisibility().get() == null) {
			throw new BadRequestException("Visibility is required");
		}
	}

	private void validateTags(Book book, Set<Long> tagIds) {
		if (tagIds == null || tagIds.isEmpty()) {
			return;
		}
		if (book.getTags() == null || book.getTags().size() != tagIds.size()) {
			throw new ResourceNotFoundException("One or more tags not found");
		}
	}

	private Book findEntity(Long id) {
		return bookRepository
			.findById(id)
		 .orElseThrow(() -> new ResourceNotFoundException("Book with id " + id + " not found"));
	}
}
