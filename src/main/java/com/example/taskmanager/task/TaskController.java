package com.example.taskmanager.task;

import com.example.taskmanager.user.*;
import jakarta.validation.Valid; import jakarta.validation.constraints.*;
import org.springframework.data.domain.*; import org.springframework.data.web.PageableDefault; import org.springframework.http.*; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
import java.time.*;

@RestController @RequestMapping("/api/tasks")
public class TaskController {
    private final TaskRepository tasks; private final UserRepository users;
    public TaskController(TaskRepository tasks,UserRepository users){this.tasks=tasks;this.users=users;}
    public record TaskRequest(@NotBlank @Size(max=200) String title,@Size(max=2000) String description,LocalDate dueDate,@NotNull Task.Status status){}
    public record TaskResponse(Long id,String title,String description,LocalDate dueDate,Task.Status status,Instant createdAt,Instant updatedAt){static TaskResponse from(Task t){return new TaskResponse(t.getId(),t.getTitle(),t.getDescription(),t.getDueDate(),t.getStatus(),t.getCreatedAt(),t.getUpdatedAt());}}
    @GetMapping public Page<TaskResponse> all(Authentication a,@PageableDefault(size=20,sort="createdAt",direction=Sort.Direction.DESC) Pageable p){return tasks.findByOwnerEmail(a.getName(),p).map(TaskResponse::from);}
    @GetMapping("/{id}") public TaskResponse one(@PathVariable Long id,Authentication a){return TaskResponse.from(owned(id,a));}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public TaskResponse create(@Valid @RequestBody TaskRequest r,Authentication a){User u=users.findByEmailIgnoreCase(a.getName()).orElseThrow(); return TaskResponse.from(tasks.save(new Task(r.title().trim(),r.description(),r.dueDate(),u)));}
    @PutMapping("/{id}") public TaskResponse update(@PathVariable Long id,@Valid @RequestBody TaskRequest r,Authentication a){Task t=owned(id,a);t.update(r.title().trim(),r.description(),r.dueDate(),r.status());return TaskResponse.from(tasks.save(t));}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id,Authentication a){tasks.delete(owned(id,a));}
    private Task owned(Long id,Authentication a){return tasks.findByIdAndOwnerEmail(id,a.getName()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Task not found"));}
}
