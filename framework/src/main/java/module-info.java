// Het framework als Java-module: enkel de packages die hier ge-export worden,
// zijn zichtbaar voor andere modules (zoals de gui).
module framework {
    exports eventbroker;    // Event, EventBroker, EventListener, EventPublisher
    exports network;        // Network, Connection, ConnectionListener
}
