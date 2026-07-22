/**
 *
 */
package de.hrw.fweg.verein.business;

/**
 * @author andriesc
 */
public class FormerMember implements MemberStatusInterface {
    private final Member member;

    /**
     * @param member Das Mitglied, dessen aktueller Status dieses Objekt ist
     */
    public FormerMember(Member member) {
        this.member = member;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setPointsForRanking(int points) {
        throw new RuntimeException("Ehemalige Mitglieder haben keine Punkte im Ranking.");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setMemberToPassive() {
        // bislang nicht implementiert, damit können ehemalige Mitglieder derzeit keine passiven
        // Mitglieder werden
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setMemberToActive() {
        // bislang nicht implementiert, damit können ehemalige Mitglieder derzeit keine aktiven
        // Mitglieder werden
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isActive() {
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setLastYearOfMembership(int year) {
        member.lastYearOfMembership = year;
        if (Member.getCurrentYear() <= year) {
            setMemberToPassive();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isFormerMember() {
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setMemberToFormer() {
        // bislang nicht implementiert
    }

}
