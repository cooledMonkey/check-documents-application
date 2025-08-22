package ru.example.check_documents_application.exception;

public class UserAlreadyExists extends  RuntimeException{
    public UserAlreadyExists(){super("User already exists");}
}
