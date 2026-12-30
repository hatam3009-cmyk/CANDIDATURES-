package app;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
@Component
public class Reminders {
  private final Applications repo;
  Reminders(Applications repo) { this.repo = repo; }

  /** Au démarrage puis toutes les heures : relance à faire après 7 jours sans nouvelles. */
  @Scheduled(fixedRate = 1, timeUnit = TimeUnit.HOURS)
  public void run() {
    var late = repo.findByStatusAndLastContactLessThanEqual(JobApplication.Status.SENT, LocalDate.now().minusDays(7));
    late.forEach(a -> a.reminderDue = true);
    repo.saveAll(late);
  }
}
