package com.example.projectjavawed.controller;

import com.example.projectjavawed.model.entity.Equipment;
import com.example.projectjavawed.model.enums.EquipmentStatus;
import com.example.projectjavawed.repository.EquipmentRepository;
import com.example.projectjavawed.web.dto.EquipmentForm;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/admin/equipments")
@PreAuthorize("hasRole('ADMIN')")
public class AdminEquipmentController {

    private final EquipmentRepository equipmentRepository;

    public AdminEquipmentController(EquipmentRepository equipmentRepository) {
        this.equipmentRepository = equipmentRepository;
    }

    @GetMapping
    public String list(@RequestParam(name = "q", required = false) String q, Model model) {
        var items = (q == null || q.isBlank())
                ? equipmentRepository.findAll()
                : equipmentRepository.findByNameContainingIgnoreCase(q.trim());
        model.addAttribute("items", items);
        model.addAttribute("q", q == null ? "" : q);
        return "admin/equipments/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        EquipmentForm form = new EquipmentForm();
        form.setStatus(EquipmentStatus.active.name());
        form.setQuantity(0);
        model.addAttribute("form", form);
        return "admin/equipments/form";
    }

    @PostMapping("/new")
    public String createSubmit(
            @Valid @ModelAttribute("form") EquipmentForm form,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) return "admin/equipments/form";
        Equipment e = new Equipment();
        applyForm(e, form);
        equipmentRepository.save(e);
        return "redirect:/admin/equipments?created";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Equipment e = equipmentRepository.findById(id).orElseThrow();
        EquipmentForm form = toForm(e);
        model.addAttribute("id", id);
        model.addAttribute("form", form);
        return "admin/equipments/form";
    }

    @PostMapping("/{id}/edit")
    public String editSubmit(
            @PathVariable Long id,
            @Valid @ModelAttribute("form") EquipmentForm form,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("id", id);
            return "admin/equipments/form";
        }
        Equipment e = equipmentRepository.findById(id).orElseThrow();
        applyForm(e, form);
        equipmentRepository.save(e);
        return "redirect:/admin/equipments?updated";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        equipmentRepository.deleteById(id);
        return "redirect:/admin/equipments?deleted";
    }

    private EquipmentForm toForm(Equipment e) {
        EquipmentForm f = new EquipmentForm();
        f.setName(e.getName());
        f.setQuantity(Optional.ofNullable(e.getQuantity()).orElse(0));
        f.setDescription(e.getDescription());
        f.setStatus(e.getStatus() == null ? EquipmentStatus.active.name() : e.getStatus().name());
        return f;
    }

    private void applyForm(Equipment e, EquipmentForm form) {
        e.setName(form.getName());
        e.setQuantity(form.getQuantity());
        e.setDescription(form.getDescription());
        e.setStatus(EquipmentStatus.valueOf(form.getStatus()));
    }
}

