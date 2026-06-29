package com.example.housepredict;

import androidx.appcompat.app.AppCompatActivity;

import android.content.res.AssetFileDescriptor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;

public class MainActivity extends AppCompatActivity {

    EditText etArea, etBedrooms;
    Button btnPredict;
    TextView txtResult;

    Interpreter interpreter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etArea = findViewById(R.id.etArea);
        etBedrooms = findViewById(R.id.etBedrooms);
        btnPredict = findViewById(R.id.btnPredict);
        txtResult = findViewById(R.id.txtResult);


        try {
            interpreter = new Interpreter(loadModelFile());
            txtResult.setText("Model Loaded Successfully");
        } catch (Exception e) {
            e.printStackTrace();
        }

        btnPredict.setOnClickListener(v -> {

            if (interpreter == null) {
                txtResult.setText("Interpreter NULL");
                return;
            }

            try {

                float area = Float.parseFloat(etArea.getText().toString());
                float bedrooms = Float.parseFloat(etBedrooms.getText().toString());

                area = area / 2600f;
                bedrooms = bedrooms / 6f;

                float[][] input = new float[1][2];
                input[0][0] = area;
                input[0][1] = bedrooms;

                float[][] output = new float[1][1];

                interpreter.run(input, output);

                float price = output[0][0] * 118;

                txtResult.setText("Predicted Price : " + price + " Lakhs");

            } catch (Exception e) {
                txtResult.setText("Prediction Error : " + e.getMessage());
            }

        });

    }

    private MappedByteBuffer loadModelFile() throws IOException {

        AssetFileDescriptor fileDescriptor =
                getAssets().openFd("regression_model.tflite");

        FileInputStream inputStream =
                new FileInputStream(fileDescriptor.getFileDescriptor());

        FileChannel fileChannel = inputStream.getChannel();

        long startOffset = fileDescriptor.getStartOffset();

        long declaredLength = fileDescriptor.getDeclaredLength();

        return fileChannel.map(
                FileChannel.MapMode.READ_ONLY,
                startOffset,
                declaredLength
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (interpreter != null) {
            interpreter.close();
        }
    }
}