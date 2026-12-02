package app;

import java.util.Scanner;

import catalogo.Catalogo;
import catalogo.CatalogoArmazenamentos;
import catalogo.CatalogoFontes;
import catalogo.CatalogoGabinetes;
import catalogo.CatalogoMemorias;
import catalogo.CatalogoPlacasDeVideo;
import catalogo.CatalogoPlacasMae;
import catalogo.CatalogoProcessadores;
import modelo.Computador;
import modelo.Peca;

/** Interação com o usuário pelo terminal. */
public class MenuConsole {

    private static final int LIMITE_LISTAGEM = 15;

    private final Scanner entrada = new Scanner(System.in);
    private final Computador pc = new Computador();

    private final Catalogo processadores = new CatalogoProcessadores();
    private final Catalogo placasMae = new CatalogoPlacasMae();
    private final Catalogo memorias = new CatalogoMemorias();
    private final Catalogo placasDeVideo = new CatalogoPlacasDeVideo();
    private final Catalogo armazenamentos = new CatalogoArmazenamentos();
    private final Catalogo fontes = new CatalogoFontes();
    private final Catalogo gabinetes = new CatalogoGabinetes();

    public void iniciar() {
        System.out.println("=============================================");
        System.out.println("  DREAM SETUP - montagem com checagem de compatibilidade");
        System.out.println("  Escolha as peças em qualquer ordem: a lista mostra só");
        System.out.println("  o que combina com o que você já escolheu.");
        System.out.println("=============================================");

        boolean rodando = true;
        while (rodando) {
            System.out.println();
            System.out.println(pc.resumo());
            System.out.println("1. Escolher / trocar peça");
            System.out.println("2. Remover peça");
            System.out.println("3. Definir orçamento");
            System.out.println("4. Finalizar e validar montagem");
            System.out.println("0. Sair");
            switch (ler("> ")) {
                case "1": escolherPeca(); break;
                case "2": removerPeca(); break;
                case "3": definirOrcamento(); break;
                case "4": finalizar(); break;
                case "0": rodando = false; break;
                default: System.out.println("Opção inválida.");
            }
        }
        System.out.println("Até mais!");
    }

    private void escolherPeca() {
        Catalogo catalogo = escolherCategoria();
        if (catalogo == null) {
            return;
        }
        String busca = ler("Filtrar pelo nome (ex.: ryzen, rtx 4060, corsair) ou Enter para todos: ");
        System.out.println();
        catalogo.listarCompativeis(pc, busca, LIMITE_LISTAGEM);

        String id = ler("Digite o ID da peça (Enter para voltar): ");
        if (id.isEmpty()) {
            return;
        }
        Peca peca = catalogo.buscarPorId(id);
        if (peca == null) {
            System.out.println("ID não encontrado em " + catalogo.getNomeCategoria() + ".");
            return;
        }
        if (peca.getPreco() > catalogo.precoMaximo(pc)) {
            System.out.println("Recusado: a peça ultrapassa o orçamento.");
            return;
        }
        String motivo = pc.instalar(peca);
        if (motivo == null) {
            System.out.println("Instalado: " + peca.getNome());
        } else {
            System.out.println("INCOMPATÍVEL: " + motivo);
        }
    }

    private void removerPeca() {
        Catalogo catalogo = escolherCategoria();
        if (catalogo == null) {
            return;
        }
        Peca atual = catalogo.pecaInstalada(pc);
        if (atual == null) {
            System.out.println("Não há " + catalogo.getNomeCategoria() + " na montagem.");
        } else {
            pc.remover(atual);
            System.out.println("Removido: " + atual.getNome());
        }
    }

    private void definirOrcamento() {
        String valor = ler("Orçamento em US$ (0 = sem limite): ").replace(",", ".");
        try {
            double orcamento = Double.parseDouble(valor);
            if (orcamento > 0 && orcamento < pc.getTotal()) {
                System.out.println("Aviso: a montagem atual já custa mais que isso.");
            }
            pc.setOrcamento(orcamento);
        } catch (NumberFormatException e) {
            System.out.println("Valor inválido.");
        }
    }

    private void finalizar() {
        String pendencias = pc.pendencias();
        if (pendencias.isEmpty()) {
            System.out.println("\nMontagem COMPLETA e COMPATÍVEL:");
            System.out.println(pc.resumo());
        } else {
            System.out.println("\nA montagem ainda não está pronta:");
            System.out.print(pendencias);
        }
    }

    private Catalogo escolherCategoria() {
        System.out.println("\n1. Processador     2. Placa-mãe   3. Memória RAM   4. Placa de vídeo");
        System.out.println("5. Armazenamento   6. Fonte       7. Gabinete      0. Voltar");
        switch (ler("Categoria: ")) {
            case "1": return processadores;
            case "2": return placasMae;
            case "3": return memorias;
            case "4": return placasDeVideo;
            case "5": return armazenamentos;
            case "6": return fontes;
            case "7": return gabinetes;
            default: return null;
        }
    }

    private String ler(String mensagem) {
        System.out.print(mensagem);
        if (!entrada.hasNextLine()) {
            return "0";
        }
        return entrada.nextLine().trim();
    }
}
