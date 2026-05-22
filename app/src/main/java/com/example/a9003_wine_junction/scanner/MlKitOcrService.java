package com.example.a9003_wine_junction.scanner;

import android.graphics.Bitmap;

import com.example.a9003_wine_junction.service.OcrService;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

public class MlKitOcrService implements OcrService {

    @Override
    public void recognize(Bitmap image, OcrCallback callback) {

        InputImage inputImage = InputImage.fromBitmap(image, 0);

        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                .process(inputImage)
                .addOnSuccessListener(result -> {
                    if (callback != null) {
                        callback.onSuccess(result.getText());
                    }
                })
                .addOnFailureListener(e -> {
                    if (callback != null) {
                        callback.onError(e);
                    }
                });
    }
}
