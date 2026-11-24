package com.eventos.view;

import com.eventos.command.EmitirBilheteResultado;
import com.eventos.controller.BilheteController;
import com.eventos.controller.ClienteController;
import com.eventos.controller.EventoController;
import com.eventos.model.Cliente;
import com.eventos.model.Evento;
import com.eventos.model.TipoBilhete;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Scanner;

/**
 * MVC - View: apenas interação com o usuário (console). Não acessa
 * DAO nem regra de negócio diretamente — sempre via Controller.
 */
public class MenuView {

    private final Scanner scanner = new Scanner(System.in);
    private final EventoController eventoController;
    private final ClienteController clienteController;
    private final BilheteController bilheteController;

    public MenuView(EventoController eventoController, ClienteController clienteController,
                     BilheteController bilheteController) {
        this.eventoController = eventoController;
        this.clienteController = clienteController;
        this.bilheteController = bilheteController;
    }

    public void iniciar() {
        boolean continuar = true;
        while (continuar) {
            exibirMenu();
            int opcao = lerInteiro();
            continuar = processarOpcao(opcao);
        }
        System.out.println("Encerrando aplicação. Até mais!");
    }

    private void exibirMenu() {
        System.out.println("\n=== Gerenciamento de Bilhetes E-Sports ===");
        System.out.println("1. Cadastrar evento");
        System.out.println("2. Listar eventos");
        System.out.println("3. Cadastrar cliente");
        System.out.println("4. Emitir bilhete (automação de preço por lote)");
        System.out.println("5. Cancelar bilhete");
        System.out.println("6. Fazer check-in (QR Code)");
        System.out.println("7. Listar bilhetes de um evento");
        System.out.println("0. Sair");
        System.out.print("Escolha uma opção: ");
    }

    private boolean processarOpcao(int opcao) {
        try {
            switch (opcao) {
                case 1: cadastrarEvento(); break;
                case 2: listarEventos(); break;
                case 3: cadastrarCliente(); break;
                case 4: emitirBilhete(); break;
                case 5: cancelarBilhete(); break;
                case 6: fazerCheckIn(); break;
                case 7: listarBilhetesDoEvento(); break;
                case 0: return false;
                default: System.out.println("Opção inválida.");
            }
        } catch (RuntimeException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        return true;
    }

    private void cadastrarEvento() {
        System.out.print("Nome do evento: ");
        String nome = scanner.nextLine();
        System.out.print("Jogo/modalidade: ");
        String jogo = scanner.nextLine();
        System.out.print("Local: ");
        String local = scanner.nextLine();
        System.out.print("Endereço: ");
        String endereco = scanner.nextLine();
        System.out.print("Capacidade total: ");
        int capacidade = Integer.parseInt(scanner.nextLine());
        System.out.print("Preço base (R$): ");
        double preco = Double.parseDouble(scanner.nextLine());

        Evento evento = eventoController.cadastrar(
                nome, jogo, LocalDateTime.now().plusDays(30), local, endereco, capacidade, preco);
        System.out.println("Evento cadastrado: " + evento);
    }

    private void listarEventos() {
        eventoController.consultarTodos().forEach(System.out::println);
    }

    private void cadastrarCliente() {
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("CPF: ");
        String cpf = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Telefone: ");
        String telefone = scanner.nextLine();
        System.out.print("Data de nascimento (AAAA-MM-DD): ");
        LocalDate nascimento = LocalDate.parse(scanner.nextLine());
        System.out.print("Endereço: ");
        String endereco = scanner.nextLine();

        Cliente cliente = clienteController.cadastrar(nome, cpf, email, telefone, nascimento, endereco);
        System.out.println("Cliente cadastrado: " + cliente);
    }

    private void emitirBilhete() {
        System.out.print("ID do evento: ");
        int idEvento = Integer.parseInt(scanner.nextLine());
        System.out.print("ID do cliente: ");
        int idCliente = Integer.parseInt(scanner.nextLine());
        System.out.print("Tipo (PISTA, VIP, CAMAROTE): ");
        TipoBilhete tipo = TipoBilhete.valueOf(scanner.nextLine().trim().toUpperCase());

        EmitirBilheteResultado resultado = bilheteController.emitir(idEvento, idCliente, tipo);
        System.out.println("Bilhete emitido: " + resultado.getBilhete());
        System.out.println("Comprovante: " + resultado.getComprovante());
    }

    private void cancelarBilhete() {
        System.out.print("ID do bilhete a cancelar: ");
        int idBilhete = Integer.parseInt(scanner.nextLine());
        System.out.println("Cancelado: " + bilheteController.cancelar(idBilhete));
    }

    private void fazerCheckIn() {
        System.out.print("Código QR do comprovante: ");
        String codigoQR = scanner.nextLine();
        System.out.println("Check-in realizado: " + bilheteController.realizarCheckIn(codigoQR));
    }

    private void listarBilhetesDoEvento() {
        System.out.print("ID do evento: ");
        int idEvento = Integer.parseInt(scanner.nextLine());
        bilheteController.consultarPorEvento(idEvento).forEach(System.out::println);
    }

    private int lerInteiro() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
