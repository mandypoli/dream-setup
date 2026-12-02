package catalogo;

import java.util.Scanner;

import modelo.Computador;
import modelo.Peca;
import modelo.PlacaMae;

public class CatalogoPlacasMae extends Catalogo {

    public CatalogoPlacasMae() {
        super("placas_mae.csv");
    }

    @Override
    protected Peca criarPeca(String id, Scanner c) {
        return new PlacaMae(id, texto(c), decimal(c), texto(c), texto(c), texto(c), inteiro(c), inteiro(c));
    }

    @Override
    public Peca pecaInstalada(Computador pc) {
        return pc.getPlacaMae();
    }

    @Override
    public String getNomeCategoria() {
        return "Placa-mãe";
    }
}
