/**
 * Payment.java
 * Model class representing payment transactions
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Payment entity class - represents financial transactions
 * including membership payments and other fees
 */
public class Payment {

    // =========================================================================
    // INSTANCE VARIABLES
    // =========================================================================

    private int id;                           // Primary key
    private int memberId;                     // Foreign key to members
    private double amount;                    // Payment amount
    private LocalDateTime paymentDate;        // Date and time of payment
    private String paymentMethod;             // Method: cash/credit_card/debit_card/bank_transfer/online
    private String transactionId;             // External transaction reference
    private String description;               // Payment description
    private String receiptNumber;             // Receipt number
    private String status;                    // Status: completed/pending/failed/refunded
    private Integer processedBy;              // User ID who processed the payment
    private LocalDateTime createdAt;          // Creation timestamp

    // Transient fields for display purposes (not persisted)
    private String memberName;                // Name of the member
    private String processedByName;           // Name of the user who processed

    // =========================================================================
    // CONSTRUCTORS
    // =========================================================================

    /**
     * Default constructor
     */
    public Payment() {
        this.status = "completed";
        this.paymentMethod = "cash";
        this.paymentDate = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Parameterized constructor for creating new payments
     *
     * @param memberId      Member ID
     * @param amount        Payment amount
     * @param paymentMethod Payment method
     * @param description   Payment description
     */
    public Payment(int memberId, double amount, String paymentMethod, String description) {
        this();
        this.memberId = memberId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.description = description;
    }

    /**
     * Full constructor with all fields
     */
    public Payment(int id, int memberId, double amount, LocalDateTime paymentDate,
                   String paymentMethod, String transactionId, String description,
                   String receiptNumber, String status, Integer processedBy,
                   LocalDateTime createdAt) {
        this.id = id;
        this.memberId = memberId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.transactionId = transactionId;
        this.description = description;
        this.receiptNumber = receiptNumber;
        this.status = status;
        this.processedBy = processedBy;
        this.createdAt = createdAt;
    }

    // =========================================================================
    // GETTERS AND SETTERS
    // =========================================================================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getProcessedBy() {
        return processedBy;
    }

    public void setProcessedBy(Integer processedBy) {
        this.processedBy = processedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getProcessedByName() {
        return processedByName;
    }

    public void setProcessedByName(String processedByName) {
        this.processedByName = processedByName;
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    /**
     * Get formatted amount string
     * @return formatted amount with currency symbol
     */
    public String getFormattedAmount() {
        return String.format("$%.2f", amount);
    }

    /**
     * Get formatted payment date
     * @return formatted date string
     */
    public String getFormattedPaymentDate() {
        if (paymentDate != null) {
            return paymentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }
        return "";
    }

    /**
     * Get display-friendly payment method
     * @return formatted payment method string
     */
    public String getPaymentMethodDisplay() {
        if (paymentMethod == null) {
            return "Cash";
        }
        switch (paymentMethod.toLowerCase()) {
            case "credit_card":
                return "Credit Card";
            case "debit_card":
                return "Debit Card";
            case "bank_transfer":
                return "Bank Transfer";
            case "online":
                return "Online";
            case "cash":
            default:
                return "Cash";
        }
    }

    /**
     * Check if payment is completed
     * @return true if status is completed
     */
    public boolean isCompleted() {
        return "completed".equalsIgnoreCase(this.status);
    }

    /**
     * Check if payment is pending
     * @return true if status is pending
     */
    public boolean isPending() {
        return "pending".equalsIgnoreCase(this.status);
    }

    /**
     * Check if payment was refunded
     * @return true if status is refunded
     */
    public boolean isRefunded() {
        return "refunded".equalsIgnoreCase(this.status);
    }

    /**
     * Generate a receipt number if not set
     * @return generated receipt number
     */
    public String generateReceiptNumber() {
        if (receiptNumber == null || receiptNumber.isEmpty()) {
            String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            receiptNumber = "RCP-" + dateStr + "-" + String.format("%04d", id);
        }
        return receiptNumber;
    }

    @Override
    public String toString() {
        return "Payment #" + id + " - " + getFormattedAmount() + " (" + getFormattedPaymentDate() + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Payment payment = (Payment) o;
        return id == payment.id;
    }

    @Override
    public int hashCode() {
        return 31 * id;
    }
}
