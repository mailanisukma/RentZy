package com.example.rentzy;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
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

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;

public class RingkasanActivity extends AppCompatActivity {

    private static final String TAG = "RingkasanActivity";
    private static final String NOMOR_RENTAL = "081234567890";

    private String nama, hp, mobil, tglMulai, tglSelesai, teksRingkasan;
    private int hari, total;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ringkasan);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        Log.d(TAG, "onCreate");

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        // ambil data dari MainActivity
        Intent intent = getIntent();
        nama = intent.getStringExtra(MainActivity.EXTRA_NAMA);
        hp = intent.getStringExtra(MainActivity.EXTRA_HP);
        mobil = intent.getStringExtra(MainActivity.EXTRA_MOBIL);
        hari = intent.getIntExtra(MainActivity.EXTRA_HARI, 0);
        String tambahan = intent.getStringExtra(MainActivity.EXTRA_TAMBAHAN);
        String pengambilan = intent.getStringExtra(MainActivity.EXTRA_PENGAMBILAN);
        tglMulai = intent.getStringExtra(MainActivity.EXTRA_TGL_MULAI);
        tglSelesai = intent.getStringExtra(MainActivity.EXTRA_TGL_SELESAI);
        total = intent.getIntExtra(MainActivity.EXTRA_TOTAL, 0);

        teksRingkasan = getString(R.string.format_ringkasan,
                nama, hp, mobil, hari, tambahan, pengambilan, tglMulai, tglSelesai);

        TextView tvDetail = findViewById(R.id.tv_detail);
        TextView tvTotal = findViewById(R.id.tv_total);
        tvDetail.setText(teksRingkasan);
        tvTotal.setText(HargaCalculator.formatRupiah(total));

        findViewById(R.id.btn_telepon).setOnClickListener(v ->
                bukaIntent(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + NOMOR_RENTAL))));

        findViewById(R.id.btn_lokasi).setOnClickListener(v -> {
            Uri lokasi = Uri.parse("geo:0,0?q=" + Uri.encode("rental mobil terdekat"));
            bukaIntent(new Intent(Intent.ACTION_VIEW, lokasi));
        });

        findViewById(R.id.btn_bagikan).setOnClickListener(v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, getString(R.string.teks_bagikan,
                    teksRingkasan, HargaCalculator.formatRupiah(total)));
            startActivity(Intent.createChooser(share, getString(R.string.bagikan_via)));
        });

        findViewById(R.id.btn_konfirmasi).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.konfirmasi_judul)
                        .setMessage(R.string.konfirmasi_pesan)
                        .setPositiveButton(R.string.ya, (dialog, which) -> konfirmasi())
                        .setNegativeButton(R.string.batal, null)
                        .show());
    }

    private void konfirmasi() {
        String kode = "RNT-" + String.format(Locale.US, "%05d", System.currentTimeMillis() % 100000);
        simpanKeRekap(kode);

        Intent hasil = new Intent();
        hasil.putExtra(MainActivity.EXTRA_KODE, kode);
        setResult(RESULT_OK, hasil);
        finish();
    }

    private void simpanKeRekap(String kode) {
        try {
            JSONObject penyewa = new JSONObject();
            penyewa.put("kode", kode);
            penyewa.put("nama", nama);
            penyewa.put("hp", hp);
            penyewa.put("mobil", mobil);
            penyewa.put("hari", hari);
            penyewa.put("mulai", tglMulai);
            penyewa.put("selesai", tglSelesai);
            penyewa.put("total", total);
            RekapStorage.simpan(this, penyewa);
            Log.d(TAG, "Disimpan ke rekap: " + kode);
        } catch (JSONException e) {
            Log.e(TAG, "Gagal simpan rekap", e);
        }
    }

    private void bukaIntent(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.tidak_ada_aplikasi, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
