package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class DataHolder {

    private final InstructorRepository instructorRepository;
    private final WorkshopRepository workshopRepository;
    private final RegistrationRepository registrationRepository;

    public DataHolder(InstructorRepository instructorRepository,
                      WorkshopRepository workshopRepository,
                      RegistrationRepository registrationRepository) {
        this.instructorRepository = instructorRepository;
        this.workshopRepository = workshopRepository;
        this.registrationRepository = registrationRepository;
    }

    private Instructor instructor(String name, String surname, String email, String expertise, String username) {
        Instructor instructor = new Instructor(name, surname, email, expertise);
        instructor.setUsername(username);
        return instructor;
    }

    @PostConstruct
    public void init() {

        if (instructorRepository.count() == 0) {

            List<Instructor> instructors = List.of(
                    instructor("John", "Smith", "john.smith@gmail.com", "Java Programming", "john.smith"),

                    instructor("Sarah", "Johnson", "sarah.johnson@gmail.com", "Spring Boot", "sarah.johnson"),

                    instructor("Michael", "Brown", "michael.brown@gmail.com", "Web Development", "michael.brown")
            );

            instructorRepository.saveAll(instructors);
        }

        Map<String, Instructor> instructors = instructorRepository.findAll()
                .stream()
                .collect(Collectors.toMap(
                        Instructor::getEmail,
                        Function.identity()
                ));

        if (workshopRepository.count() == 0) {

            List<Workshop> workshops = List.of(
                    new Workshop("Java Fundamentals", "Programming",
                            1500, 20, instructors.get("john.smith@gmail.com")),

                    new Workshop("Spring Boot", "Programming",
                            2000, 15, instructors.get("sarah.johnson@gmail.com")),

                    new Workshop("Web Development", "Web",
                            1800, 25, instructors.get("michael.brown@gmail.com")),

                    new Workshop("Database Design", "Databases",
                            1600, 10, instructors.get("john.smith@gmail.com")),

                    new Workshop("UI/UX Design", "Design",
                            1200, 12, instructors.get("michael.brown@gmail.com")),

                    new Workshop("Cyber Security", "Security",
                            2500, 8, instructors.get("sarah.johnson@gmail.com")),

                    new Workshop("Machine Learning", "AI",
                            3000, 5, instructors.get("john.smith@gmail.com")),

                    new Workshop("Cloud Computing", "Cloud",
                            2200, 10, instructors.get("sarah.johnson@gmail.com")),

                    new Workshop("Mobile Development", "Mobile",
                            1900, 0, instructors.get("michael.brown@gmail.com")),

                    new Workshop("DevOps", "Programming",
                            2300, 7, instructors.get("john.smith@gmail.com"))
            );

            workshopRepository.saveAll(workshops);
        }

        if (registrationRepository.count() == 0) {

            Map<String, Workshop> workshops = workshopRepository.findAll()
                    .stream()
                    .collect(Collectors.toMap(
                            Workshop::getTitle,
                            Function.identity()
                    ));

            List<Registration> registrations = List.of(
                    new Registration(workshops.get("Java Fundamentals"),
                            "Alice Smith", "alice@example.com", 2),

                    new Registration(workshops.get("Spring Boot"),
                            "Bob Jones", "bob@example.com", 1),

                    new Registration(workshops.get("DevOps"),
                            "Charlie Brown", "charlie@example.com", 3),

                    new Registration(workshops.get("Web Development"),
                            "Diana Prince", "diana@example.com", 1),

                    new Registration(workshops.get("Database Design"),
                            "Evan Wright", "evan@example.com", 2),

                    new Registration(workshops.get("UI/UX Design"),
                            "Fiona Gallagher", "fiona@example.com", 1),

                    new Registration(workshops.get("Cyber Security"),
                            "George Clark", "george@example.com", 2),

                    new Registration(workshops.get("Machine Learning"),
                            "Hannah Abbott", "hannah@example.com", 1),

                    new Registration(workshops.get("Cloud Computing"),
                            "Ian Malcolm", "ian@example.com", 2),

                    new Registration(workshops.get("Mobile Development"),
                            "Julia Roberts", "julia@example.com", 1)
            );

            registrationRepository.saveAll(registrations);
        }
    }
}