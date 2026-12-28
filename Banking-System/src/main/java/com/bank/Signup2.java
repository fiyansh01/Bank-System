package com.bank;

public class Signup2 {
    public void attachKyc(String formNo, String panOrId, String accountType){
        BankStore.SignupDraft draft = BankStore.DRAFTS.get(formNo);
        if(draft == null){
            throw new IllegalStateException("Draft not found for formNo :" + formNo);
        }
        draft.panOrId = panOrId.trim();
        draft.accountType = "CURRENT".equalsIgnoreCase(accountType) ? "CURRENT" : "SAVINGS";
    }
}
