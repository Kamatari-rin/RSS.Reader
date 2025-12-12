package com.example.rss.core.event;

public interface EventBus {

    void publish(Event event);

    <E extends Event> void subscribe(Class<E> eventType, EventListener<E> listener);

    interface EventListener<E extends Event> {
        void onEvent(E event);
    }
}
