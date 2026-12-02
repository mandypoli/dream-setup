package catalogo;

import java.util.Scanner;

import modelo.Computador;
import modelo.Peca;
import modelo.Gabinete;

public class CatalogoGabinetes extends Catalogo {

    public CatalogoGabinetes() {
        super("gabinetes.csv");
    }

    @Override
    protected Peca criarPeca(String id, Scanner c) {
        return new Gabinete(id, texto(c), decimal(c), texto(c), texto(c), inteiro(c));
    }

    @Override
    public Peca pecaInstalada(Computador pc) {
        return pc.getGabinete();
    }

    @Override
    public String getNomeCategoria() {
        return "Gabinete";
    }
}
