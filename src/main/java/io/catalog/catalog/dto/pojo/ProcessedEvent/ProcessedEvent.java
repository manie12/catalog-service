package io.catalog.catalog.dto.pojo.ProcessedEvent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedEvent {
    private OffsetDateTime processedAt;
}
