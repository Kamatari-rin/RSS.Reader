package com.example.rss.infra.event;

import com.example.rss.core.event.Event;
import com.example.rss.core.event.EventBus;

import java.util.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class SimpleEventBus implements EventBus {

    private final Map<Class<? extends Event>, List<EventListener<?>>> listeners =
            new ConcurrentHashMap<>();

    @Override
    public <E extends Event> void subscribe(Class<E> eventType, EventListener<E> listener) {
        listeners
                .computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>())
                .add(listener);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void publish(Event event) {
        List<EventListener<?>> list = listeners.get(event.getClass());
        if (list == null) return;

        for (EventListener<?> rawListener : list) {
            EventListener<Event> listener = (EventListener<Event>) rawListener;
            try {
                listener.onEvent(event);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}
