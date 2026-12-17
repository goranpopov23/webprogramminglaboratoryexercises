package mk.ukim.finki.wp.lab.service;

import mk.ukim.finki.wp.lab.model.Workshop;
import java.util.List;

public interface WorkshopService {
    List<Workshop> listAll();
    List<Workshop> search(String text, Double maxPrice);
    List<Workshop> findAllByInstructor(Long instructorId);
    Workshop saveWorkshop(String title, String category, Double price, Integer capacity, Long instructorId);
    Workshop saveWorkshop(String title, String category, Double price, Integer capacity, String instructorUsername);
    Workshop editWorkshop(Long workshopId, String title, String category, Double price, Integer capacity, Long instructorId);
    Workshop editWorkshop(Long workshopId, String title, String category, Double price, Integer capacity, String instructorUsername);
    Workshop deleteWorkshop(Long id);
    Workshop findById(Long id);
    boolean canEdit(Long workshopId, String username, boolean isAdmin);
}