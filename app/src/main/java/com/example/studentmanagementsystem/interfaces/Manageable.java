package com.example.studentmanagementsystem.interfaces;

import java.util.ArrayList;

/** ABSTRACTION: contract for every database "manager" (DAO). Activities depend on this, not on SQL. */
public interface Manageable<T> {
    long add(T item);              // INSERT  (returns new id, or -1 on failure)
    int update(T item);            // UPDATE  (returns rows changed)
    int delete(long id);           // DELETE  (returns rows removed)
    ArrayList<T> getAll();         // SELECT all
    T getById(long id);            // SELECT one (null if not found)
}
