package main.java.com.library.models;

import java.time.LocalDateTime;
import java.util.UUID;

public class BorrowRecord {
    private UUID recordId;
    private UUID loanId;
    private UUID itemId;
    private UUID readerId;
    private LocalDateTime actionTime;
    private String actionType; // BORROW, RETURN, RENEW, RESERVE
    private String actionBy; // Система или библиотекарь
    private String notes;

    public BorrowRecord(UUID loanId, UUID itemId, UUID readerId,
                        String actionType, String actionBy, String notes) {
        this.recordId = UUID.randomUUID();
        this.loanId = loanId;
        this.itemId = itemId;
        this.readerId = readerId;
        this.actionTime = LocalDateTime.now();
        this.actionType = actionType;
        this.actionBy = actionBy;
        this.notes = notes;
    }

    // Геттеры
    public UUID getRecordId() { return recordId; }
    public UUID getLoanId() { return loanId; }
    public UUID getItemId() { return itemId; }
    public UUID getReaderId() { return readerId; }
    public LocalDateTime getActionTime() { return actionTime; }
    public String getActionType() { return actionType; }
    public String getActionBy() { return actionBy; }
    public String getNotes() { return notes; }

    @Override
    public String toString() {
        return String.format("%s: %s в %s",
                actionType, itemId.toString().substring(0, 8),
                actionTime.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
    }
}