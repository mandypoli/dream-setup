package catalogo;

import java.util.Scanner;

import modelo.Computador;
import modelo.Peca;
import modelo.Processador;

public class CatalogoProcessadores extends Catalogo {

    public CatalogoProcessadores() {
        super("processadores.csv");
    }

    @Override
    protected Peca criarPeca(String id, Scanner c) {
        return new Processador(id, texto(c), decimal(c), inteiro(c), decimal(c), decimal(c), texto(c), inteiro(c),
                texto(c).equals("sim"));
    }

    @Override
    public Peca pecaInstalada(Computador pc) {
        return pc.getProcessador();
    }

    @Override
    public String getNomeCategoria() {
        return "Processador";
    }
}
