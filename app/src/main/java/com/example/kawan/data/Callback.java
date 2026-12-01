package com.example.kawan.data;

public interface Callback<T> {
    void onSuccess(T result);
    void onError(String message);
}