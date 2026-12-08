package com.example.rentzy;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

// rekap penyewa disimpan di SharedPreferences dalam format JSON
public class RekapStorage {

    private static final String NAMA_PREF = "rekap_penyewa";
    private static final String KEY_DATA = "data";

    public static JSONArray ambilSemua(Context context) {
        SharedPreferences pref = context.getSharedPreferences(NAMA_PREF, Context.MODE_PRIVATE);
        try {
            return new JSONArray(pref.getString(KEY_DATA, "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    public static void simpan(Context context, JSONObject penyewa) {
        JSONArray semua = ambilSemua(context);
        semua.put(penyewa);
        context.getSharedPreferences(NAMA_PREF, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_DATA, semua.toString())
                .apply();
    }

    public static void hapusSemua(Context context) {
        context.getSharedPreferences(NAMA_PREF, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_DATA)
                .apply();
    }
}
