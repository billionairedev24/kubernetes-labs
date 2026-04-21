package com.meda.kubernetes.controller;

import com.meda.kubernetes.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.InetAddress;
import java.net.UnknownHostException;

/*
 * ===============================================================
 * TodoController.java — the web layer.
 * ===============================================================
 * Teaching note:
 *   A controller translates HTTP requests into calls on the
 *   domain (the repository) and picks a template to render.
 *
 *   Routes:
 *     GET  /                -> list all todos (renders todos.html)
 *     POST /todos           -> add a new todo, then redirect to /
 *     POST /todos/{id}/done -> toggle done, then redirect to /
 *     POST /todos/{id}/delete -> delete, then redirect to /
 *
 *   Notice the "greeting" field: it reads a value from the
 *   environment-driven application.yaml. When we later inject
 *   that value through a Kubernetes ConfigMap, the UI will
 *   change WITHOUT a code rebuild. That is the configuration
 *   story we want the student to see.
 * ===============================================================
 */
@Controller
public class TodoController {

    private final TodoRepository repository;

    /** Injected from application.yaml (property `app.greeting`). */
    @Value("${app.greeting:Hello from the Todo app}")
    private String greeting;

    public TodoController(TodoRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public String list(Model model) {
        model.addAttribute("greeting", greeting);
        model.addAttribute("todos", repository.findAll());
        // Pass the hostname so the UI can show WHICH pod served the
        // request. When we scale the Deployment to 2+ replicas and
        // refresh, the student will see the Service round-robin.
        model.addAttribute("host", resolveHost());
        // The string "todos" maps to src/main/resources/templates/todos.html
        return "todos";
    }

    private String resolveHost() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "unknown";
        }
    }

    @PostMapping("/todos")
    public String add(@RequestParam("task") String task) {
        if (task != null && !task.isBlank()) {
            repository.add(task.trim());
        }
        // Post-Redirect-Get pattern: avoids resubmission on refresh.
        return "redirect:/";
    }

    @PostMapping("/todos/{id}/done")
    public String toggle(@PathVariable Long id) {
        repository.toggle(id);
        return "redirect:/";
    }

    @PostMapping("/todos/{id}/delete")
    public String delete(@PathVariable Long id) {
        repository.delete(id);
        return "redirect:/";
    }
}
