/**
 *
 */
package de.hrw.fweg.verein.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author andriesc
 * TODO A6 a) [Zweig Checkstyle] 1.	Die Klasse zeigt bei der Prüfung mit Checkstyle mehrere
 *  Probleme. Beheben Sie alle.
 */
@SuppressWarnings({"JavadocDeclaration", "CallToPrintStackTrace", "DuplicatedCode"})
public class DataStore implements DataStoreReadInterface, DataStoreWriteInterface {

    private static final String ERROR_POINTS_OF_MEMBER_COULD_NOT_BE_READ
        = "Points of member could not be read.";
    private static final String ERROR_LAST_YEAR_OF_MEMBERSHIP_COULD_NOT_BE_READ
        = "Last year of membership could not be read.";
    private static final String ERROR_FIRST_YEAR_OF_MEMBERSHIP_COULD_NOT_BE_READ
        = "First year of membership could not be read.";
    private static final String ERROR_RESULT_SET = "result set error";
    private static final String ERROR_LAST_NAME_OF_MEMBER_COULD_NOT_BE_READ
        = "Last name of member could not be read.";
    private static final String ERROR_FIRST_NAME_OF_MEMBER_COULD_NOT_BE_READ
        = "First name of member could not be read.";
    private static final String ERROR_MITGLIEDSGEBUEHREN_KONNTEN_NICHT_GESPEICHERT_WERDEN
        = "Mitgliedsgebühren konnten nicht gespeichert werden.";
    private static final String ERROR_STATUS_DER_MITGLIEDSCHAFT_KONNTE_NICHT_GESPEICHERT_WERDEN
        = "Status der Mitgliedschaft konnte nicht gespeichert werden.";
    private static final String ERROR_JAHR_LETZTER_MITGLIEDSCHAFT_KONNTE_NICHT_GESPEICHERT_WERDEN
        = "Jahr der letzten Mitgliedschaft konnte nicht gespeichert werden.";
    private static final String ERROR_MITGLIED_KONNTE_NICHT_HINZUGEFUEGT_WERDEN
        = "Mitglied konnte nicht hinzugefügt werden.";
    private static final String ERROR_MITGLIED_KONNTE_NICHT_GESPEICHERT_WERDEN
        = "Mitglied konnte nicht gespeichert werden.";
    private static final String CONNECTION_CANNOT_BE_CLOSED = "Database connection"
        + " cannot be closed.";
    private final String dbUrl = "jdbc:hsqldb:file:"
        + "../vereinsverwaltung.db-layer/database/clubdb";
    private final String dbUser = "sa";
    private final String dbPassword = "";
    private Connection conn;

    /**
     * Connects to the database. Will then start the database, if it is not already running, and
     * load the database files.
     *
     * @throws SQLException
     */
    public DataStore() throws SQLException {
        // connect to the database. This will load the db files and start the
        // database if it is not already running.
        conn = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }

    private void safeClose(Connection c) {
        try {
            if (c != null) {
                c.close();
            }
        } catch (SQLException e) {
            throw new PersistenceException(CONNECTION_CANNOT_BE_CLOSED);
        }
    }

    /**
     * closes database connection.
     */
    public void close() throws SQLException {
        if (conn != null) {
            conn.close();
            conn = null;
        }
    }

