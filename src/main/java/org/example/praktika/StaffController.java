package org.example.praktika;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Random;

@Controller
public class StaffController {

    private final ApplicationRepository repo;

    public StaffController(ApplicationRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/staff/dashboard")
    public String staffDashboard(Model model) {
        List<Application> apps = repo.findAll().stream()
                .filter(app -> app.getStatus() != null && app.getStatus().equals("На проверке у сотрудника"))
                .toList();
        model.addAttribute("applications", apps);
        return "staff-dashboard";
    }

    @PostMapping("/staff/process/{id}")
    public String processApplication(@PathVariable Long id,
                                     @RequestParam Integer pageCount,
                                     @RequestParam(required = false) MultipartFile file) {
        Application app = repo.findById(id).orElseThrow();
        app.setPageCount(pageCount);
        app.setTotalPrice(pageCount * 250);
        app.setStatus("Ожидает оплаты");
        repo.save(app);
        return "redirect:/staff/dashboard";
    }

    @GetMapping("/staff/application/{id}")
    public String showApplicationDetail(@PathVariable Long id, Model model) {
        Application app = repo.findById(id).orElseThrow();
        model.addAttribute("app", app);
        return "application-detail";
    }
}