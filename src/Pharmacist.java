import java.util.ArrayList;
import java.util.List;

public class Pharmacist {
    private final int staffId;
    private final String name;
    private final String role = "Pharmacist";
    private final List<Medicine> medicines = new ArrayList<>();
    private final List<StockTransaction> transactions = new ArrayList<>();

    public Pharmacist(int staffId, String name) {
        this.staffId = staffId;
        this.name = name;
    }

    public void receiveStock(Medicine medicine, StockBatch batch) {
        if (!medicines.contains(medicine)) {
            medicines.add(medicine);
        }
        medicine.addBatch(batch);
        StockTransaction t = new StockTransaction();
        t.logStockIn(batch.getQuantity(), "Received batch " + batch.getBatchNo());
        transactions.add(t);
    }

    public Medicine findMedicine(String medicineName) {
        for (Medicine m : medicines) {
            if (m.getName().equalsIgnoreCase(medicineName.trim())) {
                return m;
            }
        }
        return null;
    }

    public boolean dispenseMedicine(Prescription rx) {
        List<StockTransaction> txns = new Dispensing().dispense(rx);
        transactions.addAll(txns);
        return !txns.isEmpty();
    }

    public void viewStock() {
        for (Medicine m : medicines) {
            System.out.println(m.getName() + ": " + m.getBalance() + " " + m.getUnit());
        }
    }

    public List<StockTransaction> getTransactions() { return transactions; }
    public int getStaffId() { return staffId; }
    public String getName() { return name; }
    public String getRole() { return role; }
}
