package ru.maks.NauJava.service;

import ru.maks.NauJava.entity.Report;

public interface ReportService {

    /**
     * Создаёт запись отчёта в статусе ожидания.
     *
     * @return идентификатор созданного отчёта
     */
    Long createReport();

    /**
     * Возвращает отчёт по идентификатору.
     *
     * @param id идентификатор отчёта
     * @return отчёт или {@code null}, если не найден
     */
    Report getReport(Long id);

    /**
     * Запускает асинхронное формирование HTML-отчёта по статистике.
     *
     * @param reportId идентификатор отчёта
     */
    void generateReportAsync(Long reportId);
}