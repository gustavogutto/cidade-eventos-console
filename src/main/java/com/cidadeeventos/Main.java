package com.cidadeeventos;

import com.cidadeeventos.controller.MenuController;
import com.cidadeeventos.repository.EventRepository;
import com.cidadeeventos.service.EventService;
import com.cidadeeventos.service.UserService;

public class Main {
    public static void main(String[] args) {
        EventRepository repo = new EventRepository("events.data");
        EventService eventService = new EventService(repo);
        UserService userService = new UserService();

        // load persisted events
        eventService.load();

        MenuController menu = new MenuController(eventService, userService);
        menu.start();

        // save events on exit
        eventService.save();
        System.out.println("Até logo!");
    }
}
