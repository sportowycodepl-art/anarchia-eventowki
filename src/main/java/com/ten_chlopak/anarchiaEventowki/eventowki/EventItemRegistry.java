package com.ten_chlopak.anarchiaEventowki.eventowki;

import java.util.*;

public class EventItemRegistry {
    private final Map<String, EventItem> items = new LinkedHashMap<>();

    public void register(EventItem item) {
        items.put(item.getItemKey().getKey(), item);
    }

    public EventItem get(String key) {
        return items.get(key);
    }

    public Collection<EventItem> getAll() {
        return items.values();
    }

    public List<EventItem> getByCategory(String category) {
        return items.values().stream()
                .filter(i -> i.getCategory().equals(category))
                .toList();
    }
}
