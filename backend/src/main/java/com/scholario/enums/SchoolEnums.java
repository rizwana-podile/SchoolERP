package com.scholario.enums;

public final class SchoolEnums {
    private SchoolEnums() {}

    public enum AttendanceStatus {
        PRESENT, ABSENT, LATE, HALF_DAY, APPROVED_LEAVE
    }

    public enum AdmissionStatus {
        ENQUIRY, SUBMITTED, DOCS_VERIFIED, INTERVIEW_SCHEDULED, APPROVED, REJECTED, ENROLLED
    }

    public enum InvoiceStatus {
        PENDING, PARTIALLY_PAID, PAID, OVERDUE, CANCELLED
    }

    public enum LeaveStatus {
        PENDING, APPROVED, REJECTED
    }
}
