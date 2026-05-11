package com.example.projectjavawed.controller;

import com.example.projectjavawed.model.entity.AcademicEvaluation;
import com.example.projectjavawed.model.entity.BorrowingDetail;
import com.example.projectjavawed.model.entity.BorrowingRecord;
import com.example.projectjavawed.model.entity.Equipment;
import com.example.projectjavawed.model.entity.MentoringSession;
import com.example.projectjavawed.model.entity.User;
import com.example.projectjavawed.model.enums.BorrowingStatus;
import com.example.projectjavawed.model.enums.MentoringSessionStatus;
import com.example.projectjavawed.repository.AcademicEvaluationRepository;
import com.example.projectjavawed.repository.BorrowingRecordRepository;
import com.example.projectjavawed.repository.EquipmentRepository;
import com.example.projectjavawed.repository.MentoringSessionRepository;
import com.example.projectjavawed.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.example.projectjavawed.web.dto.LecturerEquipmentForm;
import com.example.projectjavawed.web.dto.LecturerEvaluationForm;

@Controller
@RequestMapping("/lecturer")
@PreAuthorize("hasRole('LECTURER')")
public class LecturerSessionsController {

    private final UserRepository userRepository;
    private final MentoringSessionRepository mentoringSessionRepository;
    private final AcademicEvaluationRepository academicEvaluationRepository;
    private final BorrowingRecordRepository borrowingRecordRepository;
    private final EquipmentRepository equipmentRepository;

    public LecturerSessionsController(
            UserRepository userRepository,
            MentoringSessionRepository mentoringSessionRepository,
            AcademicEvaluationRepository academicEvaluationRepository,
            BorrowingRecordRepository borrowingRecordRepository,
            EquipmentRepository equipmentRepository
    ) {
        this.userRepository = userRepository;
        this.mentoringSessionRepository = mentoringSessionRepository;
        this.academicEvaluationRepository = academicEvaluationRepository;
        this.borrowingRecordRepository = borrowingRecordRepository;
        this.equipmentRepository = equipmentRepository;
    }

    @GetMapping("/sessions")
    public String list(Authentication authentication, Model model) {
        User lecturer = userRepository.findByUsername(authentication.getName()).orElseThrow();
        var sessions = mentoringSessionRepository.findByLecturer(lecturer);
        sessions.sort(Comparator.comparing(MentoringSession::getSessionTime).reversed());
        model.addAttribute("sessions", sessions);
        return "lecturer/sessions/list";
    }

    // CORE-06: tiếp nhận ca "Chờ xác nhận"
    @PostMapping("/sessions/{id}/accept")
    public String accept(Authentication authentication, @PathVariable Long id) {
        User lecturer = userRepository.findByUsername(authentication.getName()).orElseThrow();
        MentoringSession s = mentoringSessionRepository.findById(id).orElseThrow();
        if (!s.getLecturer().getId().equals(lecturer.getId())) return "redirect:/error/403";
        if (s.getStatus() == MentoringSessionStatus.pending) {
            s.setStatus(MentoringSessionStatus.confirmed);
            mentoringSessionRepository.save(s);
        }
        return "redirect:/lecturer/sessions";
    }

