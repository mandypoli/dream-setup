package modelo;

public class Gabinete extends Peca {

    private final String tipo;
    private final String maiorPlacaSuportada; // ATX, MicroATX ou MiniITX
    private final int baias35;

    public Gabinete(String id, String nome, double preco, String tipo, String maiorPlacaSuportada, int baias35) {
        super(id, nome, preco);
        this.tipo = tipo;
        this.maiorPlacaSuportada = maiorPlacaSuportada;
        this.baias35 = baias35;
    }

    /** Regra 5: o gabinete comporta a placa-mãe se ela for do mesmo tamanho ou menor. */
    public String motivoRecusaPlaca(PlacaMae placa) {
        if (tamanho(placa.getFormato()) > tamanho(maiorPlacaSuportada)) {
            return "placa-mãe " + placa.getFormato() + " não cabe em gabinete " + maiorPlacaSuportada;
        }
        return null;
    }

    /** Regra 7: HD de 3,5" precisa de baia de 3,5" no gabinete. */
    public String motivoRecusaArmazenamento(Armazenamento disco) {
        if (disco.precisaBaia35() && baias35 == 0) {
            return "disco de 3,5\" e o gabinete não tem baia de 3,5\"";
        }
        return null;
    }

    private static int tamanho(String formato) {
        if (formato.equals("ATX")) {
            return 3;
        }
        if (formato.equals("MicroATX")) {
            return 2;
        }
        return 1; // MiniITX
    }

    @Override
    public String getCategoria() {
        return "Gabinete";
    }

    @Override
    public String getDetalhes() {
        return String.format("%s | placas até %s | baias 3,5\": %d", tipo, maiorPlacaSuportada, baias35);
    }

    @Override
    public String verificarCompatibilidade(Computador pc) {
        String motivo = null;
        if (pc.getPlacaMae() != null) {
            motivo = motivoRecusaPlaca(pc.getPlacaMae());
        }
        if (motivo == null && pc.getArmazenamento() != null) {
            motivo = motivoRecusaArmazenamento(pc.getArmazenamento());
        }
        return motivo;
    }

    @Override
    public void instalarEm(Computador pc) {
        pc.setGabinete(this);
    }

    @Override
    public void removerDe(Computador pc) {
        pc.setGabinete(null);
    }
}
