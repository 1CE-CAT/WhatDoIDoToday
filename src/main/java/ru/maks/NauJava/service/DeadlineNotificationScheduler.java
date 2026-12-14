package ru.maks.NauJava.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ru.maks.NauJava.dao.TaskRepository;
import ru.maks.NauJava.entity.Task;
import ru.maks.NauJava.entity.TaskStatus;

@Component
public class DeadlineNotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(DeadlineNotificationScheduler.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final TaskRepository taskRepository;
    private final NotificationService notificationService;

    /**
     * @param taskRepository репозиторий задач
     * @param notificationService сервис оповещений
     */
    @Autowired
    public DeadlineNotificationScheduler(TaskRepository taskRepository,
                                         NotificationService notificationService) {
        this.taskRepository = taskRepository;
        this.notificationService = notificationService;
    }

    /**
     * Проверяет задачи с активными оповещениями и создаёт уведомления при приближении или просрочке дедлайна.
     */
    @Scheduled(fixedDelayString = "${app.notifications.check-interval-ms:100}")
    @Transactional
    public void checkDeadlines() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threshold = now.plusMinutes(15);

        log.debug("Запуск проверки дедлайнов задач до {}", threshold.format(FORMATTER));

        try {
            Iterable<Task> allTasks = taskRepository.findAll();
            List<Task> dueTasks = new ArrayList<>();
            for (Task task : allTasks) {
                if (task.isNotificationEnabled()
                        && task.getDeadline() != null
                        && !task.getDeadline().isAfter(threshold)
                        && task.getStatus() != TaskStatus.DONE) {
                    dueTasks.add(task);
                }
            }

            for (Task task : dueTasks) {
                String deadlineFormatted = task.getDeadline().format(FORMATTER);
                String message = task.getDeadline().isBefore(now)
                        ? "Просрочен дедлайн задачи «" + task.getTitle() + "» (" + deadlineFormatted + ")"
                        : "Скоро дедлайн задачи «" + task.getTitle() + "» (" + deadlineFormatted + ")";

                notificationService.createDeadlineNotificationIfAbsent(task, message);
            }
        } catch (Exception ex) {
            log.error("Ошибка при фоновой проверке дедлайнов задач", ex);
        }
    }
}