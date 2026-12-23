package com.example.todoapp;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CalendarController {

    @GetMapping("/calendar")
    public String calendar(@RequestParam(required = false) Integer year,
                           @RequestParam(required = false) Integer month,
                           Model model) {
        YearMonth current = YearMonth.now();
        YearMonth selected = YearMonth.of(
                year == null ? current.getYear() : year,
                month == null ? current.getMonthValue() : month);
        LocalDate firstDay = selected.atDay(1);
        LocalDate lastDay = selected.atEndOfMonth();

        List<List<LocalDate>> weeks = new ArrayList<>();
        List<LocalDate> week = new ArrayList<>();
        int leadingBlanks = firstDay.getDayOfWeek().getValue() % 7;
        for (int i = 0; i < leadingBlanks; i++) {
            week.add(null);
        }
        for (LocalDate day = firstDay; !day.isAfter(lastDay); day = day.plusDays(1)) {
            week.add(day);
            if (week.size() == 7) {
                weeks.add(week);
                week = new ArrayList<>();
            }
        }
        if (!week.isEmpty()) {
            while (week.size() < 7) {
                week.add(null);
            }
            weeks.add(week);
        }

        YearMonth previous = selected.minusMonths(1);
        YearMonth next = selected.plusMonths(1);
        model.addAttribute("year", selected.getYear());
        model.addAttribute("month", selected.getMonthValue());
        model.addAttribute("firstDay", firstDay);
        model.addAttribute("lastDay", lastDay);
        model.addAttribute("weeks", weeks);
        model.addAttribute("previous", previous);
        model.addAttribute("next", next);
        return "calendar";
    }
}
