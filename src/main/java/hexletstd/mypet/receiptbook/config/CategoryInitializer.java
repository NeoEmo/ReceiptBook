package hexletstd.mypet.receiptbook.config;

import hexletstd.mypet.receiptbook.model.Category;
import hexletstd.mypet.receiptbook.repository.CategoryRepository;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class CategoryInitializer implements ApplicationRunner {
	private static final List<String> DEFAULT_CATEGORIES =
			List.of("Салаты", "Супы", "Основные блюда", "Десерты", "Напитки", "Выпечка");
	private final CategoryRepository categoryRepository;

	public CategoryInitializer(CategoryRepository categoryRepository) {
		this.categoryRepository = categoryRepository;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (categoryRepository.count() > 0) {
			return;
		}

		List<Category> categories = DEFAULT_CATEGORIES.stream().map(name -> {
			Category category = new Category();
			category.setName(name);
			return category;
		}).toList();
		categoryRepository.saveAll(categories);
	}
}
