package com.kingkongapps.wordmaster.repository;

import com.kingkongapps.wordmaster.model.TermMaster;
import com.kingkongapps.wordmaster.model.WordMaster;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WordMasterRepository extends JpaRepository<WordMaster, Long> {
    List<WordMaster> findAllByOrderByHangulAsc();
    List<WordMaster> findByDelYnOrderByHangulAsc(String delYn);
    List<WordMaster> findByHangul(String hangul);
    List<WordMaster> findByHangulContainingAndDelYnOrderByHangulAsc(String hangul, String delYn);
    List<WordMaster> findByDelYnOrderByLastUpdateDesc(String delYn);
}

