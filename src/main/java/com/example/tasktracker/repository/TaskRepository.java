package com.example.tasktracker.repository;

import com.example.tasktracker.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    // duplicate check for Creation
    boolean existsByTitleIgnoreCase(String title);

    // duplicate check for updating.
    boolean existsByTitleIgnoreCaseAndIdNot(String title, Long id);
}
