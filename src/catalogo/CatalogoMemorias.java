package catalogo;

import java.util.Scanner;

import modelo.Computador;
import modelo.Peca;
import modelo.MemoriaRam;

public class CatalogoMemorias extends Catalogo {

    public CatalogoMemorias() {
        super("memorias.csv");
    }

    @Override
    protected Peca criarPeca(String id, Scanner c) {
        return new MemoriaRam(id, texto(c), decimal(c), texto(c), inteiro(c), inteiro(c), inteiro(c), inteiro(c));
    }

    @Override
    public Peca pecaInstalada(Computador pc) {
        return pc.getMemoria();
    }

    @Override
    public String getNomeCategoria() {
        return "Memória RAM";
    }
}
