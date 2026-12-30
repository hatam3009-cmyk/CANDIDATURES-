package app;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:test", "spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class AppTest {
  @Autowired MockMvc mvc;
  @Autowired Applications repo;
  @Autowired Reminders reminders;

  private JobApplication old() {
    var a = new JobApplication();
    a.company = "ACME";
    a.position = "Développeur";
    a.lastContact = LocalDate.now().minusDays(8);
    return repo.save(a);
  }
  @Test void flagsOldApplication() {
    var id = old().id;
    reminders.run();
    assertTrue(repo.findById(id).orElseThrow().reminderDue);
  }
  @Test void rejectsNonPdf() throws Exception {
    var file = new MockMultipartFile("file", "cv.pdf", "application/pdf", "bonjour".getBytes());
    mvc.perform(multipart("/api/applications/" + old().id + "/cv").file(file)).andExpect(status().isUnsupportedMediaType());
  }
}
