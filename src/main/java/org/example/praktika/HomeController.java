package org.example.praktika;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class HomeController {
    private final ApplicationRepository repo;

    public HomeController(ApplicationRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/payment/{id}")
    public String paymentPage(@PathVariable Long id, Model model) {
        Application app = repo.findById(id).orElseThrow();
        model.addAttribute("app", app);
        return "payment";
    }

    @GetMapping("/status/{id}")
    public String status(@PathVariable Long id, HttpSession session, Model model) {
        String clientInn = (String) session.getAttribute("clientInn");
        if (clientInn == null) {
            return "redirect:/login";
        }
        if (id > 0) {
            Application currentApp = repo.findById(id).orElseThrow();
            if (currentApp.getStatus() != null && "Ожидает оплаты".equals(currentApp.getStatus().trim())) {
                currentApp.setStatus("Оплачено, на подписи у директора");
                repo.save(currentApp);
            }
        }
        List<Application> userRequests = repo.findAll().stream()
                .filter(app -> clientInn.equals(app.getInn()))
                .toList();
        model.addAttribute("applications", userRequests);
        return "status";
    }
}