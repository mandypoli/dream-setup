package catalogo;

import java.util.Scanner;

import modelo.Computador;
import modelo.Peca;
import modelo.FonteAlimentacao;

public class CatalogoFontes extends Catalogo {

    public CatalogoFontes() {
        super("fontes.csv");
    }

    @Override
    protected Peca criarPeca(String id, Scanner c) {
        return new FonteAlimentacao(id, texto(c), decimal(c), inteiro(c), texto(c), texto(c));
    }

    @Override
    public Peca pecaInstalada(Computador pc) {
        return pc.getFonte();
    }

    @Override
    public String getNomeCategoria() {
        return "Fonte";
    }
}
