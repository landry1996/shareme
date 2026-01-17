package net.landry.sharemebackend.user.service;

import net.landry.sharemebackend.user.domain.enums.AccountType;
import net.landry.sharemebackend.user.dto.AccountPlanDto;

import java.util.List;

public interface AccountPlanService {

    AccountPlanDto getPlan(AccountType type);

    List<AccountPlanDto> getAllPlans();
}
