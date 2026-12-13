package com.ahmadrezagh671.JwtTestProject.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "users")
public class MyUser {

    @Id
    ObjectId id;

    @Indexed(unique = true)
    String username;

    String name, password;
    Date joinDate;
    MyUserRole role;
}
