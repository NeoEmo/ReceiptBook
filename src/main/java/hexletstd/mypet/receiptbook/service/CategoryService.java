package hexletstd.mypet.receiptbook.service;

import hexletstd.mypet.receiptbook.dto.category.CategoryDTO;
import hexletstd.mypet.receiptbook.mapper.CategoryMapper;
import hexletstd.mypet.receiptbook.repository.CategoryRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CategoryService {
	private final CategoryRepository categoryRepository;
	private final CategoryMapper categoryMapper;

	public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
		this.categoryRepository = categoryRepository;
		this.categoryMapper = categoryMapper;
	}

	public List<CategoryDTO> findAll() {
		return categoryMapper.toDTOList(categoryRepository.findAllByOrderByNameAsc());
	}
}
