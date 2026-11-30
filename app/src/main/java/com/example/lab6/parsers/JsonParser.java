package com.example.lab6.parsers;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class JsonParser {
    public static String getRandomFact(InputStream stream) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(stream));
        String line = "";
        String data = "";
        while(line != null){
            line = bufferedReader.readLine();
            data = data + line;
        }

        String result = "";
        try {
            JSONObject jData = new JSONObject(data);

            String fact = jData.getString("text");
            String source = jData.getString("source");
            result = String.format("%s,\n(Source: %s)", fact, source);

        } catch (JSONException e) {
            e.printStackTrace();
        }
        return result;
    }

}
