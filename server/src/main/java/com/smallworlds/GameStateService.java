package com.smallworlds;

import com.smallworlds.service.result.ServiceResult;
import org.red5.server.adapter.MultiThreadedApplicationAdapter;
import org.red5.server.api.IConnection;
import org.red5.server.api.Red5;
import org.red5.server.api.scope.IScope;
import org.red5.server.api.so.ISharedObject;
import org.red5.server.api.so.ISharedObjectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class GameStateService extends MultiThreadedApplicationAdapter {
    private static final Logger log = LoggerFactory.getLogger(GameStateService.class);

    // SO names and keys expected by the SmallWorlds client
    private static final String CONTROLLED_SO_SUFFIX = "GAME_STATE_CONTROLLED_SHARED_OBJECT";
    private static final String CONTROLLER_SO_SUFFIX = "GAME_STATE_CONTROLLER";

    // Server->client event names
    private static final String EVT_GAME_STARTED = "gameStarted";
    private static final String EVT_PLAYER_JOINED = "playerJoined";
    private static final String EVT_START_COUNTDOWN = "startCountdown";
    private static final String EVT_TURN_CHANGED = "turnChanged";
    private static final String EVT_CONTROLLER_CONNECT = "controllerConnect"; // if client expects this

    // New event names for pool widget
    private static final String EVT_POOL_GAME_STARTED = "poolGameStarted";
    private static final String EVT_POOL_PLAYER_ADDED = "poolPlayerAdded";
    private static final String EVT_POOL_TURN_CHANGED = "poolTurnChanged";

    // Attribute keys used inside the controlled SO
    private static final String ATTR_GAME_STATE = "GAME_STATE";
    private static final String ATTR_GAME_DATA = "GAME_DATA";
    private static final String ATTR_PLAYER_QUEUE = "PLAYER_QUEUE";
    private static final String ATTR_MIN_PLAYERS = "MIN_PLAYERS";
    private static final String ATTR_MAX_PLAYERS = "MAX_PLAYERS";
    private static final String ATTR_NEEDS_ALL_PLAYERS = "NEEDS_ALL_PLAYERS";

    // Controller meta-attributes read by the client
    private static final String ATTR_HANDLER = "handler";
    private static final String ATTR_METHODS = "methods";

    // States
    private static final int GAME_STATE_AWAITING_PLAYERS = 0;
    private static final int GAME_STATE_FULL = 1;
    private static final int GAME_STATE_COUNTING_DOWN = 2;
    private static final int GAME_STATE_PLAYING = 3;
    private static final String EVT_PLAYER_LEFT = "playerLeft";
    private static final String CONTROLLED_PROPERTY_CHALLENGE_ID = "challengeId";

    private ISharedObjectService sharedObjectService;

    /* ----------------------------- Helpers ----------------------------- */

    private IScope scope() {
        IConnection conn = Red5.getConnectionLocal();
        return (conn != null) ? conn.getScope() : null;
    }

    private ISharedObjectService soService(IScope s) {
        if (sharedObjectService == null && s != null) {
            sharedObjectService = (ISharedObjectService) s.getContext().getBean(ISharedObjectService.BEAN_NAME);
            log.debug("SharedObjectService initialized for scope={}", s.getName());
        }
        return sharedObjectService;
    }

    private static final class ConnectArgs {
        final String authToken;
        final Long authTimestamp;
        final String widgetId;
        final String itemId;
        final String gameId;
        final int minPlayers;
        final int maxPlayers;
        final String tournamentId;
        final boolean autoStart;
        final String challengeId;
        final boolean needsAllPlayers;

        ConnectArgs(String authToken,
                    Long authTimestamp,
                    String widgetId,
                    String itemId,
                    String gameId,
                    int minPlayers,
                    int maxPlayers,
                    String tournamentId,
                    boolean autoStart,
                    String challengeId,
                    boolean needsAllPlayers) {
            this.authToken = authToken;
            this.authTimestamp = authTimestamp;
            this.widgetId = widgetId;
            this.itemId = itemId;
            this.gameId = gameId;
            this.minPlayers = minPlayers;
            this.maxPlayers = maxPlayers;
            this.tournamentId = tournamentId;
            this.autoStart = autoStart;
            this.challengeId = challengeId;
            this.needsAllPlayers = needsAllPlayers;
        }
    }

    private ConnectArgs parseConnectArgs(Object[] params) {
        if (params == null || params.length < 2) {
            throw new IllegalArgumentException("connect() expects at least auth token and widget id");
        }

        String authToken = null;
        Long authTimestamp = null;
        String rawToken = stringValue(params[0]);
        if (rawToken != null && !rawToken.isBlank()) {
            String tokenWorking = rawToken;
            int commaIdx = rawToken.indexOf(',');
            if (commaIdx > -1 && commaIdx < rawToken.length() - 1) {
                tokenWorking = rawToken.substring(0, commaIdx);
                String ts = rawToken.substring(commaIdx + 1).trim();
                authTimestamp = parseLong(ts);
            }
            authToken = tokenWorking;
        }

        String widgetId = stringValue(params[1]);
        String itemId = extractItemId(widgetId);
        if (itemId == null) {
            throw new IllegalArgumentException("Unable to determine widget item id from connect() payload");
        }

        String gameId = stringValue(params.length > 2 ? params[2] : null);
        int minPlayers = asInt(params.length > 3 ? params[3] : null);
        int maxPlayers = asInt(params.length > 4 ? params[4] : null);
        String tournamentId = stringValue(params.length > 5 ? params[5] : null);
        boolean autoStart = asBoolean(params.length > 6 ? params[6] : null);
        String challengeId = stringValue(params.length > 7 ? params[7] : null);
        boolean needsAllPlayers = asBoolean(params.length > 8 ? params[8] : null);

        return new ConnectArgs(authToken,
            authTimestamp,
            widgetId,
            itemId,
            gameId,
            minPlayers,
            maxPlayers,
            tournamentId,
            autoStart,
            challengeId,
            needsAllPlayers);
    }

    private String stringValue(Object value) {
        if (value == null) {
            return null;
        }
        String v = String.valueOf(value).trim();
        return v.isEmpty() || "null".equalsIgnoreCase(v) ? null : v;
    }

    private Long parseLong(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            log.debug("Unable to parse long from '{}': {}", value, e.getMessage());
            return null;
        }
    }

    private boolean isNumeric(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private String extractItemId(String widgetId) {
        if (widgetId == null) {
            return null;
        }
        return widgetId;
    }

    private int asInt(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        String str = stringValue(value);
        if (str != null) {
            try {
                return (int) Math.round(Double.parseDouble(str));
            } catch (NumberFormatException e) {
                log.debug("Unable to parse int from '{}': {}", str, e.getMessage());
            }
        }
        return 0;
    }

    private boolean asBoolean(Object value) {
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue() != 0;
        }
        String str = stringValue(value);
        return str != null && Boolean.parseBoolean(str);
    }

    private String widgetSoName(String itemId, String suffix) {
        return "Widget." + itemId + "." + suffix;
    }

    private ISharedObject getOrCreateSO(IScope s, String soName) {
        ISharedObjectService svc = soService(s);
        if (svc == null) {
            throw new IllegalStateException("SharedObjectService not available");
        }
        if (!svc.hasSharedObject(s, soName)) {
            log.info("Creating shared object: {}", soName);
            svc.createSharedObject(s, soName, false);
        } else {
            log.debug("Using existing shared object: {}", soName);
        }
        return svc.getSharedObject(s, soName);
    }

    private ISharedObject getControlledSO(IScope s, String itemId) {
        return getOrCreateSO(s, widgetSoName(itemId, CONTROLLED_SO_SUFFIX));
    }

    private ISharedObject getControllerSO(IScope s, String itemId) {
        ISharedObject so = getOrCreateSO(s, widgetSoName(itemId, CONTROLLER_SO_SUFFIX));
        if (so.getAttribute(ATTR_HANDLER) == null) {
            so.setAttribute(ATTR_HANDLER, "gameStateHandler");
            so.setAttribute(ATTR_METHODS, Arrays.asList(
                EVT_GAME_STARTED,
                EVT_PLAYER_JOINED,
                EVT_START_COUNTDOWN,
                EVT_TURN_CHANGED,
                EVT_CONTROLLER_CONNECT
            ));
            log.debug("Initialized controller SO meta. handler=gameStateHandler, methods={}", so.getAttribute(ATTR_METHODS));
        }
        return so;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> ensureGameDataInitialized(ISharedObject controlledSO, String itemId) {
        Map<String, Object> gameData = (Map<String, Object>) controlledSO.getAttribute(ATTR_GAME_DATA);
        if (gameData != null && controlledSO.getAttribute(ATTR_GAME_STATE) != null) {
            return gameData;
        }
        log.debug("Initializing GAME_DATA and GAME_STATE for itemId={}", itemId);

        gameData = new HashMap<>();
        gameData.put("started", false);
        gameData.put("finished", false);
        gameData.put("startTime", 0L);
        gameData.put("ids", new ArrayList<String>());
        gameData.put("elimPlayers", 0);
        gameData.put("players", 0);
        gameData.put("gold", 0);
        gameData.put("score", 0);
        gameData.put("winningsGold", 0);
        gameData.put("rank", 0);
        gameData.put("tokens", 0);
        gameData.put("id", itemId);
        gameData.put("state", GAME_STATE_AWAITING_PLAYERS);
        gameData.put("winningTokens", 0);
        gameData.put("info", null);
        gameData.put("rep", 0);
        gameData.put("currentPlayerIds", new ArrayList<String>());

        controlledSO.setAttribute(ATTR_GAME_STATE, GAME_STATE_AWAITING_PLAYERS);
        controlledSO.setAttribute(ATTR_GAME_DATA, gameData);

        if (controlledSO.getAttribute(ATTR_PLAYER_QUEUE) == null) {
            controlledSO.setAttribute(ATTR_PLAYER_QUEUE, new ArrayList<String>());
        }

        return gameData;
    }

    @SuppressWarnings("unchecked")
    private static <T> List<T> listAttr(ISharedObject so, String key, Class<T> type) {
        Object v = so.getAttribute(key);
        if (v instanceof List) {
            return (List<T>) v;
        }
        return new ArrayList<>();
    }

    private void dispatch(ISharedObject controllerSO, String itemId, String event, Object... args) {
        List<Object> list = (args == null) ? Collections.emptyList() : Arrays.asList(args);
        try {
            log.info("Dispatch event -> itemId={}, event={}, args={}", itemId, event, list);
            controllerSO.sendMessage(event, list);
        } catch (Exception e) {
            log.error("Dispatch failed -> itemId={}, event={}, args={}", itemId, event, list, e);
        }
    }

    /* --------------------------- Remote methods --------------------------- */

    public GameStateService() { }

    public GameStateService(IScope scope) {
        this.sharedObjectService = (ISharedObjectService) scope.getContext().getBean(ISharedObjectService.BEAN_NAME);
        log.debug("Ctor-initialized SharedObjectService for scope={}", scope != null ? scope.getName() : "null");
    }

    // Client calls this first to connect to the widget/game
    public ServiceResult connect(Object[] params) {
        log.info("connect() triggered. params={}", Arrays.toString(params));
        try {
            IScope s = scope();
            if (s == null) {
                return new ServiceResult("No scope available");
            }

            ConnectArgs args = parseConnectArgs(params);
            log.debug("connect() scope={}, widgetId={}, itemId={}, gameId={}, minPlayers={}, maxPlayers={}, autoStart={}, needsAllPlayers={}",
                s.getName(), args.widgetId, args.itemId, args.gameId, args.minPlayers, args.maxPlayers, args.autoStart, args.needsAllPlayers);

            IConnection conn = Red5.getConnectionLocal();
            if (conn != null) {
                conn.setAttribute("itemId", args.itemId);
                conn.setAttribute("widgetId", args.widgetId);
                conn.setAttribute("gameId", args.gameId);
                conn.setAttribute("minPlayers", args.minPlayers);
                conn.setAttribute("maxPlayers", args.maxPlayers);
                conn.setAttribute("autoStart", args.autoStart);
                conn.setAttribute("needsAllPlayers", args.needsAllPlayers);
                if (args.tournamentId != null) {
                    conn.setAttribute("tournamentId", args.tournamentId);
                }
                if (args.challengeId != null) {
                    conn.setAttribute("challengeId", args.challengeId);
                }
                log.debug("Connection {} bound to widgetId={} itemId={} gameId={}",
                    conn.getClient() != null ? conn.getClient().getId() : "unknown", args.widgetId, args.itemId, args.gameId);
            }

            ISharedObject controlledSO = getControlledSO(s, args.itemId);
            ISharedObject controllerSO = getControllerSO(s, args.itemId);

            controlledSO.beginUpdate();
            try {
                Map<String, Object> gameData = ensureGameDataInitialized(controlledSO, args.itemId);
                if (args.gameId != null) {
                    gameData.put("gameId", args.gameId);
                }
                gameData.put("minPlayers", args.minPlayers);
                gameData.put("maxPlayers", args.maxPlayers);
                gameData.put("needsAllPlayers", args.needsAllPlayers);
                controlledSO.setAttribute(ATTR_GAME_DATA, gameData);
                controlledSO.setAttribute(ATTR_MIN_PLAYERS, args.minPlayers);
                controlledSO.setAttribute(ATTR_MAX_PLAYERS, args.maxPlayers);
                controlledSO.setAttribute(ATTR_NEEDS_ALL_PLAYERS, args.needsAllPlayers);
                if (args.challengeId != null) {
                    controlledSO.setAttribute(CONTROLLED_PROPERTY_CHALLENGE_ID, args.challengeId);
                }
            } finally {
                controlledSO.endUpdate();
            }

            dispatch(controllerSO, args.itemId, EVT_CONTROLLER_CONNECT, args.itemId);
            return new ServiceResult();
        } catch (Exception e) {
            log.error("connect error", e);
            return new ServiceResult("Failed to connect: " + e.getMessage());
        }
    }

    public ServiceResult startGameWithCurrentPlayers(Object[] params) {
        log.info("startGameWithCurrentPlayers() triggered. params={}", Arrays.toString(params));
        try {
            IScope s = scope();
            if (s == null) return new ServiceResult("No scope");

            IConnection conn = Red5.getConnectionLocal();
            String itemId = (conn != null) ? String.valueOf(conn.getAttribute("itemId")) : null;
            if (itemId == null) return new ServiceResult("Missing itemId");

            ISharedObject controlledSO = getControlledSO(s, itemId);
            ISharedObject controllerSO = getControllerSO(s, itemId);

            controlledSO.beginUpdate();
            try {
                Map<String, Object> gameData = ensureGameDataInitialized(controlledSO, itemId);
                gameData.put("started", true);
                gameData.put("startTime", System.currentTimeMillis());
                controlledSO.setAttribute(ATTR_GAME_DATA, gameData);
                controlledSO.setAttribute(ATTR_GAME_STATE, GAME_STATE_PLAYING);
                log.debug("Game state set to PLAYING for itemId={}", itemId);
            } finally {
                controlledSO.endUpdate();
            }

            dispatch(controllerSO, itemId, EVT_GAME_STARTED, itemId);
            dispatch(controllerSO, itemId, EVT_POOL_GAME_STARTED, itemId);
            return new ServiceResult();
        } catch (Exception e) {
            log.error("startGameWithCurrentPlayers error", e);
            return new ServiceResult("Failed to start game: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public ServiceResult addPlayerToGame(Object[] params) {
        log.info("addPlayerToGame() triggered. params={}", Arrays.toString(params));
        try {
            IScope s = scope();
            if (s == null) return new ServiceResult("No scope");

            // Fix: read params[0] instead of params[1]
//            if (params == null || params.length < 1) {
//                return ServiceResult.error("Missing itemId");
//            }
            String itemId;

            String playerId = (params != null && params.length > 0) ? String.valueOf(params[1]) : null;
            if (playerId == null || playerId.isBlank()) {
                return new ServiceResult("Missing playerId");
            }

            IConnection conn = Red5.getConnectionLocal();
            itemId = (conn != null) ? String.valueOf(conn.getAttribute("itemId")) : null;
            if (itemId == null) return new ServiceResult("Missing itemId");

            ISharedObject controlledSO = getControlledSO(s, itemId);
            ISharedObject controllerSO = getControllerSO(s, itemId);

            final int[] playersAfter = {0};
            controlledSO.beginUpdate();
            try {
                Map<String, Object> gameData = ensureGameDataInitialized(controlledSO, itemId);

                List<String> ids = (List<String>) gameData.get("ids");
                if (ids == null) ids = new ArrayList<>();
                if (!ids.contains(playerId)) {
                    ids.add(playerId);
                    gameData.put("ids", ids);
                    int newCount = ((Number) gameData.getOrDefault("players", 0)).intValue() + 1;
                    gameData.put("players", newCount);
                    playersAfter[0] = newCount;
                    log.debug("Player {} added to itemId={}, players={}", playerId, itemId, newCount);
                }

                List<String> queue = listAttr(controlledSO, ATTR_PLAYER_QUEUE, String.class);
                if (!queue.contains(playerId)) {
                    queue.add(playerId);
                    controlledSO.setAttribute(ATTR_PLAYER_QUEUE, queue);
                    log.debug("Queue updated for itemId={}, queue={}", itemId, queue);
                }

                List<String> currentPlayerIds = (List<String>) gameData.get("currentPlayerIds");
                if (currentPlayerIds == null) currentPlayerIds = new ArrayList<>();
                if (currentPlayerIds.isEmpty() && !queue.isEmpty()) {
                    currentPlayerIds.add(queue.get(0));
                    gameData.put("currentPlayerIds", currentPlayerIds);
                    log.debug("Current player initialized to {}", currentPlayerIds.get(0));
                }

                int players = ((Number) gameData.getOrDefault("players", 0)).intValue();
                Integer gs = (Integer) controlledSO.getAttribute(ATTR_GAME_STATE);
                if (players >= 2 && (gs == null || gs == GAME_STATE_AWAITING_PLAYERS)) {
                    controlledSO.setAttribute(ATTR_GAME_STATE, GAME_STATE_COUNTING_DOWN);
                    log.info("Transition -> COUNTING_DOWN for itemId={}, players={}", itemId, players);
                    dispatch(controllerSO, itemId, EVT_START_COUNTDOWN, players);
                }

                controlledSO.setAttribute(ATTR_GAME_DATA, gameData);
            } finally {
                controlledSO.endUpdate();
            }

            notifyPlayerJoined(controllerSO, itemId, playerId, playersAfter);
            return new ServiceResult();
        } catch (Exception e) {
            log.error("addPlayerToGame error", e);
            return new ServiceResult("Failed to add player: " + e.getMessage());
        }
    }

    public ServiceResult startPoolGame(Object[] params) {
        log.info("startPoolGame() triggered. params={}", Arrays.toString(params));
        try {
            IScope s = scope();
            if (s == null) return new ServiceResult("No scope");

            IConnection conn = Red5.getConnectionLocal();
            String itemId = (conn != null) ? String.valueOf(conn.getAttribute("itemId")) : null;
            if (itemId == null) return new ServiceResult("Missing itemId");

            ISharedObject controlledSO = getControlledSO(s, itemId);
            ISharedObject controllerSO = getControllerSO(s, itemId);

            controlledSO.beginUpdate();
            try {
                // Initialize game state for pool
                Map<String, Object> gameData = ensureGameDataInitialized(controlledSO, itemId);
                gameData.put("started", true);
                controlledSO.setAttribute(ATTR_GAME_DATA, gameData);
                controlledSO.setAttribute(ATTR_GAME_STATE, GAME_STATE_PLAYING);
                log.debug("Pool game state set to PLAYING for itemId={}", itemId);
            } finally {
                controlledSO.endUpdate();
            }

            dispatch(controllerSO, itemId, EVT_GAME_STARTED, itemId);
            dispatch(controllerSO, itemId, EVT_POOL_GAME_STARTED, itemId);
            return new ServiceResult();
        } catch (Exception e) {
            log.error("startPoolGame error", e);
            return new ServiceResult("Failed to start pool game: " + e.getMessage());
        }
    }

    public ServiceResult addPoolPlayer(Object[] params) {
        log.info("addPoolPlayer() triggered. params={}", Arrays.toString(params));
        try {
            IScope s = scope();
            if (s == null) return new ServiceResult("No scope");

            String playerId = (params != null && params.length > 0) ? String.valueOf(params[0]) : null;
            if (playerId == null || playerId.isBlank()) {
                if (params != null && params.length > 1) {
                    playerId = String.valueOf(params[1]);
                }
            }
            if (playerId == null || playerId.isBlank()) {
                return new ServiceResult("Missing playerId");
            }

            IConnection conn = Red5.getConnectionLocal();
            String itemId = (conn != null) ? String.valueOf(conn.getAttribute("itemId")) : null;
            if (itemId == null) return new ServiceResult("Missing itemId");

            ISharedObject controlledSO = getControlledSO(s, itemId);
            ISharedObject controllerSO = getControllerSO(s, itemId);

            final int[] playersAfter = {0};
            controlledSO.beginUpdate();
            try {
                Map<String, Object> gameData = ensureGameDataInitialized(controlledSO, itemId);

                List<String> ids = (List<String>) gameData.get("ids");
                if (ids == null) ids = new ArrayList<>();
                if (!ids.contains(playerId)) {
                    ids.add(playerId);
                    gameData.put("ids", ids);
                    int newCount = ((Number) gameData.getOrDefault("players", 0)).intValue() + 1;
                    gameData.put("players", newCount);
                    playersAfter[0] = newCount;
                    log.debug("Player {} added to itemId={}, players={}", playerId, itemId, newCount);
                }

                List<String> queue = listAttr(controlledSO, ATTR_PLAYER_QUEUE, String.class);
                if (!queue.contains(playerId)) {
                    queue.add(playerId);
                    controlledSO.setAttribute(ATTR_PLAYER_QUEUE, queue);
                    log.debug("Queue updated for itemId={}, queue={}", itemId, queue);
                }

                List<String> currentPlayerIds = (List<String>) gameData.get("currentPlayerIds");
                if (currentPlayerIds == null) currentPlayerIds = new ArrayList<>();
                if (currentPlayerIds.isEmpty() && !queue.isEmpty()) {
                    currentPlayerIds.add(queue.get(0));
                    gameData.put("currentPlayerIds", currentPlayerIds);
                    log.debug("Current player initialized to {}", currentPlayerIds.get(0));
                }

                controlledSO.setAttribute(ATTR_GAME_DATA, gameData);
            } finally {
                controlledSO.endUpdate();
            }

            dispatch(controllerSO, itemId, EVT_POOL_PLAYER_ADDED, playerId, playersAfter[0]);
            return new ServiceResult();
        } catch (Exception e) {
            log.error("addPoolPlayer error", e);
            return new ServiceResult("Failed to add pool player: " + e.getMessage());
        }
    }

    public ServiceResult switchTurn(Object[] params) {
        log.info("switchTurn() triggered. params={}", Arrays.toString(params));
        try {
            IScope s = scope();
            if (s == null) return new ServiceResult("No scope");

            IConnection conn = Red5.getConnectionLocal();
            String itemId = (conn != null) ? String.valueOf(conn.getAttribute("itemId")) : null;
            if (itemId == null) return new ServiceResult("Missing itemId");

            ISharedObject controlledSO = getControlledSO(s, itemId);
            ISharedObject controllerSO = getControllerSO(s, itemId);

            controlledSO.beginUpdate();
            String newCurrent = null;
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> gameData = (Map<String, Object>) controlledSO.getAttribute(ATTR_GAME_DATA);
                if (gameData == null) {
                    gameData = ensureGameDataInitialized(controlledSO, itemId);
                }

                @SuppressWarnings("unchecked")
                List<String> queue = listAttr(controlledSO, ATTR_PLAYER_QUEUE, String.class);
                @SuppressWarnings("unchecked")
                List<String> currentPlayerIds = (List<String>) gameData.get("currentPlayerIds");
                if (currentPlayerIds == null) currentPlayerIds = new ArrayList<>();

                if (queue.size() >= 2) {
                    String current = currentPlayerIds.isEmpty() ? queue.get(0) : currentPlayerIds.get(0);
                    int idx = queue.indexOf(current);
                    int nextIdx = (idx >= 0) ? (idx + 1) % queue.size() : 0;
                    newCurrent = queue.get(nextIdx);
                    currentPlayerIds.clear();
                    currentPlayerIds.add(newCurrent);
                    gameData.put("currentPlayerIds", currentPlayerIds);
                    controlledSO.setAttribute(ATTR_GAME_DATA, gameData);
                    log.info("Turn changed -> {}", newCurrent);
                } else if (queue.size() == 1) {
                    newCurrent = queue.get(0);
                    currentPlayerIds.clear();
                    currentPlayerIds.add(newCurrent);
                    gameData.put("currentPlayerIds", currentPlayerIds);
                    controlledSO.setAttribute(ATTR_GAME_DATA, gameData);
                    log.info("Turn set -> {}", newCurrent);
                } else {
                    log.debug("switchTurn called but queue is empty for itemId={}", itemId);
                }
            } finally {
                controlledSO.endUpdate();
            }

            if (newCurrent != null) {
                dispatch(controllerSO, itemId, EVT_TURN_CHANGED, newCurrent);
                dispatch(controllerSO, itemId, EVT_POOL_TURN_CHANGED, newCurrent);
            }
            return new ServiceResult();
        } catch (Exception e) {
            log.error("switchTurn error", e);
            return new ServiceResult("Failed to switch turn: " + e.getMessage());
        }
    }

    public ServiceResult switchPoolTurn(Object[] params) {
        log.info("switchPoolTurn() triggered. params={}", Arrays.toString(params));
        try {
            IScope s = scope();
            if (s == null) return new ServiceResult("No scope");

            IConnection conn = Red5.getConnectionLocal();
            String itemId = (conn != null) ? String.valueOf(conn.getAttribute("itemId")) : null;
            if (itemId == null) return new ServiceResult("Missing itemId");

            ISharedObject controlledSO = getControlledSO(s, itemId);
            ISharedObject controllerSO = getControllerSO(s, itemId);

            controlledSO.beginUpdate();
            String newCurrent = null;
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> gameData = (Map<String, Object>) controlledSO.getAttribute(ATTR_GAME_DATA);
                if (gameData == null) {
                    gameData = ensureGameDataInitialized(controlledSO, itemId);
                }

                @SuppressWarnings("unchecked")
                List<String> queue = listAttr(controlledSO, ATTR_PLAYER_QUEUE, String.class);
                @SuppressWarnings("unchecked")
                List<String> currentPlayerIds = (List<String>) gameData.get("currentPlayerIds");
                if (currentPlayerIds == null) currentPlayerIds = new ArrayList<>();

                if (queue.size() >= 2) {
                    String current = currentPlayerIds.isEmpty() ? queue.get(0) : currentPlayerIds.get(0);
                    int idx = queue.indexOf(current);
                    int nextIdx = (idx >= 0) ? (idx + 1) % queue.size() : 0;
                    newCurrent = queue.get(nextIdx);
                    currentPlayerIds.clear();
                    currentPlayerIds.add(newCurrent);
                    gameData.put("currentPlayerIds", currentPlayerIds);
                    controlledSO.setAttribute(ATTR_GAME_DATA, gameData);
                    log.info("Pool turn changed -> {}", newCurrent);
                } else if (queue.size() == 1) {
                    newCurrent = queue.get(0);
                    currentPlayerIds.clear();
                    currentPlayerIds.add(newCurrent);
                    gameData.put("currentPlayerIds", currentPlayerIds);
                    controlledSO.setAttribute(ATTR_GAME_DATA, gameData);
                    log.info("Pool turn set -> {}", newCurrent);
                } else {
                    log.debug("switchPoolTurn called but queue is empty for itemId={}", itemId);
                }
            } finally {
                controlledSO.endUpdate();
            }

            if (newCurrent != null) {
                dispatch(controllerSO, itemId, EVT_POOL_TURN_CHANGED, newCurrent);
            }
            return new ServiceResult();
        } catch (Exception e) {
            log.error("switchPoolTurn error", e);
            return new ServiceResult("Failed to switch pool turn: " + e.getMessage());
        }
    }

    public ServiceResult removePlayerFromGame(Object[] params) {
        log.info("removePlayerFromGame() triggered. params={}", Arrays.toString(params));
        try {
            IScope s = scope();
            if (s == null) return new ServiceResult("No scope");

            String playerId = (params != null && params.length > 0) ? String.valueOf(params[0]) : null;
            if (playerId == null || playerId.isBlank()) {
                return new ServiceResult("Missing playerId");
            }

            IConnection conn = Red5.getConnectionLocal();
            String itemId = (conn != null) ? String.valueOf(conn.getAttribute("itemId")) : null;
            if (itemId == null) return new ServiceResult("Missing itemId");

            ISharedObject controlledSO = getControlledSO(s, itemId);
            ISharedObject controllerSO = getControllerSO(s, itemId);

            controlledSO.beginUpdate();
            try {
                Map<String, Object> gameData = ensureGameDataInitialized(controlledSO, itemId);
                List<String> ids = (List<String>) gameData.get("ids");
                if (ids != null && ids.remove(playerId)) {
                    gameData.put("ids", ids);
                    int newCount = ((Number) gameData.getOrDefault("players", 0)).intValue() - 1;
                    gameData.put("players", newCount);
                    log.debug("Player {} removed from itemId={}, players={}", playerId, itemId, newCount);
                }

                // Update current player IDs and queue as necessary
                // Ensure to handle cases where the current player is removed

                controlledSO.setAttribute(ATTR_GAME_DATA, gameData);
            } finally {
                controlledSO.endUpdate();
            }

            dispatch(controllerSO, itemId, EVT_PLAYER_LEFT, playerId);
            return new ServiceResult();
        } catch (Exception e) {
            log.error("removePlayerFromGame error", e);
            return new ServiceResult("Failed to remove player: " + e.getMessage());
        }
    }

    private void notifyPlayerJoined(ISharedObject controllerSO, String itemId, String playerId, int[] playersAfter) {
        // Fire both legacy and pool-specific events
        dispatch(controllerSO, itemId, EVT_PLAYER_JOINED, playerId, playersAfter[0]);
        dispatch(controllerSO, itemId, EVT_POOL_PLAYER_ADDED, playerId, playersAfter[0]);
    }

    private void setupControllerMeta(ISharedObject controllerSO, String itemId) {
        controllerSO.setAttribute(ATTR_HANDLER, itemId);

        // Include all event names clients might subscribe to
        List<String> methods = Arrays.asList(
            EVT_GAME_STARTED,
            EVT_PLAYER_JOINED,
            EVT_TURN_CHANGED,
            EVT_START_COUNTDOWN,
            EVT_PLAYER_LEFT,
            EVT_POOL_GAME_STARTED,
            EVT_POOL_PLAYER_ADDED,
            EVT_POOL_TURN_CHANGED
        );
        controllerSO.setAttribute(ATTR_METHODS, methods);
    }
}