package com.canteen.model;

public enum OrderStatus {
    PENDING("Pending"), ACCEPTED("Accepted"), PREPARING("Preparing"), READY("Ready"),
    COMPLETED("Completed"), CANCELLED("Cancelled");

    private final String label;
    OrderStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
    /** Active = the student is still waiting for the food. */
    public boolean isActive() {
        return this == PENDING || this == ACCEPTED || this == PREPARING || this == READY;
    }
    @Override public String toString() { return label; }
}
