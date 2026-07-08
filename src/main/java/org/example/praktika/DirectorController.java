package org.example.praktika;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.apache.poi.xwpf.usermodel.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Controller
public class DirectorController {
    private final ApplicationRepository repo;
    public DirectorController(ApplicationRepository repo){
        this.repo=repo;
    }
    @GetMapping("/director/login")
    public String Loginpage(){
        return "director-login";
    }
    @PostMapping("/director/login")
    public String handleDirectorLogin(@RequestParam String pin, HttpSession session, Model model) {
        if ("1234".equals(pin)) {
            session.setAttribute("directorLoggedIn", true);
            return "redirect:/director/dashboard";
        }
        model.addAttribute("error", "Неверный ПИН-код директора!");
        return "director-login";
    }
    @GetMapping("/director/easy-login")
    public String easyLogin(HttpSession session) {
        session.setAttribute("directorLoggedIn", true);
        return "redirect:/director/dashboard";
    }
    @GetMapping("/director/dashboard")
    public String dashboard(Model model, HttpSession session){
        if (session.getAttribute("directorLoggedIn") == null) {
            return "redirect:/director/login";
        }
        List<Application> apps = repo.findAll();
        model.addAttribute("applications", apps);
        return "director-dashboard";
    }
    @PostMapping("/director/approve/{id}")
    public String approve(@PathVariable Long id, HttpSession session){
        if (session.getAttribute("directorLoggedIn") == null) {
            return "redirect:/director/login";
        }
        Application app = repo.findById(id).orElseThrow();
        app.setStatus("Одобрено");
        repo.save(app);
        return "redirect:/director/preview/" + id;
    }
    @PostMapping("/director/reject/{id}")
    public String reject(@PathVariable Long id, @RequestParam("reason") String reason, HttpSession session){
        if (session.getAttribute("directorLoggedIn") == null) {
            return "redirect:/director/login";
        }
        Application app = repo.findById(id).orElseThrow();
        app.setStatus("Отклонено");
        app.setRejectReason(reason);
        repo.save(app);
        return "redirect:/director/preview/" + id;
    }
    @GetMapping("/director/preview/{id}")
    public String previewPage(@PathVariable Long id, Model model) {
        Application app = repo.findById(id).orElseThrow();
        if (app.getPageCount() == null || app.getPageCount() == 0) {
            app.setPageCount(1);
        }
        model.addAttribute("app", app);
        return "director-preview";
    }
    @GetMapping("/director/download/{id}")
    public void downloadWord(@PathVariable Long id, HttpServletResponse response) throws IOException {
        Application app = repo.findById(id).orElseThrow();
        XWPFDocument document = new XWPFDocument();
        int totalPages = (app.getPageCount() != null && app.getPageCount() > 0) ? app.getPageCount() : 1;
        for (int i = 1; i <= totalPages; i++) {
            XWPFParagraph p = document.createParagraph();
            XWPFRun r = p.createRun();
            r.setFontSize(12);
            if (i == 1) {
                p.setAlignment(ParagraphAlignment.CENTER);
                r.setBold(true);
                r.setFontSize(16);
                r.setText("МИНИСТЕРСТВО ГОСУДАРСТВЕННЫХ УСЛУГ");
                r.addCarriageReturn();
                r.setText("ОФИЦИАЛЬНЫЙ ЭЛЕКТРОННЫЙ ДОКУМЕНТ №" + app.getId());
                XWPFParagraph pBody = document.createParagraph();
                XWPFRun rBody = pBody.createRun();
                rBody.setText("Тип документа: " + app.getDocumentType());
                rBody.addCarriageReturn();
                rBody.setText("Заявитель: " + app.getLastName() + " " + app.getFirstName() + " " + app.getMiddleName());
                rBody.addCarriageReturn();
                rBody.setText("ИНН: " + app.getInn());
            } else if (i == totalPages) {
                p.setAlignment(ParagraphAlignment.LEFT);
                r.setBold(true);
                r.setText("Раздел " + i + ". Финальное электронное заверение руководства");
                XWPFParagraph pSeal = document.createParagraph();
                pSeal.setBorderBottom(Borders.DOUBLE);
                pSeal.setBorderTop(Borders.DOUBLE);
                pSeal.setBorderLeft(Borders.DOUBLE);
                pSeal.setBorderRight(Borders.DOUBLE);
                XWPFRun rSeal = pSeal.createRun();
                rSeal.setBold(true);
                rSeal.setColor("1E3A8A");
                rSeal.setText(" [ ЭЛЕКТРОННАЯ ПЕЧАТЬ ] ");
                rSeal.addCarriageReturn();
                rSeal.setText(" ДОКУМЕНТ ОДОБРЕН И ПОДПИСАН ДИРЕКТОРОМ ");
                rSeal.addCarriageReturn();
                rSeal.setText(" ПОДТВЕРЖДЕННЫЙ ОБЪЕМ: " + totalPages + " СТР. ");
                rSeal.addCarriageReturn();
                rSeal.setText(" ЦИФРОВОЙ КЛЮЧ: ID-" + app.getId() + "HOP" + totalPages + "STR");
            } else {
                p.setAlignment(ParagraphAlignment.LEFT);
                r.setBold(false);
                r.setText("Раздел " + i + ". Доп страница");
                r.addCarriageReturn();
                r.setText(" Оллололо");
            }
            if (i < totalPages) {
                document.createParagraph().setPageBreak(true);
            }
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        response.setHeader("Content-Disposition", "attachment; filename=document_id_" + id + ".docx");
        document.write(response.getOutputStream());
        document.close();
    }
}