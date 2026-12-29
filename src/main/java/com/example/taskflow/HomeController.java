package com.example.taskflow;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.util.HtmlUtils;

@Controller
public class HomeController {

    private final TaskService service;

    public HomeController(TaskService service) {
        this.service = service;
    }

    @GetMapping(value = "/", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String home() {
        StringBuilder html = new StringBuilder();
        html.append("<h1>TaskFlow</h1>");
        html.append("<form method='post' action='/add'>")
                .append("<input id='title' name='title' placeholder='Yeni gorev' required> ")
                .append("<button id='add'>Ekle</button></form><ul>");

        for (TaskService.Task task : service.list()) {
            html.append("<li>")
                    .append(HtmlUtils.htmlEscape(task.title()))
                    .append(" - <b>").append(task.status()).append("</b> ");
            if (!task.status().equals("TAMAMLANDI")) {
                html.append(button("/advance", task.id(), "Ilerlet", "advance"));
            }
            html.append(button("/delete", task.id(), "Sil", "delete"))
                    .append("</li>");
        }
        return html.append("</ul>").toString();
    }

    private String button(String action, int id, String text, String css) {
        return "<form method='post' action='" + action + "' style='display:inline'>"
                + "<input type='hidden' name='id' value='" + id + "'>"
                + "<button class='" + css + "'>" + text + "</button></form> ";
    }

    @PostMapping("/add")
    public String add(@RequestParam("title") String title) {
        if (!title.isBlank()) {
            service.add(title);
        }
        return "redirect:/";
    }

    @PostMapping("/advance")
    public String advance(@RequestParam("id") int id) {
        service.advance(id);
        return "redirect:/";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam("id") int id) {
        service.delete(id);
        return "redirect:/";
    }
}