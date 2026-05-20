package com.hms.dto;

public class AnalyticsDashboardDto {
    private long approvedAppointments;
    private long pendingAppointments;
    private long rejectedAppointments;
    private long completedAppointments;

    // Getters and Setters
    public long getApprovedAppointments() { return approvedAppointments; }
    public void setApprovedAppointments(long approvedAppointments) { this.approvedAppointments = approvedAppointments; }
    public long getPendingAppointments() { return pendingAppointments; }
    public void setPendingAppointments(long pendingAppointments) { this.pendingAppointments = pendingAppointments; }
    public long getRejectedAppointments() { return rejectedAppointments; }
    public void setRejectedAppointments(long rejectedAppointments) { this.rejectedAppointments = rejectedAppointments; }
    public long getCompletedAppointments() { return completedAppointments; }
    public void setCompletedAppointments(long completedAppointments) { this.completedAppointments = completedAppointments; }
}
