public class Prescription {
    private static int nextId = 1;

    private final int rxId;
    private final Medicine medicine;
    private final int quantity;
    private final String instructions;

    public Prescription(Medicine medicine, int quantity, String instructions) {
        this.rxId = nextId++;
        this.medicine = medicine;
        this.quantity = quantity;
        this.instructions = instructions;
    }

    public boolean checkAvailability() {
        return medicine.getBalance() >= quantity;
    }

    public int getRxId() { return rxId; }
    public Medicine getMedicine() { return medicine; }
    public int getQuantity() { return quantity; }
    public String getInstructions() { return instructions; }
}
