package in.orcas.entity;

import jakarta.persistence.*;
import jakarta.persistence.Lob;

import java.time.LocalDateTime;

@Entity
@Table(name = "EMAILS")
public class Email {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "email_seq")
    @SequenceGenerator(name = "email_seq", sequenceName = "EMAIL_SEQ", allocationSize = 1)
    private Long id;

    @Column(name = "SENDER", nullable = false, length = 200)
    private String sender;

    @Column(name = "SUBJECT", nullable = false, length = 500)
    private String subject;

    @Lob
    @Column(name = "CONTENT", nullable = false)
    private String content;

    @Column(name = "RECEIVED_DATE", nullable = false)
    private LocalDateTime receivedDate;

    @Lob
    @Column(name = "AI_ANALYSIS")
    private String aiAnalysis;

    @Column(name = "DEPARTMENT", length = 50)
    private String department;

    @Column(name = "FORWARDED_TO", length = 200)
    private String forwardedTo;

    @Column(name = "STATUS", nullable = false, length = 20)
    private String status;

    @Column(name = "PROCESSED_DATE")
    private LocalDateTime processedDate;

    @Lob
    @Column(name = "ERROR_MESSAGE")
    private String errorMessage;

    // Constructors
    public Email() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(LocalDateTime receivedDate) {
        this.receivedDate = receivedDate;
    }

    public String getAiAnalysis() {
        return aiAnalysis;
    }

    public void setAiAnalysis(String aiAnalysis) {
        this.aiAnalysis = aiAnalysis;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getForwardedTo() {
        return forwardedTo;
    }

    public void setForwardedTo(String forwardedTo) {
        this.forwardedTo = forwardedTo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getProcessedDate() {
        return processedDate;
    }

    public void setProcessedDate(LocalDateTime processedDate) {
        this.processedDate = processedDate;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
