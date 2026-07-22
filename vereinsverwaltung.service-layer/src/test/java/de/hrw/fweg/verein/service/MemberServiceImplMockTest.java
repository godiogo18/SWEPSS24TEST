/**
 *
 */
package de.hrw.fweg.verein.service;

import de.hrw.fweg.verein.business.Member;
import de.hrw.fweg.verein.persistence.DataStoreReadInterface;
import de.hrw.fweg.verein.persistence.DataStoreWriteInterface;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author andriesc
 * <p>
 * TODO A13 Diese Testklasse soll Mockito zum Test von MemberServiceImpl (Attribut memberService)
 *  mit Mock-Objekten für die Datenbankschicht verwenden. Es ist erst ein Testfall
 *  testGetAllMembers() vorhanden, allerdings wird die Testklasse noch nicht fertig für die
 *  Durchführung von Tests initialisiert. Im Einzelnen:
 *  a) Vervollständigen Sie die Initialisierung der vorhandenen Attribute dbReadMock und
 *  dbWriteMock durch Mockito-Mock-Objekte so, dass der Testfall testGetAllMembers() korrekt
 *  durchläuft. Die Initialisierung soll so platziert werden, dass sie automatisch für weitere
 *  Testfälle in der Klasse nutzbar wäre. Vorhanden dafür sind bereits die vollständigen Testdaten
 *  als Konstanten. Achtung: Die Initialisierung soll nur die notwendigen Daten beinhalten.
 *  b) Initialisieren Sie das Attribut memberService mit einem Objekt des Typs MemberServiceImpl
 *  so, dass die Mock-Objekte auch verwendet werden.
 */
public class MemberServiceImplMockTest {
    private static final String NACHNAME_MEIER = "Meier";
    private static final String VORNAME_HEINER = "Heiner";
    private MemberServiceInterface memberService;
    private DataStoreReadInterface dbReadMock;
    private DataStoreWriteInterface dbWriteMock;

    @Test
    public void testGetAllMembers() {
        List<Member> allMembers = memberService.getAllMembers();
        assertEquals(1, allMembers.size());

        Member member = allMembers.get(0);

        assertEquals(VORNAME_HEINER, member.getFirstName());
        assertEquals(NACHNAME_MEIER, member.getLastName());
        assertTrue(member.isActive());
    }

}
