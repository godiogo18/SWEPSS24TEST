/**
 *
 */
package de.hrw.fweg.verein.business;

/**
 * @author andriesc
 * <p>
 * TODO A10 a) Vervollständigen Sie die Implementierung von ActiveMember und PassiveMember in
 *  den Methoden setMemberToActive() und setMemberToPassive() und entfernen Sie dabei die
 *  Kommentare „// TODO Auto-generated method stub“.
 */
public class ActiveMember implements MemberStatusInterface {
    private final Member member;

    /**
     * @param member Das Mitglied, dessen aktueller Status dieses Objekt ist
     */
    public ActiveMember(Member member) {
        this.member = member;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setPointsForRanking(int points) {
        member.points = points;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setMemberToPassive() {
        this.member.setCurrentState(new PassiveMember(this.member));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setMemberToActive() {
        System.out.println("Member already active!");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isActive() {
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setLastYearOfMembership(int year) {
        member.lastYearOfMembership = year;
        if (Member.getCurrentYear() > year) {
            setMemberToFormer();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isFormerMember() {
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setMemberToFormer() {
        // bislang nicht implementiert, damit können aktive Mitglieder derzeit keine ehemaligen
        // Mitglieder werden
    }

}
