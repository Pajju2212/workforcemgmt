package com.railse.hiring.workforcemgmt.dto;
import lombok.Data;
@Data
public class CreateCommentRequest {
    private String text;
    private Long userId; // In a real app, you'd get this from security context
}