package com.railse.hiring.workforcemgmt.model.history;

import lombok.Data;

@Data
public class Comment {
    private String text;
    private Long userId; // In a real app, this would be a full user object
    private Long timestamp;
}