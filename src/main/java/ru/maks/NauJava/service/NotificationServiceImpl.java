package ru.maks.NauJava.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.maks.NauJava.dao.NotificationRepository;
import ru.maks.NauJava.dao.UserRepository;
import ru.maks.NauJava.entity.Notification;
import ru.maks.NauJava.entity.Task;
import ru.maks.NauJava.entity.User;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    /**
     * @param notificationRepository репозиторий оповещений
     * @param userRepository репозиторий пользователей
     */
    @Autowired
    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notification> getUserNotifications(String username) {
        User user = userRepository.findByName(username)
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден: " + username));
        return notificationRepository.findByUserIdOrderByTriggeredAtDesc(user.getId());
    }

    @Override
    public void markAsRead(Long notificationId, String username) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NoSuchElementException("Оповещение не найдено: " + notificationId));

        if (notification.getUser() == null || !username.equals(notification.getUser().getName())) {
            log.warn("Пользователь '{}' попытался отметить чужое оповещение id={}", username, notificationId);
            throw new SecurityException("Нет доступа к оповещению id=" + notificationId);
        }

        notification.setRead(true);
        notificationRepository.save(notification);
        log.info("Оповещение id={} отмечено прочитанным пользователем '{}'", notificationId, username);
    }

    @Override
    public void createDeadlineNotificationIfAbsent(Task task, String message) {
        if (task == null || task.getId() == null || task.getUser() == null) {
            return;
        }
        if (notificationRepository.existsByTaskId(task.getId())) {
            return;
        }

        Notification notification = new Notification();
        notification.setMessage(message);
        notification.setTriggeredAt(LocalDateTime.now());
        notification.setRead(false);
        notification.setUser(task.getUser());
        notification.setTask(task);

        notificationRepository.save(notification);
        log.info("Создано оповещение по задаче id={} ('{}') для пользователя '{}'",
                task.getId(), task.getTitle(), task.getUser().getName());
    }
}