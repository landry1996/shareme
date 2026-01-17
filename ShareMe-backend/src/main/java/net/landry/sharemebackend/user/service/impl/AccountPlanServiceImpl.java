package net.landry.sharemebackend.user.service.impl;

import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.user.domain.enums.AccountType;
import net.landry.sharemebackend.user.dto.AccountPlanDto;
import net.landry.sharemebackend.user.service.AccountPlanService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AccountPlanServiceImpl implements AccountPlanService {

    // Définition centralisée des plans
    private static final Map<AccountType, AccountPlanDto> PLANS = Map.of(
            AccountType.FREE, new AccountPlanDto(
                    AccountType.FREE,
                    "FREE",
                    "Pour un usage personnel limité.",
                    1,      // maxProfiles
                    1,      // maxDevices
                    5,      // maxActiveTokens

                    false,  // dynamicQr
                    false,  // aliasPhone
                    false,  // ghostMode
                    false,  // autoDeleteQr
                    false,  // analyticsAccess
                    false,  // matchMemory
                    true,   // multiLanguageQr (on peut permettre même aux FREE)
                    false,  // customAvatar3D
                    false,  // exportToCrm

                    List.of(
                            "1 profil de contact",
                            "1 appareil actif",
                            "QR statique",
                            "5 partages actifs max"
                    )
            ),

            AccountType.PRO, new AccountPlanDto(
                    AccountType.PRO,
                    "PRO",
                    "Parfait pour les professionnels et créateurs.",
                    5,
                    3,
                    50,

                    true,   // dynamicQr
                    true,   // aliasPhone
                    true,   // ghostMode
                    true,   // autoDeleteQr
                    true,   // analyticsAccess
                    true,   // matchMemory
                    true,   // multiLanguageQr
                    true,   // customAvatar3D
                    true,   // exportToCrm

                    List.of(
                            "QR dynamique + expiration",
                            "Alias numéro (numéro masqué)",
                            "Ghost mode / QR secret",
                            "Match Propre (souvenir rencontre)",
                            "Analytics des scans",
                            "Export CRM (LinkedIn / HubSpot)"
                    )
            )
    );

    @Override
    public AccountPlanDto getPlan(AccountType type) {
        return PLANS.get(type);
    }

    @Override
    public List<AccountPlanDto> getAllPlans() {
        return PLANS.values().stream().toList();
    }
}
