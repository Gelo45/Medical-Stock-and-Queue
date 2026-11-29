package rhu;

import rhu.model.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CoreClassesTest {

    static int passed = 0;
    static int failed = 0;

    // Display test results
    static void check(String testName, boolean condition) {
        if (condition) {
            System.out.println("[PASS] " + testName);
            passed++;
        } else {
            System.out.println("[FAIL] " + testName);
            failed++;
        }
    }

    // Test invalid inputs
    static void checkInvalid(String testName, Runnable action) {
        try {
            action.run();
            check(testName, false);
        } catch (IllegalArgumentException e) {
            check(testName, true);
        }
    }

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println(" MEDICAL STOCK AND QUEUE SYSTEM TESTS");
        System.out.println("======================================");

        // 1. STAFF TEST
        Staff nurse = new Staff(1, "Ana Santos",
                "Nurse", "password123");

        check("Staff login with correct password",
                nurse.login("password123"));

        check("Staff login with incorrect password",
                !nurse.login("wrongpassword"));

        // 2. ADMIN TEST
        Admin admin = new Admin(1, "Admin Reyes",
                "admin@rhu.ph", "admin123");

        admin.manageAccounts(nurse);

        check("Admin login",
                admin.login("admin123"));

        check("Admin account management",
                admin.getStaff().size() == 1);

        // 3. PHARMACIST TEST
        Pharmacist pharmacist = new Pharmacist(2,
                "Ben Cruz", "Pharmacist", "pharma123");

        check("Pharmacist login",
                pharmacist.login("pharma123"));

        check("Pharmacist incorrect login",
                !pharmacist.login("wrong"));

        // 4. RESIDENT TEST
        Resident resident = new Resident(1,
                "Maria Santos",
                LocalDate.of(1990, 5, 10),
                "Sorsogon",
                "NONE");

        check("Resident information",
                resident.getName().equals("Maria Santos"));

        check("Resident history initially empty",
                resident.getHistory().isEmpty());

        // 5. QUEUE TICKET TEST
        QueueTicket ticket = new QueueTicket(
                1, 101, "Consultation", resident);

        ticket.issueTicket();

        check("Queue ticket issued",
                ticket.getStatus().equals("WAITING"));

        check("Queue ticket has issue time",
                ticket.getTimeIssued() != null);

        ticket.callNext();

        check("Queue ticket called",
                ticket.getStatus().equals("CALLED"));

        ticket.updateStatus("DONE");

        check("Queue ticket updated",
                ticket.getStatus().equals("DONE"));

        // 6. CONSULTATION TEST
        Consultation consultation = new Consultation(
                1, LocalDate.now(), nurse, resident, ticket);

        consultation.recordVisit(
                "Fever", "Rest and drink water");

        check("Consultation diagnosis recorded",
                consultation.getDiagnosis().equals("Fever"));

        check("Consultation notes recorded",
                consultation.getNotes().equals("Rest and drink water"));

        resident.addConsultation(consultation);

        check("Resident consultation history updated",
                resident.getHistory().size() == 1);

        // 7. MEDICINE TEST
        Medicine medicine = new Medicine(
                1, "Paracetamol", "Tablet", 10);

        check("Medicine initially has zero stock",
                medicine.getBalance() == 0);

        check("Medicine low stock detection",
                medicine.isLowStock());

        // 8. STOCK BATCH TEST
        StockBatch batch1 = new StockBatch(
                "B001", 20,
                LocalDate.now().plusDays(60),
                "DOH", medicine);

        check("Stock batch added to medicine",
                medicine.getBatches().size() == 1);

        check("Stock batch initial quantity",
                batch1.getQuantity() == 20);

        batch1.add(10);

        check("Stock batch quantity increased",
                batch1.getQuantity() == 30);

        batch1.deduct(5);

        check("Stock batch quantity deducted",
                batch1.getQuantity() == 25);

        checkInvalid("Invalid stock addition rejected",
                () -> batch1.add(0));

        checkInvalid("Negative stock addition rejected",
                () -> batch1.add(-5));

        checkInvalid("Negative stock deduction rejected",
                () -> batch1.deduct(-5));

        checkInvalid("Deduction beyond available stock rejected",
                () -> batch1.deduct(100));

        // 9. STOCK TRANSACTION TEST
        StockTransaction stockIn = new StockTransaction(
                1, "IN", 10, "Stock delivery",
                batch1, pharmacist);

        stockIn.logStockIn();

        check("Stock-in transaction recorded",
                batch1.getQuantity() == 35);

        check("Pharmacist transaction history updated",
                pharmacist.getTransactions().size() == 1);

        StockTransaction stockOut = new StockTransaction(
                2, "OUT", 5, "Stock release",
                batch1, pharmacist);

        stockOut.logStockOut();

        check("Stock-out transaction recorded",
                batch1.getQuantity() == 30);

        check("Transaction type recorded",
                stockOut.getType().equals("OUT"));

        // 10. PRESCRIPTION TEST
        Prescription prescription = new Prescription(
                1, 5, "Take as prescribed", medicine);

        check("Prescription medicine availability",
                prescription.checkAvailability());

        Prescription unavailablePrescription = new Prescription(
                2, 1000, "Take as prescribed", medicine);

        check("Insufficient medicine detected",
                !unavailablePrescription.checkAvailability());

        // 11. DISPENSING TEST
        StockBatch batch2 = new StockBatch(
                "B002", 10,
                LocalDate.now().plusDays(30),
                "Municipal", medicine);

        Prescription dispensingPrescription = new Prescription(
                3, 5, "Take as prescribed", medicine);

        Dispensing dispensing = new Dispensing(
                1, dispensingPrescription, pharmacist);

        check("FEFO selects earliest-expiring batch",
                dispensing.selectBatchFEFO() == batch2);

        dispensing.dispense(3);

        check("Medicine successfully dispensed",
                dispensing.getQtyGiven() == 5);

        check("Dispensing transaction created",
                dispensing.getTransaction() != null);

        check("Dispensed stock deducted",
                batch2.getQuantity() == 5);

        check("Pharmacist dispensing history updated",
                pharmacist.getDispensings().size() == 1);

        // 12. ALERT TEST
        Alert alert = new Alert(
                1, "LOW_STOCK",
                "Paracetamol is low in stock",
                medicine, null);

        alert.raiseAlert();

        check("Alert successfully raised",
                alert.getDateRaised() != null);

        // 13. REPORT TEST
        Database database = new Database(
                "rhu_db", "localhost");

        List<StockTransaction> transactions =
                new ArrayList<>(pharmacist.getTransactions());

        Report report = new Report(
                1, "inventory", "November 2026",
                transactions, database);

        report.generate();

        check("Report successfully generated",
                report.getGeneratedOn() != null);

        check("Report transaction source available",
                report.getSource().size() == transactions.size());

        admin.addReport(report);

        check("Admin report list updated",
                admin.viewReports().size() == 1);

        // 14. DATABASE TEST
        check("Database name",
                database.getDbName().equals("rhu_db"));

        check("Database host",
                database.getHost().equals("localhost"));

        // These methods are placeholders in the current project.
        database.connect();
        database.saveData();
        database.loadData();
        database.backup();

        check("Database placeholder methods execute",
                true);

        // FINAL TEST SUMMARY
        System.out.println("\n======================================");
        System.out.println("           TEST SUMMARY");
        System.out.println("======================================");

        System.out.println("Total Passed: " + passed);
        System.out.println("Total Failed: " + failed);
        System.out.println("Total Tests:  " + (passed + failed));

        if (failed == 0) {
            System.out.println("\nALL TESTS PASSED!");
        } else {
            System.out.println("\nSOME TESTS FAILED!");
        }

        System.out.println("======================================");
    }
}
