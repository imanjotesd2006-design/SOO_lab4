package eventbroker;

import java.util.LinkedList;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

// Asynchrone EventBroker (Framework versie 2.0).
//
// - addEvent() zet een event enkel in de queue (opgave 5.2) en keert meteen terug.
// - Een aparte draad (run(), opgave 5.3) haalt de events van de queue en verwerkt ze.
// - start()/stop() starten en stoppen die draad (opgave 5.4).
// - Alle toegang tot de queue is gesynchroniseerd op het queue-object (opgave 5.5).
// - Bij een lege queue wacht de draad met wait() i.p.v. busy te pollen (opgave 7).
final public class EventBroker implements Runnable {

    // Thread-safe collecties: listeners kunnen (bv. bij opgave 6) geregistreerd worden
    // terwijl de broker-draad er net over itereert.
    protected Set<EventListener> listeners = new CopyOnWriteArraySet<>();
    protected Map<String, Set<EventListener>> listenersPerType = new ConcurrentHashMap<>();
    protected final static EventBroker broker = new EventBroker();

    // opgave 5.1: queue met events die binnengekomen zijn maar nog niet verwerkt
    private final LinkedList<QueueItem> queue = new LinkedList<>();

    private boolean stopped = true;    // enkel gelezen/aangepast binnen synchronized(queue)
    private Thread brokerThread;

    // opgave 5.1: private inner klasse die een event samen met zijn bron bijhoudt
    private static class QueueItem {
        private final EventPublisher source;
        private final Event event;

        QueueItem(EventPublisher source, Event event) {
            this.source = source;
            this.event = event;
        }
    }

    private EventBroker() {
    }

    public static EventBroker getEventBroker() {
        return broker;
    }

    public void addEventListener(EventListener s) {
        listeners.add(s);
    }

    public void addEventListener(String type, EventListener s) {
        listenersPerType.computeIfAbsent(type, t -> new CopyOnWriteArraySet<>()).add(s);
    }

    public void removeEventListener(EventListener s) {
        listeners.remove(s);
        for (Set<EventListener> set : listenersPerType.values()) {
            set.remove(s);
        }
    }

    // opgave 5.2: niet meer process() oproepen, maar een QueueItem in de queue zetten
    void addEvent(EventPublisher source, Event e) {
        synchronized (queue) {
            if (stopped) {
                // na stop() (of voor start()) worden geen events aanvaard
                return;
            }
            queue.add(new QueueItem(source, e));
            queue.notifyAll();          // opgave 7: wachtende broker-draad wakker maken
        }
    }

    // opgave 5.4: start een nieuwe draad die de queue afhandelt
    public void start() {
        synchronized (queue) {
            if (!stopped) {
                return;                 // draait al
            }
            stopped = false;
        }
        brokerThread = new Thread(this, "EventBroker");
        brokerThread.start();
    }

    // opgave 5.4: geen nieuwe events meer toelaten en pas terugkeren als de queue leeg is
    public void stop() {
        synchronized (queue) {
            if (stopped) {
                return;
            }
            stopped = true;
            queue.notifyAll();          // broker-draad wakker maken zodat hij kan eindigen
        }
        try {
            // run() eindigt pas wanneer de queue leeg is en het laatste event verwerkt is
            brokerThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // opgave 5.3: in een lus events van de queue halen en verwerken
    @Override
    public void run() {
        while (true) {
            QueueItem item;
            synchronized (queue) {
                // opgave 7: guarded block i.p.v. busy wait
                while (queue.isEmpty() && !stopped) {
                    try {
                        queue.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                if (queue.isEmpty()) {
                    return;             // gestopt en queue leeg -> draad eindigt
                }
                item = queue.poll();
            }
            // verwerken BUITEN het synchronized blok: anders moeten de publishers
            // (addEvent) wachten zolang een event verwerkt wordt
            process(item.source, item.event);
        }
    }

    private void process(EventPublisher source, Event e) {
        for (EventListener l : listeners) {
            if (l != source) {
                l.handleEvent(e); // prevent loops !
            }
        }

        Set<EventListener> typed = listenersPerType.get(e.getType());
        if (typed != null) {
            for (EventListener l : typed) {
                if (l != source) {
                    l.handleEvent(e);
                }
            }
        }
    }
}
