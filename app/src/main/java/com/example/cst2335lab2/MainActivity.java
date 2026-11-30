package com.example.cst2335lab2;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Lab6CatImages";

    private ImageView catImage;
    private ProgressBar progressBar;
    private CatImages catImagesTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        catImage = findViewById(R.id.catImage);
        progressBar = findViewById(R.id.progressBar);

        catImagesTask = new CatImages();
        catImagesTask.execute("https://cataas.com/cat?json=true");
    }

    private class CatImages extends AsyncTask<String, Integer, String> {

        private Bitmap bitmap;

        @Override
        protected String doInBackground(String... params) {

            while (!isCancelled()) {

                try {
                    URL jsonUrl = new URL(params[0]);

                    HttpURLConnection connection =
                            (HttpURLConnection) jsonUrl.openConnection();

                    connection.setConnectTimeout(15000);
                    connection.setReadTimeout(15000);

                    StringBuilder response = new StringBuilder();

                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(
                                    connection.getInputStream()))) {

                        String line;

                        while ((line = reader.readLine()) != null) {
                            response.append(line);
                        }

                    } finally {
                        connection.disconnect();
                    }

                    JSONObject json =
                            new JSONObject(response.toString());

                    String id = json.optString(
                            "id", json.optString("_id"));

                    if (id.isEmpty()) {
                        throw new Exception("Missing cat image ID");
                    }

                    String imageUrl = json.optString(
                            "url", "/cat/" + id);

                    if (!imageUrl.startsWith("http")) {
                        imageUrl = new URL(
                                jsonUrl, imageUrl).toString();
                    }

                    File imageFile = new File(
                            getFilesDir(), id + ".jpg");

                    bitmap = null;

                    if (imageFile.exists()) {

                        bitmap = BitmapFactory.decodeFile(
                                imageFile.getAbsolutePath());

                        if (bitmap != null) {
                            Log.d(TAG, "Loaded local image: " + id);
                        }
                    }

                    if (bitmap == null) {

                        URL url = new URL(imageUrl);

                        HttpURLConnection imageConnection =
                                (HttpURLConnection) url.openConnection();

                        imageConnection.setConnectTimeout(15000);
                        imageConnection.setReadTimeout(15000);

                        try (InputStream input =
                                     imageConnection.getInputStream()) {

                            bitmap = BitmapFactory.decodeStream(input);

                        } finally {
                            imageConnection.disconnect();
                        }

                        if (bitmap != null) {

                            try (FileOutputStream output =
                                         new FileOutputStream(imageFile)) {

                                if (!bitmap.compress(
                                        Bitmap.CompressFormat.JPEG,
                                        100,
                                        output)) {

                                    throw new Exception(
                                            "Unable to save image");
                                }
                            }

                            Log.d(TAG, "Downloaded and saved: " + id);
                        }
                    }

                    if (bitmap == null) {
                        throw new Exception("Unable to decode image");
                    }

                    publishProgress(-1);

                    for (int i = 0; i <= 100; i++) {

                        if (isCancelled()) {
                            return "Cancelled";
                        }

                        publishProgress(i);
                        Thread.sleep(50);
                    }

                } catch (InterruptedException e) {

                    return "Cancelled";

                } catch (Exception e) {

                    Log.e(TAG, "Error loading cat image", e);

                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException interrupted) {
                        return "Cancelled";
                    }
                }
            }

            return "Finished";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {

            if (isCancelled()) {
                return;
            }

            if (values[0] == -1) {

                catImage.setImageBitmap(bitmap);
                progressBar.setProgress(0);

            } else {

                progressBar.setProgress(values[0]);
            }
        }
    }

    @Override
    protected void onDestroy() {

        if (catImagesTask != null) {
            catImagesTask.cancel(true);
        }

        super.onDestroy();
    }
}
