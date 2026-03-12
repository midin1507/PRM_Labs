package com.example.lab10;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface PersonDao {

    @Query("SELECT * FROM person_table")
    List<Person> loadAllPersons();

    @Query("SELECT * FROM person_table WHERE uid = :id")
    Person loadPersonById(int id);

    @Insert
    void insert(Person person);

    @Update
    void update(Person person);

    @Delete
    void delete(Person person);
}

