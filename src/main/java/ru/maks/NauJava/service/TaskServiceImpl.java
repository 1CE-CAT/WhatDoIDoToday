package ru.maks.NauJava.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.maks.NauJava.dao.NotificationRepository;
import ru.maks.NauJava.dao.TaskRepository;
import ru.maks.NauJava.dao.UserRepository;
import ru.maks.NauJava.entity.Task;
import ru.maks.NauJava.entity.TaskStatus;
import ru.maks.NauJava.entity.User;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskServiceImpl.class);

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    /**
     * @param taskRepository репозиторий задач
     * @param userRepository репозиторий пользователей
     * @param notificationRepository репозиторий оповещений
     */
    @Autowired
    public TaskServiceImpl(TaskRepository taskRepository,
                           UserRepository userRepository,
                           NotificationRepository notificationRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> getUserTasks(String username, TaskStatus status, Boolean sortByDeadlineAsc) {
        log.debug("Получение задач пользователя '{}', статус={}, sortByDeadlineAsc={}",
                username, status, sortByDeadlineAsc);

        List<Task> tasks = taskRepository.findByUserName(username);

        if (status != null) {
            tasks = tasks.stream()
                    .filter(task -> task.getStatus() == status)
                    .toList();
        }

        if (sortByDeadlineAsc != null) {
            Comparator<Task> comparator = Comparator.comparing(
                    Task::getDeadline,
                    Comparator.nullsLast(Comparator.naturalOrder())
            );
            if (!sortByDeadlineAsc) {
                comparator = comparator.reversed();
            }
            tasks = tasks.stream()
                    .sorted(comparator)
                    .toList();
        }

        return tasks;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Task> getUserTaskById(Long taskId, String username) {
        return taskRepository.findById(taskId)
                .filter(task -> task.getUser() != null && username.equals(task.getUser().getName()));
    }

    @Override
    public Task createTask(String username,
                           String title,
                           String description,
                           LocalDateTime deadline,
                           boolean notificationEnabled) {
        User user = userRepository.findByName(username)
                .orElseThrow(() -> {
                    log.warn("Попытка создать задачу для несуществующего пользователя '{}'", username);
                    return new NoSuchElementException("Пользователь не найден: " + username);
                });

        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus(TaskStatus.NEW);
        task.setDeadline(deadline);
        task.setNotificationEnabled(notificationEnabled);
        task.setUser(user);

        Task saved = taskRepository.save(task);
        log.info("Создана задача id={} ('{}') для пользователя '{}'", saved.getId(), saved.getTitle(), username);
        return saved;
    }

    @Override
    public Task updateTask(Long taskId,
                           String username,
                           String title,
                           String description,
                           TaskStatus status,
                           LocalDateTime deadline,
                           boolean notificationEnabled) {
        Task task = getOwnedTaskOrThrow(taskId, username);

        task.setTitle(title);
        task.setDescription(description);
        if (status != null) {
            task.setStatus(status);
        }
        task.setDeadline(deadline);
        task.setNotificationEnabled(notificationEnabled);

        Task updated = taskRepository.save(task);
        log.info("Обновлена задача id={} пользователя '{}'", updated.getId(), username);
        return updated;
    }

    @Override
    public Task updateTaskStatus(Long taskId, String username, TaskStatus status) {
        Task task = getOwnedTaskOrThrow(taskId, username);
        task.setStatus(status);

        Task updated = taskRepository.save(task);
        log.info("Изменён статус задачи id={} на {} для пользователя '{}'", updated.getId(), status, username);
        return updated;
    }

    @Override
    public void deleteTask(Long taskId, String username) {
        Task task = getOwnedTaskOrThrow(taskId, username);
        notificationRepository.deleteByTaskId(task.getId());
        taskRepository.delete(task);
        log.info("Удалена задача id={} пользователя '{}'", taskId, username);
    }

    private Task getOwnedTaskOrThrow(Long taskId, String username) {
        return getUserTaskById(taskId, username)
                .orElseThrow(() -> {
                    log.warn("Задача id={} не найдена или не принадлежит пользователю '{}'", taskId, username);
                    return new NoSuchElementException("Задача не найдена: " + taskId);
                });
    }
}