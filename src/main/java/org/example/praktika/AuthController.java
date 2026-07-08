package org.example.praktika;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
public class AuthController {
    private final CitizenRepository citizenRepo;
    private final ApplicationRepository appRepo;

    @Autowired
    public AuthController(CitizenRepository citizenRepo, ApplicationRepository appRepo) {
        this.citizenRepo = citizenRepo;
        this.appRepo = appRepo;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "index";
    }

    @PostMapping("/login")
    public String handleLogin(@RequestParam String inn, @RequestParam String password, HttpSession session, Model model) {
        System.out.println("=== ВХОД В СИСТЕМУ ===");
        System.out.println("ИНН: " + inn);
        System.out.println("Пароль: " + password);

        if (inn == null || inn.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            model.addAttribute("error", "ИНН и пароль не могут быть пустыми!");
            return "index";
        }

        try {
            Citizen citizen = citizenRepo.findById(inn.trim()).orElse(null);

            if (citizen == null) {
                System.out.println("❌ Гражданин не найден: " + inn);
                model.addAttribute("error", "Гражданин с таким ИНН не найден в базе граждан!");
                return "index";
            }

            System.out.println("✅ Найден гражданин: " + citizen.getFullname());
            System.out.println("Пароль в БД: " + citizen.getPassword());

            if (citizen.getPassword() == null || citizen.getPassword().trim().isEmpty()) {
                citizen.setPassword(password);
                citizenRepo.save(citizen);
                session.setAttribute("clientInn", citizen.getInn());
                System.out.println("✅ Пароль сохранен для: " + citizen.getInn());
                return "redirect:/status/0";
            }

            if (citizen.getPassword().equals(password)) {
                session.setAttribute("clientInn", citizen.getInn());
                System.out.println("✅ Успешный вход: " + citizen.getInn());
                return "redirect:/status/0";
            }

            System.out.println("❌ Неверный пароль для: " + citizen.getInn());
            model.addAttribute("error", "Неверный пароль!");
            return "index";

        } catch (Exception e) {
            System.err.println("❌ ОШИБКА: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Ошибка при входе: " + e.getMessage());
            return "index";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/status/0")
    public String showStatus(HttpSession session, Model model) {
        if (session.getAttribute("clientInn") == null) {
            return "redirect:/login";
        }
        String inn = (String) session.getAttribute("clientInn");
        List<Application> apps = appRepo.findAll().stream()
                .filter(app -> inn.equals(app.getInn()))
                .toList();
        model.addAttribute("applications", apps);
        return "status";
    }

    @GetMapping("/application/{id}")
    public String viewApplication(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("clientInn") == null) {
            return "redirect:/login";
        }
        String inn = (String) session.getAttribute("clientInn");
        Optional<Application> appOpt = appRepo.findById(id);
        if (appOpt.isEmpty()) {
            return "redirect:/status/0";
        }
        Application app = appOpt.get();
        if (!app.getInn().equals(inn)) {
            return "redirect:/status/0";
        }
        model.addAttribute("app", app);
        return "application-detail";
    }

    @GetMapping("/pay/{id}")
    public String showPayment(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("clientInn") == null) {
            return "redirect:/login";
        }
        String inn = (String) session.getAttribute("clientInn");
        Optional<Application> appOpt = appRepo.findById(id);
        if (appOpt.isEmpty()) {
            return "redirect:/status/0";
        }
        Application app = appOpt.get();
        if (!app.getInn().equals(inn)) {
            return "redirect:/status/0";
        }
        model.addAttribute("application", app);
        return "payment";
    }

    @PostMapping("/payment/{id}")
    public String processPayment(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("clientInn") == null) {
            return "redirect:/login";
        }
        Optional<Application> appOpt = appRepo.findById(id);
        if (appOpt.isPresent()) {
            Application app = appOpt.get();
            app.setStatus("Оплачено");
            appRepo.save(app);
        }
        return "redirect:/status/0";
    }

}