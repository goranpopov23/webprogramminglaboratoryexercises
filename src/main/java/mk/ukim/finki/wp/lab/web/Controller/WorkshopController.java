package mk.ukim.finki.wp.lab.web.Controller;

import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.InstructorService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import mk.ukim.finki.wp.lab.service.impl.InstructorServiceImpl;
import mk.ukim.finki.wp.lab.service.impl.WorkshopServiceImpl;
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


    public WorkshopController(WorkshopServiceImpl workshopService, InstructorServiceImpl instructorService) {
        this.workshopService = workshopService;
        this.instructorService = instructorService;
    }

    @GetMapping
    public String getWorkshopsPage(
            @RequestParam(required = false) String text,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Long instructorId,
            @RequestParam(required = false) String errorMessage,
            Model model) {

        if (errorMessage != null && !errorMessage.isEmpty()) {
            model.addAttribute("hasError", true);
            model.addAttribute("error", errorMessage);
        } else {
            model.addAttribute("hasError", false);
        }

        if (text != null && text.isBlank()) {
            text = null;
        }

        List<Workshop> workshops;

        if (instructorId != null) {
            workshops = workshopService.findAllByInstructor(instructorId);
        } else if (text != null || maxPrice != null) {
            workshops = workshopService.search(text, maxPrice);
        } else {
            workshops = workshopService.listAll();
        }

        model.addAttribute("workshops", workshops);
        model.addAttribute("instructors", instructorService.findAll());

        // Preserve selected filter values in the page.
        model.addAttribute("text", text);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("instructorId", instructorId);

        return "listWorkshops";
    }

    @PostMapping("/add")
    public String saveWorkshop(@RequestParam String title,
                               @RequestParam String category,
                               @RequestParam Double price,
                               @RequestParam Integer capacity,
                               @RequestParam Long instructorId) {

        try {
            workshopService.saveWorkshop(title, category, price, capacity, instructorId);
            return "redirect:/workshops";
        } catch (IllegalArgumentException exception) {
            String message = URLEncoder.encode(exception.getMessage(), StandardCharsets.UTF_8);
            return "redirect:/workshops?errorMessage=" + message;
        }
    }

    @PostMapping("/edit/{workshopId}")
    public String editWorkshop(@PathVariable Long workshopId,
                               @RequestParam String title,
                               @RequestParam String category,
                               @RequestParam Double price,
                               @RequestParam Integer capacity,
                               @RequestParam Long instructorId) {

        try {
            workshopService.editWorkshop(workshopId, title, category, price, capacity, instructorId);
            return "redirect:/workshops";
        } catch (IllegalArgumentException exception) {
            String message = URLEncoder.encode(exception.getMessage(), StandardCharsets.UTF_8);
            return "redirect:/workshops?errorMessage=" + message;
        }
    }
    @PostMapping("/delete/{id}")
    public String deleteWorkshop(@PathVariable Long id) {

        workshopService.deleteWorkshop(id);

        return "redirect:/workshops";
    }

    @GetMapping("/workshop-form")
    public String getAddWorkshopPage(Model model) {

        model.addAttribute("workshop", new Workshop());
        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("formAction", "/workshops/add");

        return "workshop-form";
    }

    @GetMapping("/workshop-form/{id}")
    public String getEditWorkshopForm(@PathVariable Long id, Model model) {

        Workshop workshop = workshopService.findById(id);

        if (workshop == null) {
            return "redirect:/workshops?errorMessage=WorkshopNotFound";
        }

        model.addAttribute("workshop", workshop);
        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("formAction", "/workshops/edit/" + id);

        return "workshop-form";
    }
}
