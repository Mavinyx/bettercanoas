package br.gov.rs.canoas.bettercanoas.domain.report;

import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;

public record InspectorImagePayload(
        Resource resource,
        MediaType mediaType
) {
}
