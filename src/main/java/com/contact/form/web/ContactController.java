package com.contact.form.web;

import com.contact.form.service.ContactSubmissionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContactController {

    private final ContactSubmissionService submissionService;

    public ContactController(ContactSubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/contact";
    }

    @GetMapping("/contact")
    public String showForm(Model model) {
        if (!model.containsAttribute("contactForm")) {
            model.addAttribute("contactForm", new ContactFormRequest("", "", "", ""));
        }

        return "contact";
    }

    @PostMapping("/contact")
    public String submit(
        @Valid @ModelAttribute("contactForm") ContactFormRequest contactForm,
        BindingResult bindingResult,
        RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "contact";
        }

        submissionService.submit(contactForm);
        redirectAttributes.addFlashAttribute("successMessage", "Thanks! Your message has been sent.");
        return "redirect:/contact";
    }
}
