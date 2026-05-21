package com.qizhi.pwt.approval;

import com.qizhi.pwt.approval.model.Approval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApprovalRepository extends JpaRepository<Approval, Long> {

    List<Approval> findByTimeEntryIdOrderByCreatedAtAsc(Long timeEntryId);

    Optional<Approval> findTopByTimeEntryIdAndActionOrderByCreatedAtDesc(Long timeEntryId, String action);

    long countByAction(String action);
}
