package controller;

/** Implemented by controllers whose screen reloads its data from the database. */
public interface Refreshable {
    void refresh();
}
