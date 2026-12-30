package app;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/applications")
public class Api {
  record NewApplication(String company, String position) {}
  private final Applications repo;
  Api(Applications repo) { this.repo = repo; }

  @GetMapping
  List<JobApplication> list() { return repo.findAll(); }

  @PostMapping @ResponseStatus(HttpStatus.CREATED)
  JobApplication create(@RequestBody NewApplication in) {
    if (in.company() == null || in.company().isBlank() || in.position() == null || in.position().isBlank())
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    var a = new JobApplication();
    a.company = in.company();
    a.position = in.position();
    return repo.save(a);
  }
  // Changer le statut ou noter une relance remet le délai à zéro.
  @PutMapping("/{id}/status/{status}")
  JobApplication status(@PathVariable long id, @PathVariable JobApplication.Status status) {
    var a = find(id);
    a.status = status;
    a.lastContact = LocalDate.now();
    a.reminderDue = false;
    return repo.save(a);
  }
  @PostMapping("/{id}/cv")
  JobApplication upload(@PathVariable long id, @RequestParam MultipartFile file) throws IOException {
    var bytes = file.getBytes();
    if (bytes.length < 5 || !new String(bytes, 0, 5).equals("%PDF-"))
      throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "PDF uniquement");
    var a = find(id);
    a.cv = bytes;
    a.hasCv = true;
    return repo.save(a);
  }
  @GetMapping("/{id}/cv")
  ResponseEntity<byte[]> download(@PathVariable long id) {
    var a = find(id);
    if (a.cv == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=cv-" + id + ".pdf").body(a.cv);
  }
  private JobApplication find(long id) {
    return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  }
}
