package modelo;

public class MemoriaRam extends Peca {

    private final String tipo;          // DDR4 ou DDR5
    private final int velocidadeMHz;
    private final int modulos;
    private final int gbPorModulo;
    private final int latenciaCas;

    public MemoriaRam(String id, String nome, double preco, String tipo, int velocidadeMHz,
                      int modulos, int gbPorModulo, int latenciaCas) {
        super(id, nome, preco);
        this.tipo = tipo;
        this.velocidadeMHz = velocidadeMHz;
        this.modulos = modulos;
        this.gbPorModulo = gbPorModulo;
        this.latenciaCas = latenciaCas;
    }

    public String getTipo() {
        return tipo;
    }

    public int getModulos() {
        return modulos;
    }

    public int getCapacidadeTotalGB() {
        return modulos * gbPorModulo;
    }

    @Override
    public String getCategoria() {
        return "Memória RAM";
    }

    @Override
    public String getDetalhes() {
        return String.format("%s-%d | %dx%d GB (%d GB) | CL%d", tipo, velocidadeMHz, modulos, gbPorModulo,
                getCapacidadeTotalGB(), latenciaCas);
    }

    @Override
    public String verificarCompatibilidade(Computador pc) {
        if (pc.getPlacaMae() != null) {
            return pc.getPlacaMae().motivoRecusaMemoria(this);
        }
        return null;
    }

    @Override
    public void instalarEm(Computador pc) {
        pc.setMemoria(this);
    }

    @Override
    public void removerDe(Computador pc) {
        pc.setMemoria(null);
    }
}
