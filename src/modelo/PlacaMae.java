package modelo;

public class PlacaMae extends Peca {

    private final String soquete;
    private final String formato;       // ATX, MicroATX ou MiniITX
    private final String tipoMemoria;   // DDR4 ou DDR5
    private final int memoriaMaxGB;
    private final int slotsMemoria;

    public PlacaMae(String id, String nome, double preco, String soquete, String formato,
                    String tipoMemoria, int memoriaMaxGB, int slotsMemoria) {
        super(id, nome, preco);
        this.soquete = soquete;
        this.formato = formato;
        this.tipoMemoria = tipoMemoria;
        this.memoriaMaxGB = memoriaMaxGB;
        this.slotsMemoria = slotsMemoria;
    }

    public String getFormato() {
        return formato;
    }

    /** Regra 1: o soquete do processador deve ser igual ao da placa. */
    public String motivoRecusaProcessador(Processador cpu) {
        if (!soquete.equals(cpu.getSoquete())) {
            return "processador é " + cpu.getSoquete() + ", a placa-mãe é " + soquete;
        }
        return null;
    }

    /** Regras 2, 3 e 4: tipo DDR, quantidade de pentes e capacidade máxima. */
    public String motivoRecusaMemoria(MemoriaRam ram) {
        if (!tipoMemoria.equals(ram.getTipo())) {
            return "memória é " + ram.getTipo() + ", a placa-mãe só aceita " + tipoMemoria;
        }
        if (ram.getModulos() > slotsMemoria) {
            return "kit tem " + ram.getModulos() + " pentes, a placa-mãe tem " + slotsMemoria + " slots";
        }
        if (ram.getCapacidadeTotalGB() > memoriaMaxGB) {
            return "kit tem " + ram.getCapacidadeTotalGB() + " GB, a placa-mãe suporta até " + memoriaMaxGB + " GB";
        }
        return null;
    }

    @Override
    public String getCategoria() {
        return "Placa-mãe";
    }

    @Override
    public String getDetalhes() {
        return String.format("%s | %s | %s | %d slots | até %d GB", soquete, formato, tipoMemoria,
                slotsMemoria, memoriaMaxGB);
    }

    @Override
    public String verificarCompatibilidade(Computador pc) {
        String motivo = null;
        if (pc.getProcessador() != null) {
            motivo = motivoRecusaProcessador(pc.getProcessador());
        }
        if (motivo == null && pc.getMemoria() != null) {
            motivo = motivoRecusaMemoria(pc.getMemoria());
        }
        if (motivo == null && pc.getGabinete() != null) {
            motivo = pc.getGabinete().motivoRecusaPlaca(this);
        }
        return motivo;
    }

    @Override
    public void instalarEm(Computador pc) {
        pc.setPlacaMae(this);
    }

    @Override
    public void removerDe(Computador pc) {
        pc.setPlacaMae(null);
    }
}
