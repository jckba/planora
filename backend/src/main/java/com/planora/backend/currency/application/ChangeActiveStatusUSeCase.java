package com.planora.backend.currency.application;

public interface ChangeActiveStatusUSeCase {
    void execute(short id, boolean active);
}
