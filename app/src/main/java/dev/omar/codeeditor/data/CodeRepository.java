package dev.omar.codeeditor.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class CodeRepository {

    private static final String PREF_NAME = "saved";
    private static final String KEY_CODE = "code";
    private static final String DEFAULT_ASSET_FILE = "code.txt";

    private final Context context;
    private final SharedPreferences preferences;

    public CodeRepository(Context context) {
        this.context = context.getApplicationContext();
        this.preferences = this.context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public String getSavedCode() {
        return preferences.getString(KEY_CODE, readCodeFromAssets());
    }

    public void saveCode(String code) {
        preferences.edit().putString(KEY_CODE, code).apply();
    }

    public String resetCode() {
        String template = readCodeFromAssets();
        saveCode(template);
        return template;
    }

    public String readCodeFromAssets() {
        AssetManager am = context.getAssets();
        try (InputStreamReader in = new InputStreamReader(am.open(DEFAULT_ASSET_FILE));
             BufferedReader br = new BufferedReader(in)) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString();
        } catch (IOException e) {
            return "";
        }
    }
}
