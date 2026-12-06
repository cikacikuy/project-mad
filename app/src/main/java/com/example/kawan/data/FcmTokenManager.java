
package com.example.kawan.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

public class FcmTokenManager {

    public void registerToken() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;

        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) return;

                    saveToken(task.getResult());
                });
    }

    public void saveToken(String token) {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        Map<String, Object> tokenData = new HashMap<>();
        tokenData.put("uid", uid);
        tokenData.put("token", token);
        tokenData.put("updatedAt", System.currentTimeMillis());

        FirebaseFirestore.getInstance()
                .collection("device_tokens")
                .document(uid)
                .set(tokenData);
    }
}
