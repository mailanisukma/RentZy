package com.example.rentzy;

import java.util.Locale;

public class HargaCalculator {

    public static final int MOBIL_AGYA = 0;
    public static final int MOBIL_AVANZA = 1;
    public static final int MOBIL_INNOVA = 2;

    public static final int HARGA_AGYA = 300000;
    public static final int HARGA_AVANZA = 400000;
    public static final int HARGA_INNOVA = 600000;
    public static final int BIAYA_SOPIR = 150000; // per hari
    public static final int BIAYA_BBM = 250000;
    public static final int BIAYA_ANTAR = 100000;

    public static int hargaPerHari(int mobil) {
        switch (mobil) {
            case MOBIL_AGYA:
                return HARGA_AGYA;
            case MOBIL_AVANZA:
                return HARGA_AVANZA;
            case MOBIL_INNOVA:
                return HARGA_INNOVA;
            default:
                throw new IllegalArgumentException("Mobil tidak dikenal: " + mobil);
        }
    }

    public static int hitungTotal(int mobil, int jumlahHari,
                                  boolean sopir, boolean bbm, boolean diantar) {
        if (jumlahHari <= 0) {
            throw new IllegalArgumentException("Lama sewa minimal 1 hari");
        }
        int total = hargaPerHari(mobil) * jumlahHari;
        if (sopir) total += BIAYA_SOPIR * jumlahHari;
        if (bbm) total += BIAYA_BBM;
        if (diantar) total += BIAYA_ANTAR;
        return total;
    }

    // 25000 -> "Rp 25.000"
    public static String formatRupiah(long nominal) {
        return "Rp " + String.format(Locale.US, "%,d", nominal).replace(',', '.');
    }
}
