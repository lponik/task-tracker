package com.example.tasktracker.service;

import com.example.tasktracker.dto.TaskRequest;
import com.example.tasktracker.dto.TaskResponse;
import com.example.tasktracker.exception.DuplicateTaskTitleException;
import com.example.tasktracker.exception.TaskNotFoundException;
import com.example.tasktracker.model.Task;
import com.example.tasktracker.model.TaskStatus;
import com.example.tasktracker.repository.TaskRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

// This tells JUnit to enable Mockito in this test class.
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    // This creates a fake TaskRepository.
    // No real database is used.
    @Mock
    private TaskRepository taskRepository;

    private TaskService taskService;

    // Runs before each test.
    @BeforeEach
    void setUp() {
        taskService = new TaskService(taskRepository);
    }

    // Helper method to avoid repeating Task setup in every test.
    private Task makeTask(Long id, String title) {
        Task task = new Task();
        ReflectionTestUtils.setField(task, "id", id);
        task.setTitle(title);
        task.setDescription("Test description");
        task.setStatus(TaskStatus.TODO);
        task.setDueDate(LocalDate.now().plusDays(1));
        ReflectionTestUtils.setField(task, "createdAt", LocalDateTime.now());
        ReflectionTestUtils.setField(task, "updatedAt", LocalDateTime.now());
        return task;
    }

    // Helper method to create a valid request DTO.
    private TaskRequest makeRequest(String title) {
        TaskRequest request = new TaskRequest();
        ReflectionTestUtils.setField(request, "title", title);
        ReflectionTestUtils.setField(request, "description", "Test description");
        ReflectionTestUtils.setField(request, "status", TaskStatus.TODO);
        ReflectionTestUtils.setField(request, "dueDate", LocalDate.now().plusDays(1));
        return request;
    }
    @Test
    void createTask_success() {
        // Arrange
        TaskRequest request = makeRequest("Study Spring Boot");

        Task savedTask = makeTask(1L, "Study Spring Boot");

        when(taskRepository.existsByTitleIgnoreCase("Study Spring Boot"))
                .thenReturn(false);

        when(taskRepository.save(any(Task.class)))
                .thenReturn(savedTask);

        // Act
        TaskResponse response = taskService.createTask(request);

        // Assert
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Study Spring Boot");
        assertThat(response.getStatus()).isEqualTo(TaskStatus.TODO);

        verify(taskRepository).existsByTitleIgnoreCase("Study Spring Boot");
        verify(taskRepository).save(any(Task.class));
    }
    @Test
    void createTask_duplicateTitle_throwsException() {
        // Arrange
        TaskRequest request = makeRequest("Study Spring Boot");

        when(taskRepository.existsByTitleIgnoreCase("Study Spring Boot"))
                .thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> taskService.createTask(request))
                .isInstanceOf(DuplicateTaskTitleException.class)
                .hasMessageContaining("Study Spring Boot");

        verify(taskRepository).existsByTitleIgnoreCase("Study Spring Boot");

        // Important: if duplicate exists, save should NOT happen.
        verify(taskRepository, never()).save(any(Task.class));
    }
    @Test
    void getTaskById_success() {
        // Arrange
        Task task = makeTask(1L, "Study Spring Boot");

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        // Act
        TaskResponse response = taskService.getTaskById(1L);

        // Assert
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Study Spring Boot");

        verify(taskRepository).findById(1L);
    }
    @Test
    void getTaskById_notFound_throwsException() {
        // Arrange
        when(taskRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> taskService.getTaskById(99L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("99");

        verify(taskRepository).findById(99L);
    }
    @Test
    void getAllTasks_success() {
        // Arrange
        Task task1 = makeTask(1L, "Study Spring Boot");
        Task task2 = makeTask(2L, "Practice SQL");

        when(taskRepository.findAll())
                .thenReturn(List.of(task1, task2));

        // Act
        List<TaskResponse> responses = taskService.getAllTasks();

        // Assert
        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getTitle()).isEqualTo("Study Spring Boot");
        assertThat(responses.get(1).getTitle()).isEqualTo("Practice SQL");

        verify(taskRepository).findAll();
    }

}
