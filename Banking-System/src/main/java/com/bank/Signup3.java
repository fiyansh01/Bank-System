package com.bank;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

public class Signup3 {
    public record CreatedCredentials(String cardNo, String rawPin, String otp){}
    public CreatedCredentials completeSignup(String formNo, BigDecimal initialDeposit){
        BankStore.SignupDraft draft = BankStore.DRAFTS.get(formNo);
        if(draft == null || draft.panOrId == null || draft.panOrId.isBlank()){
            throw new IllegalStateException("Incomplete signup draft for formNo: " + formNo);
        }
        String cardNo = generateCardNo();
        String rawPin = String.format("%04d", ThreadLocalRandom.current().nextInt(0, 10000));
        String otp = String.format("%06d", ThreadLocalRandom.current().nextInt(0, 1000000));
        BigDecimal deposit = initialDeposit == null ? BigDecimal.ZERO : initialDeposit;

        Account account = "CURRENT". equals(draft.accountType) ? new CurrentAccount() : new SavingAccount();

        account.setFormNo(draft.formNo);
        account.setCardNo(cardNo);
        account.setFullName(draft.fullName);
        account.setEmail(draft.email);
        account.setAddress(draft.address);
        account.setPanOrId(draft.panOrId);
        account.setPinHash(BankStore.hashPin(rawPin));
        account.setOtpCode(otp);
        account.setVerified(false);
        account.setFrozen(false);
        account.setBalance(deposit);

        EntityManager em = BankStore.em();
        EntityTransaction tx = em.getTransaction();
        try{
            tx.begin();
            em.persist(account);
            if(deposit.compareTo(BigDecimal.ZERO) > 0){
                em.persist(new Txn(cardNo, "DEPOSIT", deposit, null, "Initial deposit"));

            }
            tx.commit();
            BankStore.DRAFTS.remove(formNo);
            return new CreatedCredentials(cardNo, rawPin, otp);
        }catch (RuntimeException e){
            if(tx.isActive()) tx.rollback();
            throw e;
        }finally {
            em.close();
        }
    }

    private String generateCardNo() {
        long suffix = ThreadLocalRandom.current().nextLong(1000_0000_0000L, 9999_9999_9999L);
        return "4532" + suffix;


    }
}
