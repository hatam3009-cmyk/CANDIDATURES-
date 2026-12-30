package app;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface Applications extends JpaRepository<JobApplication, Long> {
  List<JobApplication> findByStatusAndLastContactLessThanEqual(JobApplication.Status status, LocalDate date);
}
