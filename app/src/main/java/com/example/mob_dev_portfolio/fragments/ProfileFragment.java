package com.example.mob_dev_portfolio.fragments;

import static android.content.ContentValues.TAG;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.room.Room;

import com.example.mob_dev_portfolio.MainActivity;
import com.example.mob_dev_portfolio.R;
import com.example.mob_dev_portfolio.database.CovidDB;
import com.example.mob_dev_portfolio.database.Users;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class ProfileFragment extends Fragment implements View.OnClickListener, AdapterView.OnItemSelectedListener {

    private Context myContext;

    private Spinner mySpinner;

    private ExecutorService executor;

    private List<Users> user;

    private CovidDB db;

    private AppCompatButton covidPassportButton;

    private TextView covidPassportTextView;

    private ImageView qrCodeImageView;

    public ProfileFragment() {
        // require a empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        getActivity().setTitle("Profile");      // Set the action bar title to reflect the current page

        myContext = getActivity().getApplicationContext();  // Set the activity context

        String username = ((MainActivity) getActivity()).personEmail;   // Using the user email from public variable in main activity (Will probably change)

        db = Room.databaseBuilder(myContext, CovidDB.class, "Covid.DB").createFromAsset("Covid.db").build(); // Building my database from a prepopulate database in the assets folder
        this.executor = Executors.newFixedThreadPool(4);    // Using 4 threads so the main thread doesn't get blocked up when selecting the data (could cause the app to crash if run on main thread)

        // Executing the DAO query to select all the details of the user logged in
        executor.execute(
                new Runnable() {
                    @Override
                    public void run() {
                        System.out.println("Username: " + username);
                        user = db.usersDao().getDetailsOfUser(username);    // Get the details of the user that is logged in
                        executor.shutdown();
                    }
                }
        );

        while (true) {
            if (executor.isTerminated()) {
                System.out.println("Covid Status number:" + user.get(0).getCovidStatus());
                break;
            }
        }

        mySpinner = view.findViewById(R.id.covidStatusSpinner);     // Set the Spinner to the id of the one in the fragment
        covidPassportButton = view.findViewById(R.id.covidPassportButton);  // Set the button to the id of the one in the fragment
        covidPassportButton.setOnClickListener(this::onClick);  // Set the on click listener of the button to the on click function below
        covidPassportTextView = view.findViewById(R.id.covidPassportTextView); // Set the TextView to the id of the one in the fragment
        qrCodeImageView = view.findViewById(R.id.QrCodeImageView);

        ArrayAdapter<String> myAdapter = new ArrayAdapter<>(myContext, android.R.layout.simple_list_item_1, getResources().getStringArray(R.array.jabNum));
        myAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mySpinner.setAdapter(myAdapter);
        mySpinner.setOnItemSelectedListener(this);


        // Figure out how to update the database depending on the spinner selection

        switch (user.get(0).getCovidStatus()) {
            case "One":
                mySpinner.setSelection(1);
                if (user.get(0).getCovidPassport().equals("No")){       // Checks if the user has previously generated their covid passport. If not show the generate covidPassportButton.
                    noPassport(View.VISIBLE, View.GONE);
                } else{
                    noPassport(View.GONE, View.VISIBLE);
                }
                break;
            case "Two":
                mySpinner.setSelection(2);
                if (user.get(0).getCovidPassport().equals("No")){       // Checks if the user has previously generated their covid passport. If not show the generate covidPassportButton.
                    noPassport(View.VISIBLE, View.GONE);
                } else{
                    noPassport(View.GONE, View.VISIBLE);
                }
                break;
            default:      // User can't have a covid passport as they have no jabs so hide covidPassportButton and show the text field with custom message
                mySpinner.setSelection(0);
                // Hide Button Show Text Field With text saying they don't have any jabs please find a local covid centres
                covidPassportButton.setVisibility(View.GONE);
                qrCodeImageView.setVisibility(View.GONE);
                covidPassportTextView.setVisibility(View.VISIBLE);
                covidPassportTextView.setText("You don't currently have any vaccine jabs. Please visit the Google Map to find your nearest vaccine centre");
                break;
        }
        return view;
    }

    // onDestroy code to close database taken from "https://stackoverflow.com/questions/49690010/how-to-properly-close-and-reopen-room-database" (bottom answer)
    @Override
    public void onDestroy() {
        super.onDestroy();
        if(db!=null){
            if(db.isOpen()) {
                Log.d(TAG, "onDestroy ProfileFragment: Closing Database");
                db.close();
            }
            db=null;
        }
    }

    public void onClick(View view) {

        user.get(0).setCovidPassport("Yes");    // Update the covidPassport status from "No" to "Yes"
        updateUser();

        Toast t = Toast.makeText(myContext, "Covid Passport Generated", Toast.LENGTH_SHORT);
        t.show();

        noPassport(View.GONE, View.VISIBLE);
        generateQR();
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

        user.get(0).setCovidStatus(mySpinner.getSelectedItem().toString()); // Gets the list of the logged in used from the list sets the covid status to the spinner item selected

        // Use threads to run the database query
        updateUser();

        // Switch case to change the display depending on the covid status and passport
        switch (user.get(0).getCovidStatus()) {
            case "One":
                if (user.get(0).getCovidPassport().equals("No")){       // Checks if the user has previously generated their covid passport. If not show the generate covidPassportButton.
                    noPassport(View.VISIBLE, View.GONE);
                } else{
                    noPassport(View.GONE, View.VISIBLE);
                    generateQR();
                }
                break;
            case "Two":
                if (user.get(0).getCovidPassport().equals("No")){       // Checks if the user has previously generated their covid passport. If not show the generate covidPassportButton.
                    noPassport(View.VISIBLE, View.GONE);
                } else{
                    noPassport(View.GONE, View.VISIBLE);
                    generateQR();
                }
                break;
            default:      // User can't have a covid passport as they have no jabs so hide covidPassportButton and show the text field with custom message

                user.get(0).setCovidPassport("No"); // Set user details to no
                updateUser();   // Use private update user method

                covidPassportButton.setVisibility(View.GONE);
                qrCodeImageView.setVisibility(View.GONE);
                covidPassportTextView.setVisibility(View.VISIBLE);
                covidPassportTextView.setText("You don't currently have any vaccine jabs. Please visit the Google Map to find your nearest vaccine centre");
                break;
        }
    }

    // Private method to update the user details to the database
    private void updateUser() {
        this.executor = Executors.newFixedThreadPool(2);
        executor.execute(
                new Runnable() {
                    @Override
                    public void run() {
                        db.usersDao().updateUser(user.get(0));    // Update the user in the database with the new covid passport details
                        executor.shutdown();
                    }
                }
        );
    }

    // Private method to change what is displayed to the user depending on the spinner selection and their covid passport status
    private void noPassport(int covidPassport, int qrCode) {
        covidPassportButton.setVisibility(covidPassport);
        covidPassportTextView.setVisibility(View.GONE); // When choosing whether to dipslay the button or
        qrCodeImageView.setVisibility(qrCode);
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }

    private void generateQR(){  // GitHub Docs "https://github.com/journeyapps/zxing-android-embedded" (Scroll down to generate barcode example)
        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.encodeBitmap("Covid Passport", BarcodeFormat.QR_CODE, 400, 400);
            qrCodeImageView.setImageBitmap(bitmap);
        } catch(Exception e) {
            System.out.println("Exeception: " + e);
        }
    }
}