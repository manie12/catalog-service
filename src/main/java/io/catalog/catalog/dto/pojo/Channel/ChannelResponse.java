package io.catalog.catalog.dto.pojo.Channel;

import io.catalog.catalog.datatype.RecordStatus;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ChannelResponse {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private RecordStatus status;
    private Integer sortOrder;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
