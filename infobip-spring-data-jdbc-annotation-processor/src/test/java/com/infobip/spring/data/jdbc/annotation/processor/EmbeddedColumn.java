package com.infobip.spring.data.jdbc.annotation.processor;

import org.springframework.data.relational.core.mapping.Column;

public record EmbeddedColumn(
        @Column("custom_name")
        String value,
        @Column
        String other
) {}
