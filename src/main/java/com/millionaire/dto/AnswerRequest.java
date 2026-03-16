package com.millionaire.dto;

import lombok.Data;

@Data
public class AnswerRequest {
    private Long sessionId;
    private String selectedOption;
}