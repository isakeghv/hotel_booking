package com.example.dbseeding.service;

import com.example.dbseeding.data.authData.CredentialsData;
import com.example.dbseeding.data.userData.UserData;
import com.example.dbseeding.models.authModels.UserCredentials;
import com.example.dbseeding.models.userModels.User;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {
    private static final String INSERT_USER = """
        INSERT INTO users (user_id, email, first_name, last_name, phone_number, permission_level, is_active)
        VALUES (?, ?, ?, ?, ?, ?, ?)""";

    private final JdbcTemplate userJdbc;

    public UserService(@Qualifier("userJdbcTemplate") JdbcTemplate userJdbc){
        this.userJdbc = userJdbc;
    }

    private void insertInDb(List<User> users){
        List<Object[]> rows = new ArrayList<>();
        for (User u : users){
            rows.add(new Object[]{u.userId(), u.email(), u.firstName(), u.lastName(), u.phoneNumber(), u.permissionLevel(), u.isActive()});
        }
        userJdbc.batchUpdate(INSERT_USER, rows);
    }

    private List<User> createUsers(List<UserCredentials> credentials){
        CredentialsData[] credentialsData = CredentialsData.values();
        List<User> users = new ArrayList<>();
        for (int i = 0; i < credentials.size(); i++){
            UserData userData = UserData.valueOf(credentialsData[i].name());
            User user = userData.with(credentials.get(i));
            users.add(user);
        }
        return users;
    }

    public List<User> getAndInsertUsers(List<UserCredentials> credentials){
        List<User> users = createUsers(credentials);
        insertInDb(users);
        return users;
    }
}
