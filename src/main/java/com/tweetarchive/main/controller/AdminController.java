package com.tweetarchive.main.controller;

import com.tweetarchive.main.model.CustomUserDetails;
import com.tweetarchive.main.model.enums.Role;
import com.tweetarchive.main.service.AdminService;
import com.tweetarchive.main.service.CacheManagementService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;
    private final CacheManagementService cacheManagementService;

    @GetMapping
    public String dashboard(@RequestParam(required = false) String userQuery,
                            @RequestParam(required = false) String collectionQuery,
                            Model model) {
        model.addAttribute("users", adminService.findUsers(userQuery));
        model.addAttribute("collections", adminService.findCollections(collectionQuery));
        model.addAttribute("userQuery", userQuery);
        model.addAttribute("collectionQuery", collectionQuery);
        model.addAttribute("userCount", adminService.countUsers());
        model.addAttribute("collectionCount", adminService.countCollections());
        model.addAttribute("tweetCount", adminService.countTweets());
        model.addAttribute("roles", Role.values());
        return "admin";
    }

    @PostMapping("/users/{id}/role")
    public String updateRole(@PathVariable Long id, @RequestParam Role role,
                             @AuthenticationPrincipal CustomUserDetails currentUser,
                             RedirectAttributes redirect) {
        if (currentUser.getId().equals(id) && role != Role.ROLE_ADMIN) {
            redirect.addFlashAttribute("errorMessage", "No puedes quitarte tu propio rol de administrador.");
            return "redirect:/admin";
        }
        adminService.updateUserRole(id, role);
        redirect.addFlashAttribute("successMessage", "Rol actualizado.");
        return "redirect:/admin";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id,
                             @AuthenticationPrincipal CustomUserDetails currentUser,
                             RedirectAttributes redirect) {
        if (currentUser.getId().equals(id)) {
            redirect.addFlashAttribute("errorMessage", "No puedes eliminar tu propia cuenta desde aquí.");
            return "redirect:/admin";
        }
        adminService.deleteUser(id);
        redirect.addFlashAttribute("successMessage", "Usuario y sus colecciones eliminados.");
        return "redirect:/admin";
    }

    @PostMapping("/collections/{id}/visibility")
    public String updateVisibility(@PathVariable Long id, @RequestParam boolean isPublic,
                                   RedirectAttributes redirect) {
        adminService.updateCollectionVisibility(id, isPublic);
        redirect.addFlashAttribute("successMessage", "Visibilidad actualizada.");
        return "redirect:/admin";
    }

    @PostMapping("/collections/{id}/delete")
    public String deleteCollection(@PathVariable Long id, RedirectAttributes redirect) {
        adminService.deleteCollection(id);
        redirect.addFlashAttribute("successMessage", "Colección eliminada.");
        return "redirect:/admin";
    }
   @PostMapping("/cache/clear")
    public String clearTemplateCache(RedirectAttributes redirectAttributes) {
        cacheManagementService.clearTemplateCache();
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "La caché de plantillas Thymeleaf se ha limpiado correctamente."
        );
        return "redirect:/admin";
    }
}
