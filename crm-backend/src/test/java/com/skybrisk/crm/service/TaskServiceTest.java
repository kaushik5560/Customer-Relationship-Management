package com.skybrisk.crm.service;

import com.skybrisk.crm.dto.task.TaskRequest;
import com.skybrisk.crm.dto.task.TaskResponse;
import com.skybrisk.crm.model.Role;
import com.skybrisk.crm.model.Task;
import com.skybrisk.crm.model.TaskPriority;
import com.skybrisk.crm.model.TaskStatus;
import com.skybrisk.crm.model.User;
import com.skybrisk.crm.repository.TaskRepository;
import com.skybrisk.crm.repository.UserRepository;
import com.skybrisk.crm.security.SecurityUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SecurityUtils securityUtils;

    @InjectMocks
    private TaskService taskService;

    @Test
    void createTask_setsDefaultPriorityAndStatus() {
        User sales = new User("Sales", "sales@crm.com", "pw", Role.SALES);
        sales.setId(2L);

        TaskRequest req = new TaskRequest();
        req.setTitle("Call client");
        req.setDueDate(LocalDate.now().plusDays(2));

        when(securityUtils.getCurrentUser()).thenReturn(sales);
        when(securityUtils.isAdmin(sales)).thenReturn(false);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> {
            Task t = inv.getArgument(0);
            t.setId(7L);
            return t;
        });

        TaskResponse res = taskService.createTask(req);

        assertEquals(TaskPriority.MEDIUM, res.getPriority());
        assertEquals(TaskStatus.OPEN, res.getStatus());
        assertEquals(2L, res.getAssignedToId());
    }

    @Test
    void updateTask_marksCompleted() {
        User sales = new User("Sales", "sales@crm.com", "pw", Role.SALES);
        sales.setId(2L);

        Task existing = new Task();
        existing.setId(7L);
        existing.setTitle("Call client");
        existing.setAssignedTo(sales);
        existing.setStatus(TaskStatus.OPEN);

        TaskRequest req = new TaskRequest();
        req.setTitle("Call client");
        req.setStatus(TaskStatus.COMPLETED);
        req.setPriority(TaskPriority.HIGH);

        when(taskRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(securityUtils.getCurrentUser()).thenReturn(sales);
        when(securityUtils.isAdmin(sales)).thenReturn(false);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        TaskResponse res = taskService.updateTask(7L, req);

        assertEquals(TaskStatus.COMPLETED, res.getStatus());
        assertEquals(TaskPriority.HIGH, res.getPriority());
    }
}
