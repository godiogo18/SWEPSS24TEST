package de.hrw.fweg.verein.service;

import java.util.List;

import de.hrw.fweg.verein.business.Member;

/**
 * 
 * @author andriesc
 *
 */
public interface MemberServiceInterface {

    /**
     * 
     * Liefert alle gespeicherten Mitglieder zurück
     * 
     * @return Eine Liste mit allen Mitgliederobjekten aus der Datenbank
     */
    List<Member> getAllMembers();

    /**
     * Liefert eine Liste aller aktiven Mitglieder zurück
     * 
     * @return die Liste aller aktiven Mitglieder als <code>Member</code>-Objekte
     */
    List<Member> getActiveMembers();

    /**
     * Prüft, ob das übergebene Mitglied unbezahlte Mitgliedsbeiträge hat
     * 
     * @param member
     *            Das zu prüfende Mitglied
     * @return <code>true</code>, wenn das Mitglied unbezahlte Mitgliedsbeiträge hat,
     *         <code>false</code> sonst
     */
    boolean hasUnpaidFees(Member member);

    /**
     * Liefert eine Liste aller Mitglieder zurück, die noch Mitgliedsjahre ohne bezahlten Beitrag
     * haben
     * 
     * @return Die Liste aller Mitglieder mit noch offenen Beiträgen
     */
    List<Member> getMembersWithUnpaidFees();

    /**
     * Speichert das Mitglied in der Datenbank
     * 
     * @param member
     *            Das zu speichernde Mitgliedsobjekt
     */
    void storeMember(Member member);

    /**
     * Muss aufgerufen werden, wenn der Service nicht mehr benötigt wird. Gibt eventuell zentral
     * benutzte Ressourcen wieder frei.
     * 
     * @throws Exception
     *             if resources cannot be released as planned
     */
    void close() throws Exception;

    /**
     * Erzeugt ein neues Mitgliedsobjekt, das ausser einer ID und Zustand "aktiv" nichts enthält und
     * noch nicht abgespeichert ist.
     * 
     * @return Das neue Mitglied
     */
    Member createNewMember();
}
