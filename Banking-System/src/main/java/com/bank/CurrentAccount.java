package com.bank;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CURRENT")
public class CurrentAccount extends Account{
    @Override
    public String getAccontType() {
        return "CURRENT";
    }
}
