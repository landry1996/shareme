package net.landry.sharemebackend.user.service.impl;

import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.user.domain.AccountLimits;
import net.landry.sharemebackend.user.domain.enums.AccountType;
import net.landry.sharemebackend.user.service.AccountLimitsService;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AccountLimitsServiceImpl implements AccountLimitsService {

    private final Map<AccountType, AccountLimits> limitsByType;

    public AccountLimitsServiceImpl() {
        // Garde ces valeurs cohérentes avec les plans (FREE / PRO, etc.)
        Map<AccountType, AccountLimits> map = new EnumMap<>(AccountType.class);
        map.put(AccountType.FREE, new AccountLimits(
                1,   // maxProfiles
                1,   // maxDevices
                5    // maxActiveTokens
        ));
        map.put(AccountType.PRO, new AccountLimits(
                5,   // maxProfiles
                3,   // maxDevices
                50   // maxActiveTokens
        ));
        // plus tard ajouter PREMIUM, ENTERPRISE ici

        this.limitsByType = Map.copyOf(map);
    }

    @Override
    public AccountLimits getLimits(AccountType accountType) {
        return limitsByType.getOrDefault(accountType, AccountLimits.unlimited());
    }
}
