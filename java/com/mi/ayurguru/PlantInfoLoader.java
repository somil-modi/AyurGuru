package com.mi.ayurguru;


import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class PlantInfoLoader {

    public static PlantInfo getPlantInfo(Context context, String plantName) {
        try {
            InputStream is = context.getResources().openRawResource(R.raw.plant_data);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder jsonBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonBuilder.append(line);
            }

            JSONArray plantArray = new JSONArray(jsonBuilder.toString());
            for (int i = 0; i < plantArray.length(); i++) {
                JSONObject obj = plantArray.getJSONObject(i);
                if (obj.getString("name").equalsIgnoreCase(plantName)) {
                    return new PlantInfo(
                            obj.getString("name"),
                            obj.getString("scientific_name"),
                            obj.getString("uses")
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}

