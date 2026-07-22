/**
 *
 */
package de.hrw.fweg.verein.service;


import de.hrw.fweg.verein.business.Member;
import de.hrw.fweg.verein.persistence.DataStore;
import de.hrw.fweg.verein.persistence.PersistenceException;
import org.dbunit.Assertion;
import org.dbunit.IDatabaseTester;
import org.dbunit.JdbcDatabaseTester;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.xml.FlatXmlDataSet;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author andriesc
 * TODO A11 a) b) Diese Testklasse für Integrationstests soll mit DBUnit arbeiten. Setzen Sie nun
 *  folgendes um:
 *  1. DBUnit einbinden. DBUnit ist im service-layer noch nicht als Bibliothek in das Projekt
 *  eingebunden. Setzen Sie Maven dafür ein. Merkmale: Organisation org.dbunit, Kennzeichnung des
 *  Artefakts ist dbunit, benötigte Version ist 2.7.3. Definieren Sie außerdem den passenden Scope
 *  für DBUnit.
 *  2. Initialisierung der Datenbank: Es steht bereits ein XML-Schnappschuss für die Datenbank
 *  unter dem Namen full.xml im Projekt zur Verfügung. Identifizieren Sie die dafür passende
 *  Methode in der Klasse VotingServiceImplIntegrationTest und sorgen Sie dafür, dass dort mit
 *  DBUnit vor der ersten möglichen Verwendung der Datenbank und der Ausführung jedes einzelnen
 *  Tests die Datenbank mit dem Inhalt von full.xml initialisiert wird. Verwenden Sie die bereits
 *  vorbereiteten Attribute connectionString, dbUser und dbPassword.
 */
@SuppressWarnings("FieldCanBeLocal")
public class MemberServiceImplIntegrationTest {
    private static final String NACHNAME_DIJKSTRA = "Dijkstra";
    private static final String NACHNAME_MUELLER = "Müller";
    private static final String NACHNAME_DROEGEL = "Drögel";
    private static final String NACHNAME_SCHMIDT = "Schmidt";
    private static final String VORNAME_EDSGER = "Edsger";
    private static final String VORNAME_MAGNUS_MARIA = "Magnus Maria";
    private static final String VORNAME_CHRISTOPH = "Christoph";
    private static final String VORNAME_MORITZ = "Moritz";

    private final String databaseDir = "../vereinsverwaltung.db-layer/database/clubdb";
    private final String connectionString = "jdbc:hsqldb:file:" + databaseDir;
    private final String dbUser = "sa";
    private final String dbPassword = "";

    private MemberServiceInterface memberService;
    private IDatabaseTester databaseTester;

    @BeforeEach
    public void setUp() throws Exception {
        DataStore db = new DataStore();
        memberService = new MemberServiceImpl(db, db);

         databaseTester = new JdbcDatabaseTester(
                 "org.hsqldb.jdbcDriver", connectionString, dbUser, dbPassword);
         databaseTester.setDataSet(
                 new FlatXmlDataSetBuilder().build(new File("full.xml")));
         databaseTester.onSetup();


    }

    @Test
    public void testGetAllMembers() {
        List<Member> allMembers = memberService.getAllMembers();
        assertEquals(5, allMembers.size());

        // Alle Mitglieder nach ID im Array ablegen,
        // ID beginnt mit 1, Array beginnt mit 0
        Member[] allMembersArray = new Member[5];
        for (Member member : allMembers) {
            allMembersArray[member.getID() - 1] = member;
        }

        // Mitglied 0
        assertEquals(VORNAME_MORITZ, allMembersArray[0].getFirstName());
        assertTrue(allMembersArray[0].isActive());
        assertEquals(4, allMembersArray[0].getYearsWithPaidFees().size());
        // Mitglied 1
        assertEquals(NACHNAME_SCHMIDT, allMembersArray[1].getLastName());
        assertEquals(8, allMembersArray[1].getYearsWithPaidFees().size());
        // Mitglied 2
        assertEquals(1050, allMembersArray[2].getPointsForRanking());
        assertEquals(6, allMembersArray[2].getYearsWithPaidFees().size());
        // Mitglied 3
        assertEquals(2016, allMembersArray[3].getFirstYearOfMembership());
        assertEquals(7, allMembersArray[3].getYearsWithPaidFees().size());
        // Mitglied 4
        assertFalse(allMembersArray[4].isActive());
        assertEquals(0, allMembersArray[4].getLastYearOfMembership());
        assertEquals(10, allMembersArray[4].getYearsWithPaidFees().size());
    }

