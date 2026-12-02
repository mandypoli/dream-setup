package catalogo;

import java.util.Scanner;

import modelo.Computador;
import modelo.Peca;
import modelo.Armazenamento;

public class CatalogoArmazenamentos extends Catalogo {

    public CatalogoArmazenamentos() {
        super("armazenamentos.csv");
    }

    @Override
    protected Peca criarPeca(String id, Scanner c) {
        return new Armazenamento(id, texto(c), decimal(c), inteiro(c), texto(c), texto(c), texto(c));
    }

    @Override
    public Peca pecaInstalada(Computador pc) {
        return pc.getArmazenamento();
    }

    @Override
    public String getNomeCategoria() {
        return "Armazenamento";
    }
}
