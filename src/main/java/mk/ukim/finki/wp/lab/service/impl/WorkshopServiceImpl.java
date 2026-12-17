package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.InstructorService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class WorkshopServiceImpl implements WorkshopService {
    private final WorkshopRepository workshopRepository;
    private final InstructorService instructorService;
    private final InstructorRepository instructorRepository;

    public WorkshopServiceImpl(WorkshopRepository repository, InstructorService instructorService, InstructorRepository instructorRepository) {
        this.workshopRepository = repository;
        this.instructorService = instructorService;
        this.instructorRepository = instructorRepository;
    }

    @Override public List<Workshop> listAll() { return workshopRepository.findAll(); }

    @Override
    public List<Workshop> search(String text, Double maxPrice) {
        String query = text == null ? "" : text.trim().toLowerCase();
        return workshopRepository.findAll().stream()
                .filter(w -> query.isEmpty() || w.getTitle().toLowerCase().contains(query) || w.getCategory().toLowerCase().contains(query))
                .filter(w -> maxPrice == null || w.getPrice() <= maxPrice)
                .toList();
    }

    @Override public List<Workshop> findAllByInstructor(Long id) { return workshopRepository.findAllByInstructor_Id(id); }

    @Override
    public Workshop saveWorkshop(String title, String category, Double price, Integer capacity, Long instructorId) {
        Instructor instructor = instructorService.findById(instructorId);
        if (instructor == null) throw new IllegalArgumentException("Instructor not found");
        return workshopRepository.save(new Workshop(title, category, price, capacity, instructor));
    }

    @Override
    public Workshop saveWorkshop(String title, String category, Double price, Integer capacity, String username) {
        Instructor instructor = instructorRepository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("Instructor not found"));
        return workshopRepository.save(new Workshop(title, category, price, capacity, instructor));
    }

    @Override
    public Workshop editWorkshop(Long id, String title, String category, Double price, Integer capacity, Long instructorId) {
        Workshop w = findById(id);
        if (w == null) throw new IllegalArgumentException("Workshop not found");
        Instructor i = instructorService.findById(instructorId);
        if (i == null) throw new IllegalArgumentException("Instructor not found");
        w.setTitle(title); w.setCategory(category); w.setPrice(price); w.setCapacity(capacity); w.setInstructor(i);
        return workshopRepository.save(w);
    }

    @Override
    public Workshop editWorkshop(Long id, String title, String category, Double price, Integer capacity, String username) {
        Workshop w = findById(id);
        if (w == null) throw new IllegalArgumentException("Workshop not found");
        Instructor i = instructorRepository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("Instructor not found"));
        w.setTitle(title); w.setCategory(category); w.setPrice(price); w.setCapacity(capacity); w.setInstructor(i);
        return workshopRepository.save(w);
    }

    @Override
    public Workshop deleteWorkshop(Long id) {
        Workshop w = findById(id);
        if (w != null) workshopRepository.delete(w);
        return w;
    }

    @Override public Workshop findById(Long id) { return workshopRepository.findById(id).orElse(null); }

    @Override
    public boolean canEdit(Long id, String username, boolean isAdmin) {
        if (isAdmin) return true;
        Workshop w = findById(id);
        return w != null && w.getInstructor() != null && username != null && username.equals(w.getInstructor().getUsername());
    }
}