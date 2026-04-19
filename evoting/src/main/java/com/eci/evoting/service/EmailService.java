package com.eci.evoting.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendVoterRegistrationApproval(String toEmail, String voterName, String voterId, String constituency) {
        String subject = "✅ Voter Registration Approved - ECI";
        String body = """
                Dear %s,

                Congratulations! Your voter registration has been approved by the Election Commission of India (ECI).

                ═══════════════════════════════════════
                YOUR VOTER DETAILS
                ═══════════════════════════════════════
                Voter ID     : %s
                Constituency : %s
                Status       : APPROVED ✅
                ═══════════════════════════════════════

                Please keep your Voter ID safe. You will need it along with your login credentials to access the voting portal.

                Note: One voter can register in only ONE constituency. Your voting rights are tied to the above constituency.

                For any queries, contact ECI helpdesk.

                Regards,
                Election Commission of India (ECI)
                E-Voting System
                """.formatted(voterName, voterId, constituency);
        sendEmail(toEmail, subject, body);
    }

    @Async
    public void sendVoterRegistrationRejection(String toEmail, String voterName, String reason) {
        String subject = "❌ Voter Registration Rejected - ECI";
        String body = """
                Dear %s,

                We regret to inform you that your voter registration application has been rejected by the Election Commission of India.

                Reason: %s

                You may resubmit your application after correcting the mentioned issues.

                For assistance, contact ECI helpdesk.

                Regards,
                Election Commission of India (ECI)
                """.formatted(voterName, reason);
        sendEmail(toEmail, subject, body);
    }

    @Async
    public void sendNominationApproval(String toEmail, String candidateName, String electionName,
                                        String constituency, String serialNumber) {
        String subject = "✅ Nomination Approved - ECI Election";
        String body = """
                Dear %s,

                Your nomination for the upcoming election has been approved by the Election Commission of India.

                ═══════════════════════════════════════
                NOMINATION DETAILS
                ═══════════════════════════════════════
                Election     : %s
                Constituency : %s
                Serial No.   : %s
                Status       : APPROVED ✅
                ═══════════════════════════════════════

                You are now a registered candidate for this election. Voters in your constituency can vote for you during the election period.

                Best of luck!

                Regards,
                Election Commission of India (ECI)
                """.formatted(candidateName, electionName, constituency, serialNumber);
        sendEmail(toEmail, subject, body);
    }

    @Async
    public void sendNominationRejection(String toEmail, String candidateName, String reason) {
        String subject = "❌ Nomination Rejected - ECI";
        String body = """
                Dear %s,

                Your nomination application has been rejected by the Election Commission of India.

                Reason: %s

                Regards,
                Election Commission of India (ECI)
                """.formatted(candidateName, reason);
        sendEmail(toEmail, subject, body);
    }

    @Async
    public void sendVotingToken(String toEmail, String voterName, String electionName,
                                 String tokenNumber, String tokenPassword) {
        String subject = "🗳️ Your Voting Token - " + electionName;
        String body = """
                Dear %s,

                The Election Commission of India has issued your voting token for the upcoming election.

                ═══════════════════════════════════════
                YOUR VOTING TOKEN (CONFIDENTIAL)
                ═══════════════════════════════════════
                Election      : %s
                Token Number  : %s
                Token Password: %s
                ═══════════════════════════════════════

                ⚠️  IMPORTANT INSTRUCTIONS:
                1. Keep this token STRICTLY CONFIDENTIAL.
                2. This token is valid for ONE-TIME USE ONLY.
                3. Do not share this token with anyone.
                4. Use this token when casting your vote on the voting portal.
                5. Once used, this token will be invalidated immediately.

                Login to the E-Voting portal and enter these credentials when voting.

                Regards,
                Election Commission of India (ECI)
                E-Voting System
                """.formatted(voterName, electionName, tokenNumber, tokenPassword);
        sendEmail(toEmail, subject, body);
    }

    @Async
    public void sendVoteCastConfirmation(String toEmail, String voterName, String electionName,
                                          String candidateName, String constituency, String receiptHash) {
        String subject = "✅ Vote Cast Successfully - " + electionName;
        String body = """
                Dear %s,

                Your vote has been successfully recorded in the E-Voting System.

                ═══════════════════════════════════════
                VOTE RECEIPT
                ═══════════════════════════════════════
                Election      : %s
                Constituency  : %s
                Voted For     : %s
                Receipt Hash  : %s
                ═══════════════════════════════════════

                Your vote is anonymous and secure. The receipt hash above can be used to verify your vote was counted.

                Thank you for participating in the democratic process! 🇮🇳

                Regards,
                Election Commission of India (ECI)
                """.formatted(voterName, electionName, constituency, candidateName, receiptHash);
        sendEmail(toEmail, subject, body);
    }

    @Async
    public void sendLoginCredentials(String toEmail, String name, String userId, String tempPassword) {
        String subject = "🔐 Your E-Voting Portal Credentials - ECI";
        String body = """
                Dear %s,

                Your account has been created on the ECI E-Voting Portal.

                ═══════════════════════════════════════
                LOGIN CREDENTIALS
                ═══════════════════════════════════════
                User ID   : %s
                Password  : %s
                ═══════════════════════════════════════

                Please change your password after first login.
                Portal URL: http://localhost:8080

                Regards,
                Election Commission of India (ECI)
                """.formatted(name, userId, tempPassword);
        sendEmail(toEmail, subject, body);
    }

    private void sendEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            message.setFrom("noreply@eci-evoting.gov.in");
            mailSender.send(message);
            log.info("Email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
