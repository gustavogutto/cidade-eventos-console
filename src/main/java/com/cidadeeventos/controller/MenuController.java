package com.cidadeeventos.controller;

import com.cidadeeventos.model.Category;
import com.cidadeeventos.model.Event;
import com.cidadeeventos.model.User;
import com.cidadeeventos.service.EventService;
import com.cidadeeventos.service.UserService;
import com.cidadeeventos.util.DateTimeUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;

public class MenuController {

    private final EventService eventService;
    private final UserService userService;
    private final Scanner scanner;

    public MenuController(EventService eventService, UserService userService) {
        this.eventService = eventService;
        this.userService = userService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        welcome();
        while (true) {
            showMainMenu();
            String opt = scanner.nextLine().trim();
            switch (opt) {
                case "1" -> registerOrLogin();
                case "2" -> createEvent();
                case "3" -> listAllEvents();
                case "4" -> listMyEvents();
                case "5" -> joinEvent();
                case "6" -> cancelParticipation();
                case "7" -> listOngoingEvents();
                case "8" -> listPastEvents();
                case "9" -> {
                    return;
                }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    private void welcome() {
        System.out.println("==========================================");
        System.out.println("    Sistema de Eventos da Sua Cidade");
        System.out.println("==========================================");
    }

    private void showMainMenu() {
        System.out.println();
        System.out.println("Usuário atual: " + (userService.getCurrentUser() == null ? "<não logado>" : userService.getCurrentUser().getName()));
        System.out.println("1) Cadastrar/Entrar");
        System.out.println("2) Cadastrar novo evento");
        System.out.println("3) Listar todos os eventos (ordenados por proximidade)");
        System.out.println("4) Meus eventos confirmados");
        System.out.println("5) Participar de um evento");
        System.out.println("6) Cancelar participação de um evento");
        System.out.println("7) Eventos ocorrendo agora");
        System.out.println("8) Eventos já ocorridos");
        System.out.println("9) Sair");
        System.out.print("Escolha: ");
    }

    private void registerOrLogin() {
        System.out.print("Informe seu nome: ");
        String name = scanner.nextLine().trim();
        System.out.print("Informe seu e-mail: ");
        String email = scanner.nextLine().trim();
        System.out.print("Informe sua cidade: ");
        String city = scanner.nextLine().trim();
        System.out.print("Informe seu telefone (opcional): ");
        String phone = scanner.nextLine().trim();

        User u = new User(name, email, city, phone);
        userService.setCurrentUser(u);
        System.out.println("Bem-vindo(a), " + u.getName() + "!");
    }

    private void createEvent() {
        if (requireLogin()) return;

        System.out.print("Nome do evento: ");
        String name = scanner.nextLine().trim();
        System.out.print("Endereço: ");
        String address = scanner.nextLine().trim();

        Category category = askCategory();

        System.out.print("Data e hora (formato: yyyy-MM-dd HH:mm): ");
        String dateStr = scanner.nextLine().trim();
        LocalDateTime time;
        try {
            time = DateTimeUtils.parse(dateStr);
        } catch (DateTimeParseException e) {
            System.out.println("Data/hora inválida.");
            return;
        }

        System.out.print("Descrição: ");
        String description = scanner.nextLine().trim();

        Event ev = eventService.createEvent(name, address, category, time, description, userService.getCurrentUser().getCity());
        System.out.println("Evento criado com ID: " + ev.getId());
    }

    private Category askCategory() {
        System.out.println("Categorias disponíveis:");
        for (Category c : Category.values()) {
            System.out.println(" - " + c.name());
        }
        System.out.print("Escolha a categoria: ");
        String cat = scanner.nextLine().trim().toUpperCase(Locale.ROOT);
        try {
            return Category.valueOf(cat);
        } catch (IllegalArgumentException e) {
            System.out.println("Categoria inválida. Usando OUTROS.");
            return Category.OUTROS;
        }
    }

    private void listAllEvents() {
        List<Event> events = eventService.listSortedByTime();
        if (events.isEmpty()) {
            System.out.println("Nenhum evento cadastrado.");
            return;
        }
        printEvents(events, true);
    }

    private void listMyEvents() {
        if (requireLogin()) return;
        List<Event> events = eventService.listEventsForUser(userService.getCurrentUser().getEmail());
        if (events.isEmpty()) {
            System.out.println("Você não confirmou presença em nenhum evento.");
            return;
        }
        printEvents(events, false);
    }

    private void listOngoingEvents() {
        List<Event> events = eventService.listOngoing();
        if (events.isEmpty()) {
            System.out.println("Não há eventos ocorrendo agora.");
            return;
        }
        printEvents(events, false);
    }

    private void listPastEvents() {
        List<Event> events = eventService.listPast();
        if (events.isEmpty()) {
            System.out.println("Não há eventos passados.");
            return;
        }
        printEvents(events, false);
    }

    private void joinEvent() {
        if (requireLogin()) return;
        System.out.print("Informe o ID do evento: ");
        String id = scanner.nextLine().trim();
        boolean ok = eventService.joinEvent(id, userService.getCurrentUser().getEmail());
        System.out.println(ok ? "Participação confirmada!" : "Não foi possível confirmar (ID inválido?).");
    }

    private void cancelParticipation() {
        if (requireLogin()) return;
        System.out.print("Informe o ID do evento: ");
        String id = scanner.nextLine().trim();
        boolean ok = eventService.cancelParticipation(id, userService.getCurrentUser().getEmail());
        System.out.println(ok ? "Participação cancelada." : "Não foi possível cancelar (ID inválido?).");
    }

    private void printEvents(List<Event> events, boolean showStatus) {
        System.out.println("------------------------------------------------------------------------");
        for (Event e : events) {
            String status = eventService.statusFor(e);
            System.out.printf(Locale.ROOT,
                    "ID: %s | %s | %s | %s | %s | Cidade: %s%n",
                    e.getId(), e.getName(), e.getCategory(), DateTimeUtils.format(e.getTime()), e.getAddress(), e.getCity());
            System.out.println("Descrição: " + e.getDescription());
            System.out.println("Participantes: " + e.getParticipants().size());
            if (showStatus) {
                System.out.println("Status: " + status);
            }
            System.out.println("------------------------------------------------------------------------");
        }
    }

    private boolean requireLogin() {
        if (userService.getCurrentUser() == null) {
            System.out.println("Você precisa cadastrar/entrar antes.");
            return true;
        }
        return false;
    }
}
