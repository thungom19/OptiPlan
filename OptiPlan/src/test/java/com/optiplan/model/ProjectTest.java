
package com.optiplan.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProjectTest {

    @Test
    void createsProjectWithValidValues() {
        Project project = new Project(
                "P01", "Infrastructure", 30_000, 90
        );

        assertEquals("P01", project.id());
        assertEquals("Infrastructure", project.name());
        assertEquals(30_000, project.cost());
        assertEquals(90, project.benefit());
    }

    @Test
    void trimsIdAndName() {
        Project project = new Project(
                " P01 ", " Infrastructure ", 30_000, 90
        );

        assertEquals("P01", project.id());
        assertEquals("Infrastructure", project.name());
    }

    @Test
    void rejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Project(null, "Infrastructure", 30_000, 90)
        );
    }

    @Test
    void rejectsBlankId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Project(" ", "Infrastructure", 30_000, 90)
        );
    }

    @Test
    void rejectsNullName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Project("P01", null, 30_000, 90)
        );
    }

    @Test
    void rejectsBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Project("P01", " ", 30_000, 90)
        );
    }

    @Test
    void rejectsZeroCost() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Project("P01", "Infrastructure", 0, 90)
        );
    }

    @Test
    void rejectsNegativeCost() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Project("P01", "Infrastructure", -100, 90)
        );
    }

    @Test
    void rejectsNegativeBenefit() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Project("P01", "Infrastructure", 30_000, -1)
        );
    }

    @Test
    void acceptsZeroBenefit() {
        Project project = new Project(
                "P01", "Infrastructure", 30_000, 0
        );

        assertEquals(0, project.benefit());
    }
}

