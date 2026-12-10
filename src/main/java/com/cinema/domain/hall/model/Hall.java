package com.cinema.domain.hall.model;

import com.cinema.domain.shared.AggregateRoot;

public class Hall extends AggregateRoot<Long> {
    private final Long id;
    private final String name;
    private final int rowCount;

    public Hall(Long id, String name, int rowCount) {
        this.id = id;
        this.name = name;
        this.rowCount = rowCount;
    }

    @Override
    public Long id() { return id; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getRowCount() { return rowCount; }
}
