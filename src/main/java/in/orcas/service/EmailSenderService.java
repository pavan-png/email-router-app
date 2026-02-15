
package in.orcas.service;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailSenderService {

    @Autowired
    private JavaMailSender mailSender;

    public void forwardEmail(String to, String subject, String content, String originalSender) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject("Fwd: " + subject);

            String emailBody = String.format("""
                <html>
                <body>
                <h3>Forwarded Email</h3>
                <p><strong>Original Sender:</strong> %s</p>
                <p><strong>Original Subject:</strong> %s</p>
                <hr>
                <div>%s</div>
                </body>
                </html>
                """, originalSender, subject, content);

            helper.setText(emailBody, true);

            mailSender.send(message);
            System.out.println("Email forwarded successfully to: " + to);

        } catch (Exception e) {
            System.err.println("Error forwarding email: " + e.getMessage());
            throw new RuntimeException("Failed to forward email", e);
        }
    }
}
