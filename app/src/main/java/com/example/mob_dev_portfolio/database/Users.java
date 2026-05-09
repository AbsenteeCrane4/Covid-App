package com.example.mob_dev_portfolio.database;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "users", indices = {@Index(value = {"user_id", "username"}, unique = true)})
public class Users {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "user_id")
    @NonNull
    private int userId;

    @NonNull
    @ColumnInfo(name = "username")
    private String userName;

    @ColumnInfo(name = "covid_status")
    private String covidStatus;

    @ColumnInfo(name = "covid_passport")
    @NonNull
    private String covidPassport;

    public Users(@NonNull String userName, String covidStatus, String covidPassport) {
        this.userName = userName;
        this.covidStatus = covidStatus;
        this.covidPassport = covidPassport;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    @NonNull
    public String getUserName() {
        return userName;
    }

    public void setUserName(@NonNull String userName) {
        this.userName = userName;
    }

    public String getCovidStatus() {
        return covidStatus;
    }

    public void setCovidStatus(String covidStatus) {
        this.covidStatus = covidStatus;
    }

    public String getCovidPassport() {
        return covidPassport;
    }

    public void setCovidPassport(String covidPassport) {
        this.covidPassport = covidPassport;
    }
}
