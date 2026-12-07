package com.example.meteo.repository;

public interface RepositoryCallback<T> {
    void onSuccess(T data);

    void onError(String message);
}