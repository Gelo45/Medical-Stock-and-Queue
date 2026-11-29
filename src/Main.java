import java.time.LocalDate;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        Staff staff = new Staff(1, "Nurse Ana", "Staff");
        Pharmacist pharmacist = createPharmacistWithStock();
        showMenu();
        if (readInt() == 1) {
            runMainFlow(staff, pharmacist);
        } else {
            System.out.println("Goodbye.");
        }
    }

    // ---------- menu ----------

    private static void showMenu() {
        System.out.println("=== Medical Stock and Queue System ===");
        System.out.println("1. Run main flow (resident visit to dispensing)");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }

    // ---------- main flow, one small method per step ----------

    private static void runMainFlow(Staff staff, Pharmacist pharmacist) {
        Resident resident = registerStep(staff);
        QueueTicket ticket = queueStep(resident);
        Consultation consultation = consultStep(staff, ticket);
        Prescription rx = prescribeStep(staff, pharmacist, consultation);
        if (rx == null) {
            return;
        }
        dispenseStep(pharmacist, rx);
        System.out.println("Main flow finished.");
    }

    private static Resident registerStep(Staff staff) {
        System.out.print("Resident name: ");
        Resident resident = staff.registerResident(sc.nextLine().trim());
        System.out.println("Registered: " + resident.getName());
        return resident;
    }

    private static QueueTicket queueStep(Resident resident) {
        QueueTicket ticket = new QueueTicket();
        ticket.issueTicket(resident);
        ticket.callNext();
        System.out.println("Queue no. " + ticket.getQueueNo() + " - " + ticket.getStatus());
        return ticket;
    }

    private static Consultation consultStep(Staff staff, QueueTicket ticket) {
        System.out.print("Diagnosis: ");
        return staff.recordConsultation(ticket, sc.nextLine().trim());
    }

    private static Prescription prescribeStep(Staff staff, Pharmacist pharmacist, Consultation c) {
        System.out.print("Medicine name: ");
        Medicine medicine = pharmacist.findMedicine(sc.nextLine());
        if (medicine == null) {
            System.out.println("Medicine not found. Flow stopped.");
            return null;
        }
        System.out.print("Quantity: ");
        return staff.prescribe(c, medicine, readInt(), "As directed");
    }

    private static void dispenseStep(Pharmacist pharmacist, Prescription rx) {
        if (pharmacist.dispenseMedicine(rx)) {
            System.out.println("Dispensed " + rx.getQuantity() + " x " + rx.getMedicine().getName());
            printLastTransactions(pharmacist, rx);
        } else {
            System.out.println("Not enough stock. Nothing dispensed.");
        }
    }

    private static void printLastTransactions(Pharmacist pharmacist, Prescription rx) {
        for (StockTransaction t : pharmacist.getTransactions()) {
            if ("OUT".equals(t.getType())) {
                System.out.println("  " + t);
            }
        }
        System.out.println("Balance now: " + rx.getMedicine().getBalance());
    }

    // ---------- helpers ----------

    private static int readInt() {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Demo data so the flow has stock to dispense. */
    private static Pharmacist createPharmacistWithStock() {
        Pharmacist p = new Pharmacist(2, "Pharmacist Ben");
        Medicine para = new Medicine(1, "Paracetamol", "tablets", 5);
        p.receiveStock(para, new StockBatch("B-002", 10, LocalDate.now().plusMonths(6), "Donation"));
        p.receiveStock(para, new StockBatch("B-001", 2, LocalDate.now().plusDays(20), "Barangay"));
        return p;
    }
}
