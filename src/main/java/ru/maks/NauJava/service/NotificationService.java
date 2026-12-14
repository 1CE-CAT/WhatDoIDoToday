package ru.maks.NauJava.service;

import java.util.List;

import ru.maks.NauJava.entity.Notification;
import ru.maks.NauJava.entity.Task;

public interface NotificationService {

    /**
     * Возвращает оповещения пользователя.
     *
     * @param username имя пользователя
     * @return список оповещений
     */
    List<Notification> getUserNotifications(String username);

    /**
     * Отмечает оповещение пользователя как прочитанное.
     *
     * @param notificationId идентификатор оповещения
     * @param username имя пользователя
     */
    void markAsRead(Long notificationId, String username);

    /**
     * Создаёт оповещение по дедлайну задачи, если оно ещё не было создано ранее.
     *
     * @param task задача, по которой сработало оповещение
     * @param message текст оповещения
     */
    void createDeadlineNotificationIfAbsent(Task task, String message);
}