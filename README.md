# Atividade de Teste Caixa Branca — Cenário 2 (Estoque por Arquivo CSV)

Nome Aluno: Arthur Santos de Oliveira RA: 250786
Professor: Daniel Ohata

## 1. Introdução e Identificação do Cenário
Este relatório técnico apresenta a análise estática, a modelagem de fluxo de controle, o cálculo de complexidade ciclomática, o planejamento/execução de testes e a comparação entre o código legado (`original/EstoqueArquivo.java`) e a versão refatorada (`revisado/EstoqueArquivo.java`) referente ao **Cenário 2 — Estoque por arquivo CSV**.

## 2. Instruções de Execução
1. Compile os arquivos Java a partir da raiz do repositório:
   ```bash
   javac -d out original/EstoqueArquivo.java revisado/EstoqueArquivo.java testes/ExecucaoTestes.java
   ```
2. Execute a suíte repetível de testes:
   ```bash
   java -cp out ExecucaoTestes
   ```

## 3. Análise Estática
A inspeção estática foi realizada sobre `original/EstoqueArquivo.java` e registrada na aba `CAIXA BRANCO (ESTÁTICO)` de `PLANO_DE_TESTE.xlsx`. Os principais problemas envolvem exceções `IOException` ignoradas em `catch`, falta de fechamento de streams (`BufferedReader`, `FileReader`, `FileWriter`), ausência de validação de parâmetros (`codigo` nulo/vazio, `quantidade <= 0`) e leitura de linhas CSV sem verificação de colunas ou conversão numérica segura.

## 4. Grafos de Fluxo de Controle e Convenções
Foram elaborados grafos para os dois métodos principais (`consultarQuantidade` e `registrarSaida`), enquanto `getUltimaMovimentacao` é um método *getter* simples. As fontes PlantUML estão em `diagramas/`:
- `diagramas/grafo-consultar-quantidade.puml`
- `diagramas/grafo-registrar-saida.puml`

Convenções adotadas: nós (`N`) representam instruções/decisões/pontos de retorno; arestas (`E`) representam desvios de controle, iterações, `break` e desvios excepcionais relevantes de `IOException`; `P = 1` para cada componente conexo.

## 5. Cálculo de V(G) por Método
- **`consultarQuantidade(String codigo)`**: `N = 10`, `E = 13`, `P = 1` -> `V(G) = E - N + 2P = 13 - 10 + 2(1) = 5` (verificação por pontos de decisão/desvio modelados: `4 + 1 = 5`).
- **`registrarSaida(String codigo, int quantidade)`**: `N = 8`, `E = 10`, `P = 1` -> `V(G) = E - N + 2P = 10 - 8 + 2(1) = 4` (verificação por decisões/desvios relevantes: `3 + 1 = 4`).

## 6. Caminhos Básicos Independentes
- **Consultar quantidade (`V(G) = 5`)**: (1) falha/ausência ao abrir CSV; (2) laço sem correspondência / arquivo vazio; (3) correspondência com `break`; (4) falha de `IOException` durante leitura; (5) múltiplas iterações antes de encontrar/encerrar.
- **Registrar saída (`V(G) = 4`)**: (1) `quantidade > disponivel` (saldo insuficiente); (2) `quantidade <= disponivel` com gravação bem-sucedida; (3) `quantidade <= disponivel` com `IOException` na escrita; (4) condição de borda `quantidade == disponivel`.

## 7. Matriz de Casos de Teste e Resultados
Os casos de teste cobrem cenários normais, limites, entradas inválidas e condições de erro, com evidências registradas em `evidencias/execucao-testes.txt` (CT01 a CT09b executados e aprovados na versão revisada).

## 8. Correções Implementadas e Comparação Antes/Depois
- **Tratamento de exceções e confiabilidade**: blocos `catch` vazios foram substituídos por logs diagnósticos explícitos em `System.err` e retorno seguro.
- **Recursos externos**: adoção de `try-with-resources` com `StandardCharsets.UTF_8` garante o fechamento automático de leitores e escritores.
- **Validação e bordas**: rejeição de `codigo` nulo/em branco, linhas vazias/malformadas e `quantidade <= 0` em `registrarSaida`.
- **Complexidade ciclomática**: o aumento de `V(G)` na versão revisada é justificado pela inclusão de guardas de validação e tratamento explícito de erros, elevando a segurança e a confiabilidade.

## 9. Limitações
- Falhas transitórias de sistema de arquivos no meio de uma escrita/leitura são difíceis de reproduzir de forma determinística sem abstração de I/O ou mocks.
- O arquivo `movimentacoes.txt` registra saídas em modo *append* sem atualizar o saldo diretamente dentro de `estoque.csv` na lógica-base.

## 10. Conclusão e Referências
A análise estrutural e a refatoração tornaram o componente mais seguro, rastreável e testável sem alterar os contratos essenciais da classe.
- Material da disciplina de Teste de Software / Análise Caixa Branca.
- Documentação oficial Java SE (`java.io`, `java.nio.charset.StandardCharsets`).
- SOMMERVILLE, I. Engenharia de Software. 10ª ed. Pearson, 2019.
