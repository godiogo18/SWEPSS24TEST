/**
 * 
 */
package de.hrw.fweg.verein.business;

import java.util.ArrayList;
import java.util.List;

/**
 * @author andriesc
 *
 */
public class Member {
    private MemberStatusInterface state = null;
    private int number = -1;
    private String firstName = null;
    private String lastName = null;
    private int firstYearOfMembership = -1;
    private List<Integer> yearsWithPaidFees = null;

    protected int lastYearOfMembership = -1;
    protected int points = -1;

    /**
     * 
     * @param number
     *            die eindeutige Nummer des Mitglieds
     * @param firstName
     *            der Vorname des Mitglieds
     * @param lastName
     *            der Nachname des Mitglieds
     * @param firstYearOfMembership
     *            das erste Jahr der Mitgliedschaft
     * @param lastYearOfMembership
     *            das letzte Jahr seiner Mitgliedschaft oder 0, wenn es ein aktives Mitglied ist
     * @param points
     *            die aktuelle Punktzahl des Mitglieds fürs Ranking
     */
    public Member(int number, String firstName, String lastName, int firstYearOfMembership,
        int lastYearOfMembership, int points) {
        this.number = number;
        this.lastName = lastName;
        this.firstName = firstName;
        this.firstYearOfMembership = firstYearOfMembership;
        this.points = points;
        this.lastYearOfMembership = lastYearOfMembership;
        this.yearsWithPaidFees = new ArrayList<Integer>();

        if ((getCurrentYear() > lastYearOfMembership) && (lastYearOfMembership != 0)) {
            setCurrentState(new FormerMember(this));
        } else {
            setCurrentState(new ActiveMember(this));
        }
    }

    void setCurrentState(MemberStatusInterface newState) {
        this.state = newState;
    }

    /**
     * Gibt das aktuelle Jahr zur�ck, um es etwa mit dem ersten oder letzten Jahr der Mitgliedschaft
     * vergleichen zu k�nnen
     * 
     * Benutzt neue API f�r Datum und Zeit von Java 8 und gibt einfach das aktuelle Jahr als int
     * zur�ck.
     * 
     * @return das aktuelle Jahr als ganze Zahl
     */
    static protected int getCurrentYear() {
        return java.time.Year.now().getValue();
    }

    /**
     * 
     * @return gibt den Vornamen des Mitglieds zurück
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * 
     * @param firstName
     *            der neue Vorname des Mitglieds
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * 
     * @return gibt den Nachnamen des Mitglieds zurück
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * 
     * @param lastName
     *            der neue Nachname des Mitglieds
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * 
     * @return das erste Jahr der Mitgliedschaft
     */
    public int getFirstYearOfMembership() {
        return firstYearOfMembership;
    }

    /**
     * 
     * @param firstYearOfMembership
     *            das neue erste Jahr der Mitgliedschaft
     */
    public void setFirstYearOfMembership(int firstYearOfMembership) {
        this.firstYearOfMembership = firstYearOfMembership;
    }

    /**
     * 
     * @return gibt das letzte Jahr der Mitgliedschaft zurück
     */
    public int getLastYearOfMembership() {
        return lastYearOfMembership;
    }

    /**
     * 
     * @return gibt die aktuelle Punktezahl im Ranking zurück
     */
    public int getPointsForRanking() {
        return points;
    }

    /**
     * 
     * @param newPoints
     *            die neue aktuelle Punktezahl fürs Ranking
     */
    public void setPointsForRanking(int newPoints) {
        state.setPointsForRanking(newPoints);
    }

    /**
     * macht aus dem Mitglied ein passives Mitglied
     */
    public void setMemberToPassive() {
        state.setMemberToPassive();
    }

    /**
     * macht aus dem Mitglied ein aktives Mitglied
     */
    public void setMemberToActive() {
        state.setMemberToActive();
    }

    /**
     * 
     * @return <code>true</code>, wenn das Mitglied ein aktives ist, <code>false</code> sonst
     */
    public boolean isActive() {
        return state.isActive();
    }

    /**
     * 
     * @param lastYearOfMembership
     *            das neue letzte Jahr der Mitgliedschaft (0, wenn es kein letztes Jahr gibt)
     */
    public void setLastYearOfMembership(int lastYearOfMembership) {
        state.setLastYearOfMembership(lastYearOfMembership);
    }

    /**
     * 
     * @return <code>true</code>, wenn es sich um ein ehemaliges Mitglied handelt,
     *         <code>false</code> sonst
     */
    public boolean isFormerMember() {
        return state.isFormerMember();
    }

    /**
     * 
     * @return die Jahre, für die eine Mitgliedsgebühr bezahlt wurde
     */
    public List<Integer> getYearsWithPaidFees() {
        return yearsWithPaidFees;
    }

    /**
     * 
     * @param yearsWithPaidFees
     *            neue Liste der Jahre, für die eine Mitgliedsgebühr bezahlt wurde
     */
    public void setYearsWithPaidFees(List<Integer> yearsWithPaidFees) {
        this.yearsWithPaidFees = yearsWithPaidFees;
    }

    /**
     * 
     * @return die eindeutige Nummer des Mitglieds
     */
    public int getID() {
        return number;
    }

}