    @Test
    public void testGetActiveMembers() {
        List<Member> allMembers = memberService.getActiveMembers();
        assertEquals(3, allMembers.size());

        // Alle Mitglieder nach ID im Array ablegen,
        // ID beginnt mit 1, Array beginnt mit 0
        Member[] allMembersArray = new Member[5];
        for (Member member : allMembers) {
            allMembersArray[member.getID() - 1] = member;
        }

        // Mitglieder überprüfen
        assertEquals(VORNAME_MORITZ, allMembersArray[0].getFirstName());
        assertEquals(0, allMembersArray[0].getLastYearOfMembership());
        assertEquals(4, allMembersArray[0].getYearsWithPaidFees().size());
        assertEquals(NACHNAME_SCHMIDT, allMembersArray[1].getLastName());
        assertEquals(8, allMembersArray[1].getYearsWithPaidFees().size());
        assertEquals(1050, allMembersArray[2].getPointsForRanking());
        assertEquals(6, allMembersArray[2].getYearsWithPaidFees().size());

        // Status "aktiv" überprüfen
        assertTrue(allMembersArray[0].isActive());
        assertTrue(allMembersArray[1].isActive());
        assertTrue(allMembersArray[2].isActive());

    }

    @Test
    public void testCreateNewMember() {
        Member newMember = memberService.createNewMember();
        assertTrue(newMember.getID() > 0);

        List<Member> allMembers = memberService.getAllMembers();
        assertEquals(5, allMembers.size());
        for (Member member : allMembers) {
            // Sicherstellen dass es die ID des neuen Mitglieds noch nicht in der Datenbank gibt
            assertTrue(newMember.getID() != member.getID());
        }
    }
    
    /**
     * TODO A11 c) DBUnit im Test verwenden: Im Test testStoreMemberInsert() wird ein neues
     *  Mitglied in gespeichert.  Vervollständigen Sie den Test so, dass er am Ende des Tests
     *  überprüft, dass die Datenbank nur wie geplant verändert wurde und dem bereits vorliegenden
     *  XML-Schnappschuss afterinsert.xml entspricht.
     */
    @Test
    public void testStoreMemberInsert() throws Exception {
        List<Member> allMembers = memberService.getAllMembers();
        // vorher nur 5 Mitglieder
        assertEquals(5, allMembers.size());

        // insert durchführen
        Member newMember = memberService.createNewMember();
        newMember.setFirstName(VORNAME_EDSGER);
        newMember.setLastName(NACHNAME_DIJKSTRA);
        newMember.setFirstYearOfMembership(1960);
        newMember.setPointsForRanking(2340);
        newMember.setLastYearOfMembership(1962);
        newMember.setYearsWithPaidFees(Arrays.asList(1960, 1961, 1962));

        memberService.storeMember(newMember);

        // Ergebnis überprüfen
        allMembers = memberService.getAllMembers();
        // jetzt 6 Mitglieder
        assertEquals(6, allMembers.size());

        // schauen, ob das neue Mitglied wirklich enthalten ist
        boolean foundNewMember = false;
        for (Member member : allMembers) {
            if ((member.getFirstName().equals(VORNAME_EDSGER)) && (member.getLastName()
                .equals(NACHNAME_DIJKSTRA))) {
                foundNewMember = true;
                assertEquals(1960, member.getFirstYearOfMembership());
                assertEquals(1962, member.getLastYearOfMembership());
                assertEquals(2340, member.getPointsForRanking());
                assertEquals(3, member.getYearsWithPaidFees().size());
                assertEquals(Arrays.asList(1960, 1961, 1962), member.getYearsWithPaidFees());
                assertTrue(member.isFormerMember());
            }
        }
        // finale Prüfung, dass das neue Mitglied enthalten war
        assertThrows(PersistenceException.class, () -> memberService.storeMember(null));
            IDatabaseTester databaseTester = new JdbcDatabaseTester(
                    "org.hsqldb.jdbcDriver",connectionString, dbUser, dbPassword );
            IDataSet actual = databaseTester.getConnection().createDataSet();
            Assertion.assertEquals(new FlatXmlDataSetBuilder().build(new File("afterinsert.xml")),
                    actual);




        assertTrue(foundNewMember);
    }

    /**
     * TODO A12 a) Im Test testStoreIllegalMember() wird versucht, fälschlich ein Mitglied
     *  mit einer ungültigen ID abzuspeichern. Zweck des Tests ist es festzustellen, dass der
     *  service-layer dies durch eine Exception vom Typ IllegalArgumentException abwehrt. Der
     *  Test ist noch nicht vollständig, vervollständigen Sie ihn folgendermaßen: Der Test
     *  soll als korrekt durchlaufen, wenn der service-layer wie vorgesehen den richtigen
     *  Exception-Typ tatsächlich wirft, und fehlschlagen, wenn dies nicht der Fall ist.
     */

    @Test
    public void testStoreIllegalMember() {
        // versucht, ein Mitglied mit ungültiger ID in der Datenbank zu speichern
        Member illegalMember = new Member(-1, "illegal",
                "member", 2024, 0, 0);
        try {
            memberService.storeMember(illegalMember);
            fail();
        } catch (IllegalArgumentException e){
            assertEquals("Member not valid for storing in database.", e.getMessage());
        }

    }


}
