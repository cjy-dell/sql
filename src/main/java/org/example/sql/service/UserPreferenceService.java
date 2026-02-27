package org.example.sql.service;

import org.example.sql.model.UserPreference;

public interface UserPreferenceService {
    boolean saveUserPreference(String username, UserPreference preference);
    UserPreference getUserPreference(String username);
    boolean deleteUserPreference(String username);
}
