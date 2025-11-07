package com.smallworlds;

import org.red5.server.api.IAttributeStore;
import org.red5.server.api.IConnection;
import org.red5.server.api.event.IEventListener;
import org.red5.server.api.so.IClientSharedObject;
import org.red5.server.api.so.ISharedObjectListener;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class clientSO implements IClientSharedObject {
    /**
     * Connect the shared object using the passed connection.
     *
     * @param conn connect to connect to
     */
    @Override
    public void connect(IConnection conn) {

    }

    /**
     * Check if the shared object is connected to the server.
     *
     * @return is connected
     */
    @Override
    public boolean isConnected() {
        return false;
    }

    /**
     * Disconnect the shared object.
     */
    @Override
    public void disconnect() {

    }

    /**
     * Returns the version of the shared object. The version is incremented automatically on each modification.
     *
     * @return the version of the shared object
     */
    @Override
    public int getVersion() {
        return 0;
    }

    /**
     * Check if the object has been created as persistent shared object by the client.
     *
     * @return true if the shared object is persistent, false otherwise
     */
    @Override
    public boolean isPersistent() {
        return false;
    }

    /**
     * Return a map containing all attributes of the shared object. <br>
     * NOTE: The returned map will be read-only.
     *
     * @return a map containing all attributes of the shared object
     */
    @Override
    public Map<String, Object> getData() {
        return null;
    }

    /**
     * Send a message to a handler of the shared object.
     *
     * @param handler   the name of the handler to call
     * @param arguments a list of objects that should be passed as arguments to the handler
     */
    @Override
    public void sendMessage(String handler, List<?> arguments) {

    }

    /**
     * Start performing multiple updates to the shared object from serverside code.
     */
    @Override
    public void beginUpdate() {

    }

    /**
     * Start performing multiple updates to the shared object from a connected client.
     *
     * @param source Update events listener
     */
    @Override
    public void beginUpdate(IEventListener source) {

    }

    /**
     * The multiple updates are complete, notify clients about all changes at once.
     */
    @Override
    public void endUpdate() {

    }

    /**
     * Register object that will be notified about update events.
     *
     * @param listener the object to notify
     */
    @Override
    public void addSharedObjectListener(ISharedObjectListener listener) {

    }

    /**
     * Unregister object to not longer receive update events.
     *
     * @param listener the object to unregister
     */
    @Override
    public void removeSharedObjectListener(ISharedObjectListener listener) {

    }

    /**
     * Deletes all the attributes and sends a clear event to all listeners. The persistent data object is also removed from a persistent shared object.
     *
     * @return true if successful; false otherwise
     */
    @Override
    public boolean clear() {
        return false;
    }

    /**
     * Detaches a reference from this shared object, this will destroy the reference immediately. This is useful when you don't want to proxy a shared object any longer.
     */
    @Override
    public void close() {

    }

    /**
     * Get Boolean attribute by name
     *
     * @param name Attribute name
     * @return Attribute
     */
    @Override
    public Boolean getBoolAttribute(String name) {
        return null;
    }

    /**
     * Get Byte attribute by name
     *
     * @param name Attribute name
     * @return Attribute
     */
    @Override
    public Byte getByteAttribute(String name) {
        return null;
    }

    /**
     * Get Double attribute by name
     *
     * @param name Attribute name
     * @return Attribute
     */
    @Override
    public Double getDoubleAttribute(String name) {
        return null;
    }

    /**
     * Get Integer attribute by name
     *
     * @param name Attribute name
     * @return Attribute
     */
    @Override
    public Integer getIntAttribute(String name) {
        return null;
    }

    /**
     * Get List attribute by name
     *
     * @param name Attribute name
     * @return Attribute
     */
    @Override
    public List<?> getListAttribute(String name) {
        return null;
    }

    /**
     * Get boolean attribute by name
     *
     * @param name Attribute name
     * @return Attribute
     */
    @Override
    public Long getLongAttribute(String name) {
        return null;
    }

    /**
     * Get Long attribute by name
     *
     * @param name Attribute name
     * @return Attribute
     */
    @Override
    public Map<?, ?> getMapAttribute(String name) {
        return null;
    }

    /**
     * Get Set attribute by name
     *
     * @param name Attribute name
     * @return Attribute
     */
    @Override
    public Set<?> getSetAttribute(String name) {
        return null;
    }

    /**
     * Get Short attribute by name
     *
     * @param name Attribute name
     * @return Attribute
     */
    @Override
    public Short getShortAttribute(String name) {
        return null;
    }

    /**
     * Get String attribute by name
     *
     * @param name Attribute name
     * @return Attribute
     */
    @Override
    public String getStringAttribute(String name) {
        return null;
    }

    /**
     * Get the attribute names. The resulting set will be read-only.
     *
     * @return set containing all attribute names
     */
    @Override
    public Set<String> getAttributeNames() {
        return null;
    }

    /**
     * Get the attributes. The resulting map will be read-only.
     *
     * @return map containing all attributes
     */
    @Override
    public Map<String, Object> getAttributes() {
        return null;
    }

    /**
     * Set an attribute on this object.
     *
     * @param name  the name of the attribute to change
     * @param value the new value of the attribute
     * @return true if the attribute value changed otherwise false
     */
    @Override
    public boolean setAttribute(String name, Object value) {
        return false;
    }

    /**
     * Set an attribute on this object.
     *
     * @param enm   the enum of the attribute to change
     * @param value the new value of the attribute
     * @return true if the attribute value was added or changed, otherwise false
     */
    @Override
    public boolean setAttribute(Enum<?> enm, Object value) {
        return false;
    }

    /**
     * Set multiple attributes on this object.
     *
     * @param values the attributes to set
     * @return true if the attribute values changed otherwise false
     */
    @Override
    public boolean setAttributes(Map<String, Object> values) {
        return false;
    }

    /**
     * Set multiple attributes on this object.
     *
     * @param values the attributes to set
     * @return true if the attribute values changed otherwise false
     */
    @Override
    public boolean setAttributes(IAttributeStore values) {
        return false;
    }

    /**
     * Return the value for a given attribute.
     *
     * @param name the name of the attribute to get
     * @return the attribute value or null if the attribute doesn't exist
     */
    @Override
    public Object getAttribute(String name) {
        return null;
    }

    /**
     * Return the value for a given attribute.
     *
     * @param enm the enum for the attribute to get
     * @return the attribute value or null if the attribute doesn't exist
     */
    @Override
    public Object getAttribute(Enum<?> enm) {
        return null;
    }

    /**
     * Return the value for a given attribute and set it if it doesn't exist.
     * <p>
     * This is a utility function that internally performs the following code: <br>
     *
     * <pre>
     * if (!hasAttribute(name))
     *     setAttribute(name, defaultValue);
     * return getAttribute(name);
     * </pre>
     *
     * @param name         the name of the attribute to get
     * @param defaultValue the value of the attribute to set if the attribute doesn't exist
     * @return the attribute value
     */
    @Override
    public Object getAttribute(String name, Object defaultValue) {
        return null;
    }

    /**
     * Check the object has an attribute.
     *
     * @param name the name of the attribute to check
     * @return true if the attribute exists otherwise false
     */
    @Override
    public boolean hasAttribute(String name) {
        return false;
    }

    /**
     * Check the object has an attribute.
     *
     * @param enm the enum for the attribute to check
     * @return true if the attribute exists otherwise false
     */
    @Override
    public boolean hasAttribute(Enum<?> enm) {
        return false;
    }

    /**
     * Remove an attribute.
     *
     * @param name the name of the attribute to remove
     * @return true if the attribute was found and removed otherwise false
     */
    @Override
    public boolean removeAttribute(String name) {
        return false;
    }

    /**
     * Remove an attribute.
     *
     * @param enm the enum of the attribute to remove
     * @return true if the attribute was found and removed otherwise false
     */
    @Override
    public boolean removeAttribute(Enum<?> enm) {
        return false;
    }

    /**
     * Remove all attributes.
     */
    @Override
    public void removeAttributes() {

    }

    /**
     * Size of the attribute store.
     *
     * @return count of attributes
     */
    @Override
    public int size() {
        return 0;
    }

    /**
     * Register an object that provides methods which handle calls without a service name to a shared object.
     *
     * @param handler the handler object
     */
    @Override
    public void registerServiceHandler(Object handler) {

    }

    /**
     * Register an object that provides methods which can be called from a client. <br>
     * Example: <br>
     * If you registered a handler with the name "
     *
     * <pre>
     * one.two
     * </pre>
     * <p>
     * " that provides a method "
     *
     * <pre>
     * callMe
     * </pre>
     * <p>
     * ", you can call a method "
     *
     * <pre>
     * one.two.callMe
     * </pre>
     * <p>
     * " from the client.
     *
     * @param name    the name of the handler
     * @param handler the handler object
     */
    @Override
    public void registerServiceHandler(String name, Object handler) {

    }

    /**
     * Unregister the shared object handler for calls without a service name.
     *
     * @param name
     */
    @Override
    public void unregisterServiceHandler(String name) {

    }

    /**
     * Return a previously registered service handler.
     *
     * @param name the name of the handler to return
     * @return the previously registered handler
     */
    @Override
    public Object getServiceHandler(String name) {
        return null;
    }

    /**
     * Get list of registered service handler names.
     *
     * @return the names of the registered handlers
     */
    @Override
    public Set<String> getServiceHandlerNames() {
        return null;
    }
}