    @GetMapping("/sessions/{id}/complete")
    public String completeForm(Authentication authentication, @PathVariable Long id, Model model) {
        User lecturer = userRepository.findByUsername(authentication.getName()).orElseThrow();
        MentoringSession s = mentoringSessionRepository.findById(id).orElseThrow();
        if (!s.getLecturer().getId().equals(lecturer.getId())) return "redirect:/error/403";
        if (s.getStatus() == MentoringSessionStatus.cancelled) return "redirect:/lecturer/sessions";

        model.addAttribute("mentoringSession", s);
        model.addAttribute("equipments", equipmentRepository.findAll());

        LecturerEvaluationForm evaluationForm = new LecturerEvaluationForm();
        academicEvaluationRepository.findBySession(s).ifPresent(ev -> {
            evaluationForm.setRating(ev.getRating());
            evaluationForm.setEvaluation(ev.getEvaluation());
            evaluationForm.setLecturerComment(ev.getLecturerComment());
        });

        LecturerEquipmentForm equipmentForm = new LecturerEquipmentForm();
        borrowingRecordRepository.findBySession(s).ifPresent(br -> {
            if (br.getDetails() == null || br.getDetails().isEmpty()) return;
            List<BorrowingDetail> det = br.getDetails().stream()
                    .sorted(Comparator.comparing(BorrowingDetail::getId, Comparator.nullsLast(Long::compareTo)))
                    .toList();
            if (det.size() >= 1) {
                equipmentForm.setEquipment1Id(det.get(0).getEquipment().getId());
                equipmentForm.setEquipment1Qty(det.get(0).getQuantity());
            }
            if (det.size() >= 2) {
                equipmentForm.setEquipment2Id(det.get(1).getEquipment().getId());
                equipmentForm.setEquipment2Qty(det.get(1).getQuantity());
            }
            if (det.size() >= 3) {
                equipmentForm.setEquipment3Id(det.get(2).getEquipment().getId());
                equipmentForm.setEquipment3Qty(det.get(2).getQuantity());
            }
        });

        model.addAttribute("evaluationForm", evaluationForm);
        model.addAttribute("equipmentForm", equipmentForm);
        return "lecturer/sessions/complete";
    }

    // CORE-06: Lưu đánh giá (riêng)
    @PostMapping("/sessions/complete/evaluation")
    @org.springframework.transaction.annotation.Transactional
    public String saveEvaluation(
            Authentication authentication,
            @RequestParam("sessionId") Long sessionId,
            @Valid @ModelAttribute("evaluationForm") LecturerEvaluationForm form,
            BindingResult bindingResult,
            Model model
    ) {
        User lecturer = userRepository.findByUsername(authentication.getName()).orElseThrow();
        MentoringSession s = mentoringSessionRepository.findById(sessionId).orElseThrow();
        if (!s.getLecturer().getId().equals(lecturer.getId())) return "redirect:/error/403";
        if (s.getStatus() == MentoringSessionStatus.cancelled) return "redirect:/lecturer/sessions";

        if (bindingResult.hasErrors()) {
            model.addAttribute("mentoringSession", s);
            model.addAttribute("equipments", equipmentRepository.findAll());
            model.addAttribute("evaluationForm", form);
            model.addAttribute("equipmentForm", new LecturerEquipmentForm());
            return "lecturer/sessions/complete";
        }

        // evaluation (upsert)
        AcademicEvaluation eval = academicEvaluationRepository.findBySession(s).orElseGet(AcademicEvaluation::new);
        eval.setSession(s);
        eval.setLecturer(lecturer);
        eval.setStudent(s.getStudent());
        eval.setRating(form.getRating());
        eval.setEvaluation(form.getEvaluation());
        eval.setLecturerComment(form.getLecturerComment());
        academicEvaluationRepository.save(eval);

        s.setStatus(MentoringSessionStatus.completed);
        mentoringSessionRepository.save(s);

        // Auto-return equipments (nếu đã xuất kho) khi hoàn tất ca
        borrowingRecordRepository.findBySession(s).ifPresent(record -> {
            if (record.getStatus() != BorrowingStatus.dispatched) return;
            if (record.getDetails() == null || record.getDetails().isEmpty()) {
                record.setStatus(BorrowingStatus.returned);
                borrowingRecordRepository.save(record);
                return;
            }
            for (BorrowingDetail d : record.getDetails()) {
                if (d == null || d.getEquipment() == null || d.getEquipment().getId() == null) continue;
                int qty = d.getQuantity() == null ? 0 : d.getQuantity();
                if (qty <= 0) continue;
                Equipment e = equipmentRepository.findById(d.getEquipment().getId()).orElseThrow();
                int current = e.getQuantity() == null ? 0 : e.getQuantity();
                e.setQuantity(current + qty);
                equipmentRepository.save(e);
            }
            record.setStatus(BorrowingStatus.returned);
            borrowingRecordRepository.save(record);
        });

        return "redirect:/lecturer/sessions/" + sessionId + "/complete?evalSaved";
    }

