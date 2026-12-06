package com.aadi.ledger.common;
import com.aadi.ledger.account.AccountNotFoundException;
import com.aadi.ledger.account.InsufficientFundsException;
import com.aadi.ledger.transfer.IdempotencyKeyReusedException;
import com.aadi.ledger.transfer.SameAccountTransferException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AccountNotFoundException.class)
    public ProblemDetail handleNotFound(AccountNotFoundException ex){
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex){
        ProblemDetail problem=
                ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,"Request has invalid fields");
        Map<String,String> errors=new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error->errors.put(error.getField(),error.getDefaultMessage()));
        problem.setProperty("errors",errors);
        return problem;
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ProblemDetail handleInsufficientFunds(InsufficientFundsException ex){
        return ProblemDetail.
                forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT,ex.getMessage());
    }

    @ExceptionHandler(SameAccountTransferException.class)
    public ProblemDetail handleSameAccountTransfer(SameAccountTransferException ex){
        return ProblemDetail.
                forStatusAndDetail(HttpStatus.BAD_REQUEST,ex.getMessage());
    }

    @ExceptionHandler(IdempotencyKeyReusedException.class)
    public ProblemDetail handleSameIdempotencyKey(IdempotencyKeyReusedException ex){
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,ex.getMessage());
    }

    // Two requests with the same new key raced: the UNIQUE constraint let one INSERT win.
    // The loser's transaction (debit and credit included) is already rolled back, so a retry will replay.
    // shortcut: maps every constraint violation to 409; fine while idempotency_key is the only UNIQUE column.

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleConflict(DataIntegrityViolationException ex){
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "A request with this idempotency key is already being processed. Retry to get" +
                        "its results");
    }

}
