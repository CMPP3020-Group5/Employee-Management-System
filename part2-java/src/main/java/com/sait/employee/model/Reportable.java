package com.sait.employee.model;

/**
 * CONCEPT: Abstraction - an interface only says WHAT a class can do, not HOW.
 * Every class that implements it must write its own reportToManager().
 */
public interface Reportable {
    /** The employee reports to the manager. Prints one line. */
    void reportToManager();
}
