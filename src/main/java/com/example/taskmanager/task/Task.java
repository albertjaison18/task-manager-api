package com.example.taskmanager.task;

import com.example.taskmanager.user.User;
import jakarta.persistence.*;
import java.time.*;

@Entity @Table(name="tasks")
public class Task {
    public enum Status { TODO, IN_PROGRESS, COMPLETED }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String title;
    @Column(length=2000) private String description;
    private LocalDate dueDate;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Status status=Status.TODO;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) private User owner;
    @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
    @Column(nullable=false) private Instant updatedAt=Instant.now();
    protected Task(){} public Task(String title,String description,LocalDate dueDate,User owner){this.title=title;this.description=description;this.dueDate=dueDate;this.owner=owner;}
    public void update(String title,String description,LocalDate dueDate,Status status){this.title=title;this.description=description;this.dueDate=dueDate;this.status=status;this.updatedAt=Instant.now();}
    public Long getId(){return id;} public String getTitle(){return title;} public String getDescription(){return description;} public LocalDate getDueDate(){return dueDate;} public Status getStatus(){return status;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
