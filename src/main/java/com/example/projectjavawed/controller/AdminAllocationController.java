package com.example.projectjavawed.controller;

import com.example.projectjavawed.model.entity.BorrowingDetail;
import com.example.projectjavawed.model.entity.BorrowingRecord;
import com.example.projectjavawed.model.entity.Equipment;
import com.example.projectjavawed.model.enums.BorrowingStatus;
import com.example.projectjavawed.repository.BorrowingRecordRepository;
import com.example.projectjavawed.repository.EquipmentRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/allocations")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAllocationController {

    private final BorrowingRecordRepository borrowingRecordRepository;
    private final EquipmentRepository equipmentRepository;

    public AdminAllocationController(
            BorrowingRecordRepository borrowingRecordRepository,
            EquipmentRepository equipmentRepository
    ) {
        this.borrowingRecordRepository = borrowingRecordRepository;
        this.equipmentRepository = equipmentRepository;
    }

    @GetMapping
    public String list(Model model) {
        List<BorrowingRecord> pending = new ArrayList<>(
                borrowingRecordRepository.findByStatusOrderByCreatedAtDesc(BorrowingStatus.pending_dispatch));
        // Support records created before status rename.
        pending.addAll(borrowingRecordRepository.findByStatusOrderByCreatedAtDesc(BorrowingStatus.approved));
        pending.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
        model.addAttribute("pendingRecords", pending);
        model.addAttribute("dispatchedRecords",
                borrowingRecordRepository.findByStatusOrderByCreatedAtDesc(BorrowingStatus.dispatched));
        return "admin/allocations/list";
    }

    @PostMapping("/{id}/dispatch")
    @org.springframework.transaction.annotation.Transactional
    public String dispatch(@PathVariable Long id) {
        BorrowingRecord record = borrowingRecordRepository.findById(id).orElseThrow();
        if (record.getStatus() != BorrowingStatus.pending_dispatch && record.getStatus() != BorrowingStatus.approved) {
            return "redirect:/admin/allocations?updated";
        }

        List<String> shortages = new ArrayList<>();
        List<Equipment> touched = new ArrayList<>();
        for (BorrowingDetail d : record.getDetails()) {
            Equipment e = equipmentRepository.findById(d.getEquipment().getId()).orElseThrow();
            int stock = e.getQuantity() == null ? 0 : e.getQuantity();
            if (stock < d.getQuantity()) {
                shortages.add(e.getName() + " (cần " + d.getQuantity() + ", còn " + stock + ")");
            }
            touched.add(e);
        }

        if (!shortages.isEmpty()) {
            return "redirect:/admin/allocations?stockError";
        }

        for (int i = 0; i < record.getDetails().size(); i++) {
            BorrowingDetail d = record.getDetails().get(i);
            Equipment e = touched.get(i);
            e.setQuantity(e.getQuantity() - d.getQuantity());
            equipmentRepository.save(e);
        }

        record.setStatus(BorrowingStatus.dispatched);
        borrowingRecordRepository.save(record);
        return "redirect:/admin/allocations?dispatched";
    }
}

