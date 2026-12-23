package dev.helpdesk.inbox;

/** The ways to load one page of the inbox. All of them return the same rows. */
public enum Loader {
    NAIVE,

    JOIN_FETCH,
    ENTITY_GRAPH,
    BATCH,
    PROJECTION,

    /** How a paged join fetch behaved before Hibernate 7.4. */
    IN_MEMORY_PAGING,
    /** The usual way around that on older versions. */
    TWO_STEP
}
