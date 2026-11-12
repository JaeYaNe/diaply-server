package com.diaply.admin.controller;

import com.diaply.ai.dto.AiPersonaResponse;
import com.diaply.ai.dto.AiPromptTemplateResponse;
import com.diaply.ai.service.AiPersonaService;
import com.diaply.auth.service.LoginAttemptService;
import com.diaply.template.dto.VisualTemplateDto;
import com.diaply.template.service.VisualTemplateService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminPageController {

  private final AiPersonaService     aiPersonaService;
  private final VisualTemplateService visualTemplateService;
  private final LoginAttemptService  loginAttemptService;

  @Value("${admin.password}")
  private String adminPassword;

  @GetMapping
  public String index(HttpSession session, Model model) {
    if (!isLoggedIn(session)) return "redirect:/admin/login";
    List<AiPersonaResponse>         personas         = aiPersonaService.findAllPersonas();
    List<AiPromptTemplateResponse>  templates        = aiPersonaService.findAllTemplates();
    List<VisualTemplateDto>         visualTemplates  = visualTemplateService.findAll();
    model.addAttribute("personas",        personas);
    model.addAttribute("templates",       templates);
    model.addAttribute("visualTemplates", visualTemplates);
    return "admin/index";
  }

  @GetMapping("/login")
  public String loginPage(HttpSession session) {
    if (isLoggedIn(session)) return "redirect:/admin";
    return "admin/login";
  }

  @PostMapping("/login")
  public String login(@RequestParam String password, HttpSession session,
      HttpServletRequest request) {
    String key = "admin:" + request.getRemoteAddr();
    if (loginAttemptService.isBlocked(key)) {
      return "redirect:/admin/login?error=1";
    }
    if (MessageDigest.isEqual(adminPassword.getBytes(StandardCharsets.UTF_8),
        password.getBytes(StandardCharsets.UTF_8))) {
      loginAttemptService.reset(key);
      session.setAttribute("adminLoggedIn", true);
      session.setMaxInactiveInterval(60 * 60 * 4); // 4시간
      return "redirect:/admin";
    }
    loginAttemptService.recordFailure(key);
    return "redirect:/admin/login?error=1";
  }

  @GetMapping("/logout")
  public String logout(HttpSession session) {
    session.invalidate();
    return "redirect:/admin/login";
  }

  private boolean isLoggedIn(HttpSession session) {
    return Boolean.TRUE.equals(session.getAttribute("adminLoggedIn"));
  }
}
