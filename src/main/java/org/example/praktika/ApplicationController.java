package org.example.praktika;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ApplicationController {

    private final ApplicationRepository repo;
    private final CitizenRepository citizenRepo;

    public ApplicationController(ApplicationRepository repo, CitizenRepository citizenRepo) {
        this.repo = repo;
        this.citizenRepo = citizenRepo;
    }

    @GetMapping("/apply")
    public String showApplyPage(HttpSession session, Model model) {
        String clientInn = (String) session.getAttribute("clientInn");
        if (clientInn == null) {
            return "redirect:/login";
        }
        return "apply";
    }

    @PostMapping("/apply")
    public String handleApply(
            @RequestParam String phone,
            @RequestParam String email,
            @RequestParam String documentType,
            HttpSession session,
            Model model) {

        String clientInn = (String) session.getAttribute("clientInn");
        if (clientInn == null) {
            return "redirect:/login";
        }

        try {
            Citizen citizen = citizenRepo.findById(clientInn).orElseThrow();

            String fullname = citizen.getFullname() != null ? citizen.getFullname() : "";
            String[] nameParts = fullname.split(" ");

            String lastName = nameParts.length > 0 ? nameParts[0] : "";
            String firstName = nameParts.length > 1 ? nameParts[1] : "";
            String middleName = nameParts.length > 2 ? nameParts[2] : "";

            Application app = new Application();
            app.setInn(clientInn);
            app.setLastName(lastName);
            app.setFirstName(firstName);
            app.setMiddleName(middleName);
            app.setBirthDate("Указана в паспорте");
            app.setPhone(phone);
            app.setEmail(email);
            app.setDocumentType(documentType);
            app.setStatus("На проверке у сотрудника");
            app.setPageCount(0);

            repo.save(app);
            return "redirect:/status/0";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Ошибка при сохранении заявки: " + e.getMessage());
            return "apply";
        }
    }
}