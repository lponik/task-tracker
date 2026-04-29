package com.example.tasktracker.model;

// These imports give us the JPA annotations like @Entity, @Id, @Column, etc.
import jakarta.persistence.*;

// LocalDate = date only, like 2026-05-01
// LocalDateTime = date + time, like 2026-05-01T14:30:00
import java.time.LocalDate;
import java.time.LocalDateTime;

// @Entity tells JPA/Hibernate:
// "This Java class should be mapped to a database table."
@Entity

// @Table lets us control the actual database table name.
// Without this, JPA would choose a default name based on the class.
@Table(name = "tasks")
public class Task {

    // @Id marks this field as the primary key. unique
    @Id

    //“Let the DATABASE automatically generate the ID for this object”
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // title column
    @Column(nullable = false, length = 100, unique = true)
    private String title;

    //description column
    @Column(length = 500)
    private String description;


    // stores things like TODO, or DONE as a string.
    // remember @Enumerated does NOT affect the enum class itself
    // It affects how a field USING the enum is stored in the database
    @Enumerated(EnumType.STRING)

    // Status is required in the database, and sets default value to TODO upon creation
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.TODO;

    // LocalDate maps to a DATE column in Postgres.
    // don't need @Column bc there is no custom behavior that needs to be defined.
    private LocalDate dueDate;

    // createdAt table
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // updatedAt stores when the task was last modified.
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // @PrePersist runs automatically right before the entity is first saved.
    // This is useful for setting createdAt and updatedAt without doing it manually.
    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    // @PreUpdate runs automatically right before an existing row is updated.
    // This keeps updatedAt accurate whenever the task changes.
    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getter for id.
    public Long getId() {
        return id;
    }

    // Getter and setter for title.
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    // Getter and setter for description.
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Getter and setter for status.
    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    // Getter and setter for dueDate.
    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    // Getter for createdAt.
    // No setter because this should be controlled automatically.
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Getter for updatedAt.
    // Don't need setter, because @PreUpdate is acting as a setter.
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}