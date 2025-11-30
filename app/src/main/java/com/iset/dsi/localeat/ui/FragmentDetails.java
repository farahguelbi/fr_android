package com.iset.dsi.localeat.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.iset.dsi.localeat.R;
import com.iset.dsi.localeat.models.Restaurant;

import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class FragmentDetails extends Fragment implements OnMapReadyCallback {

    private Restaurant restaurant;
    private MapView mapView;
    private GoogleMap gMap;
    private TextView tvName, tvAddress, tvDistance, tvHours, tvCategory, tvRating;
    private Button btnWebsite, btnCall;
    private ImageButton btnBack;

    public static FragmentDetails newInstance(Restaurant restaurant) {
        FragmentDetails fragment = new FragmentDetails();
        Bundle args = new Bundle();
        args.putString("placeId", restaurant.getPlaceId());
        args.putString("name", restaurant.getName());
        args.putString("address", restaurant.getAddress());
        args.putDouble("lat", restaurant.getLatitude());
        args.putDouble("lng", restaurant.getLongitude());
        args.putString("type", restaurant.getDisplayType());
        args.putFloat("rating", restaurant.getRating());
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_details, container, false);

        if (getArguments() != null) {
            String placeId = getArguments().getString("placeId");
            String name = getArguments().getString("name");
            String address = getArguments().getString("address");
            double lat = getArguments().getDouble("lat");
            double lng = getArguments().getDouble("lng");
            String type = getArguments().getString("type", "Restaurant");
            float rating = getArguments().getFloat("rating", 0f);

            restaurant = new Restaurant(placeId, name, address, lat, lng);
            restaurant.setRating(rating);
        }

        tvName = view.findViewById(R.id.tvDetailsName);
        tvAddress = view.findViewById(R.id.tvDetailsAddress);
        tvDistance = view.findViewById(R.id.tvDistance);
        tvHours = view.findViewById(R.id.tvHours);
        tvCategory = view.findViewById(R.id.tvCategory);
        tvRating = view.findViewById(R.id.tvRating);
        btnWebsite = view.findViewById(R.id.btnWebsite);
        btnCall = view.findViewById(R.id.btnCall);
        btnBack = view.findViewById(R.id.btnBack);

        mapView = view.findViewById(R.id.mapViewDetails);
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        tvName.setText(restaurant.getName());
        tvAddress.setText(restaurant.getAddress());
        tvCategory.setText(getArguments().getString("type", "Restaurant"));

        if (restaurant.getRating() > 0) {
            tvRating.setText(String.format("%.1f ★", restaurant.getRating()));
        } else {
            tvRating.setText("No rating");
        }

        btnBack.setOnClickListener(v -> requireActivity().onBackPressed());

        loadPlaceDetails(restaurant.getPlaceId());

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        gMap = googleMap;
        LatLng position = new LatLng(restaurant.getLatitude(), restaurant.getLongitude());
        gMap.addMarker(new MarkerOptions().position(position).title(restaurant.getName()));
        gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 15));
    }

    private void loadPlaceDetails(String placeId) {
        String url = "https://maps.googleapis.com/maps/api/place/details/json" +
                "?place_id=" + placeId +
                "&fields=formatted_phone_number,website,opening_hours,url" +
                "&key=" + getString(R.string.google_maps_key);

        new Thread(() -> {
            try {
                URL reqUrl = new URL(url);
                HttpURLConnection conn = (HttpURLConnection) reqUrl.openConnection();
                conn.connect();

                Scanner scanner = new Scanner(conn.getInputStream()).useDelimiter("\\A");
                String response = scanner.hasNext() ? scanner.next() : "";

                JSONObject json = new JSONObject(response);
                JSONObject result = json.getJSONObject("result");

                final String phone = result.optString("formatted_phone_number", "");
                final String website = result.optString("website", "");

                String openStatus = "Hours not available";
                if (result.has("opening_hours")) {
                    JSONObject hours = result.getJSONObject("opening_hours");
                    boolean isOpen = hours.optBoolean("open_now", false);
                    openStatus = isOpen ? "Open now" : "Closed";
                }
                final String hoursText = openStatus;

                requireActivity().runOnUiThread(() -> {
                    tvHours.setText(hoursText);
                    tvDistance.setText("Calculating...");

                    if (!website.isEmpty()) {
                        btnWebsite.setEnabled(true);
                        btnWebsite.setOnClickListener(v -> {
                            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(website));
                            startActivity(intent);
                        });
                    } else {
                        btnWebsite.setEnabled(false);
                        btnWebsite.setText("No Website");
                    }

                    if (!phone.isEmpty()) {
                        btnCall.setEnabled(true);
                        btnCall.setOnClickListener(v -> {
                            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
                            startActivity(intent);
                        });
                    } else {
                        btnCall.setEnabled(false);
                        btnCall.setText("No Phone");
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "Failed to load details", Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }

    @Override public void onResume() { super.onResume(); mapView.onResume(); }
    @Override public void onPause() { super.onPause(); mapView.onPause(); }
    @Override public void onDestroy() { super.onDestroy(); mapView.onDestroy(); }
    @Override public void onLowMemory() { super.onLowMemory(); mapView.onLowMemory(); }
}