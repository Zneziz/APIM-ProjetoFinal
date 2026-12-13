package br.edu.ifsp.lms.architecture;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class ModuleBoundaryArchitectureTest {

    private static final Path SOURCE_ROOT = Paths.get("src/main/java/br/edu/ifsp/lms");
    private static final Set<String> MODULES = Set.of(
            "gestaoacademica", "curadoria", "execucao", "correcao", "analytics"
    );

    @Test
    void monolitoNaoDeveMaisConterImplementacaoLocalDoModuloExecucao() {
        Path execucaoRoot = SOURCE_ROOT.resolve("execucao");
        assertThat(Files.exists(execucaoRoot.resolve("api/ExecucaoAvaliacaoPort.java"))).isTrue();
        assertThat(Files.exists(execucaoRoot.resolve("infrastructure/client/ExecucaoAvaliacaoHttpClient.java"))).isTrue();
        assertThat(Files.exists(execucaoRoot.resolve("domain"))).isFalse();
        assertThat(Files.exists(execucaoRoot.resolve("application"))).isFalse();
        assertThat(Files.exists(execucaoRoot.resolve("infrastructure/persistence"))).isFalse();
        assertThat(Files.exists(execucaoRoot.resolve("infrastructure/web"))).isFalse();
        assertThat(Files.exists(execucaoRoot.resolve("infrastructure/api"))).isFalse();
    }

    @Test
    void modulosDevemComunicarSeApenasPeloPacoteApi() throws IOException {
        List<String> violacoes = new ArrayList<>();

        try (Stream<Path> files = Files.walk(SOURCE_ROOT)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                String rel = SOURCE_ROOT.relativize(file).toString().replace('\\', '/');
                int slash = rel.indexOf('/');
                if (slash < 0) {
                    continue;
                }
                String moduloAtual = rel.substring(0, slash);
                if (!MODULES.contains(moduloAtual) && !"config".equals(moduloAtual)) {
                    continue;
                }

                for (String line : Files.readAllLines(file)) {
                    String trimmed = line.trim();
                    if (!trimmed.startsWith("import br.edu.ifsp.lms.")) {
                        continue;
                    }
                    String rest = trimmed.substring("import br.edu.ifsp.lms.".length());
                    int dot = rest.indexOf('.');
                    if (dot < 0) {
                        continue;
                    }
                    String moduloAlvo = rest.substring(0, dot);
                    if (!MODULES.contains(moduloAlvo) || moduloAlvo.equals(moduloAtual)) {
                        continue;
                    }
                    String subpacote = rest.substring(dot + 1);
                    if ("config".equals(moduloAtual) || !subpacote.startsWith("api.")) {
                        violacoes.add(rel + " importa indevidamente: " + trimmed);
                    }
                }
            }
        }

        assertThat(violacoes).isEmpty();
    }
}
