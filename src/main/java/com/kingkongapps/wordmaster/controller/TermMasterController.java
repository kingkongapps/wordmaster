package com.kingkongapps.wordmaster.controller;

import com.kingkongapps.wordmaster.model.TermMaster;
import com.kingkongapps.wordmaster.model.WordMaster;
import com.kingkongapps.wordmaster.repository.TermMasterRepository;
import com.kingkongapps.wordmaster.repository.WordMasterRepository;
import com.kingkongapps.wordmaster.util.DateUtil;
import com.kingkongapps.wordmaster.util.StringUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/terms")
@RequiredArgsConstructor
public class TermMasterController {

    private final TermMasterRepository termRepo;
    private final WordMasterRepository wordMasterRepo;

    // ✅ 전체 목록 조회 (삭제되지 않은 것만)
    @GetMapping
    public ResponseEntity<List<TermMaster>> getAllTerms() {
        return ResponseEntity.ok(termRepo.findByDelYnOrderByTermHangulAsc("N"));
    }

    // 검색..
    @GetMapping("/search")
    public List<Map<String,Object>> searchTerms(@RequestParam("delYn") String delYn, @RequestParam("query") String query) {
        List<TermMaster> terms;
        if( "Y".equals(delYn) ) {
            terms = termRepo.findByDelYnOrderByLastUpdateDesc(delYn);
        } else {
            terms = termRepo.findByTermHangulContainingAndDelYnOrderByTermHangulAsc(query, delYn);
        }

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
        return termsMap;
    }

    // 단어 검색...짧은 단어부터 매칭...
    @GetMapping("/words2")
    public String searchWords(@RequestParam("query") String query) {
        StringBuilder result = new StringBuilder();
        String remain = query;

        while (!remain.isEmpty()) {
            boolean found = false;

            // 남은 문자열에서 앞에서부터 1글자씩 늘려가며 검색 (짧은 단어 우선)
            for (int len = 1; len <= remain.length(); len++) {
                String sub = remain.substring(0, len);
                System.out.println("sub=" + sub + ", len=" + len);

                // DB에서 단어 검색
                List<WordMaster> foundWords = wordMasterRepo.findByHangul(sub);
                if (foundWords.size() > 0) {
                    // 찾은 단어를 결과에 추가
                    result.append(foundWords.get(0).getEngShort().toUpperCase()).append(" ");
                    // 찾은 단어를 잘라내고 나머지로 다시 검색
                    remain = remain.substring(len);
                    found = true;
                    break;
                }
            }

            // 어떤 단어도 못 찾은 경우 → 한 글자 제거하고 진행
            if (!found) {
                result.append("{NOT_FOUND} ");
                remain = remain.substring(1);
            }
        }

        return result.toString().trim().replaceAll(" ", "_");
    }

