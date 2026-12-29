package com.example.taskflow;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class TaskService {

    public record Task(int id, String title, String status) {}

    private final Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int nextId = 1;

    public List<Task> list() {
        return new ArrayList<>(tasks.values());
    }

    public Task add(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Baslik bos olamaz");
        }
        Task task = new Task(nextId++, title.trim(), "YAPILACAK");
        tasks.put(task.id(), task);
        return task;
    }

    // YAPILACAK -> DEVAM EDIYOR -> TAMAMLANDI (adim atlanamaz)
    public Task advance(int id) {
        Task old = tasks.get(id);
        if (old == null) {
            throw new IllegalArgumentException("Gorev bulunamadi");
        }
        String next = old.status().equals("YAPILACAK") ? "DEVAM EDIYOR" : "TAMAMLANDI";
        Task updated = new Task(id, old.title(), next);
        tasks.put(id, updated);
        return updated;
    }

    public void delete(int id) {
        tasks.remove(id);
    }
}