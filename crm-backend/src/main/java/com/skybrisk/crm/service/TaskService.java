package com.skybrisk.crm.service;

import com.skybrisk.crm.dto.common.PageResponse;
import com.skybrisk.crm.dto.task.TaskRequest;
import com.skybrisk.crm.dto.task.TaskResponse;
import com.skybrisk.crm.exception.ForbiddenException;
import com.skybrisk.crm.exception.ResourceNotFoundException;
import com.skybrisk.crm.model.Task;
import com.skybrisk.crm.model.TaskPriority;
import com.skybrisk.crm.model.TaskStatus;
import com.skybrisk.crm.model.User;
import com.skybrisk.crm.repository.TaskRepository;
import com.skybrisk.crm.repository.UserRepository;
import com.skybrisk.crm.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository, SecurityUtils securityUtils) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> getTasks(
            TaskStatus status,
            TaskPriority priority,
            Long assignedToId,
            boolean mineOnly,
            String search,
            Pageable pageable
    ) {
        User currentUser = securityUtils.getCurrentUser();
        Long effectiveAssignedToId;
        if (!securityUtils.isAdmin(currentUser) || mineOnly) {
            effectiveAssignedToId = currentUser.getId();
        } else {
            effectiveAssignedToId = assignedToId;
        }
        String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim();

        Page<TaskResponse> page = taskRepository
                .findFiltered(effectiveAssignedToId, status, priority, normalizedSearch, pageable)
                .map(TaskResponse::from);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        Task task = findOrThrow(id);
        enforceAccess(task, securityUtils.getCurrentUser());
        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse createTask(TaskRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        Task task = new Task();
        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        task.setPriority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM);
        task.setStatus(request.getStatus() != null ? request.getStatus() : TaskStatus.OPEN);

        if (securityUtils.isAdmin(currentUser) && request.getAssignedToId() != null) {
            task.setAssignedTo(resolveUser(request.getAssignedToId()));
        } else {
            task.setAssignedTo(currentUser);
        }

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTask(Long id, TaskRequest request) {
        Task task = findOrThrow(id);
        User currentUser = securityUtils.getCurrentUser();
        enforceAccess(task, currentUser);

        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        if (securityUtils.isAdmin(currentUser)) {
            task.setAssignedTo(resolveUser(request.getAssignedToId()));
        }

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id) {
        Task task = findOrThrow(id);
        enforceAccess(task, securityUtils.getCurrentUser());
        taskRepository.delete(task);
    }

    private Task findOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }

    private User resolveUser(Long userId) {
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    private void enforceAccess(Task task, User currentUser) {
        if (!securityUtils.isAdmin(currentUser)) {
            Long assignedId = task.getAssignedTo() != null ? task.getAssignedTo().getId() : null;
            if (!currentUser.getId().equals(assignedId)) {
                throw new ForbiddenException("You do not have access to this task");
            }
        }
    }
}
