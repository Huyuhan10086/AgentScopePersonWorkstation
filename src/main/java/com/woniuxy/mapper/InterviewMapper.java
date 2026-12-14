package com.woniuxy.mapper;

import com.woniuxy.entity.InterviewPO;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface InterviewMapper extends JpaRepository<InterviewPO, String> {
    List<InterviewPO> findAllByCreatorOrderByCreateTimeDescIdDesc(Long creator);


    List<InterviewPO> findAllByCreatorAndInterviewTypeContaining(Long creator, String keyword, Pageable pageable);


    long countByCreatorAndInterviewTypeContaining(Long creator, String keyword);


    Optional<InterviewPO> findOneByIdAndCreator(String id, Long creator);
}
