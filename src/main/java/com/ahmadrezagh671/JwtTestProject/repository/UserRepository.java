package com.ahmadrezagh671.JwtTestProject.repository;

import com.ahmadrezagh671.JwtTestProject.models.MyUser;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends MongoRepository<MyUser, ObjectId> {

    boolean existsByUsername(String username);
    MyUser findByUsername(String username);

}
