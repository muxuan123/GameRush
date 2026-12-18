package com.hyperos.gamerush;

/** Result of a getprop query for one property. Immutable. */
public final class PropState {
    public enum Kind { LOADING, TRUE, FALSE, EMPTY, TIMEOUT, ERROR }

    public final Kind kind;

    private PropState(Kind kind) { this.kind = kind; }

    public static final PropState LOADING = new PropState(Kind.LOADING);
    public static final PropState TRUE = new PropState(Kind.TRUE);
    public static final PropState FALSE = new PropState(Kind.FALSE);
    public static final PropState EMPTY = new PropState(Kind.EMPTY);
    public static final PropState TIMEOUT = new PropState(Kind.TIMEOUT);
    public static final PropState ERROR = new PropState(Kind.ERROR);
}
