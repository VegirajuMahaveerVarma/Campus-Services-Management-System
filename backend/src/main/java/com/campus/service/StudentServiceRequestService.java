package com.campus.service;

import com.campus.dto.ServiceRequestDtos.CreateRequest;
import com.campus.dto.ServiceRequestDtos.Response;
import com.campus.dto.ServiceRequestDtos.UpdateStatusRequest;
import com.campus.entity.Role;
import com.campus.entity.ServiceRequestStatus;
import com.campus.entity.StudentServiceRequest;
import com.campus.repository.StudentServiceRequestRepository;
import com.campus.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

@Service
public class StudentServiceRequestService {
    private final StudentServiceRequestRepository requests;
    private final UserRepository users;
    private final NotificationService notifications;

    public StudentServiceRequestService(
            StudentServiceRequestRepository requests,
            UserRepository users,
            NotificationService notifications
    ) {
        this.requests = requests;
        this.users = users;
        this.notifications = notifications;
    }

    @Transactional
    public Response create(String email, CreateRequest request) {
        var user = users.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        StudentServiceRequest saved = requests.save(StudentServiceRequest.builder()
                .user(user)
                .serviceType(request.serviceType().trim())
                .details(request.details() == null ? "" : request.details().trim())
                .status(ServiceRequestStatus.SUBMITTED)
                .build());

        notifications.notifyRole(
                Role.ADMIN,
                "New student service request",
                request.serviceType().trim() + " requested by " + user.getEmail(),
                "SERVICE_REQUEST"
        );

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<Response> mine(String email) {
        return requests.findByUserEmailOrderByCreatedAtDesc(email).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Response> all() {
        return requests.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public Response updateStatus(Long id, UpdateStatusRequest request) {
        StudentServiceRequest item = requests.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Service request not found"));

        ServiceRequestStatus next;
        try {
            next = ServiceRequestStatus.valueOf(request.status().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Status must be SUBMITTED, IN_REVIEW, APPROVED, REJECTED or COMPLETED");
        }

        ServiceRequestStatus previous = item.getStatus();
        String previousRemarks = item.getAdminRemarks() == null ? "" : item.getAdminRemarks();
        String nextRemarks = request.adminRemarks() == null ? "" : request.adminRemarks().trim();
        item.setStatus(next);
        item.setAdminRemarks(nextRemarks);
        StudentServiceRequest saved = requests.save(item);

        if (previous != next || !previousRemarks.equals(nextRemarks)) {
            String message = previous != next
                    ? "Your " + item.getServiceType() + " request is now "
                        + next.name().replace('_', ' ').toLowerCase(Locale.ROOT) + "."
                    : "The office added a note to your " + item.getServiceType() + " request.";
            if (!nextRemarks.isBlank()) {
                message += " Admin note: " + nextRemarks;
            }
            notifications.notifyUser(item.getUser(), "Service request updated", message, "SERVICE_REQUEST_UPDATE");
        }

        return toResponse(saved);
    }

    private Response toResponse(StudentServiceRequest item) {
        return new Response(
                item.getId(),
                item.getServiceType(),
                item.getDetails(),
                item.getStatus().name(),
                item.getAdminRemarks(),
                item.getUser().getEmail(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
