package com.tekpay.platform.service;

import com.tekpay.platform.model.Terminal;
import com.tekpay.platform.model.TerminalStatus;
import com.tekpay.platform.repository.TerminalRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TerminalService {

    private final TerminalRepository terminalRepository;

    public TerminalService(TerminalRepository terminalRepository) {
        this.terminalRepository = terminalRepository;
    }

    public List<Terminal> getActiveTerminals() {
        return terminalRepository.findByStatus(TerminalStatus.ACTIVE);
    }
}
