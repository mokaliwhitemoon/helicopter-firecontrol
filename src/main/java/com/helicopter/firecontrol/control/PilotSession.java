package com.helicopter.firecontrol.control;


import java.util.UUID;



























public final class PilotSession {

    






    public static final double MAX_DISTANCE = 8.0;

    
    private UUID user;

    
    private long lastSeenTick = Long.MIN_VALUE;

    
    private long startedAtTick = Long.MIN_VALUE;

    
    private boolean hasEverConnected = false;

    public UUID user() {
        return user;
    }

    public boolean hasUser() {
        return user != null;
    }

    
    public boolean isUser(UUID id) {
        return id != null && user != null && user.equals(id);
    }

    







    public boolean connect(UUID id, long gameTime) {
        if (id == null) {
            return false;
        }
        if (user != null) {
            return user.equals(id);
        }
        this.user = id;
        this.lastSeenTick = gameTime;
        this.startedAtTick = gameTime;
        this.hasEverConnected = true;
        return true;
    }

    


    public void forceConnectUuid(UUID id, long gameTime) {
        this.user = id;
        this.lastSeenTick = gameTime;
        this.startedAtTick = gameTime;
        this.hasEverConnected = id != null;
    }

        public UUID disconnect() {
        UUID old = this.user;
        this.user = null;
        this.lastSeenTick = Long.MIN_VALUE;
        this.startedAtTick = Long.MIN_VALUE;
        return old;
    }

    
































    public boolean heartbeatUuid(UUID id, double distanceSq, long gameTime,
                                 boolean sameDimension, boolean alive) {
        if (user == null) {
            return false;
        }
        if (!alive || id == null) {
            disconnect();
            return false;
        }
        if (!user.equals(id)) {
            
            return false;
        }
        if (!sameDimension) {
            disconnect();
            return false;
        }
        if (distanceSq > MAX_DISTANCE * MAX_DISTANCE) {
            disconnect();
            return false;
        }
        this.lastSeenTick = gameTime;
        return true;
    }

    
    public boolean heartbeatUuid(UUID id, double distanceSq, long gameTime,
                                 boolean sameDimension) {
        return heartbeatUuid(id, distanceSq, gameTime, sameDimension, true);
    }

    
    public long ticksSinceSeen(long gameTime) {
        if (user == null || lastSeenTick == Long.MIN_VALUE) {
            return -1;
        }
        return gameTime - lastSeenTick;
    }

    
    public long connectedTicks(long gameTime) {
        if (user == null || startedAtTick == Long.MIN_VALUE) {
            return 0;
        }
        return gameTime - startedAtTick;
    }
}
