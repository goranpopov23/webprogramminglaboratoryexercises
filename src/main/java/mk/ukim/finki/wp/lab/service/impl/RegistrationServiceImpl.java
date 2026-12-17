package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class RegistrationServiceImpl implements RegistrationService {
    private final RegistrationRepository registrationRepository;
    private final WorkshopRepository workshopRepository;

    public RegistrationServiceImpl(RegistrationRepository repository, WorkshopRepository workshops) {
        this.registrationRepository = repository;
        this.workshopRepository = workshops;
    }

    @Override
    @Transactional
    public Registration register(String title, String name, String email, int seats, String username) {
        if (title == null || title.isBlank() || name == null || name.isBlank() || email == null || email.isBlank() || seats < 1)
            throw new IllegalArgumentException("Invalid inputs for reservation.");
        Workshop workshop = workshopRepository.findByTitle(title).orElseThrow(() -> new IllegalArgumentException("Workshop not found"));
        if (registrationRepository.existsByUsernameAndWorkshop_Id(username, workshop.getId()))
            throw new IllegalArgumentException("Already registered for this workshop");
        if (seats > workshop.getCapacity()) throw new IllegalArgumentException("Not enough free seats.");
        workshop.setCapacity(workshop.getCapacity() - seats);
        workshopRepository.save(workshop);
        return registrationRepository.save(new Registration(workshop, name, email, seats, username));
    }

    @Override public List<Registration> findAll() { return registrationRepository.findAll(); }
    @Override public List<Registration> findByWorkshopCategory(String category) { return registrationRepository.findByWorkshop_Category(category); }
    @Override public List<Registration> findAllByUsername(String username) { return registrationRepository.findAllByUsername(username); }
    @Override public List<Registration> findAllByWorkshopId(Long id) { return registrationRepository.findAllByWorkshop_Id(id); }

    @Override
    @Transactional
    public void cancel(Long id, String username) {
        Registration registration = registrationRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Registration not found"));
        if (registration.getUsername() == null || !registration.getUsername().equals(username))
            throw new AccessDeniedException("You cannot cancel another user's registration");
        Workshop workshop = registration.getWorkshop();
        workshop.setCapacity(workshop.getCapacity() + registration.getNumberOfSeats());
        workshopRepository.save(workshop);
        registrationRepository.delete(registration);
    }
}