package com.infobip.spring.data.jdbc.embedded;

import com.infobip.spring.data.jdbc.QuerydslJdbcRepository;

public interface PersonWithEmbeddedColumnRepository extends QuerydslJdbcRepository<PersonWithEmbeddedColumn, Long> {

}
