package modelo;

public class PlacaDeVideo extends Peca {

    private final String chipset;
    private final int memoriaGB;
    private final int consumoW;

    public PlacaDeVideo(String id, String nome, double preco, String chipset, int memoriaGB, int consumoW) {
        super(id, nome, preco);
        this.chipset = chipset;
        this.memoriaGB = memoriaGB;
        this.consumoW = consumoW;
    }

    public int getConsumoW() {
        return consumoW;
    }

    @Override
    public String getCategoria() {
        return "Placa de vídeo";
    }

    @Override
    public String getDetalhes() {
        return String.format("%d GB | consumo %d W", memoriaGB, consumoW);
    }

    @Override
    public String verificarCompatibilidade(Computador pc) {
        if (pc.getFonte() != null) {
            return pc.getFonte().motivoRecusaConsumo(Computador.potenciaRecomendada(pc.getProcessador(), this));
        }
        return null;
    }

    @Override
    public void instalarEm(Computador pc) {
        pc.setPlacaDeVideo(this);
    }

    @Override
    public void removerDe(Computador pc) {
        pc.setPlacaDeVideo(null);
    }
}
