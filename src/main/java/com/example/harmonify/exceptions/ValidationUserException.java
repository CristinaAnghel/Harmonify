/**
 * Clasa pentru gestionarea erorilor de validare
 * @author Anghel Elena Cristina
 * @version 5 Ianuarie 2026
 */

package com.example.harmonify.exceptions;

import java.util.Map;

public class ValidationUserException extends RuntimeException{

    private Map<String,String> errors;

    public ValidationUserException(Map<String,String> errors){

        this.errors = errors;
    }

    public Map<String,String> getErrors(){
        return errors;
    }
}