    private ResultSet executeQuery(String sql) throws SQLException {
        Connection c = null;
        try {
            if (conn == null) {
                c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            }
            else {
                c = conn;
            }
            ResultSet rs = c.createStatement().executeQuery(sql);
            c.commit();
            return rs;
        } finally {
            try {
                if (c != null && conn == null) {
                    c.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Führt Schreibzugriffe auf die Datenbank durch
     *
     * @param c         Die Connection, die verwendet werden soll
     * @param statement Das auszuführende Statement
     * @return Die Anzahl der veränderten Datensätze oder -1, wenn ein Fehler aufgetreten ist
     * @throws SQLException
     */
    private int executePreparedStatementsUpdate(Connection c, PreparedStatement statement)
        throws SQLException {
        if (c == null) {
            return -1;
        }
        try {
            c.setAutoCommit(false);

            int resultSum = statement.executeUpdate();

            if (resultSum != 0) {
                c.commit();
            }
            else {
                c.rollback();
            }

            return resultSum;
        } catch (SQLException e) {
            c.rollback();
        }
        return 0;
    }

    private boolean getBoolean(ResultSet rs) throws SQLException {
        if (rs != null && rs.next()) {
            return rs.getBoolean(1);
        }
        throw new PersistenceException(ERROR_RESULT_SET);
    }

    private int getInt(ResultSet rs) throws SQLException {
        if (rs != null && rs.next()) {
            return rs.getInt(1);
        }
        throw new PersistenceException(ERROR_RESULT_SET);
    }

    private List<Integer> getIntList(ResultSet result) throws SQLException {
        List<Integer> list = new ArrayList<>();
        while (result.next()) list.add(result.getInt(1));
        return list;
    }

    private String getString(ResultSet result) throws SQLException {
        if (result.next()) {
            return result.getString(1);
        }
        else {
            return "";
        }
    }

    private List<Integer> getResultAsInts(ResultSet result) {
        List<Integer> list = new ArrayList<>();
        try {
            while (result.next()) list.add(result.getInt(1));
        } catch (SQLException e) {
            throw new PersistenceException(ERROR_RESULT_SET, e);
        }
        return list;
    }

    private List<Integer> getResultAsInts(String sql) {
        List<Integer> list = new ArrayList<>();
        try {
            try (ResultSet result = executeQuery(sql)) {
                while (result.next()) list.add(result.getInt(1));
            }
        } catch (SQLException e) {
            throw new PersistenceException("No integers could be read.", e);
        }
        return list;
    }

    private boolean memberExists(int id) {
        Connection c = null;
       // boolean result;
        /* TODO A4 a) [Zweig PreparedStatements] Prepared Statements: Diese Klasse arbeitet
                noch nicht vollständig
                mit Prepared Statements und ist deshalb möglicherweise anfällig für manche
                Angriffe. Stellen Sie die Methode memberExists(int id) auf Prepared Statements
                um. */
        String sqlStr = "SELECT id FROM MEMBERS WHERE id= ?";

        try {
            c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            PreparedStatement pstmt = c.prepareStatement(sqlStr);

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()){
                return getBoolean(rs);
            }
            } catch (SQLException e){
                throw new PersistenceException("Member does not exist.", e);
            } finally {
                safeClose(c);
            }
            // Diesen Kommentar müssen Sie verändern, wenn Sie die Aufgaben 4 oder 6 nicht
            // bearbeiten können


    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int upsertMember(int id, String firstName, String lastName, int points,
                            int firstYearOfMembership) {
        if ((id > -1) && memberExists(id)) {
            // Perform update
            Connection c = null;
            try {
                // Mitglied aktualisieren
                c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
                String sqlStr = "UPDATE MEMBERS SET (firstName, lastName, points, firstYear) "
                    + " =(?, ?, ?, ?) WHERE id = ?;";
                PreparedStatement statement = c.prepareStatement(sqlStr);
                statement.setString(1, firstName);
                statement.setString(2, lastName);
                statement.setInt(3, points);
                statement.setInt(4, firstYearOfMembership);
                statement.setInt(5, id);

                int res = executePreparedStatementsUpdate(c, statement);

                if (res == 0) {
                    throw new PersistenceException(ERROR_MITGLIED_KONNTE_NICHT_GESPEICHERT_WERDEN);
                }

                return id;

            } catch (SQLException e) {
                throw new PersistenceException(ERROR_MITGLIED_KONNTE_NICHT_GESPEICHERT_WERDEN, e);
            } finally {
                safeClose(c);
            }

        }
        else {
            // Mitglied mit übergebener id nicht gefunden, übergebene id wird
            // deshalb ignoriert und neue id wird ermittelt

            Connection c = null;
            try {
                int maxId = getMaximumID();
                maxId++;

                // Mitglied aktualisieren
                c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
                String sqlStr = "INSERT INTO MEMBERS (id, firstName, lastName, points, firstYear,"
                    + " lastYear, active) VALUES (?, ?, ?, ?, ?, ?, ?);";
                PreparedStatement statement = c.prepareStatement(sqlStr);
                statement.setInt(1, maxId);
                statement.setString(2, firstName);
                statement.setString(3, lastName);
                statement.setInt(4, points);
                statement.setInt(5, firstYearOfMembership);
                statement.setInt(6, 0);
                statement.setBoolean(7, true);

                int res = executePreparedStatementsUpdate(c, statement);

                if (res == 0) {
                    throw new PersistenceException(ERROR_MITGLIED_KONNTE_NICHT_HINZUGEFUEGT_WERDEN);
                }

                return maxId;

            } catch (SQLException e) {
                throw new PersistenceException(ERROR_MITGLIED_KONNTE_NICHT_HINZUGEFUEGT_WERDEN, e);
            } finally {
                safeClose(c);
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setLastYearOfMembership(int lastYearOfMembership, int member) {
        Connection c = null;
        try {
            c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            String sqlStr = "UPDATE MEMBERS SET (lastYear) =(?) WHERE id=?;";
            PreparedStatement statement = c.prepareStatement(sqlStr);
            statement.setInt(1, lastYearOfMembership);
            statement.setInt(2, member);

            int res = executePreparedStatementsUpdate(c, statement);

            if (res == 0) {
                throw new PersistenceException(
                    ERROR_JAHR_LETZTER_MITGLIEDSCHAFT_KONNTE_NICHT_GESPEICHERT_WERDEN);
            }

        } catch (SQLException e) {
            throw new PersistenceException(
                ERROR_JAHR_LETZTER_MITGLIEDSCHAFT_KONNTE_NICHT_GESPEICHERT_WERDEN, e);
        } finally {
            safeClose(c);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setActive(boolean active, int member) {
        Connection c = null;
        try {
            c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            String sqlStr = "UPDATE MEMBERS SET (active) =(?) WHERE id=?;";
            PreparedStatement statement = c.prepareStatement(sqlStr);
            statement.setBoolean(1, active);
            statement.setInt(2, member);

            int res = executePreparedStatementsUpdate(c, statement);

            if (res == 0) {
                throw new PersistenceException(
                    ERROR_STATUS_DER_MITGLIEDSCHAFT_KONNTE_NICHT_GESPEICHERT_WERDEN);
            }

        } catch (SQLException e) {
            throw new PersistenceException(
                ERROR_STATUS_DER_MITGLIEDSCHAFT_KONNTE_NICHT_GESPEICHERT_WERDEN, e);
        } finally {
            safeClose(c);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Integer> getAllMembers() {
        return new ArrayList<>(getResultAsInts("SELECT id FROM MEMBERS"));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getFirstNameOfMitglied(int member) {
        Connection c = null;
        PreparedStatement statement;
        String result;
        String sqlStr = "SELECT firstname FROM MEMBERS WHERE id= ?";
        try {
            c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            statement = c.prepareStatement(sqlStr);

            statement.setInt(1, member);
            result = getString(statement.executeQuery());
        } catch (SQLException e) {
            throw new PersistenceException(ERROR_FIRST_NAME_OF_MEMBER_COULD_NOT_BE_READ, e);
        } finally {
            safeClose(c);
        }
        return result;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getLastNameOfMitglied(int member) {
        Connection c = null;
        PreparedStatement statement;
        String result;
        String sqlStr = "SELECT lastname FROM MEMBERS WHERE id= ?";
        try {
            c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            statement = c.prepareStatement(sqlStr);

            statement.setInt(1, member);
            result = getString(statement.executeQuery());
        } catch (SQLException e) {
            throw new PersistenceException(ERROR_LAST_NAME_OF_MEMBER_COULD_NOT_BE_READ, e);
        } finally {
            safeClose(c);
        }
        return result;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isMemberActive(int member) {
        Connection c = null;
        PreparedStatement statement;
        boolean result;
        String sqlStr = "SELECT active FROM MEMBERS WHERE id= ?";
        try {
            c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            statement = c.prepareStatement(sqlStr);
            statement.setInt(1, member);
            result = getBoolean(statement.executeQuery());
        } catch (SQLException e) {
            throw new PersistenceException("Member status could not be read.", e);
        } finally {
            safeClose(c);
        }
        return result;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getFirstYearOfMembership(int member) {
        Connection c = null;
        PreparedStatement statement;
        int result;
        String sqlStr = "SELECT firstyear FROM MEMBERS WHERE id= ?";
        try {
            c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            statement = c.prepareStatement(sqlStr);

            statement.setInt(1, member);
            result = getInt(statement.executeQuery());
        } catch (SQLException e) {
            throw new PersistenceException(ERROR_FIRST_YEAR_OF_MEMBERSHIP_COULD_NOT_BE_READ, e);
        } finally {
            safeClose(c);
        }
        return result;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getLastYearOfMembership(int member) {
        Connection c = null;
        PreparedStatement statement;
        int result;
        String sqlStr = "SELECT lastyear FROM MEMBERS WHERE id= ?";
        try {
            c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            statement = c.prepareStatement(sqlStr);

            statement.setInt(1, member);
            result = getInt(statement.executeQuery());
        } catch (SQLException e) {
            throw new PersistenceException(ERROR_LAST_YEAR_OF_MEMBERSHIP_COULD_NOT_BE_READ, e);
        } finally {
            safeClose(c);
        }
        return result;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Integer> getAllYearsWithPaidFees(int member) {
        Connection c = null;
        PreparedStatement statement;
        List<Integer> result;
        String sqlStr = "SELECT year FROM FEES WHERE member=?";
        try {
            c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            statement = c.prepareStatement(sqlStr);

            statement.setInt(1, member);
            result = getResultAsInts(statement.executeQuery());
        } catch (SQLException e) {
            throw new PersistenceException("Member fees could not be read.", e);
        } finally {
            safeClose(c);
        }
        return result;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getPointsForRanking(int member) {
        Connection c = null;
        PreparedStatement statement;
        int result;
        String sqlStr = "SELECT points FROM MEMBERS WHERE id= ?";
        try {
            c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            statement = c.prepareStatement(sqlStr);

            statement.setInt(1, member);
            result = getInt(statement.executeQuery());
        } catch (SQLException e) {
            throw new PersistenceException(ERROR_POINTS_OF_MEMBER_COULD_NOT_BE_READ, e);
        } finally {
            safeClose(c);
        }
        return result;
    }

    /**
     * {@inheritDoc}
     */
    public int getMaximumID() {
        return getResultAsInts("SELECT MAX(id) FROM MEMBERS").get(0);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setYearsWithPaidFees(List<Integer> yearsWithPaidFees, int member) {
        if (!memberExists(member)) {
            throw new PersistenceException("Mitglied nicht gefunden.");
        }

        Connection c = null;
        try {
            c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            String sqlStr = "DELETE FROM FEES WHERE member=?;";
            PreparedStatement statement = c.prepareStatement(sqlStr);
            statement.setInt(1, member);

            // result of executePreparedStatementsUpdate won't be used
            executePreparedStatementsUpdate(c, statement);

        } catch (SQLException e) {
            throw new PersistenceException(
                "Mitgliedsgebühren konnten vor Aktualisierung nicht gelöscht werden.");
        } finally {
            safeClose(c);
            c = null;
        }
        if (yearsWithPaidFees != null) {
            int maxIdForFees = getResultAsInts("SELECT MAX(id) FROM FEES").get(0);

            try {
                c = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
                String sqlStr = "INSERT INTO FEES (id, member, year) VALUES (?,?,?);";
                for (Integer year : yearsWithPaidFees) {
                    PreparedStatement statement = c.prepareStatement(sqlStr);
                    statement.setInt(1, ++maxIdForFees);
                    statement.setInt(2, member);
                    statement.setInt(3, year);
                    int res = executePreparedStatementsUpdate(c, statement);

                    if (res == 0) {
                        throw new PersistenceException(
                            ERROR_MITGLIEDSGEBUEHREN_KONNTEN_NICHT_GESPEICHERT_WERDEN);
                    }
                }
            } catch (SQLException e) {
                throw new PersistenceException(
                    ERROR_MITGLIEDSGEBUEHREN_KONNTEN_NICHT_GESPEICHERT_WERDEN);
            } finally {
                safeClose(c);
            }
        }
    }

}
