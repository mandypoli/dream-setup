package modelo;

public class FonteAlimentacao extends Peca {

    private final int potenciaW;
    private final String eficiencia;
    private final String modular;

    public FonteAlimentacao(String id, String nome, double preco, int potenciaW, String eficiencia,
                            String modular) {
        super(id, nome, preco);
        this.potenciaW = potenciaW;
        this.eficiencia = eficiencia;
        this.modular = modular;
    }

    public int getPotenciaW() {
        return potenciaW;
    }

    /** Regra 6: a fonte precisa atender à potência recomendada para o conjunto. */
    public String motivoRecusaConsumo(int potenciaRecomendada) {
        if (potenciaW < potenciaRecomendada) {
            return "fonte de " + potenciaW + " W, o conjunto pede no mínimo " + potenciaRecomendada + " W";
        }
        return null;
    }

    @Override
    public String getCategoria() {
        return "Fonte";
    }

    @Override
    public String getDetalhes() {
        return String.format("%d W | %s | modular: %s", potenciaW, eficiencia, modular);
    }

    @Override
    public String verificarCompatibilidade(Computador pc) {
        return motivoRecusaConsumo(Computador.potenciaRecomendada(pc.getProcessador(), pc.getPlacaDeVideo()));
    }

    @Override
    public void instalarEm(Computador pc) {
        pc.setFonte(this);
    }

    @Override
    public void removerDe(Computador pc) {
        pc.setFonte(null);
    }
}
