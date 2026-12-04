package com.example.dbseeding.service;

import com.example.dbseeding.data.authData.CredentialsData;
import com.example.dbseeding.models.authModels.UserCredentials;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuthService {

    private final PasswordEncoder passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
    private static final String HAS_CONTENT = "SELECT EXISTS (SELECT 1 FROM user_credentials)";
    private static final String INSERT_CREDENTIALS = """
        INSERT INTO user_credentials (user_id, email, password, permission_level, is_active)
        VALUES (?, ?, ?, ?, ?)""";


    private final JdbcTemplate authJdbc;

    public AuthService(@Qualifier("authJdbcTemplate") JdbcTemplate authJdbc){
        this.authJdbc = authJdbc;
    }

    public boolean hasContent(){
        Boolean hasContent = authJdbc.queryForObject(HAS_CONTENT, Boolean.class);
        return Boolean.TRUE.equals(hasContent);
    }


    private void insertCredentialsInDb(List<UserCredentials> credentials){
        List<Object[]> rows = new ArrayList<>();
        for (UserCredentials c : credentials){
            String hashedPassword = passwordEncoder.encode(c.password());
            rows.add(new Object[]{c.userId(), c.email(), hashedPassword, c.permissionLevel(), c.isActive()});
        }
        authJdbc.batchUpdate(INSERT_CREDENTIALS, rows);
    }


    private List<UserCredentials> createUserCredentials(){
        return List.of(
                CredentialsData.DANIELLA.get(),
                CredentialsData.DAVE.get(),
                CredentialsData.JANE.get(),
                CredentialsData.JOHN.get(),
                CredentialsData.MARTIN.get(),
                CredentialsData.SANDRA.get(),
                CredentialsData.WILL.get(),
                CredentialsData.ERIKA.get(),
                CredentialsData.CHRIS.get(),
                CredentialsData.LISA.get()
        );
    }

    public List<UserCredentials> getAndInsertUsers(){
        List<UserCredentials> userCredentials = createUserCredentials();
        insertCredentialsInDb(userCredentials);
        return userCredentials;
    }
}
