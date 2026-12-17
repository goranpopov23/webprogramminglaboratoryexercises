package mk.ukim.finki.wp.lab.web.Controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/my-workshops")
public class InstructorDashboardController {
    private final WorkshopService workshopService;
    private final RegistrationService registrationService;
    public InstructorDashboardController(WorkshopService workshopService, RegistrationService registrationService) {
        this.workshopService = workshopService;
        this.registrationService = registrationService;
    }

    @GetMapping
    public String myWorkshops(HttpServletRequest request, Model model) {
        List<Workshop> workshops = workshopService.listAll().stream()
                .filter(w -> w.getInstructor() != null && request.getRemoteUser().equals(w.getInstructor().getUsername())).toList();
        model.addAttribute("workshops", workshops);
        model.addAttribute("registrationService", registrationService);
        return "myWorkshops";
    }

    @GetMapping("/{id}/participants")
    public String participants(@PathVariable Long id, HttpServletRequest request, Model model) {
        if (!workshopService.canEdit(id, request.getRemoteUser(), false))
            throw new AccessDeniedException("This workshop does not belong to you");
        Workshop workshop = workshopService.findById(id);
        model.addAttribute("workshop", workshop);
        model.addAttribute("participants", registrationService.findAllByWorkshopId(id));
        return "workshopParticipants";
    }
}