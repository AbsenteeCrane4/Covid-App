package com.example.mob_dev_portfolio.fragments;

import android.content.Context;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.mob_dev_portfolio.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;


public class HomeFragment extends Fragment {
    public HomeFragment(){
        // require a empty public constructor
    }


    private ListView listView;

    private Context myContext;
    private String url = "https://api.coronavirus.data.gov.uk/v1/data";
    private RequestQueue rq;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        myContext = getActivity().getApplicationContext();

        getActivity().setTitle("Home");

        ArrayList<String> weeklyData = new ArrayList<>();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                myContext,
                android.R.layout.simple_list_item_1,
                weeklyData
        );


        rq = Volley.newRequestQueue(myContext);

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.GET,
                this.url,
                null,
                new Response.Listener<JSONObject>(){
                    @Override
                    public void onResponse(JSONObject res){

                        try {
                            JSONArray jsonArray = res.getJSONArray("data");

                            // Just before submission the API started returning null data so moved i from 0 to 80 (to test current 7 days. If the api starts sending data again change i = 0 and make i < 6)
                            for (int i = 80; i < 86; i++){
                                JSONObject caseRate = jsonArray.getJSONObject(i);

                                String date = caseRate.getString("date");   // Get the date from the api
                                Date convertedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).parse(date);    // Convert the date from String to Date format
                                SimpleDateFormat date1 = new SimpleDateFormat("EE d MMM yyyy");    // Create a new date format to show the day then month then year

                                int newCases = caseRate.getInt("latestBy"); // Get the case-rate from the api
                                String formatNewCases = NumberFormat.getNumberInstance(Locale.US).format(newCases); // Format the number to have commas

                                int totalCases = caseRate.getInt("confirmed");  // Get the total cases from the api
                                String formatTotalCases = NumberFormat.getNumberInstance(Locale.US).format(totalCases); // Format the number to have commas

                                int newDeath = caseRate.getInt("deathNew"); // Get the new deaths from the api
                                String formatNewDeath = NumberFormat.getNumberInstance(Locale.US).format(newDeath); // Format the number to have commas

                                int totalDeath = caseRate.getInt("death");  // Get the total deaths from the api
                                String formatTotalDeath = NumberFormat.getNumberInstance(Locale.US).format(totalDeath); // Format the number to have commas

                                // Add all the data to the Weekly data list
                                weeklyData.add("Date: " + String.valueOf(date1.format(convertedDate)) + "\n" + "New Cases: " + formatNewCases + "\n" + "Total Cases: " + formatTotalCases +
                                        "\n" + "New Deaths: " + formatNewDeath + "\n" + "Total Death: " + formatTotalDeath);

                                listView = view.findViewById(R.id.apiList);
                                listView.setAdapter(adapter);
                            }

                        }   catch(JSONException e) {
                            e.printStackTrace();
                        }   catch (NullPointerException nullPointerException) {
                            weeklyData.add("error catching JSON");
                            listView = view.findViewById(R.id.apiList);
                            listView.setAdapter(adapter);
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener(){
                    @Override
                    public void onErrorResponse(VolleyError error){
                        Log.i("Bad Request", error.toString());
                        System.out.println("Error Message: " + error.getMessage());
                        weeklyData.add("server error please try again");
                        listView = view.findViewById(R.id.apiList);
                        listView.setAdapter(adapter);
                    }
                }
        );

        rq.add(req);

        return view;
    }
}