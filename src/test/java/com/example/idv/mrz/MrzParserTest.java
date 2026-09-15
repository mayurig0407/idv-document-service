package com.example.idv.mrz;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.idv.support.Td3Mrz;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class MrzParserTest {

    private final MrzParser parser = new MrzParser();

    @Test
    void readsNamesFromLine1() {
        Td3Mrz mrz = Td3Mrz.passport().surname("VAN DER BERG").givenNames("ELENA ROSE");

        MrzData data = parser.parse(mrz.line1(), mrz.line2());

        assertThat(data.surname()).isEqualTo("VAN DER BERG");
        assertThat(data.givenNames()).isEqualTo("ELENA ROSE");
    }

    @Test
    void readsDocumentNumberAndNationality() {
        Td3Mrz mrz = Td3Mrz.passport().documentNumber("YT8305LM2");

        MrzData data = parser.parse(mrz.line1(), mrz.line2());

        assertThat(data.documentNumber()).isEqualTo("YT8305LM2");
        assertThat(data.issuingState()).isEqualTo("UTO");
        assertThat(data.nationality()).isEqualTo("UTO");
    }

    @Test
    void readsBirthAndExpiryDates() {
        Td3Mrz mrz = Td3Mrz.passport().dateOfBirth("850315").expiryDate("280101");

        MrzData data = parser.parse(mrz.line1(), mrz.line2());

        assertThat(data.dateOfBirth()).isEqualTo(LocalDate.of(1985, 3, 15));
        assertThat(data.expiryDate()).isEqualTo(LocalDate.of(2028, 1, 1));
    }

    @Test
    void rejectsLineOfWrongLength() {
        Td3Mrz mrz = Td3Mrz.passport();

        assertThatThrownBy(() -> parser.parse(mrz.line1(), mrz.line2().substring(0, 43)))
                .isInstanceOf(MrzFormatException.class);
    }
}
