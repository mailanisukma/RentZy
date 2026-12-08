package com.example.rentzy;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class RekapActivity extends AppCompatActivity {

    private TextView tvRingkasanRekap;
    private ArrayAdapter<String> adapter;
    private final List<String> daftarPenyewa = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_rekap);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        tvRingkasanRekap = findViewById(R.id.tv_ringkasan_rekap);

        ListView lvRekap = findViewById(R.id.lv_rekap);
        lvRekap.setEmptyView(findViewById(R.id.tv_kosong));
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, daftarPenyewa);
        lvRekap.setAdapter(adapter);
        lvRekap.setOnItemClickListener((parent, view, position, id) ->
                Toast.makeText(this, getString(R.string.penyewa_ke, position + 1),
                        Toast.LENGTH_SHORT).show());

        findViewById(R.id.btn_hapus_rekap).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.hapus_rekap_judul)
                        .setMessage(R.string.hapus_rekap_pesan)
                        .setPositiveButton(R.string.ya, (dialog, which) -> {
                            RekapStorage.hapusSemua(this);
                            muatData();
                        })
                        .setNegativeButton(R.string.batal, null)
                        .show());

        muatData();
    }

    // data terbaru ditampilkan paling atas
    private void muatData() {
        JSONArray data = RekapStorage.ambilSemua(this);
        daftarPenyewa.clear();
        long totalPendapatan = 0;

        for (int i = data.length() - 1; i >= 0; i--) {
            JSONObject p = data.optJSONObject(i);
            if (p == null) continue;

            int total = p.optInt("total");
            totalPendapatan += total;
            daftarPenyewa.add(getString(R.string.format_item_rekap,
                    p.optString("kode"), p.optString("nama"), p.optString("hp"),
                    p.optString("mobil"), p.optInt("hari"),
                    p.optString("mulai"), p.optString("selesai"),
                    HargaCalculator.formatRupiah(total)));
        }

        adapter.notifyDataSetChanged();
        tvRingkasanRekap.setText(getString(R.string.ringkasan_rekap,
                daftarPenyewa.size(), HargaCalculator.formatRupiah(totalPendapatan)));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
