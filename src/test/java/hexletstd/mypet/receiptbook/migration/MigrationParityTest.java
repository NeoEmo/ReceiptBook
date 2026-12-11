package hexletstd.mypet.receiptbook.migration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Проверяет, что наборы миграций H2 и PostgreSQL не расходятся по версиям.
 */
class MigrationParityTest {
	private static final Path MIGRATIONS = Path.of("src/main/resources/db/migration");

	/**
	 * Сравнивает имена файлов миграций в каталогах обеих СУБД.
	 *
	 * @throws IOException если каталоги миграций недоступны
	 */
	@Test
	void bothVendorsHaveSameMigrationVersions() throws IOException {
		Set<String> h2 = migrationFiles("h2");
		Set<String> postgresql = migrationFiles("postgresql");

		Assertions.assertFalse(h2.isEmpty(), "H2 migrations must not be empty");
		Assertions.assertEquals(h2, postgresql, "H2 and PostgreSQL migrations must have the same versions");
	}

	private Set<String> migrationFiles(String vendor) throws IOException {
		try (var files = Files.list(MIGRATIONS.resolve(vendor))) {
			return files
				.map(path -> path.getFileName().toString())
			 .collect(Collectors.toCollection(TreeSet::new));
		}
	}
}
