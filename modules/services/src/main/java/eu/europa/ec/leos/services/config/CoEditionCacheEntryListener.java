package eu.europa.ec.leos.services.config;

import com.hazelcast.core.EntryEvent;
import com.hazelcast.core.EntryListener;
import com.hazelcast.map.MapEvent;
import eu.europa.ec.leos.services.coedition.CoEditionService;
import eu.europa.ec.leos.vo.coedition.CoEditionActionInfo;
import eu.europa.ec.leos.vo.coedition.CoEditionVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;


@Component
public class CoEditionCacheEntryListener implements EntryListener<Object, Object> {

    private static final Logger LOG = LoggerFactory.getLogger(CoEditionCacheEntryListener.class);
    private static final String TOPIC_DOCUMENT = "/topic/document";
    private static final String TOPIC_DOCUMENT_SLASH = "/topic/document/";

    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @Autowired
    private CoEditionService coEditionService;

    @Override
    public void entryAdded(EntryEvent<Object, Object> event) {
        LOG.debug("CoEdition cache entry added: {} = {}", event.getKey(), event.getValue());
        // Handle entry addition - notify other components, update UI, etc.
        handleCoEditionEvent("ADDED", event.getKey(), event.getValue(), null);
    }

    @Override
    public void entryUpdated(EntryEvent<Object, Object> event) {
        LOG.debug("CoEdition cache entry updated: {} = {}", event.getKey(), event.getValue());
        handleCoEditionEvent("UPDATED", event.getKey(), event.getValue(), event.getOldValue());
    }

    @Override
    public void entryRemoved(EntryEvent<Object, Object> event) {
        LOG.debug("CoEdition cache entry removed: {}", event.getKey());
        handleCoEditionEvent("REMOVED", event.getKey(), null, event.getOldValue());
    }

    @Override
    public void entryEvicted(EntryEvent<Object, Object> event) {
        LOG.debug("CoEdition cache entry evicted: {}", event.getKey());
        handleCoEditionEvent("EVICTED", event.getKey(), null, event.getValue());
    }

    @Override
    public void entryExpired(EntryEvent<Object, Object> event) {
        LOG.debug("CoEdition cache entry expired: {}", event.getKey());
        handleCoEditionEvent("EXPIRED", event.getKey(), null, event.getValue());
    }

    @Override
    public void mapCleared(MapEvent event) {
        LOG.debug("CoEdition cache cleared");
    }

    @Override
    public void mapEvicted(MapEvent event) {
        LOG.debug("CoEdition cache evicted");
    }

    private void handleCoEditionEvent(String eventType, Object key, Object newValue, Object oldValue) {
        CoEditionActionInfo.Operation op = null;
        CoEditionVO value = (CoEditionVO) newValue;

        switch (eventType) {
            case "CREATED":
            case "UPDATED":
                op = CoEditionActionInfo.Operation.STORE;
                break;
            case "REMOVED":
            case "EXPIRED":
                op = CoEditionActionInfo.Operation.REMOVE;
                break;
            default:
                // NOOP for EVICTED, etc.
        }

        if (op != null) {
            CoEditionActionInfo actionInfo = new CoEditionActionInfo(true, op, value,
                    coEditionService.getCurrentEditInfo(value.getDocumentId()));
            simpMessagingTemplate.convertAndSend(
                    eu.europa.ec.leos.services.support.XmlHelper.encodeParam(TOPIC_DOCUMENT_SLASH + value.getDocumentId()),
                    actionInfo);
            simpMessagingTemplate.convertAndSend(TOPIC_DOCUMENT, coEditionService.getAllEditInfo());
        }

        // Implement your co-edition logic here
        // This replaces the JGroups replication functionality

        // Example: Publish Spring event for other components
        // applicationEventPublisher.publishEvent(new CoEditionCacheEvent(eventType, key, newValue, oldValue));
    }
}
