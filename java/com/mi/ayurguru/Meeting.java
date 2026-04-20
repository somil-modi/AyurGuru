package com.mi.ayurguru;

import android.content.Intent;
import android.os.Bundle;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public class Meeting extends Fragment {

    // 1. Declare variables for ALL 10 cards
    CardView cardOne, cardTwo, cardThree, cardFour, cardFive,
            cardSix, cardSeven, cardEight, cardNine, cardTen;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_meeting, container, false);

        // 2. Initialize ALL IDs
        cardOne = v.findViewById(R.id.cardOne);
        cardTwo = v.findViewById(R.id.cardTwo);
        cardThree = v.findViewById(R.id.cardThree);
        cardFour = v.findViewById(R.id.cardFour);
        cardFive = v.findViewById(R.id.cardFive);
        cardSix = v.findViewById(R.id.cardSix);
        cardSeven = v.findViewById(R.id.cardSeven);
        cardEight = v.findViewById(R.id.cardEight);
        cardNine = v.findViewById(R.id.cardNine);
        cardTen = v.findViewById(R.id.cardTen);


        // 3. Set Click Listeners for ALL cards using the helper function

        // Card 1
        cardOne.setOnClickListener(view ->
                openDoctorDetail("Dr. Amit Sharma", "Nadi Pariksha Expert", "12+ Yrs Exp", R.drawable.doctor_one)
        );

        // Card 2
        cardTwo.setOnClickListener(view ->
                openDoctorDetail("Dr. Neha Gupta", "Panchkarma Expert", "7+ Yrs Exp", R.drawable.ayurguru)
        );

        // Card 3
        cardThree.setOnClickListener(view ->
                openDoctorDetail("Dr. Govind Verma", "Ayurveda General", "10+ Yrs Exp", R.drawable.ayurguru)
        );

        // Card 4
        cardFour.setOnClickListener(view ->
                openDoctorDetail("Dr. Priya Singh", "Skin Specialist", "5+ Yrs Exp", R.drawable.ayurguru)
        );

        // Card 5
        cardFive.setOnClickListener(view ->
                openDoctorDetail("Dr. Rahul Roy", "Yoga & Diet Expert", "8+ Yrs Exp", R.drawable.ayurguru)
        );

        // Card 6
        cardSix.setOnClickListener(view ->
                openDoctorDetail("Dr. Anjali Desai", "Hair Specialist", "6+ Yrs Exp", R.drawable.ayurguru)
        );

        // Card 7
        cardSeven.setOnClickListener(view ->
                openDoctorDetail("Dr. Vikram Singh", "Digestive Health", "15+ Yrs Exp", R.drawable.ayurguru)
        );

        // Card 8
        cardEight.setOnClickListener(view ->
                openDoctorDetail("Dr. Soniya Mehta", "Child Care (Bal Roga)", "9+ Yrs Exp", R.drawable.ayurguru)
        );

        // Card 9
        cardNine.setOnClickListener(view ->
                openDoctorDetail("Dr. Arjun Kapoor", "Joint Pain Expert", "11+ Yrs Exp", R.drawable.ayurguru)
        );

        // Card 10
        cardTen.setOnClickListener(view ->
                openDoctorDetail("Dr. Meera Reddy", "Mental Wellness", "14+ Yrs Exp", R.drawable.ayurguru)
        );

        return v;
    }

    // --- HELPER FUNCTION ---
    // This allows us to write the Intent code only once!
    private void openDoctorDetail(String name, String specialty, String exp, int imageResId) {
        Intent intent = new Intent(getActivity(), DoctorDetailActivity.class);
        intent.putExtra("name", name);
        intent.putExtra("specialty", specialty);
        intent.putExtra("experience", exp);
        intent.putExtra("image", imageResId);
        startActivity(intent);
    }
}