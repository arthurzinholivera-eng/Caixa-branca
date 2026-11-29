import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Programa de testes repetível (sem dependência externa) para validar EstoqueArquivo revisado
 * e reproduzir comportamentos problemáticos do código original.
 */
public class ExecucaoTestes {
    private static int falhas = 0;

    public static void main(String[] args) throws IOException {
        Path tempDir = Files.createTempDirectory("caixa-branca-cenario2-");
        Path estoque = tempDir.resolve("estoque.csv");
        Path movimentacoes = tempDir.resolve("movimentacoes.txt");

        Files.writeString(estoque, "P01;15\nP02;5\n", StandardCharsets.UTF_8);

        revisado.EstoqueArquivo repo = new revisado.EstoqueArquivo(
                estoque.toString(), movimentacoes.toString());

        // CT01: código existente
        assertEquals(15, repo.consultarQuantidade("P01"), "CT01 - consultarQuantidade existente");

        // CT02: código inexistente
        assertEquals(0, repo.consultarQuantidade("INEXIST"), "CT02 - consultarQuantidade inexistente");

        // CT04: código vazio ou nulo
        assertEquals(0, repo.consultarQuantidade(""), "CT04a - consultarQuantidade vazio");
        assertEquals(0, repo.consultarQuantidade(null), "CT04b - consultarQuantidade nulo");

        // CT06: saída válida
        assertTrue(repo.registrarSaida("P01", 4), "CT06 - registrarSaida válida");
        assertEquals("P01", repo.getUltimaMovimentacao(), "CT06 - ultimaMovimentacao atualizada");

        // CT07: saída no limite exato (saldo restante de P01 após saída de 4 é 11; testando P02 com 5)
        assertTrue(repo.registrarSaida("P02", 5), "CT07 - registrarSaida limite exato");

        // CT08: saldo insuficiente
        assertFalse(repo.registrarSaida("P02", 10), "CT08 - registrarSaida saldo insuficiente");

        // CT09: quantidade negativa/zero rejeitada na versão revisada
        assertFalse(repo.registrarSaida("P01", -3), "CT09 - registrarSaida quantidade negativa rejeitada");
        assertFalse(repo.registrarSaida("P01", 0), "CT09b - registrarSaida quantidade zero rejeitada");

        // CT03: arquivo inexistente
        revisado.EstoqueArquivo repoAusente = new revisado.EstoqueArquivo(
                tempDir.resolve("nao-existe.csv").toString(), movimentacoes.toString());
        assertEquals(0, repoAusente.consultarQuantidade("P01"), "CT03 - arquivo ausente retorna 0 com log");

        if (falhas > 0) {
            System.exit(1);
        }
        System.out.println("TODOS OS TESTES REPETÍVEIS PASSARAM.");
    }

    private static void assertEquals(Object esperado, Object obtido, String nome) {
        if (!esperado.equals(obtido)) {
            falhas++;
            System.out.println("[FALHOU] " + nome + " | esperado=" + esperado + " obtido=" + obtido);
        } else {
            System.out.println("[PASSOU] " + nome + " | valor=" + obtido);
        }
    }

    private static void assertTrue(boolean cond, String nome) {
        assertEquals(true, cond, nome);
    }

    private static void assertFalse(boolean cond, String nome) {
        assertEquals(false, cond, nome);
    }
}
