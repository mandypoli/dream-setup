package modelo;

public class Processador extends Peca {

    private final int nucleos;
    private final double clockBase;
    private final double clockBoost;
    private final String soquete;
    private final int tdp;
    private final boolean videoIntegrado;

    public Processador(String id, String nome, double preco, int nucleos, double clockBase,
                       double clockBoost, String soquete, int tdp, boolean videoIntegrado) {
        super(id, nome, preco);
        this.nucleos = nucleos;
        this.clockBase = clockBase;
        this.clockBoost = clockBoost;
        this.soquete = soquete;
        this.tdp = tdp;
        this.videoIntegrado = videoIntegrado;
    }

    public String getSoquete() {
        return soquete;
    }

    public int getTdp() {
        return tdp;
    }

    public boolean temVideoIntegrado() {
        return videoIntegrado;
    }

    @Override
    public String getCategoria() {
        return "Processador";
    }

    @Override
    public String getDetalhes() {
        return String.format("%s | %d núcleos | %.1f-%.1f GHz | %d W | %s", soquete, nucleos,
                clockBase, clockBoost, tdp, videoIntegrado ? "vídeo integrado" : "SEM vídeo integrado");
    }

    @Override
    public String verificarCompatibilidade(Computador pc) {
        if (pc.getPlacaMae() != null) {
            String motivo = pc.getPlacaMae().motivoRecusaProcessador(this);
            if (motivo != null) {
                return motivo;
            }
        }
        if (pc.getFonte() != null) {
            return pc.getFonte().motivoRecusaConsumo(Computador.potenciaRecomendada(this, pc.getPlacaDeVideo()));
        }
        return null;
    }

    @Override
    public void instalarEm(Computador pc) {
        pc.setProcessador(this);
    }

    @Override
    public void removerDe(Computador pc) {
        pc.setProcessador(null);
    }
}
