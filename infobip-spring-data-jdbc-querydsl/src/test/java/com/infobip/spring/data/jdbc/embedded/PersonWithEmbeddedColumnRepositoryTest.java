package com.infobip.spring.data.jdbc.embedded;

import static com.infobip.spring.data.jdbc.embedded.QPersonWithEmbeddedColumn.personWithEmbeddedColumn;
import static org.assertj.core.api.BDDAssertions.then;

import com.infobip.spring.data.jdbc.TestBase;
import lombok.AllArgsConstructor;
import org.junit.jupiter.api.Test;

@AllArgsConstructor
public class PersonWithEmbeddedColumnRepositoryTest extends TestBase {

    private final PersonWithEmbeddedColumnRepository repository;

    @Test
    void shouldFindAllWithPredicate() {

        // given
        var johnDoe = givenSavedPerson("John", "Doe");
        givenSavedPerson("Jane", "Roe");

        // when
        var actual = repository.findAll(personWithEmbeddedColumn.surname.eq("Doe"));

        // then
        then(actual).containsExactly(johnDoe);
    }

    private PersonWithEmbeddedColumn givenSavedPerson(String givenName, String surname) {
        return repository.save(new PersonWithEmbeddedColumn(null, new GivenNameAndSurname(givenName, surname)));
    }
}
