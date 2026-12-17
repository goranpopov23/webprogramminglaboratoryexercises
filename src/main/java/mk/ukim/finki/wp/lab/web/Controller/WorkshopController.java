package mk.ukim.finki.wp.lab.web.Controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.InstructorService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
@RequestMapping("/workshops")
public class WorkshopController {
    private final WorkshopService workshopService;
    private final InstructorService instructorService;

    public WorkshopController(WorkshopService workshopService, InstructorService instructorService) {
        this.workshopService = workshopService;
        this.instructorService = instructorService;
    }

    @GetMapping
    public String getWorkshopsPage(@RequestParam(required=false) String text,
            @RequestParam(required=false) Double maxPrice,
            @RequestParam(required=false) Long instructorId,
            @RequestParam(required=false) String errorMessage,
            HttpServletRequest request, Model model) {
        if (errorMessage != null && !errorMessage.isEmpty()) model.addAttribute("errorMessage", errorMessage);
        if (text != null && text.isBlank()) text = null;
        List<Workshop> workshops;
        if (instructorId != null) workshops = workshopService.findAllByInstructor(instructorId);
        else if (text != null || maxPrice != null) workshops = workshopService.search(text, maxPrice);
        else workshops = workshopService.listAll();
        model.addAttribute("workshops", workshops);
        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("text", text);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("instructorId", instructorId);
        model.addAttribute("currentUsername", request.getRemoteUser());
        return "listWorkshops";
    }

    @PostMapping("/add")
    public String saveWorkshop(@RequestParam String title, @RequestParam String category,
            @RequestParam Double price, @RequestParam Integer capacity,
            @RequestParam(required=false) Long instructorId, Authentication authentication,
            HttpServletRequest request) {
        try {
            if (request.isUserInRole("INSTRUCTOR"))
                workshopService.saveWorkshop(title, category, price, capacity, authentication.getName());
            else
                workshopService.saveWorkshop(title, category, price, capacity, instructorId);
            return "redirect:/workshops";
        } catch (IllegalArgumentException e) {
            return "redirect:/workshops?errorMessage=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PostMapping("/edit/{workshopId}")
    public String editWorkshop(@PathVariable Long workshopId, @RequestParam String title,
            @RequestParam String category, @RequestParam Double price, @RequestParam Integer capacity,
            @RequestParam(required=false) Long instructorId, Authentication authentication,
            HttpServletRequest request) {
        if (!workshopService.canEdit(workshopId, request.getRemoteUser(), request.isUserInRole("ADMIN")))
            throw new AccessDeniedException("You cannot edit this workshop");
        try {
            if (request.isUserInRole("INSTRUCTOR"))
                workshopService.editWorkshop(workshopId, title, category, price, capacity, authentication.getName());
            else
                workshopService.editWorkshop(workshopId, title, category, price, capacity, instructorId);
            return "redirect:/workshops";
        } catch (IllegalArgumentException e) {
            return "redirect:/workshops?errorMessage=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/delete/{id}")
    public String deleteWorkshop(@PathVariable Long id) {
        workshopService.deleteWorkshop(id);
        return "redirect:/workshops";
    }

    @GetMapping("/workshop-form")
    public String getAddWorkshopPage(Model model, HttpServletRequest request) {
        model.addAttribute("workshop", new Workshop());
        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("formAction", "/workshops/add");
        model.addAttribute("isInstructor", request.isUserInRole("INSTRUCTOR"));
        if (request.isUserInRole("INSTRUCTOR")) model.addAttribute("currentInstructor", instructorService.findAll().stream()
                .filter(i -> i.getUsername().equals(request.getRemoteUser())).findFirst().orElse(null));
        return "workshop-form";
    }

    @GetMapping("/workshop-form/{id}")
    public String getEditWorkshopForm(@PathVariable Long id, Model model, HttpServletRequest request) {
        if (!workshopService.canEdit(id, request.getRemoteUser(), request.isUserInRole("ADMIN")))
            throw new AccessDeniedException("You cannot edit this workshop");
        Workshop workshop = workshopService.findById(id);
        if (workshop == null) return "redirect:/workshops?errorMessage=WorkshopNotFound";
        model.addAttribute("workshop", workshop);
        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("formAction", "/workshops/edit/" + id);
        model.addAttribute("isInstructor", request.isUserInRole("INSTRUCTOR"));
        return "workshop-form";
    }
}