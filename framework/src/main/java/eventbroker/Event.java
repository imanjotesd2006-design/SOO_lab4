package eventbroker;

import java.io.Serial;
import java.io.Serializable;
import java.util.concurrent.atomic.AtomicLong;

// Event dat via de EventBroker (en het netwerk) verstuurd wordt.
// Aanpassingen t.o.v. labo 2:
// - Serializable, zodat events via een ObjectOutputStream over het netwerk kunnen (labo 3).
// - 'message' -> 'payload': typisch een JSON-string, zodat
//   gestructureerde informatie meegestuurd kan worden.
public class Event implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    protected String type;
    protected String payload;
    // AtomicLong: n++ is geen atomaire bewerking, met meerdere klant-draden
    // zouden anders dubbele ID's kunnen ontstaan (zelfde race als opgave 4)
    private static final AtomicLong n = new AtomicLong();
    private final long id = n.getAndIncrement();

    public Event(String type, String payload) {
        this.type = type;
        this.payload = payload;
    }

    public String getPayload() {
        return payload;
    }

    public String getType() {
        return type;
    }

    @Override
    public String toString() {
        return "ID" + id + "[" + type + "] : " + payload;
    }
}
