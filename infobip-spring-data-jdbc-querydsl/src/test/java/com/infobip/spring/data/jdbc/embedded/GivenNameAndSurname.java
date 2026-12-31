package com.infobip.spring.data.jdbc.embedded;

import org.springframework.data.relational.core.mapping.Column;

public record GivenNameAndSurname(
        @Column("FirstName")
        String givenName,
        @Column("LastName")
        String surname
) {

}
