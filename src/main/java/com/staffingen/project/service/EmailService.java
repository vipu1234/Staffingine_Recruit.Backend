package com.staffingen.project.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    /**
     * Send "Application Received" email to candidate
     */
    public void sendApplicationReceivedEmail(String name, String email, String role) {
        String subject = "✅ Application Received — Staffingen LLC";
        String body = """
            <div style="font-family: 'Segoe UI', Arial, sans-serif; max-width: 600px; margin: auto; border: 1px solid #e2e8f0; border-radius: 16px; overflow: hidden;">
                <div style="background: #004A8D; padding: 32px; text-align: center;">
                    <h1 style="color: white; margin: 0; font-size: 24px;">Staffingen LLC</h1>
                    <p style="color: #93c5fd; margin: 8px 0 0; font-size: 12px; letter-spacing: 3px;">CONNECTING THE DOTS</p>
                </div>
                <div style="padding: 40px 32px;">
                    <h2 style="color: #0f172a; margin: 0 0 16px;">Dear %s,</h2>
                    <p style="color: #475569; line-height: 1.8; font-size: 15px;">
                        Thank you for applying for the <strong style="color: #004A8D;">%s</strong> position at Staffingen LLC.
                    </p>
                    <p style="color: #475569; line-height: 1.8; font-size: 15px;">
                        We have received your application and our AI-powered screening engine is currently analyzing your profile. You will be notified at each stage of the process.
                    </p>
                    <div style="background: #f1f5f9; border-radius: 12px; padding: 20px; margin: 24px 0; text-align: center;">
                        <p style="color: #64748b; font-size: 11px; text-transform: uppercase; letter-spacing: 2px; margin: 0 0 8px;">Current Status</p>
                        <p style="color: #004A8D; font-size: 20px; font-weight: bold; margin: 0;">📋 Application Received</p>
                    </div>
                    <p style="color: #94a3b8; font-size: 13px;">You can track your application status by logging into your candidate dashboard.</p>
                </div>
                <div style="background: #f8fafc; padding: 20px 32px; text-align: center; border-top: 1px solid #e2e8f0;">
                    <p style="color: #94a3b8; font-size: 11px; margin: 0;">© 2026 Staffingen LLC | ISO 9001 Certified | Equal Opportunity Employer</p>
                </div>
            </div>
        """.formatted(name, role);

        sendHtmlEmail(email, subject, body);
    }

    /**
     * Send status update email to candidate
     */
    public void sendStatusUpdateEmail(String name, String email, String newStatus, String role) {
        String subject;
        String statusEmoji;
        String statusMessage;

        switch (newStatus) {
            case "Screening" -> {
                subject = "🔍 Profile Under Review — Staffingen LLC";
                statusEmoji = "🔍";
                statusMessage = "Your application for <strong>" + role + "</strong> is now under active screening. Our team is reviewing your qualifications.";
            }
            case "Interviewing" -> {
                subject = "🎯 Interview Stage — Staffingen LLC";
                statusEmoji = "🎯";
                statusMessage = "Congratulations! You've been shortlisted for an interview for the <strong>" + role + "</strong> position. Our team will reach out with scheduling details.";
            }
            case "Hired" -> {
                subject = "🎉 Congratulations! You're Hired — Staffingen LLC";
                statusEmoji = "🎉";
                statusMessage = "We are thrilled to inform you that you have been <strong style='color: #059669;'>SELECTED</strong> for the <strong>" + role + "</strong> position at Staffingen LLC! Welcome to the team!";
            }
            case "Rejected" -> {
                subject = "📋 Application Update — Staffingen LLC";
                statusEmoji = "📋";
                statusMessage = "After careful consideration, we have decided to move forward with other candidates for the <strong>" + role + "</strong> position. We encourage you to apply for future openings.";
            }
            default -> {
                subject = "📋 Application Update — Staffingen LLC";
                statusEmoji = "📋";
                statusMessage = "Your application status for <strong>" + role + "</strong> has been updated to: <strong>" + newStatus + "</strong>.";
            }
        }

        String body = """
            <div style="font-family: 'Segoe UI', Arial, sans-serif; max-width: 600px; margin: auto; border: 1px solid #e2e8f0; border-radius: 16px; overflow: hidden;">
                <div style="background: #004A8D; padding: 32px; text-align: center;">
                    <h1 style="color: white; margin: 0; font-size: 24px;">Staffingen LLC</h1>
                    <p style="color: #93c5fd; margin: 8px 0 0; font-size: 12px; letter-spacing: 3px;">CONNECTING THE DOTS</p>
                </div>
                <div style="padding: 40px 32px;">
                    <h2 style="color: #0f172a; margin: 0 0 16px;">Dear %s,</h2>
                    <p style="color: #475569; line-height: 1.8; font-size: 15px;">%s</p>
                    <div style="background: #f1f5f9; border-radius: 12px; padding: 20px; margin: 24px 0; text-align: center;">
                        <p style="color: #64748b; font-size: 11px; text-transform: uppercase; letter-spacing: 2px; margin: 0 0 8px;">Updated Status</p>
                        <p style="color: #004A8D; font-size: 20px; font-weight: bold; margin: 0;">%s %s</p>
                    </div>
                </div>
                <div style="background: #f8fafc; padding: 20px 32px; text-align: center; border-top: 1px solid #e2e8f0;">
                    <p style="color: #94a3b8; font-size: 11px; margin: 0;">© 2026 Staffingen LLC | ISO 9001 Certified | Equal Opportunity Employer</p>
                </div>
            </div>
        """.formatted(name, statusMessage, statusEmoji, newStatus);

        sendHtmlEmail(email, subject, body);
    }

    /**
     * Send OTP for password reset
     */
    public void sendOtpEmail(String email, String otp) {
        String subject = "🔐 Password Reset OTP — Staffingen LLC";
        String body = """
            <div style="font-family: 'Segoe UI', Arial, sans-serif; max-width: 600px; margin: auto; border: 1px solid #e2e8f0; border-radius: 16px; overflow: hidden;">
                <div style="background: #004A8D; padding: 32px; text-align: center;">
                    <h1 style="color: white; margin: 0; font-size: 24px;">Staffingen LLC</h1>
                    <p style="color: #93c5fd; margin: 8px 0 0; font-size: 12px; letter-spacing: 3px;">SECURE PASSWORD RESET</p>
                </div>
                <div style="padding: 40px 32px; text-align: center;">
                    <p style="color: #475569; font-size: 15px; margin-bottom: 24px;">Use the following OTP to reset your password. This code expires in <strong>10 minutes</strong>.</p>
                    <div style="background: #f1f5f9; border-radius: 16px; padding: 24px; display: inline-block; margin: 0 auto;">
                        <p style="font-size: 36px; font-weight: bold; letter-spacing: 12px; color: #0f172a; margin: 0; font-family: monospace;">%s</p>
                    </div>
                    <p style="color: #ef4444; font-size: 12px; margin-top: 20px;">⚠️ Do not share this code with anyone.</p>
                </div>
                <div style="background: #f8fafc; padding: 20px 32px; text-align: center; border-top: 1px solid #e2e8f0;">
                    <p style="color: #94a3b8; font-size: 11px; margin: 0;">© 2026 Staffingen LLC | If you didn't request this, ignore this email.</p>
                </div>
            </div>
        """.formatted(otp);

        sendHtmlEmail(email, subject, body);
    }

    private void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom("noreply@staffingen.com");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            System.out.println("📧 Email sent to: " + to + " | Subject: " + subject);
        } catch (MessagingException e) {
            System.err.println("❌ Failed to send email to " + to + ": " + e.getMessage());
        }
    }
}
