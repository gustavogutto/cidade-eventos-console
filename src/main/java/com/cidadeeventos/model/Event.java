package com.cidadeeventos.model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class Event {
    private final String id;
    private String name;
    private String address;
    private Category category;
    private LocalDateTime time;
    private String description;
    private String city;
    private final Set<String> participants = new HashSet<>(); // emails

    public Event(String name, String address, Category category, LocalDateTime time, String description, String city) {
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.name = name;
        this.address = address;
        this.category = category;
        this.time = time;
        this.description = description;
        this.city = city;
    }

    public Event(String id, String name, String address, Category category, LocalDateTime time, String description, String city) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.category = category;
        this.time = time;
        this.description = description;
        this.city = city;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public Category getCategory() { return category; }
    public LocalDateTime getTime() { return time; }
    public String getDescription() { return description; }
    public String getCity() { return city; }
    public Set<String> getParticipants() { return participants; }

    public void addParticipant(String email) { participants.add(email); }
    public void removeParticipant(String email) { participants.remove(email); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Event)) return false;
        Event event = (Event) o;
        return Objects.equals(id, event.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
