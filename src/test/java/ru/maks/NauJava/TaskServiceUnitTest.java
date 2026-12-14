package ru.maks.NauJava;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.maks.NauJava.dao.NotificationRepository;
import ru.maks.NauJava.dao.TaskRepository;
import ru.maks.NauJava.dao.UserRepository;
import ru.maks.NauJava.entity.Task;
import ru.maks.NauJava.entity.TaskStatus;
import ru.maks.NauJava.entity.User;
import ru.maks.NauJava.service.TaskServiceImpl;

@ExtendWith(MockitoExtension.class)
class TaskServiceUnitTest {

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private NotificationRepository notificationRepository;

    private TaskServiceImpl taskService;
    private User owner;

    @BeforeEach
    void setUp() {
        taskService = new TaskServiceImpl(taskRepository, userRepository, notificationRepository);
        owner = new User();
        owner.setId(1L);
        owner.setName("ivan");
    }

    @Test
    void createTask_SavesTaskWithNewStatusAndOwner() {
        when(userRepository.findByName("ivan")).thenReturn(Optional.of(owner));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        LocalDateTime deadline = LocalDateTime.now().plusHours(2);
        Task created = taskService.createTask("ivan", "Тест", "Описание", deadline, true);

        Assertions.assertEquals("Тест", created.getTitle());
        Assertions.assertEquals(TaskStatus.NEW, created.getStatus());
        Assertions.assertEquals(owner, created.getUser());
        Assertions.assertTrue(created.isNotificationEnabled());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void getUserTasks_FiltersByStatusAndSortsByDeadlineAsc() {
        Task early = new Task();
        early.setTitle("Ранняя");
        early.setStatus(TaskStatus.IN_PROGRESS);
        early.setDeadline(LocalDateTime.now().plusHours(1));

        Task late = new Task();
        late.setTitle("Поздняя");
        late.setStatus(TaskStatus.IN_PROGRESS);
        late.setDeadline(LocalDateTime.now().plusHours(5));

        Task done = new Task();
        done.setTitle("Готовая");
        done.setStatus(TaskStatus.DONE);
        done.setDeadline(LocalDateTime.now().plusMinutes(30));

        when(taskRepository.findByUserName("ivan")).thenReturn(List.of(late, done, early));

        List<Task> result = taskService.getUserTasks("ivan", TaskStatus.IN_PROGRESS, true);

        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("Ранняя", result.get(0).getTitle());
        Assertions.assertEquals("Поздняя", result.get(1).getTitle());
    }

    @Test
    void updateTaskStatus_ForeignTaskThrowsException() {
        User other = new User();
        other.setId(2L);
        other.setName("petr");

        Task foreignTask = new Task();
        foreignTask.setId(10L);
        foreignTask.setStatus(TaskStatus.NEW);
        foreignTask.setUser(other);

        when(taskRepository.findById(10L)).thenReturn(Optional.of(foreignTask));

        Assertions.assertThrows(NoSuchElementException.class,
                () -> taskService.updateTaskStatus(10L, "ivan", TaskStatus.DONE));
    }

    @Test
    void deleteTask_DeletesNotificationsAndTaskForOwner() {
        Task ownedTask = new Task();
        ownedTask.setId(5L);
        ownedTask.setUser(owner);

        when(taskRepository.findById(5L)).thenReturn(Optional.of(ownedTask));

        taskService.deleteTask(5L, "ivan");

        verify(notificationRepository).deleteByTaskId(5L);
        verify(taskRepository).delete(ownedTask);
    }
}