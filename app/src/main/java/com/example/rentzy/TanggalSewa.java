package com.example.rentzy;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class TanggalSewa {

    // contoh: mulai 10 Des, sewa 2 hari -> selesai 12 Des
    public static Calendar hitungTanggalSelesai(Calendar mulai, int jumlahHari) {
        if (jumlahHari <= 0) {
            throw new IllegalArgumentException("Lama sewa minimal 1 hari");
        }
        Calendar selesai = (Calendar) mulai.clone();
        selesai.add(Calendar.DAY_OF_MONTH, jumlahHari);
        return selesai;
    }

    public static String format(Calendar tanggal) {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"));
        return sdf.format(tanggal.getTime());
    }
}
