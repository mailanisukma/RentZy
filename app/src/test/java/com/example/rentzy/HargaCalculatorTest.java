package com.example.rentzy;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class HargaCalculatorTest {

    @Test
    public void agya_2hari_tanpaTambahan() {
        int total = HargaCalculator.hitungTotal(HargaCalculator.MOBIL_AGYA, 2, false, false, false);
        assertEquals(600000, total);
    }

    @Test
    public void avanza_3hari_semuaTambahan() {
        int total = HargaCalculator.hitungTotal(HargaCalculator.MOBIL_AVANZA, 3, true, true, true);
        assertEquals(2000000, total);
    }

    @Test
    public void innova_1hari_denganSopir() {
        int total = HargaCalculator.hitungTotal(HargaCalculator.MOBIL_INNOVA, 1, true, false, false);
        assertEquals(750000, total);
    }

    @Test(expected = IllegalArgumentException.class)
    public void hariNol_harusError() {
        HargaCalculator.hitungTotal(HargaCalculator.MOBIL_AGYA, 0, false, false, false);
    }

    @Test
    public void formatRupiah() {
        assertEquals("Rp 25.000", HargaCalculator.formatRupiah(25000));
        assertEquals("Rp 1.500.000", HargaCalculator.formatRupiah(1500000));
    }
}
