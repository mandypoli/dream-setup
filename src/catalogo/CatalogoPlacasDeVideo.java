package catalogo;

import java.util.Scanner;

import modelo.Computador;
import modelo.Peca;
import modelo.PlacaDeVideo;

public class CatalogoPlacasDeVideo extends Catalogo {

    public CatalogoPlacasDeVideo() {
        super("placas_video.csv");
    }

    @Override
    protected Peca criarPeca(String id, Scanner c) {
        return new PlacaDeVideo(id, texto(c), decimal(c), texto(c), inteiro(c), inteiro(c));
    }

    @Override
    public Peca pecaInstalada(Computador pc) {
        return pc.getPlacaDeVideo();
    }

    @Override
    public String getNomeCategoria() {
        return "Placa de vídeo";
    }
}
