package de.hrw.fweg.verein.persistence;

import de.hrw.fweg.verein.persistence.dbloader.InitialLoad;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * @author andriesc
 */
@SuppressWarnings("FieldCanBeLocal")
public class DataStoreTest {
    private static final String VORNAME_KARL = "Karl";
    private static final String VORNAME_CHRISTOPH = "Christoph";
    private static final String VORNAME_ALEXANDER = "Alexander";
    private static final String VORNAME_MORITZ = "Moritz";
    private static final String VORNAME_HEINZ = "Heinz";
    private static final String VORNAME_KARL_HEINZ = "Karl-Heinz";
    private static final String NACHNAME_MUELLER_LUEDENSCHEID = "Müller-Lüdenscheid";
    private static final String NACHNAME_DROEGEL = "Drögel";
    private static final String NACHNAME_ANDRIESSENS = "Andriessens";
    private static final String NACHNAME_SCHMIDT = "Schmidt";
    private static final String NACHNAME_MUELLER = "Müller";
    private static final String NACHNAME_OHRENKOETTER = "Ohrenkötter";

    private static final String DATABASE_DIR = "../vereinsverwaltung.db-layer/database/clubdb";
    private final String connectionString = "jdbc:hsqldb:file:" + DATABASE_DIR;
    private final String dbUser = "sa";
    private final String dbPassword = "";
    // id des Gerichts in der Datenbank entspricht Position im Array
    // künstliche Position 0 jeweils eingefügt, die nicht verwendet wird
    private final Integer[] allMemberIds = {0, 1, 2, 3, 4, 5};
    private final String[] allLastNames = {"", NACHNAME_MUELLER, NACHNAME_SCHMIDT,
        NACHNAME_ANDRIESSENS, NACHNAME_DROEGEL, NACHNAME_MUELLER_LUEDENSCHEID};
    private final String[] allFirstNames = {"", VORNAME_MORITZ, VORNAME_ALEXANDER,
        VORNAME_CHRISTOPH, VORNAME_KARL, VORNAME_KARL};
    private final int[] allPoints = {0, 1252, 1253, 1050, 1050, 990};
    private final int[] allFirstYears = {0, 2021, 2017, 2018, 2016, 2015};
    private final int[] allLastYears = {0, 0, 0, 0, 2023, 0};
    private final int[][] allYearsWithPaidFees = {{0}, {2021, 2022, 2023, 2024},
        {2017, 2018, 2019, 2020, 2021, 2022, 2023, 2024}, {2018, 2019, 2020, 2021, 2022, 2023},
        {2016, 2017, 2018, 2019, 2020, 2021, 2022},
        {2015, 2016, 2017, 2018, 2019, 2020, 2021, 2022, 2023, 2024}};
    private final boolean[] activeStates = {true, true, true, true, false, false};
    private DataStore db;

    /**
     * @throws java.lang.Exception Weiterreichen einer Exception bei der Initialisierung
     */
    @BeforeEach
    public void setUp() throws Exception {
        // Datenbank-Verzeichnisse protokollieren
        System.out.println(
            "DataStoreTest: Nutze Datenbank in: " + System.getProperty("user.dir") + "/"
                + DATABASE_DIR);
        InitialLoad.main(null);
        db = new DataStore();
    }

    @Test
    public void testGetAllMembers() {
        List<Integer> allMembers = db.getAllMembers();
        assertEquals(5, allMembers.size());

        for (Integer member : allMembers) {
            assertEquals(allMemberIds[member], member);
        }
    }

    @Test
    public void testGetFirstNameOfMitglied() {
        List<Integer> allMembers = db.getAllMembers();
        assertEquals(5, allMembers.size());

        for (Integer member : allMembers) {
            String firstName = db.getFirstNameOfMitglied(member);
            assertEquals(allFirstNames[member], firstName);
        }
    }

    @Test
    public void testGetLastNameOfMitglied() {
        List<Integer> allMembers = db.getAllMembers();
        assertEquals(5, allMembers.size());

        for (Integer member : allMembers) {
            String lastName = db.getLastNameOfMitglied(member);
            assertEquals(allLastNames[member], lastName);
        }
    }

