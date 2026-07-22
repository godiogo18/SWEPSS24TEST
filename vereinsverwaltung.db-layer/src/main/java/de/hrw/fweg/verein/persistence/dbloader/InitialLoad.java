package de.hrw.fweg.verein.persistence.dbloader;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * @author Andriessens
 */
public final class InitialLoad {

    public static final String USER_DIR_PROPERTY = "user.dir";
    private static final String DATABASE_DIR = "../vereinsverwaltung.db-layer/database/clubdb";

    private static final String CONNECTION_STRING = "jdbc:hsqldb:file:" + DATABASE_DIR;
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    private InitialLoad() {
        // vermeiden, dass der Konstruktur dieser Hilfsklasse aufgerufen wird:
        // Deshalb Sichtbarkeit private
    }

    /**
     * Initialisiert die Datenbank.
     *
     * @param args wird nicht verwendet.
     * @throws SQLException Weiterreichen einer SQLException beim Datenbankaufbau
     */
    public static void main(final String[] args) throws SQLException {
        // Verzeichnisse ausgeben
        System.out.println(
            "InitialLoad: Basisverzeichnis: " + System.getProperty(USER_DIR_PROPERTY));
        System.out.println(
            "InitialLoad: erzeuge Datenbank in: " + System.getProperty(USER_DIR_PROPERTY) + "/"
                + DATABASE_DIR);

        // Datenbank initialisieren
        Connection c = DriverManager.getConnection(CONNECTION_STRING, DB_USER, DB_PASSWORD);
        c.setAutoCommit(false);
        System.out.println("Autocommit " + (c.getAutoCommit() ? "on" : "off"));

        c.createStatement().executeQuery("DROP TABLE FEES IF EXISTS");
        c.createStatement().executeQuery("DROP TABLE MEMBERS IF EXISTS");

        c.createStatement().executeQuery(
            "CREATE TABLE MEMBERS (id INTEGER PRIMARY KEY, lastname varchar(255),"
                + " firstname varchar(100), points INTEGER,"
                + " firstYear INTEGER, lastYear INTEGER," + " active BOOLEAN)");
        c.createStatement().executeQuery(
            "CREATE TABLE FEES (id INTEGER PRIMARY KEY, member INTEGER, year INTEGER, "
                + "constraint FK_MEMBERS FOREIGN KEY (member) REFERENCES MEMBERS(id))");

        c.createStatement().executeQuery(
            "INSERT INTO MEMBERS VALUES (1, 'Müller', 'Moritz', 1252, 2021, 0, true)");
        c.createStatement().executeQuery(
            "INSERT INTO MEMBERS VALUES (2, 'Schmidt', 'Alexander', 1253, 2017, 0, true)");
        c.createStatement().executeQuery(
            "INSERT INTO MEMBERS VALUES (3, 'Andriessens', 'Christoph', 1050, 2018, 0, true)");
        c.createStatement().executeQuery(
            "INSERT INTO MEMBERS VALUES (4, 'Drögel', 'Karl', 1050, 2016, 2023, false)");
        c.createStatement().executeQuery("INSERT INTO MEMBERS VALUES"
            + " (5, 'Müller-Lüdenscheid', 'Karl', 990, 2015, 0, false)");

        c.createStatement().executeQuery("INSERT INTO FEES VALUES (1, 1, 2021)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (2, 1, 2022)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (3, 1, 2023)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (4, 1, 2024)");

        c.createStatement().executeQuery("INSERT INTO FEES VALUES (5, 2, 2017)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (6, 2, 2018)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (7, 2, 2019)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (8, 2, 2020)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (9, 2, 2021)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (10, 2, 2022)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (11, 2, 2023)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (12, 2, 2024)");

        c.createStatement().executeQuery("INSERT INTO FEES VALUES (13, 3, 2018)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (14, 3, 2019)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (15, 3, 2020)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (16, 3, 2021)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (17, 3, 2022)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (18, 3, 2023)");

        c.createStatement().executeQuery("INSERT INTO FEES VALUES (19, 4, 2016)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (20, 4, 2017)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (21, 4, 2018)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (22, 4, 2019)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (23, 4, 2020)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (24, 4, 2021)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (25, 4, 2022)");

        c.createStatement().executeQuery("INSERT INTO FEES VALUES (26, 5, 2015)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (27, 5, 2016)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (28, 5, 2017)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (29, 5, 2018)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (30, 5, 2019)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (31, 5, 2020)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (32, 5, 2021)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (33, 5, 2022)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (34, 5, 2023)");
        c.createStatement().executeQuery("INSERT INTO FEES VALUES (35, 5, 2024)");

        c.commit();
        c.close();
        System.out.println("ready");
    }
}
