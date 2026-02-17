package eu.europa.ec.leos.ai.websockets;

import eu.europa.ec.leos.ai.model.web.websocket.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

@Component
public class MessageBroker {
    private static final Logger LOG = LoggerFactory.getLogger(MessageBroker.class);
    private final AbstractQueue<Subscription> subscriptions = new ConcurrentLinkedQueue<>();
    private final AbstractQueue<Message> pendingMessages = new ConcurrentLinkedQueue<>();
    private final ThreadPoolTaskExecutor threadPoolTaskExecutor = messageExecutor();

    public void subscribe(final SubscriptionRequest subscriptionRequest, final WebSocketSession subscriber, final String userInformation)
            throws IllegalArgumentException {
        final Filter filter = subscriptionRequest.getFilter();
        filter.getClauses().forEach(clause -> {
            if (clause.getField() == null || !clause.getField().equalsIgnoreCase("/uri")) {
                throw new IllegalArgumentException("No subscription supported for :" + clause.getField());
            }

            if (clause.getOperator() == null || !clause.getOperator().equalsIgnoreCase("one_of")) {
                throw new IllegalArgumentException("No subscription supported for :" + clause.getOperator());
            }

            if (clause.getValue() == null || clause.getValue().size() == 0) {
                throw new IllegalArgumentException("No subscription supported for null url");
            }
        });
        subscriptions.add(new Subscription(filter, subscriber, userInformation));
    }

    public void unsubscribe(final String sessionId) {
        for (final Subscription subs : subscriptions) {
            if (subs.getSubscriber().getId().equals(sessionId)) {
                subscriptions.remove(subs);
            }
        }
    }

    public void publish(final String sender) {
        pendingMessages.add(new Message(sender));
    }

    @Scheduled(fixedDelay = 3000, initialDelay = 15000)
    public void updateSubscribers() {
        for (final Message message : pendingMessages) {
            LOG.debug("updating clients for pending messages");
            pendingMessages.remove(message);
        }
    }

    private ThreadPoolTaskExecutor messageExecutor() {
        final ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();// we can use scheduler also to send notifications in batch
        executor.setThreadNamePrefix("MessageBroker-");
        executor.setCorePoolSize(Runtime.getRuntime().availableProcessors());
        executor.setQueueCapacity(1000);
        executor.initialize();
        return executor;
    }

    private static class Subscription {
        private final Filter filter;
        private final WebSocketSession subscriber;
        private final String user;

        public Subscription(final Filter filter, final WebSocketSession subscriber, final String user) {
            this.filter = filter;
            this.subscriber = subscriber;
            this.user = user;
        }

        public Filter getFilter() {
            return filter;
        }

        public WebSocketSession getSubscriber() {
            return subscriber;
        }

        public String getUser() {
            return user;
        }
    }

    private static class Message {
        private final String id;

        public Message(final String msgId) {
            this.id = msgId;
        }

        public String getId() {
            return id;
        }
    }
}
