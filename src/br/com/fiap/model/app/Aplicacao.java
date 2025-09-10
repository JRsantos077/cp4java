package br.com.fiap.model.app;

import br.com.fiap.model.Mensagem;
import br.com.fiap.model.MensagemRepository;

import java.time.LocalDate;
import java.util.Scanner;

public class Aplicacao {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        MensagemRepository repo = new MensagemRepository();

        System.out.println("==== CP – Mensagens ====");
        System.out.println("1) Inserir mensagem");
        System.out.println("2) Alterar mensagem");
        System.out.print("Escolha: ");
        int op = Integer.parseInt(sc.nextLine().trim());

        switch (op) {
            case 1 -> inserir(sc, repo);
            case 2 -> alterar(sc, repo);
            default -> System.out.println("Opção inválida.");
        }
        sc.close();
    }

    private static void inserir(Scanner sc, MensagemRepository repo) {
        System.out.println("\n== Inserir ==");
        Mensagem m = new Mensagem();

        System.out.print("Assunto: ");
        m.setAssunto(sc.nextLine());

        System.out.print("Destinatário: ");
        m.setDestinatario(sc.nextLine());

        System.out.print("Remetente: ");
        m.setRemetente(sc.nextLine());

        System.out.print("Conteúdo: ");
        m.setConteudo(sc.nextLine());

        System.out.print("Status (0=Não lida | 1=Lida | 2=Armazenada): ");
        m.setStatus(Integer.parseInt(sc.nextLine().trim()));

        m.setData(LocalDate.now());

        m.setId(0);

        repo.save(m);
        System.out.println("✅ Mensagem inserida com sucesso! ID: " + m.getId());

    }

    private static void alterar(Scanner sc, MensagemRepository repo) {
        System.out.println("\n== Alterar ==");

        System.out.print("Informe o ID da mensagem a alterar: ");
        long id = Long.parseLong(sc.nextLine().trim());

        Mensagem atual = repo.retrieveById(id);
        if (atual == null) {
            System.out.println("❌ ID não encontrado.");
            return;
        }

        System.out.println("Mensagem atual: " + atual);

        System.out.print("Novo assunto (Enter mantém): ");
        String assunto = sc.nextLine();
        if (!assunto.isBlank()) atual.setAssunto(assunto);

        System.out.print("Novo destinatário (Enter mantém): ");
        String dest = sc.nextLine();
        if (!dest.isBlank()) atual.setDestinatario(dest);

        System.out.print("Novo remetente (Enter mantém): ");
        String rem = sc.nextLine();
        if (!rem.isBlank()) atual.setRemetente(rem);

        System.out.print("Novo conteúdo (Enter mantém): ");
        String cont = sc.nextLine();
        if (!cont.isBlank()) atual.setConteudo(cont);

        System.out.print("Novo status (0/1/2, Enter mantém): ");
        String st = sc.nextLine();
        if (!st.isBlank()) atual.setStatus(Integer.parseInt(st.trim()));

        repo.update(atual);
        System.out.println("✅ Mensagem alterada com sucesso!");
    }
}
