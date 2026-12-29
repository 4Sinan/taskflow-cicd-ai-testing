package com.example.taskflow;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.util.HtmlUtils;

@Controller
public class HomeController {

    private static final String STYLE = """
            <style>
              body { font-family: Segoe UI, sans-serif; background: linear-gradient(135deg,#667eea,#764ba2);
                     min-height: 100vh; margin: 0; padding: 40px 16px; }
              .kart { max-width: 620px; margin: auto; background: white; border-radius: 16px;
                      padding: 28px; box-shadow: 0 12px 30px rgba(0,0,0,.25); }
              h1 { margin: 0; color: #4c3f91; }
              .alt { color: #777; margin: 4px 0 20px; }
              .ekle { display: flex; gap: 8px; }
              input[name=title] { flex: 1; padding: 12px; border: 2px solid #ddd; border-radius: 8px; font-size: 15px; }
              button { border: 0; border-radius: 8px; padding: 10px 14px; cursor: pointer; color: white; }
              #add { background: #4c3f91; }
              .advance { background: #2e9e6a; }
              .delete { background: #d9534f; }
              ul { list-style: none; padding: 0; }
              li { display: flex; align-items: center; gap: 8px; background: #f6f5fb;
                   padding: 12px; margin-top: 10px; border-radius: 10px; }
              li span { flex: 1; word-break: break-word; }
              b { font-size: 12px; padding: 4px 8px; border-radius: 12px; }
              .s1 { background: #ffe9b3; } .s2 { background: #cfe3ff; } .s3 { background: #c9f0d3; }
            </style>
            """;

    private final TaskService service;

    public HomeController(TaskService service) {
        this.service = service;
    }

    @GetMapping(value = "/", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String home() {
        StringBuilder html = new StringBuilder("<!DOCTYPE html><html><head><meta charset='UTF-8'>")
                .append("<title>TaskFlow</title>").append(STYLE)
                .append("</head><body><div class='kart'><h1>TaskFlow</h1>")
                .append("<p class='alt'>Görevlerini ekle, ilerlet, tamamla</p>")
                .append("<form class='ekle' method='post' action='/add'>")
                .append("<input id='title' name='title' maxlength='255' placeholder='Yeni görev' required>")
                .append("<button id='add'>Ekle</button></form><ul>");

        for (TaskService.Task task : service.list()) {
            String color = switch (task.status()) {
                case "YAPILACAK" -> "s1";
                case "DEVAM EDIYOR" -> "s2";
                default -> "s3";
            };
            html.append("<li><span>").append(HtmlUtils.htmlEscape(task.title())).append("</span>")
                    .append("<b class='").append(color).append("'>").append(task.status()).append("</b>");
            if (!task.status().equals("TAMAMLANDI")) {
                html.append(button("/advance", task.id(), "İlerlet", "advance"));
            }
            html.append(button("/delete", task.id(), "Sil", "delete")).append("</li>");
        }
        return html.append("</ul></div></body></html>").toString();
    }

    private String button(String action, int id, String text, String css) {
        return "<form method='post' action='" + action + "'>"
                + "<input type='hidden' name='id' value='" + id + "'>"
                + "<button class='" + css + "'>" + text + "</button></form>";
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