package com.example.taskflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TaskServiceTest {

    private final TaskService service = new TaskService();

    @Test
    void yeniGorevYapilacakOlur() {
        TaskService.Task task = service.add("Markete git");
        assertEquals("YAPILACAK", task.status());
        assertEquals(1, service.list().size());
    }

    @Test
    void gorevSiraylaIlerler() {
        int id = service.add("Ders calis").id();
        assertEquals("DEVAM EDIYOR", service.advance(id).status());
        assertEquals("TAMAMLANDI", service.advance(id).status());
    }

    @Test
    void gorevSilinir() {
        int id = service.add("Sil beni").id();
        service.delete(id);
        assertEquals(0, service.list().size());
    }

    @Test
    void bosBaslikKabulEdilmez() {
        assertThrows(IllegalArgumentException.class, () -> service.add("  "));
    }
}