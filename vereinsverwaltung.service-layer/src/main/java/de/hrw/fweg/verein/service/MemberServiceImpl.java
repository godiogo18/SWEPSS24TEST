/**
 * 
 */
package de.hrw.fweg.verein.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import de.hrw.fweg.verein.business.Member;
import de.hrw.fweg.verein.persistence.DataStoreReadInterface;
import de.hrw.fweg.verein.persistence.DataStoreWriteInterface;

/**
 * @author andriesc
 *
 */
public class MemberServiceImpl implements MemberServiceInterface {
    private final DataStoreReadInterface dbRead;
    private final DataStoreWriteInterface dbWrite;

    /**
     * 
     * @param dbRead
     *            Leseinterface der Datenbank
     * @param dbWrite
     *            Schreibinterface der Datenbank
     */
    public MemberServiceImpl(DataStoreReadInterface dbRead, DataStoreWriteInterface dbWrite) {
        this.dbRead = dbRead;
        this.dbWrite = dbWrite;
    }

    private Member createMemberFromDatabase(int number) {
        Member member = new Member(number, dbRead.getFirstNameOfMitglied(number),
            dbRead.getLastNameOfMitglied(number), dbRead.getFirstYearOfMembership(number),
            dbRead.getLastYearOfMembership(number), dbRead.getPointsForRanking(number));

        if (dbRead.isMemberActive(number) && !member.isFormerMember()) {
            member.setMemberToActive();
        } else if (!dbRead.isMemberActive(number) && !member.isFormerMember()) {
            member.setMemberToPassive();
        }

        member.setYearsWithPaidFees(dbRead.getAllYearsWithPaidFees(number));

        return member;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Member> getAllMembers() {
        List<Member> allMembers = new ArrayList<>();
        List<Integer> ids = dbRead.getAllMembers();

        for (int i : ids) {
            allMembers.add(createMemberFromDatabase(i));
        }

        return allMembers;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Member> getActiveMembers() {
        List<Member> allMembers = new ArrayList<>();
        List<Integer> ids = dbRead.getAllMembers();

        // Nur aktive Mitglieder zurückgeben
        for (int i : ids) {
            if (dbRead.isMemberActive(i)) {
                allMembers.add(createMemberFromDatabase(i));
            }
        }

        return allMembers;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Member> getMembersWithUnpaidFees() {
        List<Member> allMembers = new ArrayList<>();
        List<Integer> ids = dbRead.getAllMembers();

        // Nur Mitglieder mit unbezahlten Beiträge zurückgeben
        for (int i : ids) {
            Member member = createMemberFromDatabase(i);

            if (hasUnpaidFees(member)) {
                // Unbezahlte Mitgliedsbeiträge gefunden

                allMembers.add(member);
            }
        }

        return allMembers;
    }

    private boolean isMemberValidForStoring(Member member) {
        return member.getID() > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void storeMember(Member member) {
        // check member first
        if (isMemberValidForStoring(member)) {
            dbWrite.upsertMember(member.getID(), member.getFirstName(), member.getLastName(),
                member.getPointsForRanking(), member.getFirstYearOfMembership());
            dbWrite.setLastYearOfMembership(member.getLastYearOfMembership(), member.getID());
            dbWrite.setActive(member.isActive(), member.getID());
            dbWrite.setYearsWithPaidFees(member.getYearsWithPaidFees(), member.getID());
        } else {
            throw new IllegalArgumentException("Member not valid for storing in database.");
        }
    }

    /**
     * Gibt das aktuelle Jahr zurück, um es etwa mit dem ersten oder letzten Jahr der Mitgliedschaft
     * vergleichen zu können
     * <p>
     * Benutzt neue API für Datum und Zeit von Java 8 und gibt einfach das aktuelle Jahr als int
     * zurück.
     * 
     * @return das aktuelle Jahr als ganze Zahl
     */
    static private int getCurrentYear() {
        return java.time.Year.now().getValue();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Member createNewMember() {
        Member member = new Member(dbWrite.getMaximumID() + 1, "", "", 0, 0, 0);
        member.setMemberToActive();
        member.setYearsWithPaidFees(null);
        return member;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean hasUnpaidFees(Member member) {
        // Prüfen, ob es mehr Mitgliedsjahre gibt als bezahlte Jahre. Dann
        // sind noch Mitgliedsgebühren zu bezahlen.
        boolean hasUnpaidFees = false;
        int lastYearOfMembership = member.getLastYearOfMembership();
        int firstYearOfMembership = member.getFirstYearOfMembership();
        List<Integer> yearsWithPaidFees = member.getYearsWithPaidFees();
        if (lastYearOfMembership == 0) {
            // ist Mitglied ohne bekanntes Austrittsdatum
            if (getCurrentYear() - firstYearOfMembership + 1 > yearsWithPaidFees.size()) {
                hasUnpaidFees = true;
            }
        } else {
            if (getCurrentYear() < lastYearOfMembership) {
                // letztes Mitgliedsjahr liegt in der Zukunft
                if (getCurrentYear() - firstYearOfMembership + 1 > yearsWithPaidFees.size()) {
                    hasUnpaidFees = true;
                }
            } else {
                // letztes Mitgliedsjahr ist aktuelles Jahr oder in der
                // Vergangenheit
                if (lastYearOfMembership - firstYearOfMembership + 1 > yearsWithPaidFees.size()) {
                    hasUnpaidFees = true;
                }
            }
        }
        return hasUnpaidFees;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void close() throws SQLException {
        dbRead.close();
    }

}
