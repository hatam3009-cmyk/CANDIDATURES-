package app;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity
public class JobApplication {
  public enum Status { SENT, INTERVIEW, ACCEPTED, REJECTED }
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @Column(nullable = false) public String company;
  @Column(nullable = false) public String position;
  @Enumerated(EnumType.STRING) public Status status = Status.SENT;
  public LocalDate lastContact = LocalDate.now();
  public boolean reminderDue;
  public boolean hasCv;
  @JsonIgnore @Column(length = 5_242_880) public byte[] cv;
}
