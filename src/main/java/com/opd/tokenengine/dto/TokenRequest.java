package com.opd.tokenengine.dto;

import com.opd.tokenengine.model.Priority;
import com.opd.tokenengine.model.TokenSource;
import lombok.Data;

@Data
public class TokenRequest {
    private String patientName;
    private Long doctorId;
    private Priority priority;
    private TokenSource source;
}
