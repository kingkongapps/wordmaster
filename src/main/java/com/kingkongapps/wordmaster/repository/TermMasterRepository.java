package com.kingkongapps.wordmaster.repository;

import com.kingkongapps.wordmaster.model.TermMaster;
import com.kingkongapps.wordmaster.model.WordMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TermMasterRepository extends JpaRepository<TermMaster, Long> {
    // 영문/한글로 검색 기능 (선택사항)
    List<TermMaster> findByTermEngContainingOrTermHangulContaining(String eng, String hangul);

    List<TermMaster> findAllByOrderByTermEngAsc();

    List<TermMaster> findAllByOrderByTermHangulAsc();
    List<TermMaster> findByDelYnOrderByTermHangulAsc(String delYn);
    List<TermMaster> findByTermHangulContainingOrderByTermHangul(String hangul);

    List<TermMaster> findByTermHangulAndDelYnOrderByTermHangulAsc(String hangul, String delYn);
    List<TermMaster> findByTermHangulContainingAndDelYnOrderByTermHangulAsc(String termHangul, String delYn);

    List<TermMaster> findByDelYnOrderByLastUpdateDesc(String delYn);

    List<TermMaster> findByTermEng(String column);

}