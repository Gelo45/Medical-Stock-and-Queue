import java.time.LocalDate;

public class StockBatch {
    private final String batchNo;
    private int quantity;
    private final LocalDate expiryDate;
    private final String source;

    public StockBatch(String batchNo, int quantity, LocalDate expiryDate, String source) {
        this.batchNo = batchNo;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.source = source;
    }

    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    public boolean isNearExpiry() {
        return !isExpired() && expiryDate.isBefore(LocalDate.now().plusDays(30));
    }

    public boolean isUsable() {
        return quantity > 0 && !isExpired();
    }

    public void deduct(int qty) {
        if (qty <= 0 || qty > quantity) {
            throw new IllegalArgumentException("Invalid deduction: " + qty);
        }
        quantity -= qty;
    }

    public String getBatchNo() { return batchNo; }
    public int getQuantity() { return quantity; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getSource() { return source; }
}
