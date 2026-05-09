package com.example.mob_dev_portfolio.database;

import androidx.room.Dao;
import androidx.room.Query;

import java.util.List;

@Dao
public interface CovidCentreDao {

    @Query("Select * from covid_centres")
    List<CovidCentre> getAllCentres();

}
