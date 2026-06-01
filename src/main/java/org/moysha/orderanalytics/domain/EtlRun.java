package org.moysha.orderanalytics.domain;

import lombok.Builder;
import lombok.Data;
import org.moysha.orderanalytics.domain.enums.EtlRunStatus;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class EtlRun{
    UUID runId;
    EtlRunStatus status;
    Instant startedAt;
    Instant completedAt;
    long extractedCount;
    long paidCount;
    String errorMessage;

}
