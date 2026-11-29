import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Consultation {
    private static int nextId = 1;

    private final int consultId;
    private LocalDate visitDate;
    private String diagnosis;
    private String notes = "";
    private final List<Prescription> prescriptions = new ArrayList<>();

    public Consultation() {
        this.consultId = nextId++;
    }

    public void recordVisit(String diagnosis) {
        this.visitDate = LocalDate.now();
        this.diagnosis = diagnosis;
    }

    public void addPrescription(Prescription rx) {
        prescriptions.add(rx);
    }

    public int getConsultId() { return consultId; }
    public LocalDate getVisitDate() { return visitDate; }
    public String getDiagnosis() { return diagnosis; }
    public String getNotes() { return notes; }
    public List<Prescription> getPrescriptions() { return prescriptions; }
}
