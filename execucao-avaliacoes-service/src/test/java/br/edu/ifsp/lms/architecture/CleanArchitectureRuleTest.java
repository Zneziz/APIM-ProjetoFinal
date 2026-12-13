package br.edu.ifsp.lms.architecture;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class CleanArchitectureRuleTest {

    private static final Path EXECUCAO_ROOT = Paths.get("src/main/java/br/edu/ifsp/lms/execucao");

    @Test
    void execucaoDomainEApplicationNaoDevemImportarSpringOuJpa() throws IOException {
        List<String> violacoes = new ArrayList<>();

        try (Stream<Path> files = Files.walk(EXECUCAO_ROOT)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                String normalized = file.toString().replace('\\', '/');
                if (!normalized.contains("/execucao/domain/") && !normalized.contains("/execucao/application/")) {
                    continue;
                }
                for (String line : Files.readAllLines(file)) {
                    String trimmed = line.trim();
                    if (trimmed.startsWith("import org.springframework.")
                            || trimmed.startsWith("import jakarta.persistence.")
                            || trimmed.startsWith("import javax.persistence.")) {
                        violacoes.add(normalized + " -> " + trimmed);
                    }
                }
            }
        }

        assertThat(violacoes).isEmpty();
    }
}
