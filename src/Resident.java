import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Resident {
    private static int nextId = 1;

    private final int residentId;
    private final String name;
    private LocalDate birthDate;
    private String address;
    private String priorityTag = "NORMAL";
    private final List<Consultation> history = new ArrayList<>();

    public Resident(String name) {
        this.residentId = nextId++;
        this.name = name;
    }

    public void addVisit(Consultation consultation) {
        history.add(consultation);
    }

    public List<Consultation> getHistory() { return history; }
    public int getResidentId() { return residentId; }
    public String getName() { return name; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getAddress() { return address; }
    public String getPriorityTag() { return priorityTag; }
}
