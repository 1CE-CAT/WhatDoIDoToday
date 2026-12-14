package ru.maks.NauJava;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import ru.maks.NauJava.entity.Report;
import ru.maks.NauJava.entity.ReportStatus;
import ru.maks.NauJava.entity.Task;
import ru.maks.NauJava.entity.TaskStatus;
import ru.maks.NauJava.service.NotificationService;
import ru.maks.NauJava.service.ReportService;
import ru.maks.NauJava.service.TaskService;
import ru.maks.NauJava.service.UserService;
import ru.maks.NauJava.web.GlobalExceptionHandler;
import ru.maks.NauJava.web.LoginController;
import ru.maks.NauJava.web.RegistrationController;
import ru.maks.NauJava.web.ReportController;
import ru.maks.NauJava.web.TaskRestController;
import ru.maks.NauJava.web.TaskViewController;

@ExtendWith(MockitoExtension.class)
class WebLayerTest {

    @Mock
    private ReportService reportService;
    @Mock
    private TaskService taskService;
    @Mock
    private NotificationService notificationService;
    @Mock
    private UserService userService;

    private MockMvc mockMvc;
    private Principal principal;

    @BeforeEach
    void setUp() {
        principal = () -> "ivan";

        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/templates/");
        viewResolver.setSuffix(".html");

        StringHttpMessageConverter utf8StringConverter = new StringHttpMessageConverter(StandardCharsets.UTF_8);
        utf8StringConverter.setWriteAcceptCharset(false);

        mockMvc = MockMvcBuilders.standaloneSetup(
                        new ReportController(reportService),
                        new TaskRestController(taskService),
                        new TaskViewController(taskService, notificationService),
                        new RegistrationController(userService),
                        new LoginController()
                )
                .setMessageConverters(
                        utf8StringConverter,
                        new org.springframework.http.converter.json.JacksonJsonHttpMessageConverter()
                )
                .setControllerAdvice(new GlobalExceptionHandler())
                .setViewResolvers(viewResolver)
                .build();
    }

    @Test
    void createReport_StartsAsyncGenerationAndReturnsId() throws Exception {
        when(reportService.createReport()).thenReturn(42L);

        mockMvc.perform(post("/api/reports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportId").value(42));

        verify(reportService, times(1)).createReport();
        verify(reportService, times(1)).generateReportAsync(42L);
    }

    @Test
    void getReport_NotFound_Returns404() throws Exception {
        when(reportService.getReport(999L)).thenReturn(null);

        mockMvc.perform(get("/api/reports/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getReport_InProgress_ReturnsWaitingMessage() throws Exception {
        Report report = new Report();
        report.setId(1L);
        report.setStatus(ReportStatus.CREATED);
        when(reportService.getReport(1L)).thenReturn(report);

        mockMvc.perform(get("/api/reports/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Отчет еще формируется. Пожалуйста, подождите."));
    }

    @Test
    void getReport_ErrorStatus_Returns500() throws Exception {
        Report report = new Report();
        report.setId(2L);
        report.setStatus(ReportStatus.ERROR);
        report.setContent("Сбой");
        when(reportService.getReport(2L)).thenReturn(report);

        mockMvc.perform(get("/api/reports/2"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void getReport_Completed_ReturnsHtml() throws Exception {
        Report report = new Report();
        report.setId(3L);
        report.setStatus(ReportStatus.COMPLETED);
        report.setContent("<h1>Отчет</h1>");
        when(reportService.getReport(3L)).thenReturn(report);

        mockMvc.perform(get("/api/reports/3"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string("<h1>Отчет</h1>"));
    }

    @Test
    void searchByStatusAndDate_ReturnsMatchingTasks() throws Exception {
        Task task = new Task();
        task.setId(7L);
        task.setTitle("Срочная задача");
        task.setStatus(TaskStatus.NEW);
        task.setDeadline(LocalDateTime.of(2026, 11, 20, 12, 0));

        when(taskService.getUserTasks("ivan", TaskStatus.NEW, true)).thenReturn(List.of(task));

        mockMvc.perform(get("/api/task/search-by-status")
                        .principal(principal)
                        .param("status", "NEW")
                        .param("date", "2026-12-01T10:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Срочная задача"));
    }

    @Test
    void listMyTasks_ThrowsIllegalArgument_HandledAs400() throws Exception {
        when(taskService.getUserTasks("ivan", null, null))
                .thenThrow(new IllegalArgumentException("Некорректный фильтр"));

        mockMvc.perform(get("/api/task").principal(principal))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Ошибка в запросе"))
                .andExpect(jsonPath("$.message").value("Некорректный фильтр"));
    }

    @Test
    void listMyTasks_UnexpectedException_HandledAs500() throws Exception {
        when(taskService.getUserTasks("ivan", null, null))
                .thenThrow(new RuntimeException("Неожиданный сбой"));

        mockMvc.perform(get("/api/task").principal(principal))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Внутренняя ошибка сервера"));
    }

    @Test
    void viewTasks_PopulatesModelAndReturnsTaskTemplate() throws Exception {
        when(taskService.getUserTasks("ivan", null, null)).thenReturn(List.of(new Task()));
        when(notificationService.getUserNotifications("ivan")).thenReturn(List.of());

        mockMvc.perform(get("/view/task").principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("task"))
                .andExpect(model().attributeExists("tasks"))
                .andExpect(model().attributeExists("notifications"));
    }

    @Test
    void registrationGetAndLoginGet_ReturnExpectedViews() throws Exception {
        mockMvc.perform(get("/registration"))
                .andExpect(status().isOk())
                .andExpect(view().name("registration"));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void registrationPost_NewUser_DelegatesToServiceAndRedirects() throws Exception {
        mockMvc.perform(post("/registration")
                        .param("name", "newuser")
                        .param("email", "new@example.com")
                        .param("password", "secret"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verify(userService, times(1)).addUser(any());
    }

    @Test
    void registrationPost_DuplicateUser_ReturnsFormWithMessage() throws Exception {
        doThrow(new IllegalArgumentException("Пользователь с таким именем уже существует!"))
                .when(userService).addUser(any());

        mockMvc.perform(post("/registration")
                        .param("name", "admin")
                        .param("password", "secret"))
                .andExpect(status().isOk())
                .andExpect(view().name("registration"))
                .andExpect(model().attribute("message", "Пользователь с таким именем уже существует!"));

        verify(userService, times(1)).addUser(any());
    }
}