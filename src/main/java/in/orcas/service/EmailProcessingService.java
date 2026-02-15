package in.orcas.service;

import in.orcas.entity.Email;
import in.orcas.repository.EmailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class EmailProcessingService {

    @Autowired
    private EmailReaderService emailReaderService;

   /*
    @Autowired
    private GeminiAIService geminiAIService;
    */
    
    @Autowired
    private GroqAIService groqAIService;

    @Autowired
    private EmailSenderService emailSenderService;

    @Autowired
    private EmailRepository emailRepository;

    @Value("${department.technical.email}")
    private String technicalEmail;

    @Value("${department.financial.email}")
    private String financialEmail;

    @Value("${email.check.enabled:true}")
    private boolean emailCheckEnabled;

    @Scheduled(fixedDelayString = "${email.check.interval}")
    public void processEmails() {
        if (!emailCheckEnabled) {
            return;
        }

        System.out.println("Checking for new emails...");

        try {
            List<EmailReaderService.IncomingEmail> incomingEmails = emailReaderService.readUnreadEmails();

            if (incomingEmails.isEmpty()) {
                System.out.println("No new emails found.");
                return;
            }

            System.out.println("Found " + incomingEmails.size() + " new email(s).");

            for (EmailReaderService.IncomingEmail incomingEmail : incomingEmails) {
                processEmail(incomingEmail);
            }

        } catch (Exception e) {
            System.err.println("Error in email processing: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void processEmail(EmailReaderService.IncomingEmail incomingEmail) {
        Email email = new Email();
        email.setSender(incomingEmail.getSender());
        
        // Handle null subject
        String subject = incomingEmail.getSubject();
        if (subject == null || subject.trim().isEmpty()) {
            subject = "(No Subject)";
        }
        email.setSubject(subject);
        
        // Handle null content
        String content = incomingEmail.getContent();
        if (content == null || content.trim().isEmpty()) {
            content = "(No Content)";
        }
        email.setContent(content);
        
        email.setReceivedDate(LocalDateTime.ofInstant(
            incomingEmail.getReceivedDate().toInstant(),
            ZoneId.systemDefault()
        ));
        email.setStatus("PENDING");

        try {
            // Analyze with Gemini AI
           
        	//String department = geminiAIService.analyzeEmail(subject, content);
        	String department = groqAIService.analyzeEmail(subject, content);

            email.setDepartment(department);
            email.setAiAnalysis("Classified as " + department + " issue");

            // Determine forwarding address
            String forwardTo = department.equals("TECHNICAL") ? technicalEmail : financialEmail;
            email.setForwardedTo(forwardTo);

            // Forward the email
            emailSenderService.forwardEmail(
                forwardTo,
                subject,
                content,
                incomingEmail.getSender()
            );

            email.setStatus("SENT");
            email.setProcessedDate(LocalDateTime.now());

            System.out.println("Email forwarded to " + department + " department: " + forwardTo);

        } catch (Exception e) {
            email.setStatus("FAILED");
            email.setErrorMessage(e.getMessage());
            email.setProcessedDate(LocalDateTime.now());
            System.err.println("Failed to process email: " + e.getMessage());
        }

        emailRepository.save(email);
    }

    public void manualProcessEmail(Long emailId) {
        Email email = emailRepository.findById(emailId)
            .orElseThrow(() -> new RuntimeException("Email not found"));

        if (!"FAILED".equals(email.getStatus())) {
            throw new RuntimeException("Only failed emails can be reprocessed");
        }

        try {
           // String department = geminiAIService.analyzeEmail(email.getSubject(), email.getContent());
        	String department = groqAIService.analyzeEmail(email.getSubject(), email.getContent());
            email.setDepartment(department);
            email.setAiAnalysis("Reclassified as " + department + " issue");

            String forwardTo = department.equals("TECHNICAL") ? technicalEmail : financialEmail;
            email.setForwardedTo(forwardTo);

            emailSenderService.forwardEmail(
                forwardTo,
                email.getSubject(),
                email.getContent(),
                email.getSender()
            );

            email.setStatus("SENT");
            email.setProcessedDate(LocalDateTime.now());
            email.setErrorMessage(null);

            emailRepository.save(email);

        } catch (Exception e) {
            email.setErrorMessage(e.getMessage());
            emailRepository.save(email);
            throw new RuntimeException("Failed to reprocess email: " + e.getMessage());
        }
    }
}
