package com.example.mob_dev_portfolio.fragments;

import static android.content.ContentValues.TAG;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.room.Room;

import com.example.mob_dev_portfolio.MainActivity;
import com.example.mob_dev_portfolio.R;
import com.example.mob_dev_portfolio.database.CovidCentre;
import com.example.mob_dev_portfolio.database.CovidDB;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.GoogleMapOptions;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MapsFragment extends Fragment {

    private Context myContext;
    private ExecutorService executor;
    private List<CovidCentre> centres;
    private CovidDB db;
    private FusedLocationProviderClient mFusedLocationProviderClient;

    private OnMapReadyCallback callback = new OnMapReadyCallback() {

        /**
         * Manipulates the map once available.
         * This callback is triggered when the map is ready to be used.
         * This is where we can add markers or lines, add listeners or move the camera.
         * In this case, we just add a marker near Sydney, Australia.
         * If Google Play services is not installed on the device, the user will be prompted to
         * install it inside the SupportMapFragment. This method will only be triggered once the
         * user has installed Google Play services and returned to the app.
         */
        @Override
        public void onMapReady(GoogleMap googleMap) {

            int len = centres.size();

//            For loop adding all the centres to the map
            for (int i = 0; i < len; i++) {
                LatLng centreMarker = new LatLng(centres.get(i).getCentreLat(), centres.get(i).getCentreLong());
                googleMap.addMarker(new MarkerOptions().position(centreMarker).title(centres.get(i).getCentreName() + " Covid Centre"));
            }

            // Asking the user to allow the location permision
            if (ActivityCompat.checkSelfPermission(myContext, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED){  // Check to see if the app has fine location permissions granted
                googleMap.setMyLocationEnabled(true);
            }else{  // If the app doesn't have permission ask for it
                ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION}, 44);
            }

            googleMap.getUiSettings().setMyLocationButtonEnabled(true); // Show the Location Button on the maps fragment in the top right corner
            googleMap.getUiSettings().setMapToolbarEnabled(true);   // When a person clicks on a marker toolbar opens in the bottom right corner to give option of opening google maps app and give directions to the marker

            LatLng newport = new LatLng(51.589853, -2.998039);  // Create the coordinates the camera mover is going to use to set the initial map position
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(newport,9)); // Sets the camera to newport with a zoom of 9 whe you first load the google map fragment
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        getActivity().setTitle("Covid Centres Near Me");
        myContext = getActivity().getApplicationContext();
        db = Room.databaseBuilder( myContext, CovidDB.class, "Covid.DB").createFromAsset("Covid.db").build(); // Building my database from a prepopulate database in the assets folder
        this.executor = Executors.newFixedThreadPool(4);        // Using 4 threads so the main thread doesn't get blocked up when selecting the data (could cause the app to crash if run on main thread)

//        Executing the DAO query to select all the covid centres from the database
        executor.execute(
                new Runnable() {
                    @Override
                    public void run() {
                        centres = db.covidCentreDao().getAllCentres();
                        executor.shutdown();
                    }
                }
        );

        return inflater.inflate(R.layout.fragment_maps, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(callback);
        }
    }

    // onDestroy code to close database taken from "https://stackoverflow.com/questions/49690010/how-to-properly-close-and-reopen-room-database" (bottom answer)
    @Override
    public void onDestroy() {
        super.onDestroy();
        if(db!=null){
            if(db.isOpen()) {
                Log.d(TAG, "onDestroy MapsFragment: Closing Database");
                db.close();
            }
            db=null;
        }
    }


}