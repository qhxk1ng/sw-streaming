package com.smallworlds.scope;

import org.red5.server.api.IConnection;
import org.red5.server.api.event.IEvent;
import org.red5.server.api.event.IEventListener;
import org.red5.server.api.persistence.IPersistenceStore;
import org.red5.server.api.scope.IBasicScope;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.scope.IScopeSecurityHandler;
import org.red5.server.api.scope.ScopeType;

import java.util.Set;

public class object implements IBasicScope {

    /**
     * Does this scope have a parent? You can think of scopes as of tree items where scope may have a parent and children (child).
     *
     * @return true if this scope has a parent, otherwise false
     */
    @Override
    public boolean hasParent() {
        return false;
    }

    /**
     * Get this scopes parent.
     *
     * @return parent scope, or null if this scope doesn't have a parent
     */
    @Override
    public IScope getParent() {
        return null;
    }

    /**
     * Get the scopes depth, how far down the scope tree is it. The lowest depth is 0x00, the depth of Global scope. Application scope depth is 0x01. Room depth is 0x02, 0x03 and so forth.
     *
     * @return the depth
     */
    @Override
    public int getDepth() {
        return 0;
    }

    /**
     * Get the name of this scope. Eg. someroom
     *
     * @return the name
     */
    @Override
    public String getName() {
        return null;
    }

    /**
     * Get the persistable store
     *
     * @return the store
     */
    @Override
    public IPersistenceStore getStore() {
        return null;
    }

    /**
     * Get the full absolute path. Eg. host / myapp / someroom
     *
     * @return absolute scope path
     */
    @Override
    public String getPath() {
        return null;
    }

    /**
     * Get the type of the scope.
     *
     * @return type of scope
     */
    @Override
    public ScopeType getType() {
        return null;
    }

    /**
     * Sets the amount of time to keep the scope available after the last disconnect.
     *
     * @param keepDelay delay
     */
    @Override
    public void setKeepDelay(int keepDelay) {

    }

    /**
     * Validates a scope based on its name and type
     *
     * @return true if both name and type are valid, false otherwise
     */
    @Override
    public boolean isValid() {
        return false;
    }

    /**
     * Provides a means to allow a scope to perform processing on a connection prior to the actual
     * connection attempt or other handling.
     *
     * @param conn connection
     * @return true if connection is allowed and false if it is not allowed
     */
    @Override
    public boolean isConnectionAllowed(IConnection conn) {
        return false;
    }

    /**
     * Provides a means to allow a scope to perform processing on another scope prior to additional scope handling.
     *
     * @param scope scope
     * @return true if scope is allowed and false if it is not allowed
     */
    @Override
    public boolean isScopeAllowed(IScope scope) {
        return false;
    }

    /**
     * Sets the scope security handlers.
     *
     * @param securityHandlers scope security handlers
     */
    @Override
    public void setSecurityHandlers(Set<IScopeSecurityHandler> securityHandlers) {

    }

    /**
     * Dispatches event
     *
     * @param event Event object
     */
    @Override
    public void dispatchEvent(IEvent event) {

    }

    /**
     * Handle an event.
     *
     * @param event to handle
     * @return true if event was handled, false if it should bubble
     */
    @Override
    public boolean handleEvent(IEvent event) {
        return false;
    }

    /**
     * Notify of event.
     *
     * @param event the event object
     */
    @Override
    public void notifyEvent(IEvent event) {

    }

    /**
     * Add event listener to this observable
     *
     * @param listener Event listener
     * @return true if listener is added and false otherwise
     */
    @Override
    public boolean addEventListener(IEventListener listener) {
        return false;
    }

    /**
     * Remove event listener from this observable
     *
     * @param listener Event listener
     * @return true if listener is removed and false otherwise
     */
    @Override
    public boolean removeEventListener(IEventListener listener) {
        return false;
    }

    /**
     * Returns event listeners
     *
     * @return Event listeners iterator
     */
    @Override
    public Set<IEventListener> getEventListeners() {
        return null;
    }
}
