package com.example.taskmanager.task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;
import java.util.Optional;
public interface TaskRepository extends JpaRepository<Task,Long>{ Page<Task> findByOwnerEmail(String email,Pageable pageable); Optional<Task> findByIdAndOwnerEmail(Long id,String email); }
