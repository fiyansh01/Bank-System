package com.bank;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class DashBoardPage {
    public void deposit(String cardNo, BigDecimal amount){
        validatePositive(amount);
        ReentrantLock lock = BankStore.lockFor(cardNo);
        lock.lock();
        EntityManager em = BankStore.em();
        EntityTransaction tx = em.getTransaction();
        try{
            tx.begin();
            Account acc = requireActiveAccount(em, cardNo);
            acc.setBalance(acc.getBalance().add(amount));
            em.persist(new Txn(cardNo, "DEPOSIT", amount, null, "Cash deposit"));
            tx.commit();
        }
        catch (RuntimeException e){
            if(tx.isActive()) tx.rollback();
            throw e;
        }finally {
            em.close();
            lock.unlock();
        }
    }
    public void withdraw(String cardNo, BigDecimal amount){
        validatePositive(amount);
        ReentrantLock lock = BankStore.lockFor(cardNo);
        lock.lock();
        EntityManager em = BankStore.em();
        EntityTransaction tx = em.getTransaction();
        try{
            tx.begin();
            Account acc = requireActiveAccount(em, cardNo);
            if(acc.availableBalance().compareTo(amount) < 0){
                throw new IllegalStateException("Insufficient available balance");
            }
            acc.setBalance(acc.getBalance().subtract(amount));
            em.persist(new Txn(cardNo, "WITHDRAW", amount, null, "Withdrawal"));
            tx.commit();
        }catch (RuntimeException e){
            if(tx.isActive()) tx.rollback();
            throw e;
        }finally {
            em.close();
            lock.unlock();
        }
    }
    public void fastCash(String cardNo, int option){
        BigDecimal amount = switch (option){
            case 1 -> BigDecimal.valueOf(500);
            case 2 -> BigDecimal.valueOf(1000);
            case 3 -> BigDecimal.valueOf(2000);
            case 4 -> BigDecimal.valueOf(5000);
            default -> throw new IllegalArgumentException("Invalid fast cash option (1-4)");
        };
        withdraw(cardNo, amount);
    }
    public void transfer(String fromCard, String toCard, BigDecimal amount){
        validatePositive(amount);
        if(fromCard.equals(toCard)){
            throw new IllegalArgumentException("Cannot transfer to the same card");
        }
        String first = fromCard.compareTo(toCard) < 0 ? fromCard : toCard;
        String second = fromCard.compareTo(toCard) < 0 ? toCard : fromCard;

        ReentrantLock lock1 = BankStore.lockFor(first);
        ReentrantLock lock2 = BankStore.lockFor(second);

        lock1.lock();
        try{
            lock2.lock();
            try {
                EntityManager em = BankStore.em();
                EntityTransaction tx = em.getTransaction();
                try {
                    tx.begin();
                    Account sender = requireActiveAccount(em, fromCard);
                    Account reciever = requireActiveAccount(em, toCard);

                    if(sender.availableBalance().compareTo(amount) < 0){
                        throw new IllegalStateException("Insufficient available balance");
                    }
                    sender.setBalance(sender.getBalance().subtract(amount));
                    reciever.setBalance(reciever.getBalance().add(amount));

                    em.persist(new Txn(fromCard, "TRANSFER_OUT", amount, toCard, "Transfer to " + toCard));
                    em.persist(new Txn(toCard, "TRANSFER_IN", amount, fromCard, "Transfer from " + fromCard));

                    tx.commit();
                }catch (RuntimeException e){
                    if(tx.isActive()) tx.rollback();
                    throw e;
                }finally {
                    em.close();
                }
            }finally {
                lock2.lock();
            }
        }finally {
            lock1.lock();
        }
    }
    public BigDecimal balance(String cardNo){
        EntityManager em = BankStore.em();
        try{
            return requireActiveAccount(em, cardNo).getBalance();
        }finally {
            em.close();
        }
    }
    public List<Txn> miniStatement (String cardNo){
        EntityManager em = BankStore.em();
        try{
            return BankStore.recentTxns(em, cardNo, 10);
        }finally {
            em.close();
        }
    }
    public void changePin(String cardNo, String oldPin, String newPin){
        ReentrantLock lock = BankStore.lockFor(cardNo);
        lock.lock();
        EntityManager em = BankStore.em();
        EntityTransaction tx = em.getTransaction();
        try{
            tx.begin();
            Account acc = requireActiveAccount(em, cardNo);
            if(!acc.getPinHash().equals(BankStore.hashPin(oldPin))){
                throw new IllegalArgumentException("Old PIN doesn't match");
            }
            acc.setPinHash(BankStore.hashPin(newPin));
            em.persist(new Txn(cardNo, "PIN_CHANGE", BigDecimal.ZERO, null, "PIN Updated!"));
            tx.commit();

        }catch (RuntimeException e){
            if(tx.isActive()) tx.rollback();
            throw e;
        }finally {
            em.close();
            lock.unlock();
        }
    }


    private Account requireActiveAccount(EntityManager em, String cardNo) {
        Account acc = BankStore.findByCardNo(em, cardNo);
        if(acc == null) throw new IllegalArgumentException("Account not found: " + cardNo);
        if(!acc.isVerified()) throw new IllegalStateException("Account not Verified");
        if(!acc.isFrozen()) throw new IllegalStateException("Account is frozed");
        return acc;

    }

    private void validatePositive(BigDecimal amount) {
        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

    }

}
