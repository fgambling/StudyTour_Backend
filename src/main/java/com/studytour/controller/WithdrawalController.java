package com.studytour.controller;

import com.studytour.dto.Result;
import com.studytour.entity.User;
import com.studytour.entity.Withdrawal;
import com.studytour.repository.UserRepository;
import com.studytour.repository.WithdrawalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/withdrawals")
@RequiredArgsConstructor
public class WithdrawalController {

    private final WithdrawalRepository withdrawalRepository;
    private final UserRepository userRepository;

    @PostMapping("/apply")
    public Result<String> apply(@RequestBody Map<String, Object> body, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        if (amount.compareTo(BigDecimal.ZERO) <= 0) return Result.error(400, "金额必须大于0");
        if (user.getBalance().compareTo(amount) < 0) return Result.error(400, "余额不足");

        user.setBalance(user.getBalance().subtract(amount));
        userRepository.save(user);

        Withdrawal w = new Withdrawal();
        w.setUser(user);
        w.setAmount(amount);
        withdrawalRepository.save(w);
        return Result.success("提现申请已提交");
    }

    @GetMapping("/my")
    public Result<Page<Withdrawal>> my(Authentication auth,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();
        return Result.success(withdrawalRepository.findByUserOrderByCreatedAtDesc(user, PageRequest.of(page, size)));
    }
}
