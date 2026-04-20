package com.mi.ayurguru;

import static android.app.Activity.RESULT_OK;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.tensorflow.lite.DataType;
import org.tensorflow.lite.Interpreter;
import org.tensorflow.lite.support.image.TensorImage;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

public class Camera extends Fragment {

    Button cameraBtn, galleryBtn;
    ImageView imagePreview;
    TextView plantResult, advantagesResult;
    Bitmap bitmap;
    List<String> labels;
    int imageSize = 224;
    Interpreter tflite;
    private List<Plant> plantDataList;

    // New: Set a minimum confidence level (e.g., 0.7f means 70%)
    private static final float CONFIDENCE_THRESHOLD = 0.7f;

    public Camera() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_camera, container, false);

        loadLabels();
        loadPlantData();
        try {
            tflite = new Interpreter(loadModelFile());
        } catch (IOException e) {
            e.printStackTrace();
        }

        cameraBtn = view.findViewById(R.id.cameraBtn);
        galleryBtn = view.findViewById(R.id.galleryBtn);
        imagePreview = view.findViewById(R.id.imagePreview);
        plantResult = view.findViewById(R.id.plantResult);
        advantagesResult = view.findViewById(R.id.advantagesResult);

        getPermission();

        cameraBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(intent, 12);
        });

        galleryBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            startActivityForResult(intent, 10);
        });

        return view;
    }

    private MappedByteBuffer loadModelFile() throws IOException {
        AssetFileDescriptor fileDescriptor = requireContext().getAssets().openFd("plant_model.tflite");
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    private void loadPlantData() {
        try {
            InputStream inputStream = requireContext().getAssets().open("plants.json");
            InputStreamReader reader = new InputStreamReader(inputStream);
            Type listType = new TypeToken<ArrayList<Plant>>() {}.getType();
            plantDataList = new Gson().fromJson(reader, listType);
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(requireContext(), "Error loading plant data.", Toast.LENGTH_SHORT).show();
        }
    }

    void loadLabels() {
        labels = new ArrayList<>();
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(requireContext().getAssets().open("labels.txt")));
            String line;
            while ((line = reader.readLine()) != null) {
                labels.add(line);
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    void getPermission() {
        if (requireContext().checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, 11);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (data != null) {
                if (requestCode == 10) { // Gallery
                    Uri uri = data.getData();
                    if (uri != null) {
                        try {
                            bitmap = MediaStore.Images.Media.getBitmap(requireContext().getContentResolver(), uri);
                            imagePreview.setImageBitmap(bitmap);
                            predict();
                        } catch (IOException e) {
                            e.printStackTrace();
                            Toast.makeText(requireContext(), "Failed to load image", Toast.LENGTH_SHORT).show();
                        }
                    }
                } else if (requestCode == 12) { // Camera
                    if (data.getExtras() != null) {
                        bitmap = (Bitmap) data.getExtras().get("data");
                        imagePreview.setImageBitmap(bitmap);
                        predict();
                    }
                }
            }
        }
    }

    void predict() {
        if (labels == null || labels.isEmpty()) {
            Toast.makeText(requireContext(), "Error: Labels are not loaded.", Toast.LENGTH_LONG).show();
            return;
        }

        Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, imageSize, imageSize, true);
        TensorImage tensorImage = new TensorImage(DataType.FLOAT32);
        tensorImage.load(resizedBitmap);

        float[][] outputBuffer = new float[1][labels.size()];

        if (tflite != null) {
            tflite.run(tensorImage.getBuffer(), outputBuffer);
        }

        int maxIndex = 0;
        float maxConfidence = 0;
        for (int i = 0; i < labels.size(); i++) {
            if (outputBuffer[0][i] > maxConfidence) {
                maxConfidence = outputBuffer[0][i];
                maxIndex = i;
            }
        }

        // Updated: Check confidence before showing result
        if (maxConfidence > CONFIDENCE_THRESHOLD) {
            String plantName = labels.get(maxIndex);
            plantResult.setText(plantName);

            String advantages = findAdvantagesForPlant(plantName);
            advantagesResult.setText(advantages);
        } else {
            plantResult.setText("Object not detected");
            advantagesResult.setText("Please try again with a clearer image.");
        }
    }

    private String findAdvantagesForPlant(String plantName) {
        if (plantDataList != null) {
            for (Plant plant : plantDataList) {
                if (plant.getName().equalsIgnoreCase(plantName)) {
                    return plant.getMedicinal_advantages();
                }
            }
        }
        return "No medicinal information found.";
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (tflite != null) {
            tflite.close();
        }
    }
}   