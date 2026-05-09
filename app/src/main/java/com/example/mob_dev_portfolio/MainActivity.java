package com.example.mob_dev_portfolio;

import static android.content.ContentValues.TAG;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.room.Room;

import android.Manifest;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Toast;

import com.example.mob_dev_portfolio.database.CovidDB;
import com.example.mob_dev_portfolio.database.Users;
import com.example.mob_dev_portfolio.fragments.HomeFragment;
import com.example.mob_dev_portfolio.fragments.MapsFragment;
import com.example.mob_dev_portfolio.fragments.ProfileFragment;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener, OnCompleteListener<Location> {

    private Toolbar myToolbar;
    private BottomNavigationView bottomNavigationView;
    private GoogleSignInClient mGoogleSignInClient;
    private ExecutorService executor;
    private List<String> users;
    private String personName;
    public String personEmail;
    private CovidDB db;
    private FusedLocationProviderClient mFusedLocationProviderClient;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);     // Setting the main layout

        myToolbar = findViewById(R.id.myToolbar);   // Finding the toolbar I created in the main activity xml file

        setSupportActionBar(myToolbar); // Setting the toolbar to the custom toolbar

        bottomNavigationView = findViewById(R.id.bottomNavigationView); // Setting the nav-bar to the one created in the main activity xml file
        bottomNavigationView.setOnNavigationItemSelectedListener(this); // Setting the nav-bar navigation selector
        bottomNavigationView.setSelectedItemId(R.id.Home);  // Setting the initial selected nav-bar item to the home screen

        setRequestedOrientation (ActivityInfo.SCREEN_ORIENTATION_PORTRAIT); // Making the app orientation portrait

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();

        // Build a GoogleSignInClient with the options specified by gso.
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);    // Created to use in the sign-out function

        // Get the information of the signed in user
        GoogleSignInAccount acct = GoogleSignIn.getLastSignedInAccount(this);
        if (acct != null) {
            this.personName = acct.getDisplayName();
            this.personEmail = acct.getEmail();
        }


        db = Room.databaseBuilder( this, CovidDB.class, "Covid.DB").createFromAsset("Covid.db").build(); // Building my database from a prepopulate database in the assets folder
        this.executor = Executors.newFixedThreadPool(4);    // Using 4 threads so the main thread doesn't get blocked up when selecting the data (could cause the app to crash if run on main thread)

        // Executing the DAO query to select all the usernames from the database
        executor.execute(
                new Runnable() {
                    @Override
                    public void run() {
                        users = db.usersDao().getAllUsernames();    // Check which users are currently stored in the database
                        executor.shutdown();
                    }
                }
        );

        while (true) {
            if (executor.isTerminated()) {
                if (!users.contains(personEmail)){  // Check if the logged in user currently has records stored in the database and then execute the if statement if they don't exist
                    Users newUser = new Users(personEmail, "Zero", "No");   // Create the details of the new user using the user entity constructor I created
                    this.executor = Executors.newFixedThreadPool(2);    // Using 2 threads so the main thread doesn't get blocked up when selecting the data (could cause the app to crash if run on main thread)
                    executor.execute(
                            new Runnable() {
                                @Override
                                public void run() {
                                    db.usersDao().insertUser(newUser);  // Insert the new user into the users table of the database
                                    executor.shutdown();
                                }
                            }
                    );
                }
                break;
            }
        }

        this.mFusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this); // Creating the instance of fused location client

        // Checking permissions to see if location has been enabled for this app
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED){
            this.mFusedLocationProviderClient.getLastLocation().addOnCompleteListener(this);
        }else{  // If location is not enabled request permission from the user
            ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION}, 44);
        }

    }

    // Creating an instance of the fragments to use in the nav-bar switch with the empty constructors in the fragment classes
    HomeFragment homeFragment = new HomeFragment();
    ProfileFragment profileFragment = new ProfileFragment();
    MapsFragment mapsFragment = new MapsFragment();

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.Home:
                getSupportFragmentManager().beginTransaction().replace(R.id.flFragment, homeFragment).commit();
                return true;

            case R.id.Profile:
                getSupportFragmentManager().beginTransaction().replace(R.id.flFragment, profileFragment).commit();
                return true;

            case R.id.Maps:
                getSupportFragmentManager().beginTransaction().replace(R.id.flFragment, mapsFragment).commit();
                return true;

            case R.id.Logout:
                signOut();
                return true;
        }
        return false;
    }

    // onDestroy code to close database taken from "https://stackoverflow.com/questions/49690010/how-to-properly-close-and-reopen-room-database" (bottom answer)
    @Override
    public void onDestroy() {
        super.onDestroy();
        if(db!=null){
            if(db.isOpen()) {
                Log.d(TAG, "onDestroy MainActivity: Closing Database");
                db.close();
            }
            db=null;
        }
    }

    private void signOut() {
        mGoogleSignInClient.signOut()
                .addOnCompleteListener(this, new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        Toast.makeText(MainActivity.this, "Signed out Successfully", Toast.LENGTH_SHORT).show();    // Toast to let the user know they logged out
                        finish();   // Finish the current activity you are in
                    }
                });
    }

    @Override
    public void onComplete(@NonNull Task<Location> task) {
        if (!task.isSuccessful()){

        }else{
            Location l = task.getResult();
        }
    }

}