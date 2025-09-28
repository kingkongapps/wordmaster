package com.kingkongapps.wordmaster.controller;

import com.kingkongapps.wordmaster.model.WordMaster;
import com.kingkongapps.wordmaster.repository.WordMasterRepository;
import com.kingkongapps.wordmaster.util.DateUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/words")
@RequiredArgsConstructor
public class WordController {

    private final WordMasterRepository masterRepo;

    // 검색..
    @GetMapping("/search")
    public List<Map<String,Object>> searchWords(@RequestParam("delYn") String delYn, @RequestParam("query") String query) {
        List<WordMaster> words;
        if( "Y".equals(delYn) ) {
            words = masterRepo.findByDelYnOrderByLastUpdateDesc(delYn);
        } else {
            words = masterRepo.findByHangulContainingAndDelYnOrderByHangulAsc(query, delYn);
        }

        // null 체크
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
        return wordsMap;
    }

    @PostMapping("/master")
    public WordMaster createMaster(@RequestBody WordMaster master) {
        master.setDelYn("N");
//        master.setEng(master.getEng().toUpperCase());
        master = masterRepo.save(master);
        return master;
    }

    // ---------- Master 삭제 ----------
    @DeleteMapping("/master/{id}")
    public ResponseEntity<Void> deleteMaster(@PathVariable Long id) {
        return masterRepo.findById(id)
                .map(word -> {
                    word.setDelYn("Y");
                    masterRepo.save(word);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

}
