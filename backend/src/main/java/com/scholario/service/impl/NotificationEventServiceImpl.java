package com.scholario.service.impl;

import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import com.scholario.service.NotificationEventService;
import com.scholario.util.PdfReportUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class NotificationEventServiceImpl implements NotificationEventService {

    private final SchoolEventRepository eventRepo;
    private final NotificationRepository notifRepo;
    private final NotificationPreferenceRepository prefRepo;
    private final SupportTicketRepository ticketRepo;
    private final CertificateRepository certRepo;
    private final StudentRepository studentRepo;
    private final SchoolRepository schoolRepo;
    private final UserRepository userRepo;
    private final TenantAccessHelper tenant;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.host:}")
    private String smtpHost;
    @Value("${app.integrations.smtp-from:noreply@scholario.local}")
    private String smtpFrom;

    @Override
    public List<SchoolEvent> listEvents() {
        UserPrincipal p = tenant.current();
        return eventRepo.findBySchoolIdOrderByEventDateAsc(p.getSchoolId()).stream()
                .filter(e -> "ALL".equalsIgnoreCase(e.getTargetRoles()) || e.getTargetRoles().contains(p.getRoleCode())
                        || Set.of("SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL").contains(p.getRoleCode()))
                .toList();
    }

    @Override @Transactional public SchoolEvent createEvent(SchoolEvent e) { e.setSchoolId(tenant.current().getSchoolId()); return eventRepo.save(e); }

    @Override
    public List<Notification> listNotifications() {
        UserPrincipal p = tenant.current();
        if (Set.of("SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL").contains(p.getRoleCode())) {
            return notifRepo.findBySchoolIdOrderByCreatedAtDesc(p.getSchoolId());
        }
        return notifRepo.findByUserIdOrTargetRoleOrderByCreatedAtDesc(p.getId(), p.getRoleCode()).stream()
                .filter(n -> Objects.equals(n.getSchoolId(), p.getSchoolId()))
                .toList();
    }

    @Override
    @Transactional
    public Notification sendNotification(Notification n) {
        Long sid = tenant.current().getSchoolId();
        n.setSchoolId(sid);
        String ch = n.getChannel() != null ? n.getChannel().toUpperCase() : "IN_APP";
        n.setChannel(ch);
        if ("EMAIL".equals(ch)) {
            if (mailSender != null && smtpHost != null && !smtpHost.isBlank()) {
                String recipient = n.getUserId() != null ? userRepo.findById(n.getUserId()).map(User::getEmail).orElse(null) : null;
                if (recipient != null) {
                    try {
                        SimpleMailMessage msg = new SimpleMailMessage();
                        msg.setFrom(smtpFrom);
                        msg.setTo(recipient);
                        msg.setSubject(n.getTitle());
                        msg.setText(n.getMessage());
                        mailSender.send(msg);
                        n.setDeliveryStatus("EMAIL_SENT");
                    } catch (Exception ex) {
                        n.setDeliveryStatus("EMAIL_FAILED");
                    }
                } else {
                    n.setDeliveryStatus("EMAIL_SKIPPED_NO_RECIPIENT");
                }
            } else {
                n.setDeliveryStatus("PROVIDER_UNCONFIGURED");
            }
        } else if ("SMS".equals(ch)) {
            n.setDeliveryStatus("PROVIDER_UNCONFIGURED");
        } else {
            n.setDeliveryStatus("IN_APP_DELIVERED");
        }
        return notifRepo.save(n);
    }

    @Override @Transactional public void markNotificationRead(Long id) {
        notifRepo.findById(id).ifPresent(n -> { n.setRead(true); notifRepo.save(n); });
    }

    @Override public NotificationPreference getNotificationPreference() {
        Long uid = tenant.current().getId();
        return prefRepo.findByUserId(uid).orElseGet(() -> prefRepo.save(NotificationPreference.builder().userId(uid).build()));
    }

    @Override @Transactional public NotificationPreference updateNotificationPreference(NotificationPreference pref) {
        NotificationPreference existing = getNotificationPreference();
        existing.setEmailEnabled(pref.isEmailEnabled());
        existing.setSmsEnabled(pref.isSmsEnabled());
        existing.setInAppEnabled(pref.isInAppEnabled());
        return prefRepo.save(existing);
    }

    @Override
    public List<SupportTicket> listCommunications() {
        UserPrincipal p = tenant.current();
        if (Set.of("SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL", "TEACHER", "RECEPTIONIST").contains(p.getRoleCode())) {
            return ticketRepo.findBySchoolIdOrderByCreatedAtDesc(p.getSchoolId());
        }
        return ticketRepo.findByCreatedByUserIdOrderByCreatedAtDesc(p.getId());
    }

    @Override
    @Transactional
    public SupportTicket createCommunication(SupportTicket t) {
        UserPrincipal p = tenant.current();
        t.setSchoolId(p.getSchoolId());
        t.setCreatedByUserId(p.getId());
        t.setStatus("OPEN");
        return ticketRepo.save(t);
    }

    @Override
    @Transactional
    public SupportTicket replyCommunication(Long id, String replyText, String status) {
        SupportTicket t = ticketRepo.findById(id).orElseThrow(() -> AppException.notFound("Communication thread not found"));
        tenant.assertSchoolMatch(t.getSchoolId());
        t.setReplyText(replyText);
        t.setStatus(status != null ? status.toUpperCase() : "RESPONDED");
        return ticketRepo.save(t);
    }

    @Override
    public List<Certificate> listCertificates() {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode())) {
            return certRepo.findByStudentIdOrderByIssuedDateDesc(tenant.getOwnStudentOrThrow(p.getId()).getId());
        }
        return certRepo.findBySchoolIdOrderByIssuedDateDesc(p.getSchoolId());
    }

    @Override
    @Transactional
    public Certificate issueCertificate(Long studentId, String type, String purpose) {
        Student s = studentRepo.findById(studentId).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertSchoolMatch(s.getSchoolId());
        Certificate c = certRepo.save(Certificate.builder()
                .schoolId(s.getSchoolId()).studentId(studentId)
                .certificateNumber("CERT-" + System.currentTimeMillis() % 1000000)
                .certificateType(type.toUpperCase()).purpose(purpose)
                .issuedDate(LocalDate.now()).issuedBy(tenant.current().getId()).build());
        tenant.audit(s.getSchoolId(), "ISSUE_CERTIFICATE", "Certificate", c.getId(), "Issued " + type + " for " + s.getAdmissionNumber());
        return c;
    }

    @Override
    public byte[] certificatePdf(Long id) {
        Certificate c = certRepo.findById(id).orElseThrow(() -> AppException.notFound("Certificate not found"));
        Student s = studentRepo.findById(c.getStudentId()).orElseThrow();
        tenant.assertStudentAccess(s);
        School school = schoolRepo.findById(c.getSchoolId()).orElse(null);
        return PdfReportUtil.generateCertificate(school, s, c);
    }
}
