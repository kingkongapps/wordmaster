package com.kingkongapps.wordmaster.controller;

import com.kingkongapps.wordmaster.model.TermMaster;
import com.kingkongapps.wordmaster.model.WordMaster;
import com.kingkongapps.wordmaster.repository.TermMasterRepository;
import com.kingkongapps.wordmaster.repository.WordMasterRepository;
import com.kingkongapps.wordmaster.util.DateUtil;
import com.kingkongapps.wordmaster.util.StringUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequiredArgsConstructor
public class WordPageController {

    private final WordMasterRepository masterRepo;
    private final TermMasterRepository termRepo;

    // 목록 조회
    @GetMapping(value = "/meta")
    public String mainPage(Model model) {
        return "main"; // ✅ 메인 레이아웃만 반환
    }

    @GetMapping(value = "/words/word-list")
    public String wordListPage(Model model) {
        List<WordMaster> words = masterRepo.findByDelYnOrderByHangulAsc("N"); // 한글명 기준 오름차순

        words.removeIf(Objects::isNull); // 혹시 null 객체가 들어 있다면 제거

        List<Map<String,Object>> wordsMap = new ArrayList<>();
        words.forEach(w -> {
            Map<String,Object> map = new HashMap<>();
            map.put("id",          w.getId());
            map.put("hangul",      w.getHangul());
            map.put("eng",         w.getEng());
            map.put("engShort",    w.getEngShort());
            map.put("delYn",       w.getDelYn());
            map.put("firstUpdate", DateUtil.getFirstUpdateFormatted(w.getFirstUpdate()));
            map.put("lastUpdate" , DateUtil.getLastUpdateFormatted(w.getLastUpdate()));
            wordsMap.add(map);
        });

        model.addAttribute("words", wordsMap);

        return "dict/word-list";
    }

    @GetMapping(value = "/terms/term-list")
    public String termListPage(Model model) {
        List<TermMaster> terms = termRepo.findByDelYnOrderByTermHangulAsc("N");

        // null 체크
        terms.removeIf(Objects::isNull); // 혹시 null 객체가 들어 있다면 제거
        List<Map<String,Object>> termsMap = new ArrayList<>();
        terms.forEach(t -> {
            Map<String,Object> map = new HashMap<>();
            map.put("id",           t.getId());
            map.put("termHangul",   t.getTermHangul());
            map.put("termEng",      t.getTermEng());
            map.put("delYn",        t.getDelYn());
            map.put("termCamel",    StringUtil.toCamelCase(t.getTermEng()));
            map.put("termSnake",    StringUtil.toSnakeCase(t.getTermEng()));
            map.put("termDataType", t.getTermDataType());
            map.put("firstUpdate",  DateUtil.getFirstUpdateFormatted(t.getFirstUpdate()));
            map.put("lastUpdate" ,  DateUtil.getLastUpdateFormatted(t.getLastUpdate()));
            termsMap.add(map);
        });

        model.addAttribute("terms", termsMap);

        return "dict/term-list"; // ✅ 메인 레이아웃만 반환
    }
}
