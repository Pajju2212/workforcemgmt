package com.railse.hiring.workforcemgmt.dto;
import lombok.Data;
@Data
public class CommentDto {
    private String text;
    private Long userId;
    private Long timestamp;
}