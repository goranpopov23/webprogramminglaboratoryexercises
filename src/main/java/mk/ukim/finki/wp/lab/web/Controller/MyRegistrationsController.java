package mk.ukim.finki.wp.lab.web.Controller;

import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class MyRegistrationsController {
    private final RegistrationService registrationService;
    public MyRegistrationsController(RegistrationService registrationService) { this.registrationService = registrationService; }

    @GetMapping("/my-registrations")
    public String myRegistrations(HttpServletRequest request, Model model) {
        model.addAttribute("registrations", registrationService.findAllByUsername(request.getRemoteUser()));
        return "myRegistrations";
    }

    @PostMapping("/my-registrations/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpServletRequest request) {
        registrationService.cancel(id, request.getRemoteUser());
        return "redirect:/my-registrations";
    }
}