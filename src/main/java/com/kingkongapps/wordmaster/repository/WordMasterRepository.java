package com.kingkongapps.wordmaster.repository;

import com.kingkongapps.wordmaster.model.WordMaster;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WordMasterRepository extends JpaRepository<WordMaster, Long> {
    List<WordMaster> findAllByOrderByHangulAsc();
}

