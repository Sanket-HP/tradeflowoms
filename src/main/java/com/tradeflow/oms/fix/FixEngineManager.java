package com.tradeflow.oms.fix;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import quickfix.*;

import java.io.InputStream;

@Component
@RequiredArgsConstructor
@Slf4j
public class FixEngineManager {

    @Value("${quickfix.initiator.config-path}")
    private String initiatorConfigPath;

    @Value("${quickfix.acceptor.config-path}")
    private String acceptorConfigPath;

    @Value("${quickfix.enabled:true}")
    private boolean enabled;

    private final OmsInitiatorApp omsInitiatorApp;
    private final ExchangeAcceptorApp exchangeAcceptorApp;

    private SocketInitiator socketInitiator;
    private SocketAcceptor socketAcceptor;

    @PostConstruct
    public void start() {
        if (!enabled) {
            log.info("QuickFIX/J engines are disabled.");
            return;
        }

        try {
            log.info("Starting Exchange Simulator Acceptor (Port 9876)...");
            InputStream acceptorStream = new ClassPathResource(acceptorConfigPath).getInputStream();
            SessionSettings acceptorSettings = new SessionSettings(acceptorStream);
            FileStoreFactory acceptorStoreFactory = new FileStoreFactory(acceptorSettings);
            FileLogFactory acceptorLogFactory = new FileLogFactory(acceptorSettings);
            MessageFactory acceptorMessageFactory = new DefaultMessageFactory();

            socketAcceptor = new SocketAcceptor(
                    exchangeAcceptorApp,
                    acceptorStoreFactory,
                    acceptorSettings,
                    acceptorLogFactory,
                    acceptorMessageFactory
            );
            socketAcceptor.start();
            log.info("Exchange Simulator Acceptor started successfully.");

            // Give the acceptor a moment to bind to the port
            Thread.sleep(1000);

            log.info("Starting OMS Initiator (Connecting to Port 9876)...");
            InputStream initiatorStream = new ClassPathResource(initiatorConfigPath).getInputStream();
            SessionSettings initiatorSettings = new SessionSettings(initiatorStream);
            FileStoreFactory initiatorStoreFactory = new FileStoreFactory(initiatorSettings);
            FileLogFactory initiatorLogFactory = new FileLogFactory(initiatorSettings);
            MessageFactory initiatorMessageFactory = new DefaultMessageFactory();

            socketInitiator = new SocketInitiator(
                    omsInitiatorApp,
                    initiatorStoreFactory,
                    initiatorSettings,
                    initiatorLogFactory,
                    initiatorMessageFactory
            );
            socketInitiator.start();
            log.info("OMS Initiator started successfully.");

        } catch (Exception ex) {
            log.error("Failed to start QuickFIX/J engines", ex);
        }
    }

    @PreDestroy
    public void stop() {
        log.info("Stopping QuickFIX/J engines...");
        if (socketInitiator != null) {
            try {
                socketInitiator.stop();
                log.info("OMS Initiator stopped.");
            } catch (Exception e) {
                log.error("Error stopping OMS Initiator", e);
            }
        }

        if (socketAcceptor != null) {
            try {
                socketAcceptor.stop();
                log.info("Exchange Simulator Acceptor stopped.");
            } catch (Exception e) {
                log.error("Error stopping Exchange Simulator Acceptor", e);
            }
        }
    }

    public boolean isInitiatorLoggedOn() {
        if (socketInitiator == null) return false;
        for (SessionID sessionId : socketInitiator.getSessions()) {
            Session session = Session.lookupSession(sessionId);
            if (session != null && session.isLoggedOn()) {
                return true;
            }
        }
        return false;
    }
}
