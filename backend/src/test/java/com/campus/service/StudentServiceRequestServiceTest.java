package com.campus.service;

import com.campus.dto.ServiceRequestDtos.CreateRequest;
import com.campus.dto.ServiceRequestDtos.UpdateStatusRequest;
import com.campus.entity.Role;
import com.campus.entity.ServiceRequestStatus;
import com.campus.entity.StudentServiceRequest;
import com.campus.entity.User;
import com.campus.repository.StudentServiceRequestRepository;
import com.campus.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceRequestServiceTest {
    @Mock StudentServiceRequestRepository requests;
    @Mock UserRepository users;
    @Mock NotificationService notifications;
    @InjectMocks StudentServiceRequestService service;

    @Test
    void createStoresRequestAndNotifiesAdmins() {
        User student = User.builder()
                .id(1L)
                .email("student@example.com")
                .role(Role.STUDENT)
                .build();
        when(users.findByEmail("student@example.com")).thenReturn(Optional.of(student));
        when(requests.save(any(StudentServiceRequest.class))).thenAnswer(invocation -> {
            StudentServiceRequest saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        var response = service.create(
                "student@example.com",
                new CreateRequest("Bonafide Certificate", "Required for scholarship application")
        );

        assertEquals(10L, response.id());
        assertEquals("Bonafide Certificate", response.serviceType());
        assertEquals("SUBMITTED", response.status());
        verify(notifications).notifyRole(
                eq(Role.ADMIN),
                contains("service request"),
                contains("student@example.com"),
                eq("SERVICE_REQUEST")
        );
    }

    @Test
    void updateStatusNotifiesOwningStudent() {
        User student = User.builder()
                .id(1L)
                .email("student@example.com")
                .role(Role.STUDENT)
                .build();
        StudentServiceRequest item = StudentServiceRequest.builder()
                .id(8L)
                .user(student)
                .serviceType("Bonafide Certificate")
                .status(ServiceRequestStatus.SUBMITTED)
                .build();
        when(requests.findById(8L)).thenReturn(Optional.of(item));
        when(requests.save(item)).thenReturn(item);

        var response = service.updateStatus(
                8L,
                new UpdateStatusRequest("APPROVED", "Collect it from the office")
        );

        assertEquals("APPROVED", response.status());
        assertEquals("Collect it from the office", response.adminRemarks());
        verify(notifications).notifyUser(
                eq(student),
                eq("Service request updated"),
                contains("APPROVED".toLowerCase()),
                eq("SERVICE_REQUEST_UPDATE")
        );
    }

    @Test
    void invalidStatusIsRejected() {
        StudentServiceRequest item = StudentServiceRequest.builder()
                .id(8L)
                .user(User.builder().id(1L).email("student@example.com").role(Role.STUDENT).build())
                .serviceType("Bonafide Certificate")
                .status(ServiceRequestStatus.SUBMITTED)
                .build();
        when(requests.findById(8L)).thenReturn(Optional.of(item));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateStatus(8L, new UpdateStatusRequest("INVALID", ""))
        );
        verify(requests, never()).save(any());
    }
}
