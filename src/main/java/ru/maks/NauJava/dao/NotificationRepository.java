package ru.maks.NauJava.dao;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import ru.maks.NauJava.entity.Notification;

public interface NotificationRepository extends CrudRepository<Notification, Long> {

    /**
     * Возвращает оповещения пользователя, отсортированные по убыванию времени срабатывания.
     *
     * @param userId идентификатор пользователя
     * @return список оповещений
     */
    List<Notification> findByUserIdOrderByTriggeredAtDesc(Long userId);

    /**
     * Проверяет наличие оповещения по задаче.
     *
     * @param taskId идентификатор задачи
     * @return {@code true}, если оповещение уже создано
     */
    boolean existsByTaskId(Long taskId);
}