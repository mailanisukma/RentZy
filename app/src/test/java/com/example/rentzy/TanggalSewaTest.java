package com.example.rentzy;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Calendar;

public class TanggalSewaTest {

    private Calendar tanggal(int tahun, int bulan, int hari) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(tahun, bulan, hari);
        return c;
    }

    private void cek(Calendar hasil, int tahun, int bulan, int hari) {
        assertEquals(tahun, hasil.get(Calendar.YEAR));
        assertEquals(bulan, hasil.get(Calendar.MONTH));
        assertEquals(hari, hasil.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void sewa2Hari() {
        Calendar selesai = TanggalSewa.hitungTanggalSelesai(tanggal(2026, Calendar.DECEMBER, 10), 2);
        cek(selesai, 2026, Calendar.DECEMBER, 12);
    }

    @Test
    public void gantiTahun() {
        Calendar selesai = TanggalSewa.hitungTanggalSelesai(tanggal(2026, Calendar.DECEMBER, 30), 3);
        cek(selesai, 2027, Calendar.JANUARY, 2);
    }

    @Test
    public void tahunKabisat() {
        Calendar selesai = TanggalSewa.hitungTanggalSelesai(tanggal(2028, Calendar.FEBRUARY, 27), 3);
        cek(selesai, 2028, Calendar.MARCH, 1);
    }

    @Test
    public void bukanTahunKabisat() {
        Calendar selesai = TanggalSewa.hitungTanggalSelesai(tanggal(2027, Calendar.FEBRUARY, 27), 3);
        cek(selesai, 2027, Calendar.MARCH, 2);
    }

    @Test
    public void tanggalMulaiTidakBerubah() {
        Calendar mulai = tanggal(2026, Calendar.DECEMBER, 10);
        TanggalSewa.hitungTanggalSelesai(mulai, 5);
        cek(mulai, 2026, Calendar.DECEMBER, 10);
    }
}
