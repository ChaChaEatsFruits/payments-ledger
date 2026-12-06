package com.aadi.ledger.transfer;

import com.aadi.ledger.account.Account;
import com.aadi.ledger.account.AccountService;
import com.aadi.ledger.account.InsufficientFundsException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ConcurrentTransferTest {

    @Autowired
    TransferService transferService;

    @Autowired
    AccountService accountService;

    @Autowired
    LedgerEntryRepository ledgerEntryRepository;

    @Test
    void concurrentTransfersNeverOverdrawOrLoseMoney() throws Exception {
        Account sender = accountService.createAccount("Sender", new BigDecimal("1000.00"));
        Account receiver = accountService.createAccount("Receiver", new BigDecimal("0.00"));

        // 150 transfers of 10.00 = 1500.00 requested, but the sender only has 1000.00
        int attempts = 150;
        ExecutorService pool = Executors.newFixedThreadPool(10);
        CountDownLatch startGun = new CountDownLatch(1);
        AtomicInteger succeeded = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        List<Future<?>> results = new ArrayList<>();

        for (int i = 0; i < attempts; i++) {
            results.add(pool.submit(() -> {
                startGun.await(); // every task waits here so they all start at the same moment
                try {
                    transferService.transfer(UUID.randomUUID().toString(),
                            sender.getId(), receiver.getId(), new BigDecimal("10.00"));
                    succeeded.incrementAndGet();
                } catch (InsufficientFundsException e) {
                    rejected.incrementAndGet();
                }
                return null;
            }));
        }
        startGun.countDown();
        for (Future<?> result : results) {
            result.get(30, TimeUnit.SECONDS); // re-throws any unexpected exception from a task
        }
        pool.shutdown();

        BigDecimal senderBalance = accountService.getAccount(sender.getId()).getBalance();
        BigDecimal receiverBalance = accountService.getAccount(receiver.getId()).getBalance();
        BigDecimal senderLedgerTotal = ledgerEntryRepository.findAll().stream()
                .filter(entry -> entry.getAccountId().equals(sender.getId()))
                .map(LedgerEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // TODO (you): assert what MUST be true if the money was handled correctly.
        //   - how many transfers succeeded, and how many were rejected?
        //   - what is the sender's balance? the receiver's?
        //   - what must the sender's ledger entries add up to?

        assertThat(succeeded.get()).isEqualTo(100);
        assertThat(rejected.get()).isEqualTo(50);
        assertThat(senderBalance).isEqualByComparingTo("0.00");
        assertThat(receiverBalance).isEqualByComparingTo("1000.00");
        assertThat(senderLedgerTotal).isEqualByComparingTo("-1000.00");
    }
}
