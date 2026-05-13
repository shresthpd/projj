package com.tekpay.platform.repository;

import com.tekpay.platform.model.Terminal;
import com.tekpay.platform.model.TerminalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TerminalRepository extends JpaRepository<Terminal, Long> {

    List<Terminal> findByStatus(TerminalStatus status);
}
