package com.example.mob_dev_portfolio.database;


import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.RenameTable;

@Entity(tableName = "covid_centres")
public class CovidCentre {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "centre_id")
    @NonNull
    private int centreId;

    @NonNull
    @ColumnInfo(name = "centre_name")
    private String centreName;

    @NonNull
    @ColumnInfo(name = "centre_long")
    private float centreLong;

    @NonNull
    @ColumnInfo(name = "centre_lat")
    private float centreLat;

    public int getCentreId() {
        return centreId;
    }

    public String getCentreName() {
        return centreName;
    }

    public float getCentreLong() {
        return centreLong;
    }

    public float getCentreLat() {
        return centreLat;
    }

    public void setCentreId(int centreId) {
        this.centreId = centreId;
    }

    public void setCentreName(String centreName) {
        this.centreName = centreName;
    }

    public void setCentreLong(float centreLong) {
        this.centreLong = centreLong;
    }

    public void setCentreLat(float centreLat) {
        this.centreLat = centreLat;
    }
}
