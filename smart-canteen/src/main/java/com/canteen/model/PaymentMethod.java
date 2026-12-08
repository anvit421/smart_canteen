package com.canteen.model;

/** NOTE: Only CASH is a real-world method (paid at the counter). UPI/CARD are SIMULATED for the demo. */
public enum PaymentMethod {
    CASH("Cash (pay at counter)", false),
    UPI_SIMULATED("UPI (simulated)", true),
    CARD_SIMULATED("Card (simulated)", true);

    private final String label;
    private final boolean simulated;
    PaymentMethod(String label, boolean simulated) { this.label = label; this.simulated = simulated; }
    public String getLabel() { return label; }
    public boolean isSimulated() { return simulated; }
    @Override public String toString() { return label; }
}
