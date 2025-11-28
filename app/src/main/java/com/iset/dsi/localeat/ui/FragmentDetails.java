package com.iset.dsi.localeat.ui;

import android.os.Bundle;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import android.view.*;
import android.widget.*;

import com.iset.dsi.localeat.R;
import com.iset.dsi.localeat.models.Place;

public class FragmentDetails extends Fragment {

    private static final String ARG_PLACE = "arg_place";
    private Place place;

    public static FragmentDetails newInstance(Place place) {
        FragmentDetails f = new FragmentDetails();
        Bundle b = new Bundle();
        b.putSerializable(ARG_PLACE, place);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        if (getArguments() != null) {
            place = (Place) getArguments().getSerializable(ARG_PLACE);
        }
        TextView tvTitle = v.findViewById(R.id.tvTitle);
        TextView tvAddress = v.findViewById(R.id.tvAddress);
        //ImageView ivFav = v.findViewById(R.id.ivFavorite);

        tvTitle.setText(place.getName());
        tvAddress.setText(place.getAddress());

        /*ivFav.setOnClickListener(view -> {
            // toggle favorite via FirestoreHelper
            FirestoreHelper.toggleFavorite(place, success -> {
                Toast.makeText(getContext(), success ? "Added to favorites" : "Removed from favorites", Toast.LENGTH_SHORT).show();
            });
        });*/
    }
}
