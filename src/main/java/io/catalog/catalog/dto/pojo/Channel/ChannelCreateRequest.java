package io.catalog.catalog.dto.pojo.Channel;

import io.catalog.catalog.datatype.RecordStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ChannelCreateRequest {
    @Size(max = 50) private String requestId;
    @NotBlank @Size(min = 2, max = 50) @Pattern(regexp = "^[a-zA-Z0-9_-]+$") private String code;
    @NotBlank @Size(min = 2, max = 100) private String name;
    @Size(max = 255) private String description;
    private RecordStatus status;
    @Min(0) @Max(9999) private Integer sortOrder;
}
