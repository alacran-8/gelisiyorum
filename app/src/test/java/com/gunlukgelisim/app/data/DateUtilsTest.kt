package com.gunlukgelisim.app.data

import com.gunlukgelisim.app.data.DateUtils.toStorageString
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class DateUtilsTest {

    @Test
    fun yilEkiSonRakamaGoreSecilir() {
        val beklenen = mapOf(
            2021 to "'de", 2022 to "'de", 2023 to "'te", 2024 to "'te", 2025 to "'te",
            2026 to "'da", 2027 to "'de", 2028 to "'de", 2029 to "'da"
        )
        beklenen.forEach { (yil, ek) ->
            assertEquals("$yil", ek, DateUtils.turkishYearLocativeSuffix(yil))
        }
    }

    @Test
    fun sifirlaBitenYillardaOnlarBasamagiBelirler() {
        val beklenen = mapOf(
            2010 to "'da", 2020 to "'de", 2030 to "'da", 2040 to "'ta", 2050 to "'de",
            2060 to "'ta", 2070 to "'te", 2080 to "'de", 2090 to "'da",
            2000 to "'de", 1900 to "'de"
        )
        beklenen.forEach { (yil, ek) ->
            assertEquals("$yil", ek, DateUtils.turkishYearLocativeSuffix(yil))
        }
    }

    @Test
    fun turkceTarihBicimleri() {
        val tarih = LocalDate.of(2026, 12, 18)
        assertEquals("18 Aralık Cuma", DateUtils.formatTurkishFullDate(tarih))
        assertEquals("18 Aralık Cum", DateUtils.formatTurkishShortDate(tarih))
        assertEquals("Şubat 2024", DateUtils.formatTurkishMonthYear(YearMonth.of(2024, 2)))
        assertEquals("18 Aralık 2026'da", DateUtils.formatTurkishDateWithLocative(tarih))
    }

    @Test
    fun depolamaTarihiGidisDonusAyniKalir() {
        val tarih = LocalDate.of(2024, 2, 29)
        assertEquals("2024-02-29", tarih.toStorageString())
        assertEquals(tarih, DateUtils.parseStorageDate("2024-02-29"))
    }

    @Test
    fun ondalikTurkceVirgulleYazilir() {
        assertEquals("3,5", DateUtils.formatOneDecimalTr(3.5f))
    }
}
