import java.time.LocalTime;

public class QueueTicket {
    private static int nextTicketId = 1;
    private static int nextQueueNo = 1;

    private int ticketId;
    private int queueNo;
    private String service = "Consultation";
    private String priorityTag;
    private String status;
    private LocalTime timeIssued;
    private Resident resident;

    public void issueTicket(Resident resident) {
        this.resident = resident;
        this.ticketId = nextTicketId++;
        this.queueNo = nextQueueNo++;
        this.priorityTag = resident.getPriorityTag();
        this.timeIssued = LocalTime.now();
        this.status = "WAITING";
    }

    public boolean prioritize() {
        return !"NORMAL".equals(priorityTag);
    }

    public void callNext() {
        updateStatus("CALLED");
    }

    public void updateStatus(String status) {
        this.status = status;
    }

    public Resident getResident() { return resident; }
    public int getTicketId() { return ticketId; }
    public int getQueueNo() { return queueNo; }
    public String getService() { return service; }
    public String getPriorityTag() { return priorityTag; }
    public String getStatus() { return status; }
    public LocalTime getTimeIssued() { return timeIssued; }
}
