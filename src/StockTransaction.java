import java.time.LocalDate;

public class StockTransaction {
    private static int nextId = 1;

    private final int txnId;
    private String type;
    private int qty;
    private LocalDate txnDate;
    private String remarks;

    public StockTransaction() {
        this.txnId = nextId++;
    }

    public void logStockIn(int qty, String remarks) {
        record("IN", qty, remarks);
    }

    public void logStockOut(int qty, String remarks) {
        record("OUT", qty, remarks);
    }

    private void record(String type, int qty, String remarks) {
        this.type = type;
        this.qty = qty;
        this.remarks = remarks;
        this.txnDate = LocalDate.now();
    }

    public int getTxnId() { return txnId; }
    public String getType() { return type; }
    public int getQty() { return qty; }
    public LocalDate getTxnDate() { return txnDate; }
    public String getRemarks() { return remarks; }

    @Override
    public String toString() {
        return "TXN#" + txnId + " " + type + " " + qty + " (" + remarks + ")";
    }
}
