package org.tinymediamanager.scraper.tpdb;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JavCodeParserTest {
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "[WMV]ONSD-770 吉沢明歩デビュー10周年記念 エスワン全80作品コンプリートBOX 48時間|ONSD-770",
        "1pondo-021022_027-HD|1PONDO-021022-027",
        "Carib-102711-843-HD|CARIB-102711-843",
        "ABP-049 童貞くんとあやみちゃん.彩美旬果.1440p.x265|ABP-049",
        "102816-001-carib-1080p|CARIB-102816-001",
        "Caribbean-013117-363-HD|CARIBBEAN-013117-363",
        "abp548.mp4|ABP-548",
        "ABP_548|ABP-548",
        "ABP 548|ABP-548",
        "ABP.548|ABP-548",
        "[ＡＢＰ－５４８]中文字幕|ABP-548",
        "SSIS–001|SSIS-001",
        "[ABP-548] 中文标题|ABP-548",
        "ABP-548-LTX|ABP-548",
        "ABP-548-C.mp4|ABP-548",
        "SSIS-00001|SSIS-00001",
        "fc2-ppv-1234567-HD|FC2-PPV-1234567",
        "FC2_1234567|FC2-PPV-1234567",
        "HEYZO-1234|HEYZO-1234",
        "HEYDOUGA-4017-123|HEYDOUGA-4017-123",
        "1pon-021022_027|1PONDO-021022-027",
        "CARIBPR-102711-843|CARIBPR-102711-843",
        "10musume-123123-01|10MUSUME-123123-01",
        "pacopacomama-123123-02|PACOPACOMAMA-123123-02",
        "tokyo_hot-n1234-HD|TOKYO-HOT-N1234",
        "TOKYO-HOT-CZ001|TOKYO-HOT-CZ001",
        "t28-123|T28-123",
        "S2MBD-123|S2MBD-123",
        "3DSVR-123|3DSVR-123",
        "300MAAN-123|300MAAN-123",
        "748SP-001|748SP-001",
        "MKBD-S123|MKBD-S123",
        "01_ABP-548 中文字幕|ABP-548",
        "01_ABP_548 中文字幕|ABP-548",
        "438_ABP-548 中文字幕|ABP-548",
        "ABP-548 映画 Movie.2024-12-01|ABP-548"
    })
    void extractsTheCompleteIdentityWithoutMediaTags(String input, String expected) {
        assertEquals(List.of(expected), JavCodeParser.extract(input).stream().map(JavCodeParser.Code::value).toList());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"438_emiri_01_hd", "X265.1080P.mp4", "AVC-264", "HEVC-265", "1920x1080",
        "102816-001", "2026-12-02", "118ABP00548", "ABP-049XYZ", "ABP-049C", "CARIB-102711",
        "HEYDOUGA-4017", "ABC-1234567", "123ABP-548", "ABP-5489X", "FC2-PPV-1234567X",
        "Movie.2024-12-01", "Movie 2024.12.1", "Title2024_01_31", "438_emiri_01"})
    void doesNotInventOrTruncateAnIdentity(String input) {
        assertTrue(JavCodeParser.extract(input).isEmpty(), () -> "Unexpected candidate in " + input);
    }

    @Test
    void preservesDifferentCodesForTheCallerToHandleAsAmbiguous() {
        assertEquals(List.of("ABP-548", "ABP-549"),
            JavCodeParser.extract("ABP-548_ABP-549合集").stream().map(JavCodeParser.Code::value).toList());
    }

    @Test
    void deduplicatesRepeatedEquivalentCodes() {
        assertEquals(1, JavCodeParser.extract("[abp548] ABP-548 中文标题").size());
    }

    @Test
    void doesNotCollapseUnverifiedSiteAliases() {
        assertEquals(List.of("CARIB-013117-363", "CARIBBEAN-013117-363"),
            JavCodeParser.extract("CARIB-013117-363 CARIBBEAN-013117-363")
                .stream().map(JavCodeParser.Code::value).toList());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "CARIB-102711-843-1PONDO|CARIB-102711-843|1PONDO-102711-843",
        "102816-001-carib-102711-843|CARIB-102816-001|CARIB-102711-843",
        "ABP-548 + 02_ABP-549|ABP-548|ABP-549"
    })
    void preservesCrossingOrOrdinalPrefixedDistinctIdentities(String input, String first, String second) {
        assertEquals(List.of(first, second), JavCodeParser.extract(input).stream().map(JavCodeParser.Code::value).toList());
    }
}
