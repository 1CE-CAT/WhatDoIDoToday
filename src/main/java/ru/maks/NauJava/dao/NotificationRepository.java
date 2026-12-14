package ru.maks.NauJava.dao;

import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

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

    /**
     * Удаляет все оповещения, связанные с задачей.
     *
     * @param taskId идентификатор задачи
     */
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.task.id = :taskId")
    void deleteByTaskId(@Param("taskId") Long taskId);
}