package SalleDeSport.interfaces;

import java.util.List;

public interface NotificationHistoryReader {

    List<Notification> findAll();

    List<Notification> findByMemberId(int memberId);
}