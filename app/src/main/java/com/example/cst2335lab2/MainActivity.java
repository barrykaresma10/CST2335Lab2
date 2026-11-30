package com.example.cst2335lab2;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private final ArrayList<JSONObject> characters =
            new ArrayList<>();

    private CharacterAdapter adapter;

    private static final String API_URL =
            "https://swapi.dev/api/people/?format=json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ListView characterList =
                findViewById(R.id.characterList);

        adapter = new CharacterAdapter();
        characterList.setAdapter(adapter);

        characterList.setOnItemClickListener(
                (parent, view, position, id) -> {

                    JSONObject character =
                            characters.get(position);

                    String name =
                            character.optString("name");

                    String height =
                            character.optString("height");

                    String mass =
                            character.optString("mass");

                    View fragmentContainer =
                            findViewById(R.id.fragmentContainer);

                    if (fragmentContainer != null) {

                        DetailsFragment fragment =
                                DetailsFragment.newInstance(
                                        name, height, mass);

                        getSupportFragmentManager()
                                .beginTransaction()
                                .replace(
                                        R.id.fragmentContainer,
                                        fragment)
                                .commit();

                    } else {

                        Intent intent = new Intent(
                                MainActivity.this,
                                EmptyActivity.class);

                        Bundle bundle = new Bundle();

                        bundle.putString("name", name);
                        bundle.putString("height", height);
                        bundle.putString("mass", mass);

                        intent.putExtras(bundle);

                        startActivity(intent);
                    }
                });

        new DownloadCharacters().execute(API_URL);
    }

    private class DownloadCharacters
            extends AsyncTask<String, Void, JSONArray> {

        @Override
        protected JSONArray doInBackground(
                String... urls) {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(urls[0]);

                connection = (HttpURLConnection)
                        url.openConnection();

                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setRequestMethod("GET");

                StringBuilder response =
                        new StringBuilder();

                try (BufferedReader reader =
                             new BufferedReader(
                                     new InputStreamReader(
                                             connection.getInputStream()))) {

                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                }

                JSONObject json =
                        new JSONObject(response.toString());

                return json.getJSONArray("results");

            } catch (Exception e) {

                android.util.Log.e(
                        "Lab7StarWars",
                        "Unable to retrieve characters",
                        e);

                return null;

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        }

        @Override
        protected void onPostExecute(JSONArray result) {

            if (result == null) {

                Toast.makeText(
                        MainActivity.this,
                        "Unable to load characters",
                        Toast.LENGTH_LONG).show();

                return;
            }

            characters.clear();

            for (int i = 0; i < result.length(); i++) {

                JSONObject character =
                        result.optJSONObject(i);

                if (character != null) {
                    characters.add(character);
                }
            }

            adapter.notifyDataSetChanged();
        }
    }

    private class CharacterAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return characters.size();
        }

        @Override
        public Object getItem(int position) {
            return characters.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(
                int position,
                View convertView,
                ViewGroup parent) {

            TextView textView;

            if (convertView instanceof TextView) {

                textView = (TextView) convertView;

            } else {

                textView = new TextView(MainActivity.this);

                textView.setTextSize(20);
            }

            textView.setText(
                    characters.get(position)
                            .optString("name"));

            return textView;
        }
    }
}