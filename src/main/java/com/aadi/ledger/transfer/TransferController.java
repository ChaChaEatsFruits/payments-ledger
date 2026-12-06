package com.aadi.ledger.transfer;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transfers")
public class TransferController {
    private final TransferService transferService;
    public TransferController(TransferService transferService){
        this.transferService=transferService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Transfer createTransfer(@RequestBody TransferRequest request) {
        return transferService.transfer(request.fromAccountId(), request.toAccountId(), request.amount());
    }
}
