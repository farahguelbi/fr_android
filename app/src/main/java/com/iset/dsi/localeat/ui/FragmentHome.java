package com.iset.dsi.localeat.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.libraries.places.api.Places;
import com.iset.dsi.localeat.R;
import com.iset.dsi.localeat.adapters.RestaurantAdapter;
import com.iset.dsi.localeat.models.Restaurant;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FragmentHome extends Fragment implements OnMapReadyCallback {

    private MapView mapView;
    private GoogleMap gMap;
    private FusedLocationProviderClient fusedLocationClient;
    private RecyclerView rvNearby;

    private static final int LOCATION_CODE = 1001;

    public FragmentHome() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        rvNearby = view.findViewById(R.id.rvNearby);
        rvNearby.setLayoutManager(new LinearLayoutManager(requireContext())); // ✅ ADDED THIS

        // Init Places
        if (!Places.isInitialized()) {
            Places.initialize(requireContext(), getString(R.string.google_maps_key));
        }

        mapView = view.findViewById(R.id.mapView);
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        gMap = googleMap;

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_CODE);
            return;
        }

        enableUserLocation();
    }

    private void enableUserLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        gMap.setMyLocationEnabled(true);

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                LatLng myPos = new LatLng(location.getLatitude(), location.getLongitude());
                gMap.animateCamera(CameraUpdateFactory.newLatLngZoom(myPos, 14));

                loadNearbyRestaurants(myPos.latitude, myPos.longitude);
            }
        });
    }

    private void loadNearbyRestaurants(double lat, double lng) {
        Log.d("DEBUG", "Starting loadNearbyRestaurants with lat=" + lat + ", lng=" + lng);

        String url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json" +
                "?location=" + lat + "," + lng +
                "&radius=2000" +
                "&type=restaurant" +
                "&key=" + getString(R.string.google_maps_key);

        Log.d("DEBUG", "Places API URL: " + url);

        new Thread(() -> {
            try {
                URL reqUrl = new URL(url);
                HttpURLConnection conn = (HttpURLConnection) reqUrl.openConnection();
                conn.connect();

                Scanner scanner = new Scanner(conn.getInputStream()).useDelimiter("\\A");
                String response = scanner.hasNext() ? scanner.next() : "";
                Log.d("DEBUG", "Places API raw response: " + response);

                JSONObject json = new JSONObject(response);
                String status = json.optString("status");
                Log.d("DEBUG", "Places API status: " + status);

                if (!"OK".equals(status)) {
                    Log.e("DEBUG", "Places API returned error: " + status);
                    return;
                }

                JSONArray results = json.getJSONArray("results");
                Log.d("DEBUG", "Number of restaurants found: " + results.length());

                List<Restaurant> restaurants = new ArrayList<>();

                for (int i = 0; i < results.length(); i++) {
                    JSONObject place = results.getJSONObject(i);

                    String placeId = place.getString("place_id");
                    String name = place.getString("name");
                    String address = place.optString("vicinity", "Address not available");

                    JSONObject location = place.getJSONObject("geometry").getJSONObject("location");
                    double placeLat = location.getDouble("lat");
                    double placeLng = location.getDouble("lng");

                    Restaurant restaurant = new Restaurant(placeId, name, address, placeLat, placeLng);

                    if (place.has("types")) {
                        JSONArray typesArray = place.getJSONArray("types");
                        List<String> typesList = new ArrayList<>();
                        for (int j = 0; j < typesArray.length(); j++) {
                            typesList.add(typesArray.getString(j));
                        }
                        restaurant.setTypes(typesList);
                    }

                    if (place.has("rating")) {
                        restaurant.setRating((float) place.getDouble("rating"));
                    }

                    if (place.has("photos")) {
                        JSONArray photos = place.getJSONArray("photos");
                        if (photos.length() > 0) {
                            String photoRef = photos.getJSONObject(0).getString("photo_reference");
                            restaurant.setPhotoReference(photoRef);
                        }
                    }

                    restaurants.add(restaurant);

                    LatLng pos = new LatLng(placeLat, placeLng);
                    Log.d("DEBUG", "Adding marker for: " + name + " at " + placeLat + ", " + placeLng);

                    requireActivity().runOnUiThread(() ->
                            gMap.addMarker(new MarkerOptions().position(pos).title(name))
                    );
                }

                requireActivity().runOnUiThread(() -> {
                    Log.d("DEBUG", "Updating RecyclerView with " + restaurants.size() + " restaurants.");
                    RestaurantAdapter adapter = new RestaurantAdapter(restaurants,
                            restaurant -> openDetailsScreen(restaurant));
                    rvNearby.setAdapter(adapter);
                });

            } catch (Exception e) {
                Log.e("DEBUG", "Error fetching nearby restaurants", e);
            }
        }).start();
    }

    // ✅ NEW METHOD TO OPEN DETAILS SCREEN
    private void openDetailsScreen(Restaurant restaurant) {
        FragmentDetails detailsFragment = FragmentDetails.newInstance(restaurant);

        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, detailsFragment)
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        if (requestCode == LOCATION_CODE &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableUserLocation();
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    // Map lifecycle
    @Override public void onResume() { super.onResume(); mapView.onResume(); }
    @Override public void onPause() { super.onPause(); mapView.onPause(); }
    @Override public void onDestroy() { super.onDestroy(); mapView.onDestroy(); }
    @Override public void onLowMemory() { super.onLowMemory(); mapView.onLowMemory(); }
}