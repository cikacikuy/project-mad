
package com.example.kawan.model;

public class AppNotification {

    public String id = "";

    public String title = "";
    public String message = "";

    public String recipientUid = "";
    public String recipientRole = "";

    public String senderUid = "";

    public String schoolId = Konstanta.SCHOOL_ID;

    public String type = "";
    public String relatedId = "";

    public boolean isRead = false;

    public long createdAt = 0;

    public AppNotification() {
    }
}
