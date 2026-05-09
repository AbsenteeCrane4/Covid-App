package com.example.mob_dev_portfolio.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface UsersDao {
    @Query("Select username from users")
    List<String> getAllUsernames();

    @Query("Select * from users where username = :username")
    List<Users> getDetailsOfUser(String username);

    @Insert
    void insertUser(Users users);

    @Update
    void updateUser(Users users);

}
