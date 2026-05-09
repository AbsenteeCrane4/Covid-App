package com.example.mob_dev_portfolio.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {CovidCentre.class, Users.class}, version = 1)
public abstract class CovidDB extends RoomDatabase {
    public abstract CovidCentreDao covidCentreDao();
    public abstract UsersDao usersDao();
}
