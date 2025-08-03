package com.railse.hiring.workforcemgmt.service.impl;

import com.railse.hiring.workforcemgmt.common.exception.ResourceNotFoundException;
import com.railse.hiring.workforcemgmt.dto.*;
import com.railse.hiring.workforcemgmt.mapper.ITaskManagementMapper;
import com.railse.hiring.workforcemgmt.model.TaskManagement;
import com.railse.hiring.workforcemgmt.model.enums.Task;
import com.railse.hiring.workforcemgmt.model.enums.TaskStatus;
import com.railse.hiring.workforcemgmt.repository.TaskRepository;
import com.railse.hiring.workforcemgmt.service.TaskManagementService;
import org.springframework.stereotype.Service;
import com.railse.hiring.workforcemgmt.model.enums.Priority;
import com.railse.hiring.workforcemgmt.model.history.Activity;
import com.railse.hiring.workforcemgmt.model.history.Comment;
import com.railse.hiring.workforcemgmt.dto.CreateCommentRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskManagementServiceImpl implements TaskManagementService {

    private final TaskRepository taskRepository;
    private final ITaskManagementMapper taskMapper;

    public TaskManagementServiceImpl(TaskRepository taskRepository, ITaskManagementMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    public TaskManagementDto findTaskById(Long id) {
        TaskManagement task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.modelToDto(task);
    }

    @Override
    public List<TaskManagementDto> createTasks(TaskCreateRequest createRequest) {
        List<TaskManagement> createdTasks = new ArrayList<>();
        for (TaskCreateRequest.RequestItem item : createRequest.getRequests()) {
            TaskManagement newTask = new TaskManagement();
            newTask.setReferenceId(item.getReferenceId());
            newTask.setReferenceType(item.getReferenceType());
            newTask.setTask(item.getTask());
            newTask.setAssigneeId(item.getAssigneeId());
            newTask.setPriority(item.getPriority());
            newTask.setTaskDeadlineTime(item.getTaskDeadlineTime());
            newTask.setStatus(TaskStatus.ASSIGNED);
            newTask.setDescription("New task created.");
            newTask.setCreationTime(System.currentTimeMillis());
            createdTasks.add(taskRepository.save(newTask));
            logActivity(newTask, "Task created.");
        }
        return taskMapper.modelListToDtoList(createdTasks);
    }

    @Override
    public List<TaskManagementDto> updateTasks(UpdateTaskRequest updateRequest) {
        List<TaskManagement> updatedTasks = new ArrayList<>();
        for (UpdateTaskRequest.RequestItem item : updateRequest.getRequests()) {
            TaskManagement task = taskRepository.findById(item.getTaskId())
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + item.getTaskId()));
            if (item.getTaskStatus() != null) {
                task.setStatus(item.getTaskStatus());
            }
            if (item.getDescription() != null) {
                task.setDescription(item.getDescription());
            }
            updatedTasks.add(taskRepository.save(task));
            logActivity(task, "Task updated. Status is now " + task.getStatus());
        }
        return taskMapper.modelListToDtoList(updatedTasks);
    }

    @Override
    public String assignByReference(AssignByReferenceRequest request) {
        List<Task> applicableTasks = Task.getTasksByReferenceType(request.getReferenceType());
        List<TaskManagement> existingTasks = taskRepository.findByReferenceIdAndReferenceType(request.getReferenceId(), request.getReferenceType());

        for (Task taskType : applicableTasks) {
            List<TaskManagement> tasksOfType = existingTasks.stream()
                    .filter(t -> t.getTask() == taskType && t.getStatus() != TaskStatus.COMPLETED && t.getStatus() != TaskStatus.CANCELLED)
                    .collect(Collectors.toList());

            if (!tasksOfType.isEmpty()) {
                // BUG FIX: Reassign the first task to the new assignee
                TaskManagement taskToAssign = tasksOfType.get(0);
                taskToAssign.setAssigneeId(request.getAssigneeId());
                taskRepository.save(taskToAssign);

                // BUG FIX: Cancel any other duplicate tasks for the same reference
                if (tasksOfType.size() > 1) {
                    for (int i = 1; i < tasksOfType.size(); i++) {
                        TaskManagement taskToCancel = tasksOfType.get(i);
                        taskToCancel.setStatus(TaskStatus.CANCELLED);
                        taskRepository.save(taskToCancel);
                    }
                }
            } else {
                // Create a new task if no active ones exist
                TaskManagement newTask = new TaskManagement();
                newTask.setReferenceId(request.getReferenceId());
                newTask.setReferenceType(request.getReferenceType());
                newTask.setTask(taskType);
                newTask.setAssigneeId(request.getAssigneeId());
                newTask.setStatus(TaskStatus.ASSIGNED);
                taskRepository.save(newTask);
            }
        }
        return "Tasks assigned successfully for reference " + request.getReferenceId();
    }

    @Override
    public List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request) {
        List<TaskManagement> tasks = taskRepository.findByAssigneeIdIn(request.getAssigneeIds());

        // Final logic including Bug #2 fix and Feature #1 enhancement
        List<TaskManagement> filteredTasks = tasks.stream()
                // Filter out CANCELLED tasks (from our bug fix)
                .filter(task -> task.getStatus() != TaskStatus.CANCELLED)
                // Implement the "Smart" view logic
                .filter(task -> {
                    // Task must have a creation time to be considered
                    if (task.getCreationTime() == null) return false;

                    // Condition 1: Task started WITHIN the date range
                    boolean isWithinRange = task.getCreationTime() >= request.getStartDate() &&
                            task.getCreationTime() <= request.getEndDate();

                    // Condition 2: Task started BEFORE the range but is still not completed
                    boolean isOpenBeforeRange = task.getCreationTime() < request.getStartDate() &&
                            task.getStatus() != TaskStatus.COMPLETED;

                    return isWithinRange || isOpenBeforeRange;
                })
                .collect(Collectors.toList());

        return taskMapper.modelListToDtoList(filteredTasks);
    }
    // In TaskManagementServiceImpl.java

    @Override
    public TaskManagementDto updateTaskPriority(Long taskId, Priority priority) {
        TaskManagement task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        task.setPriority(priority);
        logActivity(task, "Priority changed to " + priority);
        taskRepository.save(task);
        // We will add activity logging here in the next feature
        return taskMapper.modelToDto(task);
    }

    @Override
    public List<TaskManagementDto> findTasksByPriority(Priority priority) {
        return taskRepository.findAll().stream()
                .filter(task -> task.getPriority() == priority)
                .map(taskMapper::modelToDto)
                .collect(Collectors.toList());
    }
    // In TaskManagementServiceImpl.java
    private void logActivity(TaskManagement task, String description) {
        Activity activity = new Activity();
        activity.setDescription(description);
        activity.setTimestamp(System.currentTimeMillis());
        task.getActivityHistory().add(activity);
    }
    // In TaskManagementServiceImpl.java
    @Override
    public TaskManagementDto addComment(Long taskId, CreateCommentRequest request) {
        TaskManagement task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        Comment newComment = new Comment();
        newComment.setText(request.getText());
        newComment.setUserId(request.getUserId()); // In a real app, this would be the logged-in user
        newComment.setTimestamp(System.currentTimeMillis());
        task.getComments().add(newComment);

        logActivity(task, "Comment added by user " + request.getUserId());
        taskRepository.save(task);
        return taskMapper.modelToDto(task);
    }
}
