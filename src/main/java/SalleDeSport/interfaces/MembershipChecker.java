package SalleDeSport.interfaces;

import SalleDeSport.model.Member;


@FunctionalInterface
public interface MembershipChecker {

    /**
     * @throws com.gym.exception.InvalidMembershipException if the member cannot book
     */
    void checkCanBook(Member member);
}

