package ru.example.check_documents_application.exception;

public class VerifyJobNotPending extends RuntimeException{
    public VerifyJobNotPending() {
        super("Verification job not in pending status");
    }
}
