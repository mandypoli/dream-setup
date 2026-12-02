package modelo;

/**
 * Superclasse abstrata de todas as peças.
 * Guarda o que é comum (id, nome, preço) e obriga cada tipo de peça
 * a implementar suas próprias regras (polimorfismo).
 */
public abstract class Peca {

    private final String id;
    private final String nome;
    private final double preco;

    protected Peca(String id, String nome, double preco) {
        this.id = id;
        this.nome = nome;
        this.preco = preco;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public double getPreco() {
        return preco;
    }

    /** Nome da categoria, ex.: "Processador". */
    public abstract String getCategoria();

    /** Atributos específicos de cada tipo de peça (núcleos, GB, watts...). */
    public abstract String getDetalhes();

    /**
     * Verifica se esta peça é compatível com as peças já instaladas no computador.
     * @return null se for compatível; caso contrário, o motivo da incompatibilidade.
     */
    public abstract String verificarCompatibilidade(Computador pc);

    /** Coloca esta peça no slot correto do computador. */
    public abstract void instalarEm(Computador pc);

    /** Retira esta peça do slot correspondente do computador. */
    public abstract void removerDe(Computador pc);

    /** Linha padrão de exibição; o trecho variável vem de getDetalhes(). */
    public String exibir() {
        return String.format("%-9s %-48s US$ %8.2f | %s", id, encurtar(nome, 48), preco, getDetalhes());
    }

    private static String encurtar(String texto, int max) {
        return texto.length() <= max ? texto : texto.substring(0, max - 3) + "...";
    }
}
