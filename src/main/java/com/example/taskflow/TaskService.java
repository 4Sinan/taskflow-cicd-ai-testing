package com.example.taskflow;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;

@Service
public class TaskService {

    public record Task(int id, String title, String status) {}

    private final JdbcClient db;

    public TaskService(JdbcClient db) {
        this.db = db;
    }

    public List<Task> list() {
        return db.sql("SELECT id, title, status FROM tasks ORDER BY id")
                .query(Task.class).list();
    }

    public Task add(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Baslik bos olamaz");
        }
        GeneratedKeyHolder key = new GeneratedKeyHolder();
        db.sql("INSERT INTO tasks (title, status) VALUES (?, 'YAPILACAK')")
                .param(title.trim())
                .update(key, "id");
        return find(key.getKey().intValue());
    }

    // YAPILACAK -> DEVAM EDIYOR -> TAMAMLANDI (adim atlanamaz)
    public Task advance(int id) {
        String next = find(id).status().equals("YAPILACAK") ? "DEVAM EDIYOR" : "TAMAMLANDI";
        db.sql("UPDATE tasks SET status = ? WHERE id = ?")
                .param(next).param(id).update();
        return find(id);
    }

    public void delete(int id) {
        db.sql("DELETE FROM tasks WHERE id = ?").param(id).update();
    }

    private Task find(int id) {
        return db.sql("SELECT id, title, status FROM tasks WHERE id = ?")
                .param(id)
                .query(Task.class).optional()
                .orElseThrow(() -> new IllegalArgumentException("Gorev bulunamadi"));
    }
}