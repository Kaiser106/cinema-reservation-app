package com.cinema.domain.theatre.model;

import com.cinema.domain.shared.AggregateRoot;
import java.util.UUID;

public class TheatreInfo extends AggregateRoot<UUID> {
    private final UUID id;
    private final String name;
    private final String address;

    public TheatreInfo(UUID id, String name, String address) {
        this.id = id;
        this.name = name;
        this.address = address;
    }

    @Override
    public UUID id() { return id; }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
}
