package com.example.projectjavawed.model.enums;

public enum BorrowingStatus {
    pending_dispatch,
    approved, // backward compatibility for existing records
    dispatched,
    returned,
    rejected
}

