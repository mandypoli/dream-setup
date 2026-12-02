package modelo;

public class Armazenamento extends Peca {

    private final int capacidadeGB;
    private final String tipo;       // SSD ou HDD
    private final String formato;    // 2.5, 3.5 ou M.2-2280
    private final String interfaceConexao;

    public Armazenamento(String id, String nome, double preco, int capacidadeGB, String tipo,
                         String formato, String interfaceConexao) {
        super(id, nome, preco);
        this.capacidadeGB = capacidadeGB;
        this.tipo = tipo;
        this.formato = formato;
        this.interfaceConexao = interfaceConexao;
    }

    public boolean precisaBaia35() {
        return formato.equals("3.5");
    }

    @Override
    public String getCategoria() {
        return "Armazenamento";
    }

    @Override
    public String getDetalhes() {
        String capacidade = capacidadeGB >= 1000 ? (capacidadeGB / 1000) + " TB" : capacidadeGB + " GB";
        return String.format("%s %s | %s | %s", tipo, capacidade, formato, interfaceConexao);
    }

    @Override
    public String verificarCompatibilidade(Computador pc) {
        if (pc.getGabinete() != null) {
            return pc.getGabinete().motivoRecusaArmazenamento(this);
        }
        return null;
    }

    @Override
    public void instalarEm(Computador pc) {
        pc.setArmazenamento(this);
    }

    @Override
    public void removerDe(Computador pc) {
        pc.setArmazenamento(null);
    }
}
