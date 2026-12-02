package modelo;

/**
 * A montagem em andamento: um campo para cada tipo de peça, mais o orçamento.
 */
public class Computador {

    /** Estimativa fixa para placa-mãe, memória, discos e ventoinhas. */
    private static final int CONSUMO_DEMAIS_COMPONENTES_W = 100;
    /** Folga de 25% sobre o consumo estimado. */
    private static final double MARGEM_FONTE = 1.25;

    private Processador processador;
    private PlacaMae placaMae;
    private MemoriaRam memoria;
    private PlacaDeVideo placaDeVideo;
    private FonteAlimentacao fonte;
    private Gabinete gabinete;
    private Armazenamento armazenamento;
    private double orcamento; // 0 = sem limite

    /**
     * Tenta instalar a peça. Só instala se ela for compatível com o que já está montado.
     * @return null se instalou; caso contrário, o motivo da recusa.
     */
    public String instalar(Peca peca) {
        String motivo = peca.verificarCompatibilidade(this);
        if (motivo == null) {
            peca.instalarEm(this);
        }
        return motivo;
    }

    public void remover(Peca peca) {
        peca.removerDe(this);
    }

    /** Potência mínima de fonte para o processador e a placa de vídeo informados. */
    public static int potenciaRecomendada(Processador cpu, PlacaDeVideo gpu) {
        int consumo = CONSUMO_DEMAIS_COMPONENTES_W;
        if (cpu != null) {
            consumo += cpu.getTdp();
        }
        if (gpu != null) {
            consumo += gpu.getConsumoW();
        }
        return (int) Math.ceil(consumo * MARGEM_FONTE);
    }

    public double getTotal() {
        return preco(processador) + preco(placaMae) + preco(memoria) + preco(placaDeVideo)
                + preco(fonte) + preco(gabinete) + preco(armazenamento);
    }

    private static double preco(Peca peca) {
        return peca == null ? 0 : peca.getPreco();
    }

    /** Lista o que ainda falta para a montagem ficar completa e funcional. */
    public String pendencias() {
        StringBuilder sb = new StringBuilder();
        if (processador == null) sb.append("  - falta o processador\n");
        if (placaMae == null) sb.append("  - falta a placa-mãe\n");
        if (memoria == null) sb.append("  - falta a memória RAM\n");
        if (armazenamento == null) sb.append("  - falta o armazenamento\n");
        if (fonte == null) sb.append("  - falta a fonte\n");
        if (gabinete == null) sb.append("  - falta o gabinete\n");
        // Regra 8: processador sem vídeo integrado exige placa de vídeo
        if (processador != null && !processador.temVideoIntegrado() && placaDeVideo == null) {
            sb.append("  - o processador não tem vídeo integrado: é obrigatório ter placa de vídeo\n");
        }
        if (orcamento > 0 && getTotal() > orcamento) {
            sb.append(String.format("  - total acima do orçamento (US$ %.2f)%n", orcamento));
        }
        return sb.toString();
    }

    public String resumo() {
        StringBuilder sb = new StringBuilder();
        linha(sb, "Processador", processador);
        linha(sb, "Placa-mãe", placaMae);
        linha(sb, "Memória RAM", memoria);
        linha(sb, "Placa de vídeo", placaDeVideo);
        linha(sb, "Armazenamento", armazenamento);
        linha(sb, "Fonte", fonte);
        linha(sb, "Gabinete", gabinete);
        sb.append(String.format("  TOTAL: US$ %.2f", getTotal()));
        if (orcamento > 0) {
            sb.append(String.format("  (orçamento US$ %.2f, restam US$ %.2f)", orcamento, orcamento - getTotal()));
        }
        sb.append(String.format("%n  Fonte recomendada para o conjunto: %d W%n",
                potenciaRecomendada(processador, placaDeVideo)));
        return sb.toString();
    }

    private static void linha(StringBuilder sb, String rotulo, Peca peca) {
        sb.append(String.format("  %-15s %s%n", rotulo + ":",
                peca == null ? "-" : peca.getNome() + String.format(" (US$ %.2f)", peca.getPreco())));
    }

    // ---- getters e setters (setters usados pelas peças em instalarEm/removerDe) ----

    public Processador getProcessador() { return processador; }
    void setProcessador(Processador p) { this.processador = p; }

    public PlacaMae getPlacaMae() { return placaMae; }
    void setPlacaMae(PlacaMae p) { this.placaMae = p; }

    public MemoriaRam getMemoria() { return memoria; }
    void setMemoria(MemoriaRam m) { this.memoria = m; }

    public PlacaDeVideo getPlacaDeVideo() { return placaDeVideo; }
    void setPlacaDeVideo(PlacaDeVideo p) { this.placaDeVideo = p; }

    public FonteAlimentacao getFonte() { return fonte; }
    void setFonte(FonteAlimentacao f) { this.fonte = f; }

    public Gabinete getGabinete() { return gabinete; }
    void setGabinete(Gabinete g) { this.gabinete = g; }

    public Armazenamento getArmazenamento() { return armazenamento; }
    void setArmazenamento(Armazenamento a) { this.armazenamento = a; }

    public double getOrcamento() { return orcamento; }

    public void setOrcamento(double orcamento) {
        this.orcamento = Math.max(0, orcamento);
    }
}
