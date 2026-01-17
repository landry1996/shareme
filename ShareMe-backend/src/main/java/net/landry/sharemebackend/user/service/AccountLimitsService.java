package net.landry.sharemebackend.user.service;

import net.landry.sharemebackend.user.domain.AccountLimits;
import net.landry.sharemebackend.user.domain.enums.AccountType;


public interface AccountLimitsService {

    AccountLimits getLimits(AccountType accountType);
}
