package mk.ukim.finki.wp.lab.web.Controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestHeader;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
public class RegistrationController {
    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/registration")
    public String register(@RequestParam String workshopTitle, @RequestParam String participantName,
            @RequestParam String participantEmail, @RequestParam Integer numSeats,
            HttpServletRequest request, @RequestHeader(value="User-Agent", required=false) String userAgent,
            Model model) {
        try {
            Registration registration = registrationService.register(workshopTitle, participantName,
                    participantEmail, numSeats, request.getRemoteUser());
            model.addAttribute("registration", registration);
            model.addAttribute("ipAddress", request.getRemoteAddr());
            model.addAttribute("userAgent", userAgent);
            return "registrationConfirmation";
        } catch (IllegalArgumentException e) {
            return "redirect:/workshops?errorMessage=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }
}