public class Staff {
    private final int staffId;
    private final String name;
    private final String role;

    public Staff(int staffId, String name, String role) {
        this.staffId = staffId;
        this.name = name;
        this.role = role;
    }

    public Resident registerResident(String residentName) {
        return new Resident(residentName);
    }

    public Consultation recordConsultation(QueueTicket ticket, String diagnosis) {
        Consultation consultation = new Consultation();
        consultation.recordVisit(diagnosis);
        ticket.getResident().addVisit(consultation);
        ticket.updateStatus("CONSULTED");
        return consultation;
    }

    public Prescription prescribe(Consultation consultation, Medicine medicine,
                                  int quantity, String instructions) {
        Prescription rx = new Prescription(medicine, quantity, instructions);
        consultation.addPrescription(rx);
        return rx;
    }

    public int getStaffId() { return staffId; }
    public String getName() { return name; }
    public String getRole() { return role; }
}