    // Greedy search .. 긴 문자열 부터 매칭...
    @GetMapping("/words")
    @ResponseBody
    public Map<String,String> searchWordsGreedy(@RequestParam("query") String query) {
        StringBuilder result = new StringBuilder();
        StringBuilder notFound = new StringBuilder();
        String remain = query;

        while (!remain.isEmpty()) {
            boolean found = false;

            // 남은 문자열에서 앞에서부터 길이를 줄여가며 검색
            for (int len = remain.length(); len > 0; len--) {
                String sub = remain.substring(0, len);
                System.out.println("sub=" + sub + ", len=" + len + ", found=" + found);

                List<WordMaster> foundWords = wordMasterRepo.findByHangul(sub);
                if (foundWords.size() > 0) {
                    // 찾은 단어를 결과에 추가
                    result.append(foundWords.get(0).getEngShort()).append(" ");
                    // 남은 문자열로 갱신
                    remain = remain.substring(len);
                    found = true;
                    notFound.append("#");
                    System.out.println("notFound=" + notFound);
                    break;
                }
            }

            // 못 찾은 글자가 있으면 {NOT_FOUND} 처리
            if (!found) {
                String nf = remain.substring(0, 1);
                notFound.append(nf);
                result.append("{NF} ");
                remain = remain.substring(1);
            }
            System.out.println("notFound=" + notFound);
        }

        System.out.println("못 찾은 글자: " + notFound.toString());
        String cleanedResult = result.toString().trim().replaceAll(" ", "_");

        // NF 계산하가...
        Map<String,String> resultMap = new HashMap<>();
        String termEngResult = "";
        String termNoWordLink = "";
        String noWord = "";
        String[] tmp = cleanedResult.split("_");
        boolean found = false;
        int nfCount = 0;
        for(int i=0; i<tmp.length; i++) {
            String token = tmp[i];
            if( "{NF}".equals(token)) {
                nfCount++;
                termEngResult += (found ? "_": "" ) + notFound.substring(i,i+1);
                noWord        += notFound.substring(i,i+1);
                found = false;
            } else {
                termEngResult  += (termEngResult.isEmpty() ? "" : "_") + token;
                //<a href="#" onclick="myFunction(); return false;">클릭해서 함수 실행</a>
                if( noWord.isEmpty() ) {
                    termNoWordLink += (termNoWordLink.isEmpty() ? "" : "_") + token;
                } else {
                    termNoWordLink += (termNoWordLink.isEmpty() ? "(" : "_(") + "<a href='#' onclick='sendToWord(`" + noWord + "`); return false;'>" + noWord + "</a>)" + (noWord.isEmpty() ? "" : "_") + token;
                }
                found = true;
                noWord = "";
            }
            System.out.println("token=" + token);
            System.out.println("termEngResult=" + termEngResult);
        }
        if( !noWord.isEmpty() ) {
            termNoWordLink += (termNoWordLink.isEmpty() ? "(" : "_(") + "<a href='#' onclick='sendToWord(`" + noWord + "`); return false;'>" + noWord + "</a>)";
        }

        resultMap.put("termEng", termEngResult);
        resultMap.put("termNoWordLink", termNoWordLink);
        resultMap.put("noWordFound", nfCount>0 ? "Y":"N");
        return resultMap;
    }

    // ✅ 단건 조회
    @GetMapping("/{id}")
    public ResponseEntity<TermMaster> getTerm(@PathVariable Long id) {
        return termRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ 등록
    @PostMapping
    public ResponseEntity<TermMaster> createTerm(@RequestBody TermMaster term) {
        term.setDelYn("N"); // 기본값 설정
        term.setTermEng(term.getTermEng().toLowerCase());
        term.setTermDataType(term.getTermDataType().toLowerCase());
        return ResponseEntity.ok(termRepo.save(term));
    }

    // ✅ 수정
    @PutMapping("/{id}")
    public ResponseEntity<TermMaster> updateTerm(@PathVariable Long id, @RequestBody TermMaster updated) {
        return termRepo.findById(id)
                .map(term -> {
                    term.setTermEng(updated.getTermEng().toUpperCase());
                    term.setTermHangul(updated.getTermHangul());
                    term.setTermDesc(updated.getTermDesc());
                    return ResponseEntity.ok(termRepo.save(term));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ 삭제 (논리 삭제)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTerm(@PathVariable Long id) {
        return termRepo.findById(id)
                .map(term -> {
                    term.setDelYn("Y");
                    termRepo.save(term);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @GetMapping("/comment")
    @ResponseBody
    public Map<String,String> searchTermHangul(@RequestParam("column") String column) {
        Map<String,String> resultMap = new HashMap<>();

        List<TermMaster> list = termRepo.findByTermEng(column);
        if( list.size()>0) {
            TermMaster term = list.get(0);
            resultMap.put("termHangul", term.getTermHangul());
        } else {
            resultMap.put("termHangul", "");
        }
        return resultMap;
    }

}