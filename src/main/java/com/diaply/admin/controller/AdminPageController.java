package com.diaply.admin.controller;

import com.diaply.ai.dto.AiPersonaResponse;
import com.diaply.ai.dto.AiPromptTemplateResponse;
import com.diaply.ai.service.AiPersonaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminPageController {

  private final AiPersonaService aiPersonaService;

  @Value("${admin.password:reday-admin-2026}")
  private String adminPassword;

  @GetMapping
  public String index(HttpSession session, Model model) {
    if (!isLoggedIn(session)) return "redirect:/admin/login";
    List<AiPersonaResponse>         personas  = aiPersonaService.findAllPersonas();
    List<AiPromptTemplateResponse>  templates = aiPersonaService.findAllTemplates();
    model.addAttribute("personas",  personas);
    model.addAttribute("templates", templates);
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
    if (adminPassword.equals(password)) {
      session.setAttribute("adminLoggedIn", true);
      session.setMaxInactiveInterval(60 * 60 * 4); // 4시간
      return "redirect:/admin";
    }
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
