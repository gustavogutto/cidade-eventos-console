package com.cidadeeventos.service;

import com.cidadeeventos.model.Event;
import com.cidadeeventos.model.Category;
import com.cidadeeventos.repository.EventRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class EventService {
    private final EventRepository repository;
    private final Map<String, Event> events = new HashMap<>();

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    public void load() {
        List<Event> loaded = repository.loadAll();
        for (Event e : loaded) {
            events.put(e.getId(), e);
        }
    }

    public void save() {
        repository.saveAll(events.values());
    }

    public Event createEvent(String name, String address, Category category, LocalDateTime time, String description, String city) {
        Event e = new Event(name, address, category, time, description, city);
        events.put(e.getId(), e);
        return e;
    }

    public List<Event> listSortedByTime() {
        LocalDateTime now = LocalDateTime.now();
        return events.values().stream()
                .sorted(Comparator.comparing((Event e) -> e.getTime().isBefore(now)) // past last
                        .thenComparing(e -> Duration.between(now, e.getTime()).abs()))
                .collect(Collectors.toList());
    }

    public List<Event> listEventsForUser(String email) {
        return events.values().stream()
                .filter(e -> e.getParticipants().contains(email))
                .sorted(Comparator.comparing(Event::getTime))
                .collect(Collectors.toList());
    }

    public boolean joinEvent(String id, String email) {
        Event e = events.get(id);
        if (e == null) return false;
        e.addParticipant(email);
        return true;
    }

    public boolean cancelParticipation(String id, String email) {
        Event e = events.get(id);
        if (e == null) return false;
        e.removeParticipant(email);
        return true;
    }

    public List<Event> listOngoing() {
        LocalDateTime now = LocalDateTime.now();
        return events.values().stream()
                .filter(e -> isOngoing(e, now))
                .sorted(Comparator.comparing(Event::getTime))
                .collect(Collectors.toList());
    }

    public List<Event> listPast() {
        LocalDateTime now = LocalDateTime.now();
        return events.values().stream()
                .filter(e -> e.getTime().isBefore(now))
                .sorted(Comparator.comparing(Event::getTime))
                .collect(Collectors.toList());
    }

    public String statusFor(Event e) {
        LocalDateTime now = LocalDateTime.now();
        if (isOngoing(e, now)) {
            return "OCORRENDO AGORA";
        } else if (e.getTime().isAfter(now)) {
            long minutes = Duration.between(now, e.getTime()).toMinutes();
            if (minutes < 60) return "Começa em " + minutes + " min";
            long hours = minutes / 60;
            long rest = minutes % 60;
            return "Começa em " + hours + "h" + (rest>0?rest+"m":"");
        } else {
            return "JÁ OCORREU";
        }
    }

    private boolean isOngoing(Event e, LocalDateTime now) {
        // consider event duration default 2 hours unless stated otherwise
        LocalDateTime end = e.getTime().plusHours(2);
        return !now.isBefore(e.getTime()) && !now.isAfter(end);
    }
}
