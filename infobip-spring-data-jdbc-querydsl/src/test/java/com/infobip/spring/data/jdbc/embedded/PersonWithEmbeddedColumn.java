package com.infobip.spring.data.jdbc.embedded;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Embedded;
import org.springframework.data.relational.core.mapping.Table;

@Table("Person")
public record PersonWithEmbeddedColumn(
        @Id
        Long id,
        @Embedded(onEmpty = Embedded.OnEmpty.USE_NULL)
        GivenNameAndSurname name
) {

}
