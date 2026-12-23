package dev.helpdesk;

import dev.helpdesk.inbox.LabService;
import dev.helpdesk.inbox.Loader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class InboxQueryCountTest {

    @Autowired
    LabService lab;

    @ParameterizedTest
    @CsvSource({
            "NAIVE,            41",   // 1 + 20 customers + 20 reply lists
            "JOIN_FETCH,       1",
            "ENTITY_GRAPH,     1",
            "BATCH,            3",    // tickets, customers, replies
            "PROJECTION,       1",
            "IN_MEMORY_PAGING, 1",
            "TWO_STEP,         2"
    })
    void queriesForOnePageOfTwenty(Loader loader, int expected) {
        assertThat(lab.run(loader, 0, 20).queries()).isEqualTo(expected);
    }

    /** The real definition of N+1: the query count grows with the number of rows. */
    @Test
    void naiveGrowsWithThePageSize() {
        assertThat(lab.run(Loader.NAIVE, 0, 10).queries()).isEqualTo(21);
        assertThat(lab.run(Loader.NAIVE, 0, 50).queries()).isEqualTo(101);
    }

    @ParameterizedTest
    @EnumSource(value = Loader.class, mode = EnumSource.Mode.EXCLUDE, names = "NAIVE")
    void fixesDoNotGrowWithThePageSize(Loader loader) {
        assertThat(lab.run(loader, 0, 50).queries()).isEqualTo(lab.run(loader, 0, 10).queries());
    }

    /** One query is not automatically good: this one loads every ticket to show twenty. */
    @Test
    void inMemoryPagingLoadsTheWholeTable() {
        assertThat(lab.run(Loader.IN_MEMORY_PAGING, 0, 20).entities()).isGreaterThan(500);
    }

    /** Would fail on Hibernate older than 7.4, where JOIN_FETCH and ENTITY_GRAPH page in memory. */
    @ParameterizedTest
    @EnumSource(value = Loader.class, names = {"JOIN_FETCH", "ENTITY_GRAPH", "BATCH", "TWO_STEP"})
    void theOthersLoadOnlyThePage(Loader loader) {
        assertThat(lab.run(loader, 0, 20).entities()).isLessThan(100);
    }

    @Test
    void projectionLoadsNoEntities() {
        assertThat(lab.run(Loader.PROJECTION, 0, 20).entities()).isZero();
    }

    @ParameterizedTest
    @EnumSource(Loader.class)
    void everyLoaderReturnsTheSameRows(Loader loader) {
        assertThat(lab.run(loader, 1, 20).rows())
                .hasSize(20)
                .isEqualTo(lab.run(Loader.NAIVE, 1, 20).rows());
    }

    @ParameterizedTest
    @EnumSource(Loader.class)
    void aPageAfterTheLastOneIsEmpty(Loader loader) {
        assertThat(lab.run(loader, 999, 20).rows()).isEmpty();
    }
}
