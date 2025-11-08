package com.example.Digital_Library.repository;

//These are the interfaces that give you a direct connection to your database tables.

//Tells which table in the DB to operate on
//Repositories are data access interfaces
import com.example.Digital_Library.model.Author;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
//Prevents nullpointer exceptions
import java.util.Optional;

//JpaRepository<Author, Long>
//Author -> the table name
//Long -> the data type of the primary key
//Spring bean -> Java object
@Repository
//Treat it as a Spring Bean: Does component scan -> Provide concrete implementation -> Inject (Autowire it) into other classes
//Act as a Data Access Object (DAO): Exception Translation
public interface AuthorRepository extends JpaRepository<Author, Long> {
    //Implementation provided at runtime
    //By parsing the method name
    Optional<Author> findByName(String name);
}
