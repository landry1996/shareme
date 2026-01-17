package net.landry.sharemebackend.user.controller;

import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.user.domain.enums.AccountType;
import net.landry.sharemebackend.user.dto.AccountPlanDto;
import net.landry.sharemebackend.user.service.AccountPlanService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/account/plans")
@RequiredArgsConstructor
public class AccountPlanController {

    private final AccountPlanService accountPlanService;

    @GetMapping
    public List<AccountPlanDto> getAllPlans() {
        return accountPlanService.getAllPlans();
    }

    @GetMapping("/{type}")
    public AccountPlanDto getPlan(@PathVariable AccountType type) {
        return accountPlanService.getPlan(type);
    }
}
