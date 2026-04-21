package com.meda.kubernetes.model;

/*
 * ===============================================================
 * Todo.java — the domain model / data shape of a single todo item.
 * ===============================================================
 * Teaching note:
 *   A "model" represents the data the application manipulates.
 *   Here we use a Java `record` — an immutable data carrier with
 *   auto-generated constructor, getters, equals, and hashCode.
 *
 *   Fields:
 *     id    : unique identifier (set by the repository)
 *     task  : the free-text description the user enters
 *     done  : true if the user has ticked it off
 *
 *   Because records are immutable, to "update" one we create a
 *   new copy with different values (see TodoRepository#toggle).
 * ===============================================================
 */
public record Todo(Long id, String task, boolean done) {

    /** Convenience: return a copy with `done` flipped. */
    public Todo toggleDone() {
        return new Todo(id, task, !done);
    }
}
