package com.meda.kubernetes.repository;

import com.meda.kubernetes.model.Todo;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/*
 * ===============================================================
 * TodoRepository.java — in-memory storage for Todo items.
 * ===============================================================
 * Teaching note (why in-memory and not a database?):
 *   For lab #1 we keep dependencies to a minimum — no database,
 *   no JDBC driver, no schema migrations. Data is stored in a
 *   ConcurrentHashMap that lives only as long as the process.
 *
 * IMPLICATION for Kubernetes:
 *   When the pod restarts, all todos disappear. That is EXACTLY
 *   the point we want to demonstrate — stateless workloads are
 *   the easy case. Later labs will introduce persistent volumes
 *   and a real database to show how stateful workloads differ.
 *
 *   @Repository is a Spring stereotype. It tells the framework
 *   "this bean participates in the persistence layer" and makes
 *   it injectable into controllers.
 * ===============================================================
 */
@Repository
public class TodoRepository {

    private final Map<Long, Todo> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    /** Seed a couple of rows so the UI is not empty on first load. */
    public TodoRepository() {
        add("Learn what a container is");
        add("Build a Docker image from source");
        add("Deploy to Minikube");
    }

    public Collection<Todo> findAll() {
        return store.values();
    }

    public Todo add(String task) {
        long id = idSequence.incrementAndGet();
        Todo todo = new Todo(id, task, false);
        store.put(id, todo);
        return todo;
    }

    public void delete(Long id) {
        store.remove(id);
    }

    public void toggle(Long id) {
        Todo existing = store.get(id);
        if (existing != null) {
            store.put(id, existing.toggleDone());
        }
    }
}
