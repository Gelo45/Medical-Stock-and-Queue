import java.util.ArrayList;
import java.util.List;

public class Medicine {
    private final int medicineId;
    private final String name;
    private final String unit;
    private final int minLevel;
    private final List<StockBatch> batches = new ArrayList<>();

    public Medicine(int medicineId, String name, String unit, int minLevel) {
        this.medicineId = medicineId;
        this.name = name;
        this.unit = unit;
        this.minLevel = minLevel;
    }

    public void addBatch(StockBatch batch) {
        batches.add(batch);
    }

    public int getBalance() {
        int total = 0;
        for (StockBatch b : batches) {
            if (b.isUsable()) {
                total += b.getQuantity();
            }
        }
        return total;
    }

    public boolean isLowStock() {
        return getBalance() <= minLevel;
    }

    public List<StockBatch> getBatches() { return batches; }
    public int getMedicineId() { return medicineId; }
    public String getName() { return name; }
    public String getUnit() { return unit; }
    public int getMinLevel() { return minLevel; }
}