    @Test
    public void testIsMemberActive() {
        List<Integer> allMembers = db.getAllMembers();
        assertEquals(5, allMembers.size());
        for (Integer member : allMembers) {
            Boolean memberStatus = db.isMemberActive(member);
            assertEquals(activeStates[member], memberStatus);
        }
    }

    @Test
    public void testGetFirstYearOfMembership() {
        List<Integer> allMembers = db.getAllMembers();
        assertEquals(5, allMembers.size());
        for (Integer member : allMembers) {
            int firstYear = db.getFirstYearOfMembership(member);
            assertEquals(allFirstYears[member], firstYear);
        }
    }

    @Test
    public void testGetLastYearOfMembership() {
        List<Integer> allMembers = db.getAllMembers();
        assertEquals(5, allMembers.size());
        for (Integer member : allMembers) {
            int lastYear = db.getLastYearOfMembership(member);
            assertEquals(allLastYears[member], lastYear);
        }
    }

    @Test
    public void testGetAllYearsWithPaidFees() {
        int yearsCounter = 0;

        List<Integer> allMembers = db.getAllMembers();
        assertEquals(5, allMembers.size());

        for (Integer member : allMembers) {
            HashSet<Integer> yearsWithPaidFeesForMember = new HashSet<>(
                db.getAllYearsWithPaidFees(member));
            assertEquals(allYearsWithPaidFees[member].length, yearsWithPaidFeesForMember.size());
            for (int paidYear : allYearsWithPaidFees[member]) {
                assertTrue(yearsWithPaidFeesForMember.contains(paidYear));
                yearsCounter++;
            }
        }
        assertEquals(35, yearsCounter);
    }

    @Test
    public void testGetPointsForRanking() {
        List<Integer> allMembers = db.getAllMembers();
        assertEquals(5, allMembers.size());
        for (Integer member : allMembers) {
            int points = db.getPointsForRanking(member);
            assertEquals(allPoints[member], points);
        }
    }

    @Test
    public void testUpsertMember() {
        List<Integer> allMembers = db.getAllMembers();
        assertEquals(5, allMembers.size());

        // Test upsert
        assertEquals(VORNAME_MORITZ, db.getFirstNameOfMitglied(1));
        int id = db.upsertMember(1, VORNAME_KARL_HEINZ, db.getLastNameOfMitglied(1),
            db.getPointsForRanking(1), db.getFirstYearOfMembership(1));

        assertEquals(1, id);

        allMembers = db.getAllMembers();
        assertEquals(5, allMembers.size());

        assertEquals(VORNAME_KARL_HEINZ, db.getFirstNameOfMitglied(1));

        // Test insert
        id = db.upsertMember(-1, VORNAME_HEINZ, NACHNAME_OHRENKOETTER, 2450, 2023);

        allMembers = db.getAllMembers();
        assertEquals(6, allMembers.size());

        assertEquals(VORNAME_HEINZ, db.getFirstNameOfMitglied(id));
        assertEquals(NACHNAME_OHRENKOETTER, db.getLastNameOfMitglied(id));
        assertEquals(2023, db.getFirstYearOfMembership(id));
        assertEquals(0, db.getLastYearOfMembership(id));
        assertEquals(2450, db.getPointsForRanking(id));
        assertEquals(0, db.getAllYearsWithPaidFees(id).size());
    }

    @Test
    public void testSetLastYearOfMembership() {
        List<Integer> allMembers = db.getAllMembers();
        assertEquals(5, allMembers.size());
        int member = allMembers.iterator().next();
        int lastYear = db.getLastYearOfMembership(member);
        db.setLastYearOfMembership(lastYear + 1, member);
        assertEquals(lastYear + 1, db.getLastYearOfMembership(member));
    }

    @Test
    public void testSetActive() {
        List<Integer> allMembers = db.getAllMembers();
        assertEquals(5, allMembers.size());
        int member = allMembers.iterator().next();
        boolean active = db.isMemberActive(member);
        db.setActive(!active, member);
        assertEquals(!active, db.isMemberActive(member));
    }

    @Test
    public void testSetActiveForNotExistingMember() {
        int maxID = db.getMaximumID();
        try {
            db.setActive(true, maxID + 1);
            fail();
        } catch (PersistenceException e) {
            assertEquals("Status der Mitgliedschaft konnte nicht gespeichert werden.",
                e.getMessage());
        }
    }
}
