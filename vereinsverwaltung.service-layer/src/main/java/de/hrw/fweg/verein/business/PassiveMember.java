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
 *
 */
public class PassiveMember implements MemberStatusInterface {
    private final Member member;

    /**
     *
     * @param member
     *            das Mitglied, dessen aktueller Status dieses Objekt ist
     */
    public PassiveMember(Member member) {
        this.member = member;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setPointsForRanking(int points) {
        throw new RuntimeException(
            "Passive Mitglieder können keine neuen Punkte im Ranking erhalten.");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setMemberToPassive() {
        throw new IllegalStateException();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setMemberToActive() {
        this.member.setCurrentState(new ActiveMember(this.member));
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
        // bislang nicht implementiert, damit können passive Mitglieder derzeit keine ehemaligen
        // Mitglieder werden
    }

}
