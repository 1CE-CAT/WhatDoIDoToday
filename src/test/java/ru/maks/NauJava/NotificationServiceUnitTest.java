package ru.maks.NauJava;

import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.maks.NauJava.dao.NotificationRepository;
import ru.maks.NauJava.dao.UserRepository;
import ru.maks.NauJava.entity.Notification;
import ru.maks.NauJava.entity.Task;
import ru.maks.NauJava.entity.User;
import ru.maks.NauJava.service.NotificationServiceImpl;

@ExtendWith(MockitoExtension.class)
class NotificationServiceUnitTest {

    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private UserRepository userRepository;

    private NotificationServiceImpl notificationService;
    private User user;
    private Task task;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationServiceImpl(notificationRepository, userRepository);
        user = new User();
        user.setId(1L);
        user.setName("ivan");

        task = new Task();
        task.setId(5L);
        task.setTitle("Важная задача");
        task.setUser(user);
    }

    @Test
    void createDeadlineNotificationIfAbsent_CreatesWhenNotExists() {
        when(notificationRepository.existsByTaskId(5L)).thenReturn(false);

        notificationService.createDeadlineNotificationIfAbsent(task, "Скоро дедлайн");

        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    @Test
    void createDeadlineNotificationIfAbsent_SkipsWhenAlreadyExists() {
        when(notificationRepository.existsByTaskId(5L)).thenReturn(true);

        notificationService.createDeadlineNotificationIfAbsent(task, "Скоро дедлайн");

        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    void markAsRead_UpdatesFlagForOwner() {
        Notification notification = new Notification();
        notification.setId(100L);
        notification.setUser(user);
        notification.setRead(false);

        when(notificationRepository.findById(100L)).thenReturn(Optional.of(notification));

        notificationService.markAsRead(100L, "ivan");

        Assertions.assertTrue(notification.isRead());
        verify(notificationRepository, times(1)).save(notification);
    }
}