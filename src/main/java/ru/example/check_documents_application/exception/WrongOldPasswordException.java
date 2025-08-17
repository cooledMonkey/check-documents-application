package ru.example.check_documents_application.exception;

public class WrongOldPasswordException extends RuntimeException{
    public WrongOldPasswordException(){
        super("Wrong old password");
    }
}
