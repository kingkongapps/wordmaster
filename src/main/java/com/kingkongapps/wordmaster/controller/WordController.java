package com.kingkongapps.wordmaster.controller;

import com.kingkongapps.wordmaster.model.TermMaster;
import com.kingkongapps.wordmaster.model.WordDetail;
import com.kingkongapps.wordmaster.model.WordMaster;
import com.kingkongapps.wordmaster.repository.TermMasterRepository;
import com.kingkongapps.wordmaster.repository.WordDetailRepository;
import com.kingkongapps.wordmaster.repository.WordMasterRepository;
import com.kingkongapps.wordmaster.util.StringConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/meta")
@RequiredArgsConstructor
public class WordController {

    private final WordMasterRepository masterRepo;
    private final WordDetailRepository detailRepo;
    private final TermMasterRepository termRepo;
    // 목록 조회
//    @GetMapping
//    public String list(Model model) {
//        List<WordMaster> masters = masterRepo.findAllByOrderByHangulAsc(); // 한글명 기준 오름차순
//
//        // null 체크
//        masters.removeIf(Objects::isNull); // 혹시 null 객체가 들어 있다면 제거
//        // details null이면 빈 리스트로 초기화
//        masters.forEach(m -> {
//            if (m.getDetails() == null) m.setDetails(new ArrayList<>());
//        });
//        model.addAttribute("masters", masters);
//        return "word/list";
//    }

//    @GetMapping
//    public String dictionaryPage(Model model) {
//        List<WordMaster> masters = masterRepo.findAllByOrderByHangulAsc(); // 한글명 기준 오름차순
//
//        // null 체크
//        masters.removeIf(Objects::isNull); // 혹시 null 객체가 들어 있다면 제거
//        // details null이면 빈 리스트로 초기화
//        masters.forEach(m -> {
//            if (m.getDetails() == null) m.setDetails(new ArrayList<>());
//        });
//        model.addAttribute("masters", masters);
//        return "layout/dict-layout"; // ✅ 메인 레이아웃만 반환
//    }

    @GetMapping
    public String mainPage(Model model) {
        return "main"; // ✅ 메인 레이아웃만 반환
    }
    @GetMapping(value = "/word-list")
    public String wordListPage(Model model) {
        List<WordMaster> masters = masterRepo.findAllByOrderByHangulAsc(); // 한글명 기준 오름차순

        // null 체크
        masters.removeIf(Objects::isNull); // 혹시 null 객체가 들어 있다면 제거
        // details null이면 빈 리스트로 초기화
        masters.forEach(m -> {
            if (m.getDetails() == null) m.setDetails(new ArrayList<>());
        });
        model.addAttribute("masters", masters);

        return "dict/word-list";
    }
    @GetMapping(value = "/term-list")
    public String termListPage(Model model) {
        List<TermMaster> terms = termRepo.findAllByOrderByTermHangulAsc();

        // null 체크
        terms.removeIf(Objects::isNull); // 혹시 null 객체가 들어 있다면 제거
        List<Map<String,String>> termsMap = new ArrayList<>();
        terms.forEach(t -> {
            Map<String,String> map = new HashMap<>();
            map.put("termHangul", t.getTermHangul());
            map.put("termEng",    t.getTermEng());
            map.put("termCamel", StringConverter.toCamelCase(t.getTermEng()));
            map.put("termSnake", StringConverter.toSnakeCase(t.getTermEng()));
            termsMap.add(map);
        });

        model.addAttribute("terms", termsMap);

        return "dict/term-list"; // ✅ 메인 레이아웃만 반환
    }


    @PostMapping("/master")
    @ResponseBody
    public WordMaster addMaster(@RequestBody WordMaster master) {
        master.setEng(master.getEng().toUpperCase());
        master = masterRepo.save(master);
        return master;
    }

    // ---------- Master 삭제 ----------
    @DeleteMapping("/master/{id}")
    public ResponseEntity<Void> deleteMaster(@PathVariable Long id) {
        // 1️⃣ 먼저 관련 Detail 삭제
        masterRepo.deleteById(id);

        return ResponseEntity.ok().build();
    }

    // 상세 + detail 추가
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        WordMaster master = masterRepo.findById(id).orElseThrow();
        model.addAttribute("master", master);
        model.addAttribute("detail", new WordDetail());
        return "word/detail";
    }

    @PostMapping("/{id}/details")
    @ResponseBody
    public WordDetail addDetail(@PathVariable Long id, @RequestBody WordDetail detail) {
        WordMaster master = masterRepo.findById(id).orElseThrow();
        WordDetail newDetail = new WordDetail();
        newDetail.setHangul(master.getHangul());
        newDetail.setEngShort(detail.getEngShort().toUpperCase());

        System.out.println("newDetail.toString=" + newDetail.toString());

        master.addDetail(newDetail);
        masterRepo.save(master);
        return newDetail;
    }

    // =========================
    // Detail 수정 처리
    // =========================
    @PostMapping("/detail/{detailId}/update")
    public String updateDetail(@PathVariable Long detailId,
                               @RequestParam String engShort) {
        WordDetail detail = detailRepo.findById(detailId)
                .orElseThrow(() -> new IllegalArgumentException("Detail not found: " + detailId));

        detail.setEngShort(engShort.toUpperCase());
        detailRepo.save(detail); // 저장

        // 수정한 Detail의 master id로 redirect
        Long masterId = detail.getMaster().getId();
        return "redirect:/meta";
    }

    @PostMapping("/detail/{id}/delete")
    @ResponseBody
    public ResponseEntity<String> deleteDetail(@PathVariable Long id) {
        WordDetail detail = detailRepo.findById(id).orElse(null);
        if (detail == null) {
            return ResponseEntity.notFound().build();
        }

        WordMaster master = detail.getMaster();
        master.getDetails().remove(detail); // 양방향 연관관계 제거
        detailRepo.delete(detail);          // 실제 DB 삭제

        return ResponseEntity.ok("삭제 성공");
    }

}
