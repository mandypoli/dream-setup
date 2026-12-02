package catalogo;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import modelo.Computador;
import modelo.Peca;

/**
 * Lê as peças de um arquivo CSV (separado por ';') e aplica os filtros.
 * Cada subclasse sabe criar o seu tipo de peça a partir de uma linha do arquivo.
 *
 * O arquivo é percorrido linha a linha a cada consulta, então nenhuma lista
 * de peças precisa ficar guardada na memória.
 */
public abstract class Catalogo {

    private static final String PASTA_DADOS = "dados/";

    private final String arquivo;

    protected Catalogo(String arquivo) {
        this.arquivo = PASTA_DADOS + arquivo;
    }

    /** Monta a peça a partir dos campos que vêm depois do id. */
    protected abstract Peca criarPeca(String id, Scanner campos);

    /** Peça desta categoria que já está instalada no computador (ou null). */
    public abstract Peca pecaInstalada(Computador pc);

    public abstract String getNomeCategoria();

    /**
     * Mostra as peças que passam em todos os filtros: texto buscado, compatibilidade
     * com a montagem atual e orçamento restante.
     */
    public void listarCompativeis(Computador pc, String busca, int limite) {
        String termo = busca.trim().toLowerCase();
        double precoMaximo = precoMaximo(pc);
        int mostradas = 0;
        int compativeis = 0;
        int incompativeis = 0;
        int foraDoOrcamento = 0;

        try (BufferedReader leitor = abrir()) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                Peca peca = converter(linha);
                if (!peca.getNome().toLowerCase().contains(termo)) {
                    continue;
                }
                if (peca.verificarCompatibilidade(pc) != null) {
                    incompativeis++;
                } else if (peca.getPreco() > precoMaximo) {
                    foraDoOrcamento++;
                } else {
                    compativeis++;
                    if (mostradas < limite) {
                        System.out.println("  " + peca.exibir());
                        mostradas++;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler " + arquivo + ": " + e.getMessage());
            return;
        }

        System.out.printf("%n  %d compatíveis (mostrando %d) | %d descartadas por incompatibilidade",
                compativeis, mostradas, incompativeis);
        if (foraDoOrcamento > 0) {
            System.out.printf(" | %d acima do orçamento", foraDoOrcamento);
        }
        System.out.println();
    }

    /** Procura uma peça pelo id (ex.: CPU0001). Retorna null se não existir. */
    public Peca buscarPorId(String id) {
        String procurado = id.trim().toUpperCase() + ";";
        try (BufferedReader leitor = abrir()) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.startsWith(procurado)) {
                    return converter(linha);
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler " + arquivo + ": " + e.getMessage());
        }
        return null;
    }

    /** Quanto ainda dá para gastar nesta categoria (considera trocar a peça atual). */
    public double precoMaximo(Computador pc) {
        if (pc.getOrcamento() <= 0) {
            return Double.MAX_VALUE;
        }
        Peca atual = pecaInstalada(pc);
        double devolvido = atual == null ? 0 : atual.getPreco();
        return pc.getOrcamento() - pc.getTotal() + devolvido;
    }

    private BufferedReader abrir() throws IOException {
        BufferedReader leitor = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8));
        leitor.readLine(); // pula o cabeçalho
        return leitor;
    }

    private Peca converter(String linha) {
        Scanner campos = new Scanner(linha).useDelimiter(";");
        String id = campos.next();
        return criarPeca(id, campos);
    }

    // Leitura dos campos sem depender do Locale (o CSV usa ponto como separador decimal)
    protected static String texto(Scanner campos) {
        return campos.next();
    }

    protected static int inteiro(Scanner campos) {
        return Integer.parseInt(campos.next().trim());
    }

    protected static double decimal(Scanner campos) {
        return Double.parseDouble(campos.next().trim());
    }
}
