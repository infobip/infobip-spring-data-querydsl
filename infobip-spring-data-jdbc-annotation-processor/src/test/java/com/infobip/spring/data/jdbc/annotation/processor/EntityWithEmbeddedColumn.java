package com.infobip.spring.data.jdbc.annotation.processor;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Embedded;

import static org.springframework.data.relational.core.mapping.Embedded.OnEmpty.USE_NULL;

public record EntityWithEmbeddedColumn(
        @Id
        Long id,
        @Embedded(onEmpty = USE_NULL)
        EmbeddedColumn embedded,
        @Embedded(onEmpty = USE_NULL, prefix = "prefix_")
        EmbeddedColumn prefixedEmbedded
) {}
