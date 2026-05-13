package com.tekpay.platform;

import com.tekpay.platform.controller.TerminalController;
import com.tekpay.platform.model.Terminal;
import com.tekpay.platform.model.TerminalStatus;
import com.tekpay.platform.service.OrderService;
import com.tekpay.platform.service.ProductService;
import com.tekpay.platform.service.TerminalService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TerminalController.class)
class TerminalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TerminalService terminalService;

    @MockBean
    private ProductService productService;

    @MockBean
    private OrderService orderService;

    @Test
    void listTerminalsReturnsActiveTerminals() throws Exception {
        Terminal terminal = new Terminal();
        terminal.setId(1L);
        terminal.setName("Front Desk Terminal 1");
        terminal.setStatus(TerminalStatus.ACTIVE);

        Mockito.when(terminalService.getActiveTerminals())
                .thenReturn(Collections.singletonList(terminal));

        mockMvc.perform(get("/api/terminals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Front Desk Terminal 1"));
    }
}
