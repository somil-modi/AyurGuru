package com.mi.ayurguru;


import android.content.Context;
import android.graphics.Bitmap;
import org.tensorflow.lite.Interpreter;
import org.tensorflow.lite.support.image.TensorImage;
import org.tensorflow.lite.support.common.FileUtil;
import org.tensorflow.lite.DataType;

import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.util.List;

public class PlantClassifier {
    private Interpreter tflite;
    private List<String> labels;

    public PlantClassifier(Context context) throws IOException {
        MappedByteBuffer model = FileUtil.loadMappedFile(context, "plant_model.tflite");
        tflite = new Interpreter(model);
        labels = FileUtil.loadLabels(context, "labels.txt");
    }

    public String classify(Bitmap bitmap) {
        Bitmap resized = Bitmap.createScaledBitmap(bitmap, 224, 224, true);  // use model input size
        TensorImage image = new TensorImage(DataType.UINT8);
        image.load(resized);

        float[][] output = new float[1][labels.size()];
        tflite.run(image.getBuffer(), output);

        int maxIndex = 0;
        for (int i = 1; i < output[0].length; i++) {
            if (output[0][i] > output[0][maxIndex]) {
                maxIndex = i;
            }
        }
        return labels.get(maxIndex);
    }
}

