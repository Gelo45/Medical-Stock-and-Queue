import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Dispensing {
    private static int nextId = 1;

    private final int dispenseId;
    private int qtyGiven;
    private LocalDate dispDate;

    public Dispensing() {
        this.dispenseId = nextId++;
    }

    /** Dispenses the prescription batch by batch (FEFO). Returns one stock-out txn per batch used. */
    public List<StockTransaction> dispense(Prescription rx) {
        List<StockTransaction> txns = new ArrayList<>();
        if (!rx.checkAvailability()) {
            return txns;
        }
        int remaining = rx.getQuantity();
        while (remaining > 0) {
            StockBatch batch = selectBatchFEFO(rx.getMedicine());
            int take = Math.min(remaining, batch.getQuantity());
            batch.deduct(take);
            txns.add(logOut(take, rx, batch));
            remaining -= take;
        }
        qtyGiven = rx.getQuantity();
        dispDate = LocalDate.now();
        return txns;
    }

    /** First-Expiry-First-Out: usable batch with the earliest expiry date. */
    public StockBatch selectBatchFEFO(Medicine medicine) {
        StockBatch best = null;
        for (StockBatch b : medicine.getBatches()) {
            if (b.isUsable() && (best == null || b.getExpiryDate().isBefore(best.getExpiryDate()))) {
                best = b;
            }
        }
        return best;
    }

    private StockTransaction logOut(int qty, Prescription rx, StockBatch batch) {
        StockTransaction t = new StockTransaction();
        t.logStockOut(qty, "Rx " + rx.getRxId() + " from batch " + batch.getBatchNo());
        return t;
    }

    public int getDispenseId() { return dispenseId; }
    public int getQtyGiven() { return qtyGiven; }
    public LocalDate getDispDate() { return dispDate; }
}