    // CORE-06: Lưu thiết bị (riêng)
    @PostMapping("/sessions/complete/equipments")
    @org.springframework.transaction.annotation.Transactional
    public String saveEquipments(
            Authentication authentication,
            @RequestParam("sessionId") Long sessionId,
            @ModelAttribute("equipmentForm") LecturerEquipmentForm form,
            BindingResult bindingResult,
            Model model
    ) {
        User lecturer = userRepository.findByUsername(authentication.getName()).orElseThrow();
        MentoringSession s = mentoringSessionRepository.findById(sessionId).orElseThrow();
        if (!s.getLecturer().getId().equals(lecturer.getId())) return "redirect:/error/403";
        if (s.getStatus() == MentoringSessionStatus.cancelled) return "redirect:/lecturer/sessions";

        validateEquipmentLine(bindingResult, form.getEquipment1Id(), form.getEquipment1Qty(), "equipment1Id", "equipment1Qty", 1);
        validateEquipmentLine(bindingResult, form.getEquipment2Id(), form.getEquipment2Qty(), "equipment2Id", "equipment2Qty", 2);
        validateEquipmentLine(bindingResult, form.getEquipment3Id(), form.getEquipment3Qty(), "equipment3Id", "equipment3Qty", 3);

        if (bindingResult.hasErrors()) {
            model.addAttribute("mentoringSession", s);
            model.addAttribute("equipments", equipmentRepository.findAll());
            model.addAttribute("equipmentForm", form);
            LecturerEvaluationForm evaluationForm = new LecturerEvaluationForm();
            academicEvaluationRepository.findBySession(s).ifPresent(ev -> {
                evaluationForm.setRating(ev.getRating());
                evaluationForm.setEvaluation(ev.getEvaluation());
                evaluationForm.setLecturerComment(ev.getLecturerComment());
            });
            model.addAttribute("evaluationForm", evaluationForm);
            return "lecturer/sessions/complete";
        }

        // borrowing record (upsert) — mutate collection in-place so orphanRemoval/cascade work reliably
        BorrowingRecord record = borrowingRecordRepository.findBySession(s).orElseGet(BorrowingRecord::new);
        record.setSession(s);
        record.setStudent(s.getStudent());
        record.setStatus(BorrowingStatus.pending_dispatch);

        List<BorrowingDetail> newDetails = new ArrayList<>();
        addDetail(newDetails, record, form.getEquipment1Id(), form.getEquipment1Qty());
        addDetail(newDetails, record, form.getEquipment2Id(), form.getEquipment2Qty());
        addDetail(newDetails, record, form.getEquipment3Id(), form.getEquipment3Qty());

        if (record.getDetails() == null) {
            record.setDetails(new ArrayList<>());
        } else {
            record.getDetails().clear();
        }
        for (BorrowingDetail d : newDetails) {
            d.setBorrowingRecord(record);
            record.getDetails().add(d);
        }

        borrowingRecordRepository.save(record);
        return "redirect:/lecturer/sessions/" + sessionId + "/complete?equipSaved";
    }

    private void addDetail(List<BorrowingDetail> details, BorrowingRecord record, Long equipmentId, Integer qty) {
        if (equipmentId == null) return;
        if (qty == null || qty < 1) return;
        Equipment eq = equipmentRepository.findById(equipmentId).orElseThrow();
        BorrowingDetail d = new BorrowingDetail();
        d.setBorrowingRecord(record);
        d.setEquipment(eq);
        d.setQuantity(qty);
        details.add(d);
    }

    private void validateEquipmentLine(
            BindingResult br,
            Long equipmentId,
            Integer qty,
            String equipmentIdField,
            String qtyField,
            int index
    ) {
        if (equipmentId == null && qty == null) return;
        if (equipmentId == null) {
            br.rejectValue(equipmentIdField, "equipment.required", "Vui lòng chọn thiết bị " + index);
            return;
        }
        if (qty == null || qty < 1) {
            br.rejectValue(qtyField, "qty.invalid", "Vui lòng nhập số lượng thiết bị " + index + " (>= 1)");
        }
    }
}

