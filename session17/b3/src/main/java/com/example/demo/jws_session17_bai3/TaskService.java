package com.example.demo.jws_session17_bai3;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TaskService {

    private final Map<UUID, TaskAuthorizationInfo> taskAuthorizationInfo = new ConcurrentHashMap<>();

    public boolean isTaskOwner(UUID taskId, String username) {
        TaskAuthorizationInfo task = taskAuthorizationInfo.get(taskId);
        return task != null && task.ownerUsername().equals(username);
    }

    public String getTaskCreator(UUID taskId) {
        TaskAuthorizationInfo task = taskAuthorizationInfo.get(taskId);
        return task == null ? null : task.creatorUsername();
    }

    public void saveTaskAuthorizationInfo(UUID taskId, String ownerUsername, String creatorUsername) {
        taskAuthorizationInfo.put(
                Objects.requireNonNull(taskId),
                new TaskAuthorizationInfo(ownerUsername, creatorUsername)
        );
    }

    private record TaskAuthorizationInfo(String ownerUsername, String creatorUsername) {

        private TaskAuthorizationInfo {
            Objects.requireNonNull(ownerUsername);
            Objects.requireNonNull(creatorUsername);
        }
    }
}
