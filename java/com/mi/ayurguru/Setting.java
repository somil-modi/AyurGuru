package com.mi.ayurguru;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;


public class Setting extends Fragment {

    /* ---------- constants ---------- */
    private static final String PREFS_NAME   = "ProfilePrefs";
    private static final String IMAGE_FLAG   = "hasProfile";      // boolean flag

    /* ---------- views & prefs ---------- */
    private ImageView        profileImage;
    private SharedPreferences prefs;
    private FirebaseUser currentUser;
    private String userId;
    private String internalFileName;
    private String prefsName;

    /* ---------- user details ----------*/
    FirebaseAuth auth;
    FirebaseUser user;
    TextView textView;






    /* ---------- SAF launcher ---------- */
    private final ActivityResultLauncher<String[]> docPicker =
            registerForActivityResult(new OpenDocument(), uri -> {
                if (uri != null) handleImageChosen(uri);
            });

    /* ---------- lifecycle ---------- */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_setting, container, false);

        /* ---------- profile image ---------- */
        profileImage = v.findViewById(R.id.profileImage);
        prefs        = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            userId = currentUser.getUid();  // Unique per user
            internalFileName = "profile_" + userId + ".jpg";   // Unique filename
            prefsName = "ProfilePrefs_" + userId;              // Unique SharedPreferences
            prefs = requireActivity().getSharedPreferences(prefsName, Context.MODE_PRIVATE);
        }

        loadStoredAvatar();                         // show saved or default

        profileImage.setOnClickListener(view ->
                docPicker.launch(new String[]{"image/*"}));   // open gallery / files

        /* --------- user detail ---------- */
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        textView = v.findViewById(R.id.user_details);

        if (user == null) {
            // If user is not logged in, redirect to Login activity
            Intent intent = new Intent(getActivity(), Login.class);
            startActivity(intent);
            requireActivity().finish();  // Use Fragment-safe way to finish
        } else {
            // Display user's email
            textView.setText(user.getEmail());
        }

        /* ---------- About ---------- */
        LinearLayout AboutLayout = v.findViewById(R.id.SettingAbout);
        AboutLayout.setOnClickListener(view ->{
            Intent intent = new Intent(getActivity(),SettingAbout.class);
            startActivity(intent);
        });

        /* ---------- Account ---------- */
        LinearLayout AccountLayout = v.findViewById(R.id.SettingAccount);
        AccountLayout.setOnClickListener(view ->{
            Intent intent = new Intent(getActivity(),SettingAccount.class);
            startActivity(intent);
        });

        /* ---------- Appearance ---------- */
        LinearLayout AppearanceLayout = v.findViewById(R.id.SettingAppearance);
        AppearanceLayout.setOnClickListener(view ->{
            Intent intent = new Intent(getActivity(),SettingAppearance.class);
            startActivity(intent);
        });

        /* ---------- Documents ---------- */
        LinearLayout DocumentsLayout = v.findViewById(R.id.SettingDocuments);
        DocumentsLayout.setOnClickListener(view ->{
            Intent intent = new Intent(getActivity(),SettingDocuments.class);
            startActivity(intent);
        });

        /* ---------- HealthCard ---------- */
        LinearLayout HealthCardLayout = v.findViewById(R.id.SettingHealthCard);
        HealthCardLayout.setOnClickListener(view ->{
            Intent intent = new Intent(getActivity(), SettingHealthCard.class);
            startActivity(intent);
        });

        /* ---------- Help and Support ---------- */
        LinearLayout HelpSupportLayout = v.findViewById(R.id.SettingHelpSupport);
        HelpSupportLayout.setOnClickListener(view ->{
            Intent intent = new Intent(getActivity(), SettingHelpSupport.class);
            startActivity(intent);
        });
        /* ---------- Meeting And Orders ---------- */
        LinearLayout MeetingOrdersLayout = v.findViewById(R.id.SettingMeetingOrders);
        MeetingOrdersLayout.setOnClickListener(view ->{
            Intent intent = new Intent(getActivity(), SettingMeetingOrders.class);
            startActivity(intent);
        });

        /* ---------- Membership ---------- */
        LinearLayout MembershipLayout = v.findViewById(R.id.SettingMembership);
        MembershipLayout.setOnClickListener(view ->{
            Intent intent = new Intent(getActivity(), SettingMembership.class);
            startActivity(intent);
        });

        /* ---------- Notifications ---------- */
        LinearLayout NotificationLayout = v.findViewById(R.id.SettingNotifications);
        NotificationLayout.setOnClickListener(view ->{
            Intent intent = new Intent(getActivity(), SettingNotification.class);
            startActivity(intent);
        });

        /* ---------- Privacy and Security ---------- */
        LinearLayout PrivacySecurityLayout = v.findViewById(R.id.SettingPrivacySecurity);
        PrivacySecurityLayout.setOnClickListener(view ->{
            Intent intent = new Intent(getActivity(), SettingPrivacySecurity.class);
            startActivity(intent);
        });

        /* ---------- ReportBug ---------- */
        LinearLayout ReportBugLayout = v.findViewById(R.id.SettingReportBug);
        ReportBugLayout.setOnClickListener(view ->{
            Intent intent = new Intent(getActivity(), SettingReportBug.class);
            startActivity(intent);
        });




        /* ---------- logout ---------- */
        LinearLayout LogoutLayout = v.findViewById(R.id.logout);

        LogoutLayout.setOnClickListener(view -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(getActivity(), Login.class);
            startActivity(intent);
            requireActivity().finish();
        });

        return v;
    }

    /* ---------- load avatar on start ---------- */
    private void loadStoredAvatar() {
        if (!prefs.getBoolean(IMAGE_FLAG, false)) return;     // no custom image yet

        File file = new File(requireContext().getFilesDir(), internalFileName);
        if (file.exists()) {
            Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath());
            if (bmp != null) {
                profileImage.setImageBitmap(bmp);
                return;
            }
        }
        // If we reach here the file is missing or corrupted
        prefs.edit().putBoolean(IMAGE_FLAG, false).apply();
    }

    /* ---------- handle picked image ---------- */
    private void handleImageChosen(@NonNull Uri uri) {
        File dest = new File(requireContext().getFilesDir(), internalFileName);

        try (InputStream in  = requireContext().getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(dest)) {

            if (in == null) throw new IllegalStateException("InputStream null");

            byte[] buf = new byte[8 * 1024];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);

        } catch (Exception e) {
            Toast.makeText(getContext(), "Failed to save image: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            return;
        }

        Bitmap bmp = BitmapFactory.decodeFile(dest.getAbsolutePath());
        profileImage.setImageBitmap(bmp);
        prefs.edit().putBoolean(IMAGE_FLAG, true).apply();
    }


}