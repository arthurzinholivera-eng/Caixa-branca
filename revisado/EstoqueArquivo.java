import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Versão revisada da classe EstoqueArquivo (Cenário 2 - Estoque por arquivo CSV).
 * Corrige vazamento de recursos, tratamento silencioso de exceções e validação de entradas.
 */
public class EstoqueArquivo {
    private final String caminhoEstoque;
    private final String caminhoMovimentacoes;
    private String ultimaMovimentacao = "";

    public EstoqueArquivo() {
        this("estoque.csv", "movimentacoes.txt");
    }

    public EstoqueArquivo(String caminhoEstoque, String caminhoMovimentacoes) {
        this.caminhoEstoque = Objects.requireNonNull(caminhoEstoque, "Caminho do estoque não pode ser nulo");
        this.caminhoMovimentacoes = Objects.requireNonNull(caminhoMovimentacoes, "Caminho de movimentações não pode ser nulo");
    }

    public int consultarQuantidade(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return 0;
        }

        int quantidade = 0;
        try (BufferedReader leitor = new BufferedReader(
                new FileReader(caminhoEstoque, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] colunas = linha.split(";", -1);
                if (colunas.length >= 2 && colunas[0].trim().equals(codigo.trim())) {
                    quantidade = Integer.parseInt(colunas[1].trim());
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("[ERRO] Falha ao ler '" + caminhoEstoque + "': " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("[ERRO] Quantidade inválida em '" + caminhoEstoque + "' para código '" + codigo + "': " + e.getMessage());
        }
        return quantidade;
    }

    public boolean registrarSaida(String codigo, int quantidade) {
        if (codigo == null || codigo.isBlank() || quantidade <= 0) {
            return false;
        }

        int disponivel = consultarQuantidade(codigo);
        if (quantidade > disponivel) {
            return false;
        }

        try (BufferedWriter escrita = new BufferedWriter(
                new FileWriter(caminhoMovimentacoes, StandardCharsets.UTF_8, true))) {
            escrita.write(codigo.trim() + ";" + quantidade + System.lineSeparator());
            ultimaMovimentacao = codigo.trim();
            return true;
        } catch (IOException e) {
            System.err.println("[ERRO] Falha ao gravar em '" + caminhoMovimentacoes + "': " + e.getMessage());
            return false;
        }
    }

    public String getUltimaMovimentacao() {
        return ultimaMovimentacao;
    }
}
