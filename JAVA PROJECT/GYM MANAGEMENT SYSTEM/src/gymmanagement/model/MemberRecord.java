package gymmanagement.model;

public class MemberRecord {
    private final Member member;
    private final Membership membership;

    public MemberRecord(Member member, Membership membership) {
        this.member = member;
        this.membership = membership;
    }

    public Member getMember() {
        return member;
    }

    public Membership getMembership() {
        return membership;
    }
}
