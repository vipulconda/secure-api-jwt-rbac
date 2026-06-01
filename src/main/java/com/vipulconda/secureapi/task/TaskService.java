package com.vipulconda.secureapi.task;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vipulconda.secureapi.auth.UserPrincipal;
import com.vipulconda.secureapi.task.dto.TaskRequest;
import com.vipulconda.secureapi.task.dto.TaskResponse;
import com.vipulconda.secureapi.user.Role;
import com.vipulconda.secureapi.user.User;
import com.vipulconda.secureapi.web.ForbiddenException;
import com.vipulconda.secureapi.web.NotFoundException;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> list(UserPrincipal principal) {
        User user = principal.getUser();
        List<Task> tasks =
                user.getRole() == Role.ADMIN ? taskRepository.findAll() : taskRepository.findByOwnerId(user.getId());
        return tasks.stream().map(TaskResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse get(Long id, UserPrincipal principal) {
        Task task = taskRepository.findById(id).orElseThrow(() -> new NotFoundException("Task not found"));
        assertCanAccess(task, principal.getUser());
        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse create(TaskRequest request, UserPrincipal principal) {
        Task task = taskRepository.save(
                new Task(request.title(), request.description(), principal.getUser()));
        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse update(Long id, TaskRequest request, UserPrincipal principal) {
        Task task = taskRepository.findById(id).orElseThrow(() -> new NotFoundException("Task not found"));
        assertCanAccess(task, principal.getUser());
        task.setTitle(request.title());
        task.setDescription(request.description());
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void delete(Long id, UserPrincipal principal) {
        Task task = taskRepository.findById(id).orElseThrow(() -> new NotFoundException("Task not found"));
        assertCanAccess(task, principal.getUser());
        taskRepository.delete(task);
    }

    private void assertCanAccess(Task task, User user) {
        if (user.getRole() != Role.ADMIN && !task.getOwner().getId().equals(user.getId())) {
            throw new ForbiddenException("Not allowed to access this task");
        }
    }
}
