package com.studytour.controller;

import com.studytour.dto.Result;
import com.studytour.entity.SubAccount;
import com.studytour.entity.User;
import com.studytour.repository.SubAccountRepository;
import com.studytour.repository.UserRepository;
import com.studytour.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final SubAccountRepository subAccountRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.username:admin}")
    private String adminUsername;

    @Value("${admin.password:123456}")
    private String adminPassword;

    /** 微信小程序登录（openId + 注册信息） */
    @PostMapping("/wx-login")
    public Result<Map<String, Object>> wxLogin(@RequestBody Map<String, String> body) {
        String openId = body.get("openId");
        if (openId == null || openId.isBlank()) {
            return Result.error(400, "openId不能为空");
        }
        User user = userRepository.findByOpenId(openId).orElse(null);
        if (user == null) {
            return Result.error(404, "用户不存在，请先注册");
        }
        if (user.getStatus() == 0) {
            return Result.error(403, "账号待审核，请等待管理员审核");
        }
        if (user.getStatus() == 2) {
            return Result.error(403, "账号已被禁用");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        return Result.success(Map.of("token", token, "user", buildUserInfo(user)));
    }

    /** 注册 */
    @PostMapping("/register")
    public Result<String> register(@RequestBody Map<String, String> body) {
        String openId = body.get("openId");
        String phone = body.get("phone");
        if (userRepository.existsByOpenId(openId)) {
            return Result.error(400, "该微信账号已注册");
        }
        if (phone != null && !phone.isBlank() && userRepository.findByPhone(phone).isPresent()) {
            return Result.error(400, "该手机号已注册");
        }
        User user = new User();
        user.setOpenId(openId);
        user.setRealName(body.get("realName"));
        user.setDepartment(body.get("department"));
        user.setWorkNumber(body.get("workNumber"));
        user.setPhone(body.get("phone"));
        user.setEmail(body.get("email"));
        user.setPassword(passwordEncoder.encode(body.getOrDefault("password", UUID.randomUUID().toString())));
        user.setNickname(body.getOrDefault("nickname", body.getOrDefault("realName", "用户" + System.currentTimeMillis())));
        user.setMiniId("ST" + System.currentTimeMillis());
        user.setStatus(0);
        userRepository.save(user);
        return Result.success("注册成功，等待审核");
    }

    /** 小程序手机号+密码登录 */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String password = body.get("password");
        User user = userRepository.findByPhone(phone).orElse(null);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return Result.error(401, "手机号或密码错误");
        }
        if (user.getStatus() == 0) return Result.error(403, "账号待审核，请等待管理员审核");
        if (user.getStatus() == 2) return Result.error(403, "账号已被禁用");
        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        return Result.success(Map.of("token", token, "user", buildUserInfo(user)));
    }

    /** 后台管理员登录（固定账号） */
    @PostMapping("/admin-login")
    public Result<Map<String, Object>> adminLogin(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String password = body.get("password");
        if (!adminUsername.equals(phone) || !adminPassword.equals(password)) {
            return Result.error(401, "账号或密码错误");
        }
        String token = jwtUtil.generateToken(0L, "admin");
        return Result.success(Map.of("token", token, "user", Map.of(
                "id", 0,
                "nickname", "管理员",
                "avatar", "",
                "level", 1,
                "balance", 0.0,
                "role", "admin",
                "miniId", "ADMIN"
        )));
    }

    /** 子账号登录 */
    @PostMapping("/sub-account-login")
    public Result<Map<String, Object>> subAccountLogin(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        SubAccount sa = subAccountRepository.findByUsername(username).orElse(null);
        if (sa == null || sa.getStatus() != 1 || !passwordEncoder.matches(password, sa.getPassword())) {
            return Result.error(401, "账号或密码错误");
        }
        String token = jwtUtil.generateSubAccountToken(sa.getId(), sa.getPermissions());
        Map<String, Object> user = new HashMap<>();
        user.put("id", sa.getId());
        user.put("name", sa.getName() != null ? sa.getName() : "");
        user.put("role", "sub_admin");
        user.put("permissions", sa.getPermissions() != null ? sa.getPermissions() : "");
        return Result.success(Map.of("token", token, "user", user));
    }

    private Map<String, Object> buildUserInfo(User user) {
        return Map.of(
                "id", user.getId(),
                "nickname", user.getNickname() == null ? "" : user.getNickname(),
                "avatar", user.getAvatar() == null ? "" : user.getAvatar(),
                "level", user.getLevel(),
                "balance", user.getBalance(),
                "role", user.getRole(),
                "miniId", user.getMiniId() == null ? "" : user.getMiniId()
        );
    }
}
