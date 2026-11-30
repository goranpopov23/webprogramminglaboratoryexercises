package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.InstructorService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkshopServiceImpl implements WorkshopService {
    private final WorkshopRepository workshopRepository;
    private final InstructorService instructorService;

    public WorkshopServiceImpl(WorkshopRepository repository, InstructorServiceImpl instructorService){
        workshopRepository = repository;
        this.instructorService = instructorService;
    }

    @Override
    public List<Workshop> listAll() {
        return this.workshopRepository.findAll();
    }

    @Override
    public List<Workshop> search(String text, Double maxPrice) {
        return this.workshopRepository.findAllByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrPriceLessThanEqual(text, text, maxPrice);
    }

    @Override
    public List<Workshop> findAllByInstructor(Long instructorId) {
        return this.workshopRepository.findAllByInstructor_Id(instructorId);
    }

    @Override
    public Workshop saveWorkshop(String title, String category, Double price,
                                 Integer capacity, Long instructorId) {

        Instructor instructor = instructorService.findById(instructorId);

        if (instructor == null) {
            throw new IllegalArgumentException("Instructor not found");
        }

        Workshop workshop = new Workshop(title, category, price, capacity, instructor);

        return workshopRepository.save(workshop);
    }

    @Override
    public Workshop editWorkshop(Long workshopId, String title, String category, Double price, Integer capacity, Long instructorId) {
        Workshop workshop = workshopRepository.findById(workshopId).orElse(null);

        if (workshop == null) {
            throw new IllegalArgumentException("Workshop not found");
        }

        Instructor instructor = instructorService.findById(instructorId);

        if (instructor == null) {
            throw new IllegalArgumentException("Instructor not found");
        }

        workshop.setTitle(title);
        workshop.setCategory(category);
        workshop.setPrice(price);
        workshop.setCapacity(capacity);
        workshop.setInstructor(instructor);

        return workshopRepository.save(workshop);
    }

    @Override
    public Workshop deleteWorkshop(Long id) {
        Workshop workshop = workshopRepository.findById(id).orElse(null);

        workshopRepository.deleteById(id);

        return workshop;
    }

    @Override
    public Workshop findById(Long id) {
        return workshopRepository.findById(id).orElse(null);
    }
}
