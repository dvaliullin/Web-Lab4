package web.lab4.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import web.lab4.models.Statistics;
import web.lab4.services.ResultStorage;

import java.time.format.DateTimeFormatter;

@Controller
public class StatisticsController {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ResultStorage resultStorage;

    public StatisticsController(ResultStorage resultStorage) {
        this.resultStorage = resultStorage;
    }

    @GetMapping("/")
    public String statistics(Model model) {
        Statistics statistics = resultStorage.getStatistics();
        model.addAttribute("statistics", statistics);
        model.addAttribute("lastClearedAt", formatLastClearedAt(statistics));
        return "statistics";
    }

    @PostMapping("/clear")
    public String clear() {
        resultStorage.clear();
        return "redirect:/";
    }

    private String formatLastClearedAt(Statistics statistics) {
        if (statistics.getLastClearedAt() == null) {
            return "Ещё не очищалось";
        }
        return statistics.getLastClearedAt().format(DATE_FORMATTER);
    }
}
